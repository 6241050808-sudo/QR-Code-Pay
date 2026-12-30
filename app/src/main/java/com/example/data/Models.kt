package com.example.data

import androidx.compose.ui.graphics.Color

enum class CupSize(val label: String, val shortLabel: String) {
    SMALL("แก้วเล็ก", "เล็ก"),
    LARGE("แก้วใหญ่", "ใหญ่"),
}

enum class DrinkTone(
    val id: String,
    val label: String,
    val lightBg: Color,
    val accent: Color,
    val darkBg: Color,
) {
    WATERMELON("watermelon", "แตงโม", Color(0xFFFFE5E8), Color(0xFFEF476F), Color(0xFF421C24)),
    MANGO("mango", "มะม่วง", Color(0xFFFFF3C7), Color(0xFFF59E0B), Color(0xFF3E2F0A)),
    STRAWBERRY("strawberry", "สตรอว์เบอร์รี", Color(0xFFFFE0EA), Color(0xFFE11D62), Color(0xFF3F1627)),
    ORANGE("orange", "ส้ม", Color(0xFFFFE9D6), Color(0xFFFF7A1A), Color(0xFF42240E)),
    KIWI("kiwi", "กีวี", Color(0xFFE5F8DF), Color(0xFF2EA44F), Color(0xFF17351F)),
    MILK("milk", "นมสด", Color(0xFFE3F5FF), Color(0xFF1FA2E6), Color(0xFF112F42)),
    COCOA("cocoa", "โกโก้", Color(0xFFEEE3DB), Color(0xFF7B4B2A), Color(0xFF312219)),
    THAI_TEA("thai_tea", "ชาเย็น", Color(0xFFFFE6D1), Color(0xFFD9641E), Color(0xFF3D200E)),
    BERRY("berry", "เบอร์รี", Color(0xFFECE4FF), Color(0xFF7C4DFF), Color(0xFF2A1D45));

    companion object {
        fun fromId(id: String): DrinkTone = entries.firstOrNull { it.id == id } ?: MANGO
    }
}

data class MenuItem(
    val id: String,
    val name: String,
    val emoji: String,
    val toneId: String,
    val smallPrice: Int = 10,
    val largePrice: Int = 20,
    val imagePath: String? = null,
) {
    val tone: DrinkTone get() = DrinkTone.fromId(toneId)

    fun priceFor(size: CupSize): Int = when (size) {
        CupSize.SMALL -> smallPrice
        CupSize.LARGE -> largePrice
    }
}

data class CartItem(
    val key: String,
    val menuItemId: String,
    val name: String,
    val emoji: String,
    val toneId: String,
    val size: CupSize,
    val unitBasePrice: Int,
    val toppingExtra: Int,
    val quantity: Int,
    val imagePath: String? = null,
) {
    val unitPrice: Int get() = unitBasePrice + toppingExtra
    val subtotal: Int get() = unitPrice * quantity
    val tone: DrinkTone get() = DrinkTone.fromId(toneId)

    fun detailLabel(settings: StoreSettings): String = buildString {
        append(size.label)
        if (toppingExtra > 0) {
            append(" • ")
            append(settings.toppingLabel(toppingExtra))
        }
    }
}

data class StoreSettings(
    val storeName: String = "ร้านน้ำปั่นสดชื่น",
    val promptPayId: String = "",
    val defaultSmallPrice: Int = 10,
    val defaultLargePrice: Int = 20,
    val toppingLabel0: String = DEFAULT_TOPPING_LABEL_0,
    val toppingLabel5: String = DEFAULT_TOPPING_LABEL_5,
    val toppingLabel10: String = DEFAULT_TOPPING_LABEL_10,
) {
    fun toppingLabel(extra: Int): String = when (extra) {
        0 -> toppingLabel0.ifBlank { DEFAULT_TOPPING_LABEL_0 }
        5 -> toppingLabel5.ifBlank { DEFAULT_TOPPING_LABEL_5 }
        10 -> toppingLabel10.ifBlank { DEFAULT_TOPPING_LABEL_10 }
        else -> "+${extra}฿"
    }

    companion object {
        const val DEFAULT_TOPPING_LABEL_0 = "ปกติ"
        const val DEFAULT_TOPPING_LABEL_5 = "+5฿ ท็อปปิ้ง"
        const val DEFAULT_TOPPING_LABEL_10 = "+10฿ พิเศษ"
    }
}

data class DailySummary(
    val dateKey: String = "",
    val orderCount: Int = 0,
    val totalRevenue: Int = 0,
    val totalCups: Int = 0,
)

object DefaultMenu {
    val items: List<MenuItem> = listOf(
        MenuItem("watermelon", "แตงโมปั่น", "🍉", DrinkTone.WATERMELON.id, 10, 20),
        MenuItem("mango", "มะม่วงปั่น", "🥭", DrinkTone.MANGO.id, 10, 20),
        MenuItem("strawberry", "สตรอว์เบอร์รีปั่น", "🍓", DrinkTone.STRAWBERRY.id, 10, 20),
        MenuItem("orange", "ส้มปั่น", "🍊", DrinkTone.ORANGE.id, 10, 20),
        MenuItem("kiwi", "กีวีปั่น", "🥝", DrinkTone.KIWI.id, 10, 20),
        MenuItem("milk", "นมสดปั่น", "🥛", DrinkTone.MILK.id, 10, 20),
        MenuItem("cocoa", "โกโก้ปั่น", "🍫", DrinkTone.COCOA.id, 10, 20),
        MenuItem("thai_tea", "ชาเย็นปั่น", "🧋", DrinkTone.THAI_TEA.id, 10, 20),
    )

    val quickEmojis: List<String> = listOf(
        "🍉", "🥭", "🍓", "🍊", "🥝", "🥛", "🍫", "🧋",
        "🍍", "🍋", "🥑", "🫐", "🍇", "🍌", "🥥", "🍵",
        "🍑", "🍈", "🍎", "🍒", "☕", "🧃",
    )
}
