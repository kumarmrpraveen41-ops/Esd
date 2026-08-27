package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.BoosterDashboardScreen
import com.example.ui.screens.FpsGraphicsScreen
import com.example.ui.screens.LatencyNetworkScreen
import com.example.ui.screens.ShizukuSetupScreen
import com.example.ui.screens.TerminalLogsScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GamingBgDark
import com.example.ui.theme.GamingSurface
import com.example.ui.theme.GamingSurfaceVariant
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.BoosterViewModel

enum class BoosterTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    DASHBOARD("Booster", Icons.Default.LocalFireDepartment, "tab_dashboard"),
    LATENCY("Latency", Icons.Default.NetworkCheck, "tab_latency"),
    FPS_GRAPHICS("FPS & DPI", Icons.Default.DisplaySettings, "tab_fps"),
    SHIZUKU("Shizuku", Icons.Default.Security, "tab_shizuku"),
    TERMINAL("Logs", Icons.Default.Terminal, "tab_logs")
}

class MainActivity : ComponentActivity() {

    private val viewModel: BoosterViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf(BoosterTab.DASHBOARD) }
                val shizukuState by viewModel.shizukuState.collectAsState()
                val isShizukuActive = shizukuState.isAvailable && shizukuState.isGranted

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = GamingBgDark,
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = FireOrange,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "FREE FIRE BOOSTER",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 1.2.sp,
                                                color = TextWhite
                                            )
                                        )
                                        Text(
                                            text = "No-Root Shizuku Optimizer",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = CyberCyan,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    // Shizuku Mini Indicator Pill
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GamingSurfaceVariant)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (isShizukuActive) NeonGreen else ElectricYellow)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isShizukuActive) "ADB ON" else "SHIZUKU",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = if (isShizukuActive) NeonGreen else ElectricYellow
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = GamingSurface,
                                titleContentColor = TextWhite
                            ),
                            modifier = Modifier.statusBarsPadding()
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = GamingSurface,
                            tonalElevation = 8.dp,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            BoosterTab.values().forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.title,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.title,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 10.sp
                                            )
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextWhite,
                                        selectedTextColor = FireOrange,
                                        indicatorColor = FireOrange,
                                        unselectedIconColor = TextGray,
                                        unselectedTextColor = TextGray
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            BoosterTab.DASHBOARD -> BoosterDashboardScreen(
                                viewModel = viewModel,
                                onNavigateToSetup = { currentTab = BoosterTab.SHIZUKU },
                                onNavigateToNetwork = { currentTab = BoosterTab.LATENCY },
                                onNavigateToGraphics = { currentTab = BoosterTab.FPS_GRAPHICS }
                            )
                            BoosterTab.LATENCY -> LatencyNetworkScreen(viewModel = viewModel)
                            BoosterTab.FPS_GRAPHICS -> FpsGraphicsScreen(viewModel = viewModel)
                            BoosterTab.SHIZUKU -> ShizukuSetupScreen(viewModel = viewModel)
                            BoosterTab.TERMINAL -> TerminalLogsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
