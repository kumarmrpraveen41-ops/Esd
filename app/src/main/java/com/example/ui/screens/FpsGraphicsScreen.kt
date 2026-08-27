package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SensitivityPreset
import com.example.ui.components.GlowCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GamingBgDark
import com.example.ui.theme.GamingSurface
import com.example.ui.theme.GamingSurfaceLight
import com.example.ui.theme.GamingSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.BoosterViewModel
import kotlin.math.abs

@Composable
fun FpsGraphicsScreen(
    viewModel: BoosterViewModel,
    modifier: Modifier = Modifier
) {
    val sensitivityPresets by viewModel.sensitivityPresets.collectAsState()
    val customDpi by viewModel.customDpi.collectAsState()
    val dragStats by viewModel.dragStats.collectAsState()
    var targetHz by remember { mutableStateOf(120) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GamingBgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Interactive Headshot Drag Calibration Sandbox
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (dragStats.isHeadshot) FireOrange else CyberCyan.copy(alpha = 0.5f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = "Headshot Sandbox",
                                tint = if (dragStats.isHeadshot) FireOrange else CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "HEADSHOT DRAG SPEED TEST",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        if (dragStats.isHeadshot) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(FireOrange)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "RED NUMBER!",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = TextWhite,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }

                    Text(
                        text = "Swipe up rapidly on the touch pad below to test your Free Fire one-tap drag velocity & touch response time.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
                    )

                    // Interactive Touch Drag Pad
                    var totalDragY by remember { mutableFloatStateOf(0f) }
                    var dragStartTime by remember { mutableLongStateOf(0L) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GamingSurfaceVariant)
                            .border(
                                width = 1.5.dp,
                                color = if (dragStats.isHeadshot) FireOrange else CyberCyan.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = {
                                        totalDragY = 0f
                                        dragStartTime = System.currentTimeMillis()
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        totalDragY += dragAmount.y
                                    },
                                    onDragEnd = {
                                        val duration = System.currentTimeMillis() - dragStartTime
                                        val distance = abs(totalDragY)
                                        viewModel.recordDragGesture(distance, duration)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = if (dragStats.isHeadshot) FireOrange else CyberCyan,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "SWIPE UP TO CALIBRATE DRAG",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = TextWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = "One-tap Drag Simulator (SMG / Shotgun / Deagle)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    color = TextGray
                                )
                            )
                        }
                    }

                    // Drag Stats Metrics Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "%.2f px/ms".format(dragStats.swipeVelocityPxMs),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = CyberCyan,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Text(
                                text = "DRAG SPEED",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextGray)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${dragStats.headshotProbabilityPercent}%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (dragStats.isHeadshot) NeonGreen else ElectricYellow,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Text(
                                text = "HEADSHOT RATE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextGray)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${dragStats.recommendedDpi} DPI",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = FireOrange,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Text(
                                text = "OPTIMAL DPI",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextGray)
                            )
                        }
                    }

                    Text(
                        text = "Status: ${dragStats.dragRating}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (dragStats.isHeadshot) NeonGreen else TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // 2. Refresh Rate / FPS Panel Unlocker
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = FireOrange.copy(alpha = 0.5f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DisplaySettings,
                                contentDescription = "FPS & Refresh Rate",
                                tint = FireOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "DISPLAY REFRESH RATE LOCK",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        Text(
                            text = "120 FPS READY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Text(
                        text = "Locks hardware display driver at peak refresh rate to eliminate frame pacing drops in Free Fire.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
                    )

                    // Refresh rate buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(60, 90, 120).forEach { hz ->
                            val isSelected = targetHz == hz
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) FireOrange else GamingSurfaceVariant)
                                    .clickable {
                                        targetHz = hz
                                        viewModel.executeCustomCommand("settings put system peak_refresh_rate $hz.0 && settings put system min_refresh_rate $hz.0")
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$hz Hz",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = if (isSelected) TextWhite else TextGray
                                        )
                                    )
                                    Text(
                                        text = if (hz == 120) "Ultra Smooth" else if (hz == 90) "Balanced" else "Power Save",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = if (isSelected) TextWhite.copy(alpha = 0.8f) else TextGray
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Free Fire DPI Scaler
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberCyan.copy(alpha = 0.4f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = "DPI Aim Scaler",
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "GAMING DPI & TOUCH RESPONSE",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        Text(
                            text = "${customDpi} DPI",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = CyberCyan
                            )
                        )
                    }

                    Text(
                        text = "Increasing DPI amplifies drag swipe distance on screen, facilitating instant one-tap headshots.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
                    )

                    Slider(
                        value = customDpi.toFloat(),
                        onValueChange = { viewModel.setDpi(it.toInt()) },
                        valueRange = 360f..600f,
                        steps = 23,
                        colors = SliderDefaults.colors(
                            thumbColor = CyberCyan,
                            activeTrackColor = CyberCyan,
                            inactiveTrackColor = GamingSurfaceVariant
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "360 DPI (Stock)",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextGray)
                        )
                        Text(
                            text = "480 DPI (Recommended)",
                            style = MaterialTheme.typography.labelSmall.copy(color = CyberCyan, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "600 DPI (Ultra Drag)",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextGray)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.setDpi(480) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Set 480 DPI",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetDpi() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = TextGray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reset Default",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextGray)
                            )
                        }
                    }
                }
            }
        }

        // 4. Pro Sensitivity Presets for Free Fire
        item {
            Text(
                text = "FREE FIRE IN-GAME SENSITIVITY CONFIGURATIONS",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 1.sp
                )
            )
        }

        items(sensitivityPresets, key = { it.name }) { preset ->
            SensitivityPresetCard(
                preset = preset,
                onApplyDpi = { viewModel.setDpi(preset.recommendedDpi) }
            )
        }
    }
}

@Composable
fun SensitivityPresetCard(
    preset: SensitivityPreset,
    onApplyDpi: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlowCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = GamingSurfaceVariant
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = preset.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = TextWhite
                        )
                    )
                    Text(
                        text = preset.note,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextGray, fontSize = 11.sp)
                    )
                }

                Button(
                    onClick = onApplyDpi,
                    colors = ButtonDefaults.buttonColors(containerColor = GamingSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Apply ${preset.recommendedDpi} DPI",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Sens values grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(GamingSurface)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SensValueColumn("General", preset.general)
                SensValueColumn("Red Dot", preset.redDot)
                SensValueColumn("2x Scope", preset.scope2x)
                SensValueColumn("4x Scope", preset.scope4x)
                SensValueColumn("Sniper", preset.sniperScope)
            }
        }
    }
}

@Composable
fun SensValueColumn(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Black,
                color = FireOrange,
                fontFamily = FontFamily.Monospace
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = TextGray
            )
        )
    }
}
