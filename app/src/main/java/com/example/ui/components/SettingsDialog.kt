package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailySummary
import com.example.data.DrinkTone
import com.example.data.MenuItem
import com.example.data.PromptPayIdType
import com.example.data.PromptPayPayload
import com.example.data.StoreSettings
import com.example.ui.theme.BerryDanger
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenContainer
import com.example.ui.theme.MangoOrange
import com.example.ui.theme.PromptPayNavy
import java.io.File

@Composable
fun SettingsDialog(
    settings: StoreSettings,
    menuItems: List<MenuItem>,
    dailySummary: DailySummary,
    onDismiss: () -> Unit,
    onSaveSettings: (
        storeName: String,
        promptPayId: String,
        smallPrice: Int,
        largePrice: Int,
        toppingLabel0: String,
        toppingLabel5: String,
        toppingLabel10: String,
    ) -> Unit,
    onImportImage: suspend (Uri, String) -> String?,
    onSaveMenuItem: (MenuItem) -> Unit,
    onDeleteMenuItem: (String) -> Unit,
    onResetMenu: () -> Unit,
    onApplyDefaultPricesToAll: (smallPrice: Int, largePrice: Int) -> Unit,
    onResetDailySummary: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingItem by remember { mutableStateOf<MenuItem?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 700.dp)
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("settings_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 14.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ตั้งค่าร้านค้า & เมนู",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MangoOrange,
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("ร้านค้า & ปุ่มหัวข้อ", fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("settings_tab_store"),
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("จัดการเมนู (${menuItems.size})", fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("settings_tab_menu"),
                    )
                }

                if (selectedTab == 0) {
                    StoreSettingsTab(
                        settings = settings,
                        dailySummary = dailySummary,
                        onSave = { name, pp, s, l, t0, t5, t10 ->
                            onSaveSettings(name, pp, s, l, t0, t5, t10)
                            onDismiss()
                        },
                        onApplyPricesToAll = onApplyDefaultPricesToAll,
                        onResetSummary = onResetDailySummary,
                    )
                } else {
                    MenuManagerTab(
                        menuItems = menuItems,
                        onAddClick = {
                            editingItem = MenuItem(
                                id = "",
                                name = "",
                                emoji = "🥤",
                                toneId = DrinkTone.MANGO.id,
                                smallPrice = settings.defaultSmallPrice,
                                largePrice = settings.defaultLargePrice,
                            )
                            isAddingNew = true
                        },
                        onEditClick = { item ->
                            editingItem = item
                            isAddingNew = false
                        },
                        onDeleteClick = onDeleteMenuItem,
                        onResetMenu = onResetMenu,
                    )
                }
            }
        }
    }

    editingItem?.let { target ->
        MenuItemEditorDialog(
            initialItem = target,
            isNew = isAddingNew,
            onImportImage = onImportImage,
            onDismiss = { editingItem = null },
            onConfirm = { saved ->
                onSaveMenuItem(saved)
                editingItem = null
            },
            onDelete = if (!isAddingNew) { id ->
                onDeleteMenuItem(id)
                editingItem = null
            } else {
                null
            },
        )
    }
}

@Composable
private fun StoreSettingsTab(
    settings: StoreSettings,
    dailySummary: DailySummary,
    onSave: (String, String, Int, Int, String, String, String) -> Unit,
    onApplyPricesToAll: (Int, Int) -> Unit,
    onResetSummary: () -> Unit,
) {
    var storeName by remember(settings.storeName) { mutableStateOf(settings.storeName) }
    var promptPayInput by remember(settings.promptPayId) { mutableStateOf(settings.promptPayId) }
    var smallPriceText by remember(settings.defaultSmallPrice) { mutableStateOf(settings.defaultSmallPrice.toString()) }
    var largePriceText by remember(settings.defaultLargePrice) { mutableStateOf(settings.defaultLargePrice.toString()) }
    var toppingLabel0 by remember(settings.toppingLabel0) { mutableStateOf(settings.toppingLabel0) }
    var toppingLabel5 by remember(settings.toppingLabel5) { mutableStateOf(settings.toppingLabel5) }
    var toppingLabel10 by remember(settings.toppingLabel10) { mutableStateOf(settings.toppingLabel10) }

    val detectedType = PromptPayPayload.detectType(promptPayInput)
    val isPpValid = detectedType != PromptPayIdType.INVALID
    val parsedSmall = smallPriceText.toIntOrNull()?.coerceAtLeast(1) ?: 10
    val parsedLarge = largePriceText.toIntOrNull()?.coerceAtLeast(1) ?: 20

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        OutlinedTextField(
            value = storeName,
            onValueChange = { storeName = it.take(40) },
            label = { Text("ชื่อร้านค้า") },
            leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_store_name_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = promptPayInput,
                onValueChange = { raw ->
                    promptPayInput = raw.filter { it.isDigit() || it == '-' }.take(17)
                },
                label = { Text("เลขพร้อมเพย์ (มือถือ 10 หลัก / บัตรประชาชน 13 หลัก)") },
                placeholder = { Text("เช่น 0812345678") },
                leadingIcon = { Icon(Icons.Rounded.QrCode2, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = promptPayInput.isNotBlank() && !isPpValid,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_promptpay_input"),
            )
            if (promptPayInput.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (isPpValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = if (isPpValid) FreshGreen else BerryDanger,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isPpValid) {
                            "ตรวจพบ: ${detectedType.label} (${PromptPayPayload.formatDisplayId(promptPayInput)})"
                        } else {
                            "กรุณากรอกเบอร์มือถือ 10 หลัก (ขึ้นต้นด้วย 0) หรือเลข 13/15 หลัก"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPpValid) FreshGreen else BerryDanger,
                    )
                }
            }
        }

        // Editable topping chip labels section
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "ชื่อหัวข้อปุ่มท็อปปิ้ง (กดค้างที่ปุ่มหน้าหลักก็แก้ได้)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = toppingLabel0,
                    onValueChange = { toppingLabel0 = it.take(24) },
                    label = { Text("ปุ่มปกติ (+0฿)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_topping_label_0"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = toppingLabel5,
                        onValueChange = { toppingLabel5 = it.take(24) },
                        label = { Text("ปุ่ม +5฿") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_topping_label_5"),
                    )
                    OutlinedTextField(
                        value = toppingLabel10,
                        onValueChange = { toppingLabel10 = it.take(24) },
                        label = { Text("ปุ่ม +10฿") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_topping_label_10"),
                    )
                }
            }
        }

        // Default cup prices
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "ราคาแก้วเริ่มต้น (บาท)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = smallPriceText,
                        onValueChange = { smallPriceText = it.filter(Char::isDigit).take(4) },
                        label = { Text("แก้วเล็ก") },
                        prefix = { Text("฿") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = largePriceText,
                        onValueChange = { largePriceText = it.filter(Char::isDigit).take(4) },
                        label = { Text("แก้วใหญ่") },
                        prefix = { Text("฿") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedButton(
                    onClick = { onApplyPricesToAll(parsedSmall, parsedLarge) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text("ใช้ราคา ฿$parsedSmall / ฿$parsedLarge กับทุกเมนู")
                }
            }
        }

        // Today's sales summary card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = FreshGreenContainer.copy(alpha = 0.8f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "ยอดขายวันนี้",
                        style = MaterialTheme.typography.labelMedium,
                        color = FreshGreen,
                    )
                    Text(
                        text = "฿${dailySummary.totalRevenue} (${dailySummary.orderCount} ออเดอร์ • ${dailySummary.totalCups} แก้ว)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FreshGreen,
                    )
                }
                if (dailySummary.orderCount > 0 || dailySummary.totalRevenue > 0) {
                    TextButton(
                        onClick = onResetSummary,
                        colors = ButtonDefaults.textButtonColors(contentColor = BerryDanger),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("รีเซ็ต")
                    }
                }
            }
        }

        Button(
            onClick = {
                onSave(
                    storeName,
                    promptPayInput,
                    parsedSmall,
                    parsedLarge,
                    toppingLabel0,
                    toppingLabel5,
                    toppingLabel10,
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PromptPayNavy, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("settings_save_button"),
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "บันทึกการตั้งค่า",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun MenuManagerTab(
    menuItems: List<MenuItem>,
    onAddClick: () -> Unit,
    onEditClick: (MenuItem) -> Unit,
    onDeleteClick: (String) -> Unit,
    onResetMenu: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MangoOrange, contentColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("add_menu_item_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_add_menu), fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onResetMenu,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reset_menu_button"),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ค่าเริ่มต้น")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(menuItems, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = item.tone.lightBg.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, item.tone.accent.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!item.imagePath.isNullOrBlank()) {
                                AsyncImage(
                                    model = File(item.imagePath),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(item.emoji, fontSize = 22.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF281E16),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "เล็ก ฿${item.smallPrice} • ใหญ่ ฿${item.largePrice}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF5D4E42),
                            )
                        }
                        IconButton(
                            onClick = { onEditClick(item) },
                            modifier = Modifier.testTag("edit_menu_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_item),
                                tint = PromptPayNavy,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = { onDeleteClick(item.id) },
                            modifier = Modifier.testTag("delete_menu_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_item),
                                tint = BerryDanger,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
