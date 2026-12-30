package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.CupSize
import com.example.data.DailySummary
import com.example.data.DefaultMenu
import com.example.data.MenuItem
import com.example.data.PosRepository
import com.example.data.PromptPayPayload
import com.example.data.StoreSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class ActiveQrOrder(
    val payload: String,
    val qrBitmap: Bitmap,
    val storeName: String,
    val formattedPromptPayId: String,
    val totalAmount: Int,
    val itemsSnapshot: List<CartItem>,
    val extraAmount: Int,
)

sealed interface PosEvent {
    data class ShowMessage(val message: String, val canUndoClear: Boolean = false) : PosEvent
    data object PromptSettingsForPromptPay : PosEvent
}

data class PosUiState(
    val settings: StoreSettings = StoreSettings(),
    val menuItems: List<MenuItem> = DefaultMenu.items,
    val selectedSize: CupSize = CupSize.SMALL,
    val selectedToppingExtra: Int = 0,
    val cartItems: List<CartItem> = emptyList(),
    val extraAmountText: String = "",
    val dailySummary: DailySummary = DailySummary(),
    val activeQrOrder: ActiveQrOrder? = null,
    val isGeneratingQr: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showCartSheet: Boolean = false,
    val quickEditMenuItem: MenuItem? = null,
    val showToppingLabelsDialog: Boolean = false,
) {
    val cartSubtotal: Int get() = cartItems.sumOf { it.subtotal }
    val extraAmount: Int get() = extraAmountText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val grandTotal: Int get() = cartSubtotal + extraAmount
    val totalCups: Int get() = cartItems.sumOf { it.quantity }
    val hasOrder: Boolean get() = cartItems.isNotEmpty() || extraAmount > 0
    val isPromptPayConfigured: Boolean get() = PromptPayPayload.isValidId(settings.promptPayId)

    fun countInCart(menuItemId: String): Int =
        cartItems.filter { it.menuItemId == menuItemId }.sumOf { it.quantity }
}

class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PosRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        PosUiState(
            settings = repository.loadSettings(),
            menuItems = repository.loadMenuItems(),
            dailySummary = repository.loadDailySummary(),
        ),
    )
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PosEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<PosEvent> = _events.asSharedFlow()

    private var lastClearedCart: List<CartItem> = emptyList()
    private var lastClearedExtra: String = ""

    fun selectSize(size: CupSize) {
        _uiState.update { it.copy(selectedSize = size) }
    }

    fun selectToppingExtra(extraBaht: Int) {
        _uiState.update { state ->
            val next = if (state.selectedToppingExtra == extraBaht) 0 else extraBaht
            state.copy(selectedToppingExtra = next)
        }
    }

    fun addMenuItemToCart(menuItem: MenuItem) {
        _uiState.update { state ->
            val size = state.selectedSize
            val topping = state.selectedToppingExtra
            val key = "${menuItem.id}_${size.name}_$topping"
            val currentList = state.cartItems.toMutableList()
            val idx = currentList.indexOfFirst { it.key == key }
            if (idx >= 0) {
                val existing = currentList[idx]
                currentList[idx] = existing.copy(quantity = existing.quantity + 1)
            } else {
                currentList.add(
                    CartItem(
                        key = key,
                        menuItemId = menuItem.id,
                        name = menuItem.name,
                        emoji = menuItem.emoji,
                        toneId = menuItem.toneId,
                        size = size,
                        unitBasePrice = menuItem.priceFor(size),
                        toppingExtra = topping,
                        quantity = 1,
                        imagePath = menuItem.imagePath,
                    ),
                )
            }
            state.copy(cartItems = currentList)
        }
    }

    fun incrementCartItem(key: String) {
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.key == key) item.copy(quantity = item.quantity + 1) else item
                },
            )
        }
    }

    fun decrementCartItem(key: String) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { item ->
                if (item.key != key) {
                    item
                } else if (item.quantity > 1) {
                    item.copy(quantity = item.quantity - 1)
                } else {
                    null
                }
            }
            state.copy(cartItems = updated)
        }
    }

    fun removeCartItem(key: String) {
        _uiState.update { state ->
            state.copy(cartItems = state.cartItems.filterNot { it.key == key })
        }
    }

    fun updateExtraAmountText(raw: String) {
        val cleaned = raw.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(extraAmountText = cleaned) }
    }

    fun addQuickExtraAmount(amount: Int) {
        _uiState.update { state ->
            val next = (state.extraAmount + amount).coerceAtMost(999999)
            state.copy(extraAmountText = next.toString())
        }
    }

    fun clearExtraAmount() {
        _uiState.update { it.copy(extraAmountText = "") }
    }

    fun clearOrder(showUndo: Boolean = true) {
        val current = _uiState.value
        if (!current.hasOrder) return
        lastClearedCart = current.cartItems
        lastClearedExtra = current.extraAmountText
        _uiState.update {
            it.copy(
                cartItems = emptyList(),
                extraAmountText = "",
                selectedToppingExtra = 0,
                showCartSheet = false,
            )
        }
        if (showUndo) {
            _events.tryEmit(PosEvent.ShowMessage("ล้างรายการแล้ว", canUndoClear = true))
        }
    }

    fun undoClearOrder() {
        if (lastClearedCart.isEmpty() && lastClearedExtra.isEmpty()) return
        _uiState.update {
            it.copy(
                cartItems = lastClearedCart,
                extraAmountText = lastClearedExtra,
            )
        }
        lastClearedCart = emptyList()
        lastClearedExtra = ""
    }

    fun openCartSheet() {
        _uiState.update { it.copy(showCartSheet = true) }
    }

    fun dismissCartSheet() {
        _uiState.update { it.copy(showCartSheet = false) }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun dismissSettings() {
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    fun openQuickEditMenuItem(item: MenuItem) {
        _uiState.update { it.copy(quickEditMenuItem = item) }
    }

    fun dismissQuickEditMenuItem() {
        _uiState.update { it.copy(quickEditMenuItem = null) }
    }

    fun openToppingLabelsDialog() {
        _uiState.update { it.copy(showToppingLabelsDialog = true) }
    }

    fun dismissToppingLabelsDialog() {
        _uiState.update { it.copy(showToppingLabelsDialog = false) }
    }

    fun saveToppingLabels(label0: String, label5: String, label10: String) {
        val current = _uiState.value.settings
        val updated = current.copy(
            toppingLabel0 = label0.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_0 },
            toppingLabel5 = label5.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_5 },
            toppingLabel10 = label10.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_10 },
        )
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated, showToppingLabelsDialog = false) }
        _events.tryEmit(PosEvent.ShowMessage("อัปเดตชื่อหัวข้อท็อปปิ้งแล้ว"))
    }

    suspend fun importMenuImage(uri: Uri, menuItemId: String): String? =
        withContext(Dispatchers.IO) {
            repository.copyMenuImageToInternalStorage(uri, menuItemId)
        }

    fun generatePromptPayQr() {
        val state = _uiState.value
        if (!state.isPromptPayConfigured) {
            _events.tryEmit(PosEvent.ShowMessage("กรุณาตั้งค่าเลขพร้อมเพย์ให้ถูกต้องก่อนสร้าง QR"))
            _events.tryEmit(PosEvent.PromptSettingsForPromptPay)
            _uiState.update { it.copy(showSettingsDialog = true) }
            return
        }
        val total = state.grandTotal
        if (total <= 0) {
            _events.tryEmit(PosEvent.ShowMessage("กรุณาเลือกเมนูหรือกรอกยอดเงินก่อน"))
            return
        }

        _uiState.update { it.copy(isGeneratingQr = true, showCartSheet = false) }
        val settings = state.settings
        val itemsSnapshot = state.cartItems
        val extraSnapshot = state.extraAmount

        viewModelScope.launch {
            try {
                val (payload, bitmap) = withContext(Dispatchers.Default) {
                    val p = PromptPayPayload.generate(settings.promptPayId, total.toDouble())
                    val bmp = PromptPayPayload.generateQrBitmap(p, sizePx = 768)
                    p to bmp
                }
                _uiState.update {
                    it.copy(
                        isGeneratingQr = false,
                        activeQrOrder = ActiveQrOrder(
                            payload = payload,
                            qrBitmap = bitmap,
                            storeName = settings.storeName,
                            formattedPromptPayId = PromptPayPayload.formatDisplayId(settings.promptPayId),
                            totalAmount = total,
                            itemsSnapshot = itemsSnapshot,
                            extraAmount = extraSnapshot,
                        ),
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isGeneratingQr = false) }
                _events.tryEmit(PosEvent.ShowMessage("สร้าง QR ไม่สำเร็จ: ${e.message ?: "กรุณาตรวจสอบเลขพร้อมเพย์"}"))
            }
        }
    }

    fun dismissQrDialog() {
        _uiState.update { it.copy(activeQrOrder = null) }
    }

    fun completeOrderAndReset() {
        val qrOrder = _uiState.value.activeQrOrder ?: return
        val cups = qrOrder.itemsSnapshot.sumOf { it.quantity }
        val updatedSummary = repository.recordSale(qrOrder.totalAmount, cups)
        lastClearedCart = emptyList()
        lastClearedExtra = ""
        _uiState.update {
            it.copy(
                activeQrOrder = null,
                cartItems = emptyList(),
                extraAmountText = "",
                selectedToppingExtra = 0,
                dailySummary = updatedSummary,
            )
        }
        _events.tryEmit(PosEvent.ShowMessage("บันทึกยอด ฿${qrOrder.totalAmount} เรียบร้อย พร้อมรับออเดอร์ใหม่"))
    }

    fun saveSettings(
        storeName: String,
        promptPayId: String,
        smallPrice: Int,
        largePrice: Int,
        toppingLabel0: String,
        toppingLabel5: String,
        toppingLabel10: String,
    ) {
        val cleaned = StoreSettings(
            storeName = storeName.trim().ifBlank { "ร้านน้ำปั่นสดชื่น" },
            promptPayId = PromptPayPayload.digitsOnly(promptPayId),
            defaultSmallPrice = smallPrice.coerceAtLeast(1),
            defaultLargePrice = largePrice.coerceAtLeast(1),
            toppingLabel0 = toppingLabel0.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_0 },
            toppingLabel5 = toppingLabel5.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_5 },
            toppingLabel10 = toppingLabel10.trim().ifBlank { StoreSettings.DEFAULT_TOPPING_LABEL_10 },
        )
        repository.saveSettings(cleaned)
        _uiState.update { it.copy(settings = cleaned) }
        _events.tryEmit(PosEvent.ShowMessage("บันทึกการตั้งค่าร้านค้าแล้ว"))
    }

    fun addOrUpdateMenuItem(item: MenuItem, showToast: Boolean = false) {
        _uiState.update { state ->
            val oldItem = state.menuItems.firstOrNull { it.id == item.id }
            if (oldItem != null && oldItem.imagePath != null && oldItem.imagePath != item.imagePath) {
                repository.deleteMenuImageFile(oldItem.imagePath)
            }
            val savedItem = if (oldItem != null) item else item.copy(id = "custom_${UUID.randomUUID()}")
            val updatedMenu = if (oldItem != null) {
                state.menuItems.map { if (it.id == savedItem.id) savedItem else it }
            } else {
                state.menuItems + savedItem
            }
            repository.saveMenuItems(updatedMenu)

            // Sync updated name, emoji, tone, and image to any matching items already in the cart
            val updatedCart = state.cartItems.map { cartItem ->
                if (cartItem.menuItemId == savedItem.id) {
                    cartItem.copy(
                        name = savedItem.name,
                        emoji = savedItem.emoji,
                        toneId = savedItem.toneId,
                        imagePath = savedItem.imagePath,
                    )
                } else {
                    cartItem
                }
            }
            state.copy(
                menuItems = updatedMenu,
                cartItems = updatedCart,
                quickEditMenuItem = null,
            )
        }
        if (showToast) {
            _events.tryEmit(PosEvent.ShowMessage("บันทึกเมนู \"${item.name}\" แล้ว"))
        }
    }

    fun deleteMenuItem(id: String) {
        _uiState.update { state ->
            if (state.menuItems.size <= 1) {
                _events.tryEmit(PosEvent.ShowMessage("ต้องมีอย่างน้อย 1 เมนูในร้าน"))
                return@update state
            }
            val target = state.menuItems.firstOrNull { it.id == id }
            repository.deleteMenuImageFile(target?.imagePath)
            val updated = state.menuItems.filterNot { it.id == id }
            repository.saveMenuItems(updated)
            state.copy(
                menuItems = updated,
                cartItems = state.cartItems.filterNot { it.menuItemId == id },
                quickEditMenuItem = null,
            )
        }
    }

    fun resetMenuToDefaults() {
        val current = _uiState.value.menuItems
        current.forEach { repository.deleteMenuImageFile(it.imagePath) }
        val defaults = DefaultMenu.items
        repository.saveMenuItems(defaults)
        _uiState.update { it.copy(menuItems = defaults) }
        _events.tryEmit(PosEvent.ShowMessage("คืนค่าเมนูเริ่มต้น 8 รายการแล้ว"))
    }

    fun applyDefaultPricesToAllMenu(smallPrice: Int, largePrice: Int) {
        val s = smallPrice.coerceAtLeast(1)
        val l = largePrice.coerceAtLeast(1)
        _uiState.update { state ->
            val updated = state.menuItems.map { it.copy(smallPrice = s, largePrice = l) }
            repository.saveMenuItems(updated)
            state.copy(menuItems = updated)
        }
        _events.tryEmit(PosEvent.ShowMessage("อัปเดตราคาแก้วเล็ก ฿$s / แก้วใหญ่ ฿$l ทุกเมนูแล้ว"))
    }

    fun resetDailySummary() {
        val reset = repository.resetDailySummary()
        _uiState.update { it.copy(dailySummary = reset) }
        _events.tryEmit(PosEvent.ShowMessage("รีเซ็ตยอดขายวันนี้แล้ว"))
    }
}
