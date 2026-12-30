package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CupSize
import com.example.data.DailySummary
import com.example.data.MenuItem
import com.example.data.PromptPayPayload
import com.example.data.StoreSettings
import java.io.File
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenContainer
import com.example.ui.theme.MangoOrange
import com.example.ui.theme.PastelYellow
import com.example.ui.theme.PromptPayNavy
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunnyYellow

@Composable
fun ShopHeroBanner(
    storeName: String,
    promptPayId: String,
    isPromptPayReady: Boolean,
    dailySummary: DailySummary,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_smoothie_hero)
    } else {
        null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 126.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_smoothie_hero,
                contentDescription = stringResource(R.string.cd_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )

            // Soft left-side readability wash so Thai typography stays razor sharp over the hero art
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                            0.55f to MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                            0.85f to Color.Transparent,
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = storeName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        // PromptPay status badge (tappable to jump into settings)
                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(99.dp),
                            color = if (isPromptPayReady) PromptPayNavy else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.testTag("promptpay_status_badge"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPromptPayReady) Icons.Rounded.QrCode2 else Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = if (isPromptPayReady) Color.White else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (isPromptPayReady) {
                                        "พร้อมเพย์ ${PromptPayPayload.formatDisplayId(promptPayId)}"
                                    } else {
                                        "กดตั้งค่าเลขพร้อมเพย์"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isPromptPayReady) Color.White else MaterialTheme.colorScheme.error,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // 48dp+ accessible Settings button
                    Surface(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Today's mini shift counter chip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FreshGreenContainer.copy(alpha = 0.95f),
                    ) {
                        Text(
                            text = "วันนี้ ${dailySummary.orderCount} ออเดอร์ • ฿${dailySummary.totalRevenue}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = FreshGreen,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SizeAndToppingBar(
    selectedSize: CupSize,
    settings: StoreSettings,
    selectedToppingExtra: Int,
    onSelectSize: (CupSize) -> Unit,
    onSelectTopping: (Int) -> Unit,
    onEditToppingLabels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Chunky 2-column cup size selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CupSizePill(
                size = CupSize.SMALL,
                price = settings.defaultSmallPrice,
                selected = selectedSize == CupSize.SMALL,
                activeColor = SkyBlue,
                onClick = { onSelectSize(CupSize.SMALL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("size_small_button"),
            )
            CupSizePill(
                size = CupSize.LARGE,
                price = settings.defaultLargePrice,
                selected = selectedSize == CupSize.LARGE,
                activeColor = MangoOrange,
                onClick = { onSelectSize(CupSize.LARGE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("size_large_button"),
            )
        }

        // Topping add-on quick toggle chips (long-press any chip to rename labels!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ToppingChip(
                label = settings.toppingLabel(0),
                selected = selectedToppingExtra == 0,
                onClick = { onSelectTopping(0) },
                onLongClick = onEditToppingLabels,
                modifier = Modifier
                    .weight(1f)
                    .testTag("topping_none_chip"),
            )
            ToppingChip(
                label = settings.toppingLabel(5),
                selected = selectedToppingExtra == 5,
                onClick = { onSelectTopping(5) },
                onLongClick = onEditToppingLabels,
                modifier = Modifier
                    .weight(1.25f)
                    .testTag("topping_5_chip"),
            )
            ToppingChip(
                label = settings.toppingLabel(10),
                selected = selectedToppingExtra == 10,
                onClick = { onSelectTopping(10) },
                onLongClick = onEditToppingLabels,
                modifier = Modifier
                    .weight(1.25f)
                    .testTag("topping_10_chip"),
            )
        }
    }
}

@Composable
private fun CupSizePill(
    size: CupSize,
    price: Int,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) activeColor else MaterialTheme.colorScheme.surface,
        label = "cupSizeBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "cupSizeContent",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) activeColor else MaterialTheme.colorScheme.outline,
        label = "cupSizeBorder",
    )

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalCafe,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(if (size == CupSize.LARGE) 24.dp else 19.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = size.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                    maxLines = 1,
                )
                Text(
                    text = "฿$price / แก้ว",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = if (selected) 0.92f else 0.72f),
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ToppingChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) SunnyYellow else MaterialTheme.colorScheme.surface,
        label = "toppingBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MangoOrange else MaterialTheme.colorScheme.outline,
        label = "toppingBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF3E2200) else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "toppingText",
    )

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            ),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmoothieMenuCard(
    item: MenuItem,
    selectedSize: CupSize,
    toppingExtra: Int,
    quantityInCart: Int,
    onTapAdd: () -> Unit,
    onLongPressEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val isDark = isSystemInDarkTheme()
    val tone = item.tone
    val cardBg = if (isDark) tone.darkBg else tone.lightBg
    val displayPrice = item.priceFor(selectedSize) + toppingExtra

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "menuCardScale",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(color = tone.accent),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTapAdd()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPressEdit()
                },
            )
            .testTag("menu_item_${item.id}"),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (quantityInCart > 0) 2.dp else 1.dp,
            color = if (quantityInCart > 0) tone.accent else tone.accent.copy(alpha = 0.25f),
        ),
        shadowElevation = if (quantityInCart > 0) 3.dp else 1.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Big fruit/drink medallion (shows custom uploaded photo if set)
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.16f else 0.85f)),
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
                        Text(
                            text = item.emoji,
                            fontSize = 33.sp,
                        )
                    }
                }

                // Menu name
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 1,
                )

                // Price pill with + affordance
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = tone.accent,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "฿$displayPrice",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                if (toppingExtra > 0) {
                    Text(
                        text = "${selectedSize.shortLabel}+${toppingExtra}฿",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tone.accent,
                    )
                }
            }

            // Live quantity badge in top-right corner
            AnimatedVisibility(
                visible = quantityInCart > 0,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(PromptPayNavy),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = quantityInCart.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}
