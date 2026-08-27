package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BoosterPreset
import com.example.data.model.FreeFireEdition
import com.example.ui.components.GlowCard
import com.example.ui.components.OptimizationSwitchRow
import com.example.ui.components.ShizukuStatusBanner
import com.example.ui.components.TelemetryHudOverview
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeGlow
import com.example.ui.theme.GamingBgDark
import com.example.ui.theme.GamingSurface
import com.example.ui.theme.GamingSurfaceLight
import com.example.ui.theme.GamingSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.BoosterViewModel

@Composable
fun BoosterDashboardScreen(
    viewModel: BoosterViewModel,
    onNavigateToSetup: () -> Unit,
    onNavigateToNetwork: () -> Unit,
    onNavigateToGraphics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedEdition by viewModel.selectedEdition.collectAsState()
    val selectedPreset by viewModel.selectedPreset.collectAsState()
    val optimizations by viewModel.optimizations.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val boostProgress by viewModel.boostProgress.collectAsState()
    val shizukuState by viewModel.shizukuState.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_flame")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (boostProgress.isBoosting || telemetry.isBoostActive) 1.04f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GamingBgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Target Edition Selector (Free Fire vs Free Fire MAX)
        item {
            GameEditionSelector(
                selectedEdition = selectedEdition,
                onSelectEdition = { viewModel.selectEdition(it) },
                isInstalled = viewModel.isGameInstalled(selectedEdition)
            )
        }

        // 2. Real-Time Telemetry HUD
        item {
            TelemetryHudOverview(telemetry = telemetry)
        }

        // 3. Engine Status & Mode Switcher Banner
        item {
            ShizukuStatusBanner(
                shizukuState = shizukuState,
                onSelectMode = { viewModel.setExecutionMode(it) },
                onRequestPermission = { viewModel.requestShizukuPermission() },
                onOpenSetupGuide = onNavigateToSetup,
                onRefresh = { viewModel.refreshShizuku() }
            )
        }

        // 4. One-Tap Boost Hero Action Card
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (telemetry.isBoostActive) NeonGreen.copy(alpha = 0.6f) else FireOrange.copy(alpha = 0.6f),
                backgroundColor = GamingSurface
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (boostProgress.isBoosting) {
                        // In-progress boost animation
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { boostProgress.progress },
                                modifier = Modifier.size(56.dp),
                                color = FireOrange,
                                trackColor = GamingSurfaceVariant,
                                strokeWidth = 5.dp
                            )
                            Text(
                                text = "OPTIMIZING SYSTEM ENVIRONMENT",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = FireOrange,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = boostProgress.currentStepText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextWhite,
                                    textAlign = TextAlign.Center
                                )
                            )
                            LinearProgressIndicator(
                                progress = { boostProgress.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = FireOrange,
                                trackColor = GamingSurfaceVariant
                            )
                        }
                    } else {
                        // Boost Main Trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (telemetry.isBoostActive) "SYSTEM FULLY BOOSTED" else "EXTREME PERFORMANCE READY",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = if (telemetry.isBoostActive) NeonGreen else FireOrange
                                    )
                                )
                                Text(
                                    text = "${optimizations.count { it.isEnabled }} tweaks active for ${selectedEdition.title}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
                                )
                            }

                            if (telemetry.isBoostActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = NeonGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "120 FPS LOCK",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = NeonGreen
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Last Boost Report Banner if completed
                        boostProgress.lastReport?.let { report ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GamingSurfaceVariant)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    ReportStatPill(icon = Icons.Default.Memory, label = "RAM Cleared", value = "+${report.freedMemoryMb}MB")
                                    ReportStatPill(icon = Icons.Default.RocketLaunch, label = "Apps Trimmed", value = "${report.killedProcessesCount}")
                                    ReportStatPill(icon = Icons.Default.Wifi, label = "Wi-Fi Lock", value = "High-Perf")
                                }
                            }
                        }

                        // Giant Boost Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(pulseScale)
                        ) {
                            Button(
                                onClick = { viewModel.startExtremeBoost() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (telemetry.isBoostActive) FireOrangeGlow else FireOrange
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = TextWhite,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = if (telemetry.isBoostActive) "RE-OPTIMIZE & FLUSH BUFFER" else "BOOST ${selectedEdition.title.uppercase()}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp,
                                            color = TextWhite
                                        )
                                    )
                                }
                            }
                        }

                        // Launch Free Fire Button
                        Button(
                            onClick = { viewModel.launchFreeFire() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GamingSurfaceLight,
                                contentColor = CyberCyan
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "LAUNCH ${selectedEdition.title.uppercase()} NOW",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. System Quick Launchers (1-Tap direct shortcuts)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SYSTEM SETTINGS SHORTCUTS (1-TAP)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        letterSpacing = 1.sp
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingShortcutChip(
                        icon = Icons.Default.DeveloperMode,
                        title = "Dev Options",
                        onClick = { viewModel.nativeOptimizer.openDeveloperOptions() },
                        modifier = Modifier.weight(1f)
                    )
                    SettingShortcutChip(
                        icon = Icons.Default.Wifi,
                        title = "Wireless Debug",
                        onClick = { viewModel.nativeOptimizer.openWirelessDebugging() },
                        modifier = Modifier.weight(1f)
                    )
                    SettingShortcutChip(
                        icon = Icons.Default.DisplaySettings,
                        title = "120Hz Display",
                        onClick = { viewModel.nativeOptimizer.openDisplaySettings() },
                        modifier = Modifier.weight(1f)
                    )
                    SettingShortcutChip(
                        icon = Icons.Default.BatteryChargingFull,
                        title = "No Battery Doze",
                        onClick = { viewModel.nativeOptimizer.openBatteryOptimizationSettings() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Preset Selector Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "OPTIMIZATION PRESETS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        letterSpacing = 1.sp
                    )
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(BoosterPreset.values()) { preset ->
                        PresetChip(
                            preset = preset,
                            isSelected = selectedPreset == preset,
                            onSelect = { viewModel.selectPreset(preset) }
                        )
                    }
                }
            }
        }

        // 7. Quick Category Navigators
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickNavCard(
                    modifier = Modifier.weight(1f),
                    title = "Latency & DNS",
                    subtitle = "Ping stabilizer & TCP",
                    accentColor = CyberCyan,
                    onClick = onNavigateToNetwork
                )
                QuickNavCard(
                    modifier = Modifier.weight(1f),
                    title = "FPS & Headshot DPI",
                    subtitle = "120Hz & Drag Sandbox",
                    accentColor = FireOrange,
                    onClick = onNavigateToGraphics
                )
            }
        }

        // 8. Active Tweak Control Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE SYSTEM TWEAKS (${optimizations.count { it.isEnabled }}/${optimizations.size})",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "Enable All",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { viewModel.enableAllOptimizations(true) }
                        .padding(4.dp)
                )
            }
        }

        // 9. Tweak List Items
        items(optimizations, key = { it.id }) { tweak ->
            OptimizationSwitchRow(
                item = tweak,
                onToggle = { viewModel.toggleOptimization(tweak.id) }
            )
        }
    }
}

@Composable
fun ReportStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(12.dp))
            Text(text = value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = NeonGreen))
        }
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = TextGray))
    }
}

@Composable
fun SettingShortcutChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GamingSurface)
            .border(1.dp, GamingSurfaceVariant, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun GameEditionSelector(
    selectedEdition: FreeFireEdition,
    onSelectEdition: (FreeFireEdition) -> Unit,
    isInstalled: Boolean,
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
                Text(
                    text = "TARGET GAME EDITION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextGray,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = if (isInstalled) "INSTALLED ON DEVICE" else "PLAY STORE READY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isInstalled) NeonGreen else ElectricYellow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FreeFireEdition.values().forEach { edition ->
                    val isSelected = edition == selectedEdition
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) FireOrange.copy(alpha = 0.15f) else GamingSurfaceVariant)
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) FireOrange else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectEdition(edition) }
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = edition.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) TextWhite else TextGray
                                )
                            )
                            Text(
                                text = edition.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = if (isSelected) FireOrange else TextGray
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PresetChip(
    preset: BoosterPreset,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) FireOrange else GamingSurfaceVariant)
            .clickable { onSelect() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = preset.displayName,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isSelected) TextWhite else TextGray
            )
        )
    }
}

@Composable
fun QuickNavCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GamingSurface)
            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = TextGray
                )
            )
        }
    }
}
