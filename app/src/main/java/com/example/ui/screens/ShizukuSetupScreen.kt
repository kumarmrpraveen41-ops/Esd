package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.shizuku.ExecutionMode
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

@Composable
fun ShizukuSetupScreen(
    viewModel: BoosterViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shizukuState by viewModel.shizukuState.collectAsState()
    var testCommand by remember { mutableStateOf("getprop ro.product.model") }

    val isFullyActive = shizukuState.isAvailable && shizukuState.isGranted

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GamingBgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Current Connection Status Card
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isFullyActive) NeonGreen.copy(alpha = 0.6f) else CyberCyan.copy(alpha = 0.5f)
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
                                imageVector = if (isFullyActive) Icons.Default.CheckCircle else Icons.Default.Security,
                                contentDescription = "Shizuku Status",
                                tint = if (isFullyActive) NeonGreen else CyberCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "EXECUTION ENGINE & ENVIRONMENT",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        IconButton(
                            onClick = { viewModel.refreshShizuku() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = CyberCyan
                            )
                        }
                    }

                    Text(
                        text = shizukuState.statusMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isFullyActive) NeonGreen else TextWhite
                        )
                    )

                    // Engine selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(GamingSurfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ExecutionMode.values().forEach { mode ->
                            val isSelected = shizukuState.activeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) FireOrange else Color.Transparent)
                                    .clickable { viewModel.setExecutionMode(mode) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) TextWhite else TextGray,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatusPropertyBox(
                            label = "SHIZUKU BINDER",
                            value = if (shizukuState.isAvailable) "CONNECTED" else "NOT ACTIVE",
                            isSuccess = shizukuState.isAvailable,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPropertyBox(
                            label = "ADB PERMISSION",
                            value = if (shizukuState.isGranted) "GRANTED" else "OPTIONAL",
                            isSuccess = shizukuState.isGranted,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (shizukuState.isAvailable && !shizukuState.isGranted) {
                        Button(
                            onClick = { viewModel.requestShizukuPermission() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricYellow,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "GRANT SHIZUKU PERMISSION",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Direct System Settings Launchers
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GamingSurfaceVariant
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "1-TAP SYSTEM SETTINGS ACCESS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            letterSpacing = 1.sp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.nativeOptimizer.openDeveloperOptions() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.DeveloperMode, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Dev Options", style = MaterialTheme.typography.labelSmall.copy(color = TextWhite))
                        }

                        OutlinedButton(
                            onClick = { viewModel.nativeOptimizer.openWirelessDebugging() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Wifi, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Wireless ADB", style = MaterialTheme.typography.labelSmall.copy(color = TextWhite))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.nativeOptimizer.openBatteryOptimizationSettings() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.BatteryChargingFull, contentDescription = null, tint = FireOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Battery Exemption", style = MaterialTheme.typography.labelSmall.copy(color = TextWhite))
                        }

                        OutlinedButton(
                            onClick = { viewModel.nativeOptimizer.openPrivateDnsSettings() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.RocketLaunch, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Private DNS", style = MaterialTheme.typography.labelSmall.copy(color = TextWhite))
                        }
                    }
                }
            }
        }

        // 3. Step-by-Step Wireless Debugging Setup Guide (No Root)
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GamingSurfaceVariant
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "HOW TO SETUP SHIZUKU (NO-ROOT / WIRELESS DEBUGGING)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            letterSpacing = 1.sp
                        )
                    )

                    SetupStepRow(
                        step = "1",
                        title = "Enable Developer Options",
                        instruction = "Go to Phone Settings -> About Phone -> Tap 'Build Number' 7 times until Developer Mode is unlocked."
                    )

                    SetupStepRow(
                        step = "2",
                        title = "Enable Wireless Debugging",
                        instruction = "Connect to Wi-Fi, open Developer Options, toggle on 'Wireless Debugging'."
                    )

                    SetupStepRow(
                        step = "3",
                        title = "Pair with Shizuku App",
                        instruction = "Open the Shizuku app, tap 'Pairing' under Wireless Debugging, enter the 6-digit Wi-Fi pairing code."
                    )

                    SetupStepRow(
                        step = "4",
                        title = "Start Shizuku Service",
                        instruction = "Tap 'Start' inside the Shizuku app. Return to FF Booster and tap 'Grant Permission'."
                    )
                }
            }
        }

        // 4. Alternative PC Terminal ADB Command
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GamingSurfaceVariant
            ) {
                val adbCmd = "adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh"
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ALTERNATIVE: START VIA PC / MAC ADB",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = FireOrange,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "If your device does not support Wireless Debugging, connect via USB cable and execute:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(GamingBgDark)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = adbCmd,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = TextWhite,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("ADB Command", adbCmd))
                                Toast.makeText(context, "Command copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Command",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Interactive Command Test
        item {
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GamingSurfaceVariant
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "TEST COMMAND RUNNER",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            letterSpacing = 1.sp
                        )
                    )

                    OutlinedTextField(
                        value = testCommand,
                        onValueChange = { testCommand = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Shell / ADB Command") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GamingSurfaceVariant,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.executeCustomCommand(testCommand)
                                Toast.makeText(context, "Command executed! See Terminal tab", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = GamingBgDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "EXECUTE COMMAND",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GamingBgDark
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
fun StatusPropertyBox(
    label: String,
    value: String,
    isSuccess: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GamingSurface)
            .border(
                1.dp,
                if (isSuccess) NeonGreen.copy(alpha = 0.4f) else TextGray.copy(alpha = 0.2f),
                RoundedCornerShape(8.dp)
            )
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = if (isSuccess) NeonGreen else ElectricYellow
                )
            )
        }
    }
}

@Composable
fun SetupStepRow(
    step: String,
    title: String,
    instruction: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(FireOrange),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = TextWhite
                )
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
            Text(
                text = instruction,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = TextGray
                )
            )
        }
    }
}
