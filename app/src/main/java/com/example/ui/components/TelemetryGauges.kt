package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TelemetryData
import com.example.data.model.ThermalStatus
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GamingSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite

@Composable
fun TelemetryHudOverview(
    telemetry: TelemetryData,
    modifier: Modifier = Modifier
) {
    val pingColor = when {
        telemetry.pingMs < 45 -> NeonGreen
        telemetry.pingMs < 85 -> ElectricYellow
        else -> DangerRed
    }

    val thermalColor = when (telemetry.thermalStatus) {
        ThermalStatus.COOL -> CyberCyan
        ThermalStatus.OPTIMAL -> NeonGreen
        ThermalStatus.WARM -> ElectricYellow
        ThermalStatus.THROTTLING -> DangerRed
    }

    GlowCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (telemetry.isBoostActive) FireOrange.copy(alpha = 0.5f) else GamingSurfaceVariant
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with status indicator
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
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Live Telemetry",
                        tint = FireOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "REAL-TIME TELEMETRY",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = TextWhite
                        )
                    )
                }

                // Boost Status Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (telemetry.isBoostActive) FireOrange.copy(alpha = 0.2f) else GamingSurfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (telemetry.isBoostActive) NeonGreen else TextGray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (telemetry.isBoostActive) "BOOST ACTIVE" else "STANDBY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (telemetry.isBoostActive) FireOrange else TextGray
                        )
                    )
                }
            }

            // 4 Grid Gauges (Ping, FPS, RAM, Temp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Gauge 1: Ping
                HudGaugeTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Wifi,
                    label = "PING (LATENCY)",
                    value = "${telemetry.pingMs}",
                    unit = "ms",
                    accentColor = pingColor,
                    subtext = "Jitter: ±${telemetry.jitterMs}ms"
                )

                // Gauge 2: Target FPS
                HudGaugeTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Bolt,
                    label = "TARGET FPS",
                    value = "${telemetry.estimatedFps}",
                    unit = "FPS",
                    accentColor = CyberCyan,
                    subtext = "Panel: ${telemetry.targetFps}Hz"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Gauge 3: RAM Usage
                HudGaugeTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Memory,
                    label = "RAM USAGE",
                    value = "${telemetry.ramUsagePercent}",
                    unit = "%",
                    accentColor = if (telemetry.ramUsagePercent > 80) DangerRed else ElectricYellow,
                    subtext = "${telemetry.ramUsedMb}MB / ${telemetry.ramTotalMb}MB"
                )

                // Gauge 4: Battery Thermal
                HudGaugeTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Thermostat,
                    label = "THERMAL",
                    value = String.format("%.1f", telemetry.batteryTempC),
                    unit = "°C",
                    accentColor = thermalColor,
                    subtext = telemetry.thermalStatus.label
                )
            }

            // RAM Progress Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Memory Buffer Status",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextGray
                    )
                    Text(
                        text = if (telemetry.isBoostActive) "Caches Purged" else "Cache Purge Ready",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (telemetry.isBoostActive) NeonGreen else TextGray
                    )
                }

                val ramProgress by animateFloatAsState(
                    targetValue = (telemetry.ramUsagePercent / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                    label = "ram_progress"
                )

                LinearProgressIndicator(
                    progress = { ramProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (telemetry.ramUsagePercent > 80) DangerRed else FireOrange,
                    trackColor = GamingSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun HudGaugeTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    unit: String,
    accentColor: Color,
    subtext: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GamingSurfaceVariant.copy(alpha = 0.7f))
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGray
                    )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextWhite
                    )
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = accentColor
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = TextGray
                ),
                maxLines = 1
            )
        }
    }
}
