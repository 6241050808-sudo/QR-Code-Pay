package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

class PosRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): StoreSettings {
        val storeName = prefs.getString(KEY_STORE_NAME, null)?.takeIf { it.isNotBlank() }
            ?: "ร้านน้ำปั่นสดชื่น"
        val promptPayId = prefs.getString(KEY_PROMPTPAY_ID, "") ?: ""
        val smallPrice = prefs.getInt(KEY_SMALL_PRICE, 10).coerceAtLeast(1)
        val largePrice = prefs.getInt(KEY_LARGE_PRICE, 20).coerceAtLeast(1)
        val topping0 = prefs.getString(KEY_TOPPING_LABEL_0, null)?.takeIf { it.isNotBlank() }
            ?: StoreSettings.DEFAULT_TOPPING_LABEL_0
        val topping5 = prefs.getString(KEY_TOPPING_LABEL_5, null)?.takeIf { it.isNotBlank() }
            ?: StoreSettings.DEFAULT_TOPPING_LABEL_5
        val topping10 = prefs.getString(KEY_TOPPING_LABEL_10, null)?.takeIf { it.isNotBlank() }
            ?: StoreSettings.DEFAULT_TOPPING_LABEL_10
        return StoreSettings(
            storeName = storeName,
            promptPayId = promptPayId,
            defaultSmallPrice = smallPrice,
            defaultLargePrice = largePrice,
            toppingLabel0 = topping0,
            toppingLabel5 = topping5,
            toppingLabel10 = topping10,
        )
    }

    fun saveSettings(settings: StoreSettings) {
        prefs.edit()
            .putString(KEY_STORE_NAME, settings.storeName.trim())
            .putString(KEY_PROMPTPAY_ID, PromptPayPayload.digitsOnly(settings.promptPayId))
            .putInt(KEY_SMALL_PRICE, settings.defaultSmallPrice.coerceAtLeast(1))
            .putInt(KEY_LARGE_PRICE, settings.defaultLargePrice.coerceAtLeast(1))
            .putString(
                KEY_TOPPING_LABEL_0,
                settings.toppingLabel0.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_0 },
            )
            .putString(
                KEY_TOPPING_LABEL_5,
                settings.toppingLabel5.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_5 },
            )
            .putString(
                KEY_TOPPING_LABEL_10,
                settings.toppingLabel10.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_10 },
            )
            .apply()
    }

    fun loadMenuItems(): List<MenuItem> {
        val raw = prefs.getString(KEY_MENU_ITEMS, null) ?: return DefaultMenu.items
        return try {
            val array = JSONArray(raw)
            val parsed = buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val name = obj.optString("name").takeIf { it.isNotBlank() } ?: continue
                    val emoji = obj.optString("emoji").ifBlank { "🥤" }
                    val toneId = obj.optString("toneId").ifBlank { DrinkTone.MANGO.id }
                    val small = obj.optInt("smallPrice", 10).coerceAtLeast(1)
                    val large = obj.optInt("largePrice", 20).coerceAtLeast(1)
                    val imagePath = obj.optString("imagePath").takeIf {
                        it.isNotBlank() && File(it).exists()
                    }
                    add(MenuItem(id, name, emoji, toneId, small, large, imagePath))
                }
            }
            if (parsed.isEmpty()) DefaultMenu.items else parsed
        } catch (_: Exception) {
            DefaultMenu.items
        }
    }

    fun saveMenuItems(items: List<MenuItem>) {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("name", item.name.trim())
                .put("emoji", item.emoji)
                .put("toneId", item.toneId)
                .put("smallPrice", item.smallPrice)
                .put("largePrice", item.largePrice)
                .put("imagePath", item.imagePath ?: "")
            array.put(obj)
        }
        prefs.edit().putString(KEY_MENU_ITEMS, array.toString()).apply()
    }

    /**
     * Copies a user-picked image from the Android Photo Picker into internal app storage,
     * downscaling it to keep the menu grid crisp and fast even offline.
     */
    fun copyMenuImageToInternalStorage(uri: Uri, menuItemId: String): String? {
        return try {
            val dir = File(context.filesDir, MENU_IMAGES_DIR).apply { mkdirs() }
            val safeId = menuItemId.filter { it.isLetterOrDigit() || it == '_' }.ifBlank { "menu" }
            val destFile = File(dir, "${safeId}_${System.currentTimeMillis()}.jpg")

            // Decode bounds first to prevent OOM on high-resolution photos
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val targetMax = 512f
            val ratio = (targetMax / max(decoded.width, decoded.height).toFloat()).coerceAtMost(1f)
            val finalBitmap = if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                    true,
                ).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            FileOutputStream(destFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            finalBitmap.recycle()
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteMenuImageFile(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists() && file.parentFile?.name == MENU_IMAGES_DIR) {
                file.delete()
            }
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    fun loadDailySummary(): DailySummary {
        val today = todayKey()
        val savedDate = prefs.getString(KEY_SUMMARY_DATE, "") ?: ""
        if (savedDate != today) {
            return DailySummary(dateKey = today, orderCount = 0, totalRevenue = 0, totalCups = 0)
        }
        return DailySummary(
            dateKey = today,
            orderCount = prefs.getInt(KEY_SUMMARY_ORDERS, 0),
            totalRevenue = prefs.getInt(KEY_SUMMARY_REVENUE, 0),
            totalCups = prefs.getInt(KEY_SUMMARY_CUPS, 0),
        )
    }

    fun recordSale(amount: Int, cups: Int): DailySummary {
        val current = loadDailySummary()
        val updated = current.copy(
            orderCount = current.orderCount + 1,
            totalRevenue = current.totalRevenue + amount.coerceAtLeast(0),
            totalCups = current.totalCups + cups.coerceAtLeast(0),
        )
        prefs.edit()
            .putString(KEY_SUMMARY_DATE, updated.dateKey)
            .putInt(KEY_SUMMARY_ORDERS, updated.orderCount)
            .putInt(KEY_SUMMARY_REVENUE, updated.totalRevenue)
            .putInt(KEY_SUMMARY_CUPS, updated.totalCups)
            .apply()
        return updated
    }

    fun resetDailySummary(): DailySummary {
        val today = todayKey()
        val reset = DailySummary(dateKey = today, orderCount = 0, totalRevenue = 0, totalCups = 0)
        prefs.edit()
            .putString(KEY_SUMMARY_DATE, today)
            .putInt(KEY_SUMMARY_ORDERS, 0)
            .putInt(KEY_SUMMARY_REVENUE, 0)
            .putInt(KEY_SUMMARY_CUPS, 0)
            .apply()
        return reset
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    companion object {
        private const val PREFS_NAME = "smoothie_pos_prefs"
        private const val MENU_IMAGES_DIR = "menu_images"
        private const val KEY_STORE_NAME = "store_name"
        private const val KEY_PROMPTPAY_ID = "promptpay_id"
        private const val KEY_SMALL_PRICE = "default_small_price"
        private const val KEY_LARGE_PRICE = "default_large_price"
        private const val KEY_TOPPING_LABEL_0 = "topping_label_0"
        private const val KEY_TOPPING_LABEL_5 = "topping_label_5"
        private const val KEY_TOPPING_LABEL_10 = "topping_label_10"
        private const val KEY_MENU_ITEMS = "menu_items_json"
        private const val KEY_SUMMARY_DATE = "summary_date"
        private const val KEY_SUMMARY_ORDERS = "summary_orders"
        private const val KEY_SUMMARY_REVENUE = "summary_revenue"
        private const val KEY_SUMMARY_CUPS = "summary_cups"
    }
}
