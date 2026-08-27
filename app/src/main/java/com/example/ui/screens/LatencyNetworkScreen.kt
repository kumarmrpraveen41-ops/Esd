package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlowCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GamingBgDark
import com.example.ui.theme.GamingSurface
import com.example.ui.theme.GamingSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.BoosterViewModel
import com.example.ui.viewmodel.DnsServerInfo

@Composable
fun LatencyNetworkScreen(
    viewModel: BoosterViewModel,
    modifier: Modifier = Modifier
) {
    val telemetry by viewModel.telemetry.collectAsState()
    val dnsList by viewModel.dnsList.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GamingBgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Live Ping Diagnostic Card
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberCyan.copy(alpha = 0.5f)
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
                                imageVector = Icons.Default.NetworkCheck,
                                contentDescription = "Ping Diagnostics",
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "FREE FIRE LOW-LATENCY ROUTER",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        Text(
                            text = if (telemetry.pingMs < 50) "EXCELLENT" else "OPTIMAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = NeonGreen
                            )
                        )
                    }

                    // Ping Hero Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${telemetry.pingMs} ms",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (telemetry.pingMs < 45) NeonGreen else ElectricYellow
                                )
                            )
                            Text(
                                text = "CURRENT PING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextGray
                                )
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "±${telemetry.jitterMs} ms",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberCyan
                                )
                            )
                            Text(
                                text = "JITTER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextGray
                                )
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${telemetry.packetLossPercent}%",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonGreen
                                )
                            )
                            Text(
                                text = "PACKET LOSS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextGray
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Gaming DNS Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "GAMING DNS PRESETS (LOWEST HOPS)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "Select gaming-optimized DNS server to route Free Fire match connection through nearest edge POP.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
                )
            }
        }

        items(dnsList, key = { it.ip }) { dns ->
            DnsItemCard(
                dns = dns,
                onSelect = { viewModel.selectDns(dns.ip) }
            )
        }

        // 3. Network Tuning Commands
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GamingSurfaceVariant
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ACTIVE NETWORK TWEAKS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = FireOrange,
                            letterSpacing = 1.sp
                        )
                    )

                    NetworkTweakBullet(
                        title = "TCP Window Scaling (RFC 1323)",
                        desc = "Expands TCP receive and transmit socket buffer to 2MB for steady burst bandwidth during combat."
                    )
                    NetworkTweakBullet(
                        title = "Wi-Fi High-Performance Mode Lock",
                        desc = "Sets wifi_sleep_policy=2 to prevent wireless radio power collapse when screen dimmed."
                    )
                    NetworkTweakBullet(
                        title = "Quick UDP Internet Socket Priority",
                        desc = "Elevates UDP voice and positional sync traffic priority for Free Fire squads."
                    )
                }
            }
        }
    }
}

@Composable
fun DnsItemCard(
    dns: DnsServerInfo,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (dns.isSelected) GamingSurfaceVariant else GamingSurface)
            .border(
                width = 1.dp,
                color = if (dns.isSelected) CyberCyan else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onSelect() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (dns.isSelected) Icons.Default.CheckCircle else Icons.Default.Router,
                    contentDescription = null,
                    tint = if (dns.isSelected) CyberCyan else TextGray,
                    modifier = Modifier.size(24.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = dns.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (dns.isSelected) TextWhite else TextGray
                        )
                    )
                    Text(
                        text = "${dns.provider} • IP: ${dns.ip}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextGray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (dns.isSelected) CyberCyan.copy(alpha = 0.2f) else GamingBgDark)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${dns.latencyMs} ms",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (dns.isSelected) CyberCyan else TextGray
                    )
                )
            }
        }
    }
}

@Composable
fun NetworkTweakBullet(title: String, desc: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(CyberCyan)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextGray,
                    fontSize = 11.sp
                )
            )
        }
    }
}
