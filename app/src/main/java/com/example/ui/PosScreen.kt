package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CupSize
import com.example.data.MenuItem
import com.example.ui.components.CartPanelContent
import com.example.ui.components.MenuItemEditorDialog
import com.example.ui.components.MobileCheckoutBar
import com.example.ui.components.PromptPayQrDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.ShopHeroBanner
import com.example.ui.components.SizeAndToppingBar
import com.example.ui.components.SmoothieMenuCard
import com.example.ui.components.ToppingLabelsEditorDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: PosViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PosEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.canUndoClear) "เลิกทำ" else null,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed && event.canUndoClear) {
                        viewModel.undoClearOrder()
                    }
                }
                PosEvent.PromptSettingsForPromptPay -> Unit
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
        ) {
            val isExpandedLayout = maxWidth >= 740.dp
            val gridColumns = when {
                maxWidth >= 1040.dp -> 4
                maxWidth >= 740.dp -> 3
                maxWidth >= 500.dp -> 3
                else -> 2
            }

            if (isExpandedLayout) {
                // Canonical Tablet POS Split Layout (60% Menu / 40% Live Order Cart)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MenuArea(
                        state = state,
                        columns = gridColumns,
                        onOpenSettings = viewModel::openSettings,
                        onSelectSize = viewModel::selectSize,
                        onSelectTopping = viewModel::selectToppingExtra,
                        onEditToppingLabels = viewModel::openToppingLabelsDialog,
                        onTapMenuItem = viewModel::addMenuItemToCart,
                        onLongPressMenuItem = viewModel::openQuickEditMenuItem,
                        bottomContentPadding = 16.dp,
                        modifier = Modifier
                            .weight(1.45f)
                            .fillMaxHeight(),
                    )

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 310.dp, max = 420.dp)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    ) {
                        CartPanelContent(
                            cartItems = state.cartItems,
                            settings = state.settings,
                            extraAmountText = state.extraAmountText,
                            extraAmount = state.extraAmount,
                            totalCups = state.totalCups,
                            grandTotal = state.grandTotal,
                            isGeneratingQr = state.isGeneratingQr,
                            onIncrement = viewModel::incrementCartItem,
                            onDecrement = viewModel::decrementCartItem,
                            onRemove = viewModel::removeCartItem,
                            onExtraAmountChanged = viewModel::updateExtraAmountText,
                            onQuickAddExtra = viewModel::addQuickExtraAmount,
                            onClearExtra = viewModel::clearExtraAmount,
                            onClearOrder = { viewModel.clearOrder(showUndo = true) },
                            onGenerateQr = viewModel::generatePromptPayQr,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                        )
                    }
                }
            } else {
                // Compact Phone POS Layout (Menu Grid + Sticky Bottom Checkout Bar)
                Box(modifier = Modifier.fillMaxSize()) {
                    MenuArea(
                        state = state,
                        columns = gridColumns,
                        onOpenSettings = viewModel::openSettings,
                        onSelectSize = viewModel::selectSize,
                        onSelectTopping = viewModel::selectToppingExtra,
                        onEditToppingLabels = viewModel::openToppingLabelsDialog,
                        onTapMenuItem = viewModel::addMenuItemToCart,
                        onLongPressMenuItem = viewModel::openQuickEditMenuItem,
                        bottomContentPadding = 108.dp,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                    )

                    MobileCheckoutBar(
                        totalCups = state.totalCups,
                        extraAmount = state.extraAmount,
                        grandTotal = state.grandTotal,
                        isGeneratingQr = state.isGeneratingQr,
                        onOpenCart = viewModel::openCartSheet,
                        onClearOrder = { viewModel.clearOrder(showUndo = true) },
                        onGenerateQr = viewModel::generatePromptPayQr,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }

    // Mobile Order Cart Bottom Sheet
    if (state.showCartSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissCartSheet,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            CartPanelContent(
                cartItems = state.cartItems,
                settings = state.settings,
                extraAmountText = state.extraAmountText,
                extraAmount = state.extraAmount,
                totalCups = state.totalCups,
                grandTotal = state.grandTotal,
                isGeneratingQr = state.isGeneratingQr,
                onIncrement = viewModel::incrementCartItem,
                onDecrement = viewModel::decrementCartItem,
                onRemove = viewModel::removeCartItem,
                onExtraAmountChanged = viewModel::updateExtraAmountText,
                onQuickAddExtra = viewModel::addQuickExtraAmount,
                onClearExtra = viewModel::clearExtraAmount,
                onClearOrder = { viewModel.clearOrder(showUndo = true) },
                onGenerateQr = viewModel::generatePromptPayQr,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }

    // Quick Edit Menu Item Dialog (opened by long-pressing a menu card!)
    state.quickEditMenuItem?.let { item ->
        MenuItemEditorDialog(
            initialItem = item,
            isNew = false,
            onImportImage = viewModel::importMenuImage,
            onDismiss = viewModel::dismissQuickEditMenuItem,
            onConfirm = { saved -> viewModel.addOrUpdateMenuItem(saved, showToast = true) },
            onDelete = viewModel::deleteMenuItem,
        )
    }

    // Quick Edit Topping Labels Dialog (opened by long-pressing a topping chip!)
    if (state.showToppingLabelsDialog) {
        ToppingLabelsEditorDialog(
            settings = state.settings,
            onDismiss = viewModel::dismissToppingLabelsDialog,
            onConfirm = viewModel::saveToppingLabels,
        )
    }

    // Store & Menu Settings Dialog
    if (state.showSettingsDialog) {
        SettingsDialog(
            settings = state.settings,
            menuItems = state.menuItems,
            dailySummary = state.dailySummary,
            onDismiss = viewModel::dismissSettings,
            onSaveSettings = viewModel::saveSettings,
            onImportImage = viewModel::importMenuImage,
            onSaveMenuItem = { item -> viewModel.addOrUpdateMenuItem(item, showToast = false) },
            onDeleteMenuItem = viewModel::deleteMenuItem,
            onResetMenu = viewModel::resetMenuToDefaults,
            onApplyDefaultPricesToAll = viewModel::applyDefaultPricesToAllMenu,
            onResetDailySummary = viewModel::resetDailySummary,
        )
    }

    // Customer-facing PromptPay QR Code Payment Modal
    state.activeQrOrder?.let { qrOrder ->
        PromptPayQrDialog(
            order = qrOrder,
            settings = state.settings,
            onDismiss = viewModel::dismissQrDialog,
            onCompleteOrder = viewModel::completeOrderAndReset,
        )
    }
}

@Composable
private fun MenuArea(
    state: PosUiState,
    columns: Int,
    onOpenSettings: () -> Unit,
    onSelectSize: (CupSize) -> Unit,
    onSelectTopping: (Int) -> Unit,
    onEditToppingLabels: () -> Unit,
    onTapMenuItem: (MenuItem) -> Unit,
    onLongPressMenuItem: (MenuItem) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomContentPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "hero_banner") {
            ShopHeroBanner(
                storeName = state.settings.storeName,
                promptPayId = state.settings.promptPayId,
                isPromptPayReady = state.isPromptPayConfigured,
                dailySummary = state.dailySummary,
                onOpenSettings = onOpenSettings,
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }, key = "size_topping_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(modifier = Modifier.height(2.dp))
                SizeAndToppingBar(
                    selectedSize = state.selectedSize,
                    settings = state.settings,
                    selectedToppingExtra = state.selectedToppingExtra,
                    onSelectSize = onSelectSize,
                    onSelectTopping = onSelectTopping,
                    onEditToppingLabels = onEditToppingLabels,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "เมนูน้ำปั่นยอดฮิต",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "แตะเพิ่ม • กดค้างแก้ไข",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        items(state.menuItems, key = { it.id }) { item ->
            SmoothieMenuCard(
                item = item,
                selectedSize = state.selectedSize,
                toppingExtra = state.selectedToppingExtra,
                quantityInCart = state.countInCart(item.id),
                onTapAdd = { onTapMenuItem(item) },
                onLongPressEdit = { onLongPressMenuItem(item) },
            )
        }
    }
}
