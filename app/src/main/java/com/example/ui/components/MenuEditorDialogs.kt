package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DefaultMenu
import com.example.data.DrinkTone
import com.example.data.MenuItem
import com.example.data.StoreSettings
import com.example.ui.theme.BerryDanger
import com.example.ui.theme.MangoOrange
import com.example.ui.theme.PromptPayNavy
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun MenuItemEditorDialog(
    initialItem: MenuItem,
    isNew: Boolean,
    onImportImage: suspend (Uri, String) -> String?,
    onDismiss: () -> Unit,
    onConfirm: (MenuItem) -> Unit,
    onDelete: ((String) -> Unit)? = null,
) {
    var name by remember { mutableStateOf(initialItem.name) }
    var emoji by remember { mutableStateOf(initialItem.emoji) }
    var toneId by remember { mutableStateOf(initialItem.toneId) }
    var smallText by remember { mutableStateOf(initialItem.smallPrice.toString()) }
    var largeText by remember { mutableStateOf(initialItem.largePrice.toString()) }
    var imagePath by remember { mutableStateOf(initialItem.imagePath) }
    var isImporting by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val tone = DrinkTone.fromId(toneId)

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isImporting = true
            scope.launch {
                val importedPath = onImportImage(uri, initialItem.id.ifBlank { "custom" })
                if (importedPath != null) {
                    imagePath = importedPath
                }
                isImporting = false
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("menu_item_editor_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isNew) "เพิ่มเมนูน้ำปั่นใหม่" else "แก้ไขเมนู & รูปภาพ",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                // Image preview + Photo Picker button
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = tone.lightBg.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, tone.accent.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.9f))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                isImporting -> {
                                    CircularProgressIndicator(
                                        color = MangoOrange,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                                !imagePath.isNullOrBlank() -> {
                                    AsyncImage(
                                        model = File(imagePath!!),
                                        contentDescription = "รูปเมนู $name",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                else -> {
                                    Text(text = emoji, fontSize = 36.sp)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                enabled = !isImporting,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PromptPayNavy,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("pick_menu_image_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (imagePath.isNullOrBlank()) "เลือกรูปภาพ" else "เปลี่ยนรูปภาพ",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            if (!imagePath.isNullOrBlank()) {
                                TextButton(
                                    onClick = { imagePath = null },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BerryDanger),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("remove_menu_image_button"),
                                ) {
                                    Text("ลบรูป ใช้ไอคอนอีโมจิแทน", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text("ชื่อเมนู") },
                    placeholder = { Text("เช่น สับปะรดปั่น") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_menu_name_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = smallText,
                        onValueChange = { smallText = it.filter(Char::isDigit).take(4) },
                        label = { Text("แก้วเล็ก (฿)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = largeText,
                        onValueChange = { largeText = it.filter(Char::isDigit).take(4) },
                        label = { Text("แก้วใหญ่ (฿)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                }

                Text("ไอคอนสำรอง (เมื่อไม่ได้ใช้รูปภาพ)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DefaultMenu.quickEmojis.forEach { e ->
                        val selected = e == emoji && imagePath.isNullOrBlank()
                        Surface(
                            onClick = {
                                emoji = e
                                imagePath = null
                            },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MangoOrange else Color.Transparent,
                            ),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(e, fontSize = 22.sp)
                            }
                        }
                    }
                }

                Text("โทนสีการ์ดเมนู", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DrinkTone.entries.forEach { itemTone ->
                        val selected = itemTone.id == toneId
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(itemTone.lightBg)
                                .clickable { toneId = itemTone.id },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 28.dp else 20.dp)
                                    .clip(CircleShape)
                                    .background(itemTone.accent),
                            )
                        }
                    }
                }

                if (!isNew && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(initialItem.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = BerryDanger),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("editor_delete_menu_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ลบเมนูนี้ออกจากร้าน")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                    Button(
                        onClick = {
                            val cleanName = name.trim()
                            if (cleanName.isNotEmpty()) {
                                onConfirm(
                                    initialItem.copy(
                                        name = cleanName,
                                        emoji = emoji,
                                        toneId = toneId,
                                        smallPrice = smallText.toIntOrNull()?.coerceAtLeast(1) ?: 10,
                                        largePrice = largeText.toIntOrNull()?.coerceAtLeast(1) ?: 20,
                                        imagePath = imagePath,
                                    ),
                                )
                            }
                        },
                        enabled = name.trim().isNotEmpty() && !isImporting,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MangoOrange, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("editor_menu_save_button"),
                    ) {
                        Text(stringResource(R.string.btn_save), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ToppingLabelsEditorDialog(
    settings: StoreSettings,
    onDismiss: () -> Unit,
    onConfirm: (label0: String, label5: String, label10: String) -> Unit,
) {
    var label0 by remember(settings.toppingLabel0) { mutableStateOf(settings.toppingLabel0) }
    var label5 by remember(settings.toppingLabel5) { mutableStateOf(settings.toppingLabel5) }
    var label10 by remember(settings.toppingLabel10) { mutableStateOf(settings.toppingLabel10) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("topping_labels_editor_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = MangoOrange)
                        Text(
                            text = "แก้ไขชื่อหัวข้อท็อปปิ้ง",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                OutlinedTextField(
                    value = label0,
                    onValueChange = { label0 = it.take(24) },
                    label = { Text("ปุ่มราคาปกติ (+0฿)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topping_label_0_input"),
                )
                OutlinedTextField(
                    value = label5,
                    onValueChange = { label5 = it.take(24) },
                    label = { Text("ปุ่มเพิ่ม (+5฿)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topping_label_5_input"),
                )
                OutlinedTextField(
                    value = label10,
                    onValueChange = { label10 = it.take(24) },
                    label = { Text("ปุ่มเพิ่ม (+10฿)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topping_label_10_input"),
                )

                TextButton(
                    onClick = {
                        label0 = StoreSettings.DEFAULT_TOPPING_LABEL_0
                        label5 = StoreSettings.DEFAULT_TOPPING_LABEL_5
                        label10 = StoreSettings.DEFAULT_TOPPING_LABEL_10
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("คืนค่าชื่อเริ่มต้น")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                    Button(
                        onClick = { onConfirm(label0, label5, label10) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MangoOrange, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("topping_labels_save_button"),
                    ) {
                        Text(stringResource(R.string.btn_save), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
