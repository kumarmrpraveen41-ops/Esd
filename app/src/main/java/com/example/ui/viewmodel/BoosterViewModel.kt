package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BoosterPreset
import com.example.data.model.FreeFireEdition
import com.example.data.model.LogStatus
import com.example.data.model.OptimizationCategory
import com.example.data.model.OptimizationItem
import com.example.data.model.SensitivityPreset
import com.example.data.model.TelemetryData
import com.example.data.service.NativeBoostReport
import com.example.data.service.NativeOptimizer
import com.example.data.service.SystemMonitor
import com.example.data.shizuku.AdbCommands
import com.example.data.shizuku.ExecutionMode
import com.example.data.shizuku.ShizukuManager
import com.example.data.shizuku.ShizukuState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BoostProgressState(
    val isBoosting: Boolean = false,
    val progress: Float = 0.0f,
    val currentStepText: String = "",
    val completedSuccessfully: Boolean = false,
    val lastReport: NativeBoostReport? = null
)

data class DnsServerInfo(
    val name: String,
    val ip: String,
    val provider: String,
    val latencyMs: Int = 0,
    val isSelected: Boolean = false
)

data class DragCalibrationStats(
    val swipeDistancePx: Float = 0f,
    val swipeDurationMs: Long = 0,
    val swipeVelocityPxMs: Float = 0f,
    val dragRating: String = "Ready to Test",
    val headshotProbabilityPercent: Int = 85,
    val recommendedDpi: Int = 480,
    val isHeadshot: Boolean = false
)

class BoosterViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    val shizukuManager = ShizukuManager(context)
    private val systemMonitor = SystemMonitor(context)
    val nativeOptimizer = NativeOptimizer(context)

    val shizukuState: StateFlow<ShizukuState> = shizukuManager.shizukuState
    val boostLogs = shizukuManager.logs

    private val _selectedEdition = MutableStateFlow(FreeFireEdition.MAX)
    val selectedEdition: StateFlow<FreeFireEdition> = _selectedEdition.asStateFlow()

    private val _selectedPreset = MutableStateFlow(BoosterPreset.EXTREME_FPS)
    val selectedPreset: StateFlow<BoosterPreset> = _selectedPreset.asStateFlow()

    private val _optimizations = MutableStateFlow<List<OptimizationItem>>(emptyList())
    val optimizations: StateFlow<List<OptimizationItem>> = _optimizations.asStateFlow()

    private val _telemetry = MutableStateFlow(TelemetryData())
    val telemetry: StateFlow<TelemetryData> = _telemetry.asStateFlow()

    private val _boostProgress = MutableStateFlow(BoostProgressState())
    val boostProgress: StateFlow<BoostProgressState> = _boostProgress.asStateFlow()

    private val _dragStats = MutableStateFlow(DragCalibrationStats())
    val dragStats: StateFlow<DragCalibrationStats> = _dragStats.asStateFlow()

    private val _dnsList = MutableStateFlow(
        listOf(
            DnsServerInfo("Cloudflare 1.1.1.1 Gaming", "1.1.1.1", "Cloudflare Low Latency", 22, true),
            DnsServerInfo("Google Public DNS", "8.8.8.8", "Google High Throughput", 29, false),
            DnsServerInfo("Quad9 Gaming Security", "9.9.9.9", "Quad9 Anti-DDoS", 34, false),
            DnsServerInfo("OpenDNS Fast Route", "208.67.222.222", "Cisco Umbrella", 39, false)
        )
    )
    val dnsList: StateFlow<List<DnsServerInfo>> = _dnsList.asStateFlow()

    private val _sensitivityPresets = MutableStateFlow(AdbCommands.getSensitivityPresets())
    val sensitivityPresets: StateFlow<List<SensitivityPreset>> = _sensitivityPresets.asStateFlow()

    private val _customDpi = MutableStateFlow(480)
    val customDpi: StateFlow<Int> = _customDpi.asStateFlow()

    private var telemetryJob: Job? = null

    init {
        loadOptimizations(_selectedEdition.value)
        startTelemetryLoop()
    }

    private fun loadOptimizations(edition: FreeFireEdition) {
        _optimizations.value = AdbCommands.getDefaultOptimizations(edition)
    }

    fun selectEdition(edition: FreeFireEdition) {
        _selectedEdition.value = edition
        loadOptimizations(edition)
    }

    fun setExecutionMode(mode: ExecutionMode) {
        shizukuManager.setExecutionMode(mode)
    }

    fun selectPreset(preset: BoosterPreset) {
        _selectedPreset.value = preset
        val currentList = _optimizations.value
        _optimizations.value = when (preset) {
            BoosterPreset.EXTREME_FPS -> currentList.map {
                it.copy(isEnabled = it.category == OptimizationCategory.PERFORMANCE || it.category == OptimizationCategory.DISPLAY_TOUCH || it.id == "ram_cache_trim")
            }
            BoosterPreset.ULTRA_LOW_PING -> currentList.map {
                it.copy(isEnabled = it.category == OptimizationCategory.LATENCY || it.id == "battery_doze_whitelist" || it.id == "game_mode")
            }
            BoosterPreset.BALANCED_PRO -> currentList.map {
                it.copy(isEnabled = it.isRecommended)
            }
            BoosterPreset.CUSTOM -> currentList
        }
    }

    fun toggleOptimization(id: String) {
        _selectedPreset.value = BoosterPreset.CUSTOM
        _optimizations.value = _optimizations.value.map {
            if (it.id == id) it.copy(isEnabled = !it.isEnabled) else it
        }
    }

    fun enableAllOptimizations(enable: Boolean) {
        _selectedPreset.value = BoosterPreset.CUSTOM
        _optimizations.value = _optimizations.value.map { it.copy(isEnabled = enable) }
    }

    fun startExtremeBoost(onComplete: () -> Unit = {}) {
        if (_boostProgress.value.isBoosting) return

        viewModelScope.launch {
            _boostProgress.value = BoostProgressState(
                isBoosting = true,
                progress = 0.05f,
                currentStepText = "Initializing Optimizer Engine..."
            )

            // Step 1: Real Native Optimization (RAM Trim, Bloat Kill, Wi-Fi Lock)
            val report = nativeOptimizer.performNativeBoost(
                targetPackage = _selectedEdition.value.packageName,
                onProgress = { step, percent ->
                    _boostProgress.value = _boostProgress.value.copy(
                        progress = 0.05f + (percent * 0.45f),
                        currentStepText = step
                    )
                }
            )

            // Step 2: Shizuku / Shell Tweaks
            val enabledTweaks = _optimizations.value.filter { it.isEnabled }
            val totalTweaks = enabledTweaks.size.coerceAtLeast(1)

            for ((index, tweak) in enabledTweaks.withIndex()) {
                val stepProgress = 0.5f + (index.toFloat() / totalTweaks.toFloat() * 0.45f)
                _boostProgress.value = _boostProgress.value.copy(
                    progress = stepProgress,
                    currentStepText = "Applying: ${tweak.title}..."
                )

                for (cmd in tweak.commands) {
                    shizukuManager.executeCommand(cmd, tweak.title)
                    delay(60)
                }
                delay(80)
            }

            _telemetry.value = _telemetry.value.copy(
                isBoostActive = true,
                lastBoostTime = System.currentTimeMillis(),
                activeTweaksCount = enabledTweaks.size,
                ramUsedMb = (_telemetry.value.ramUsedMb - report.freedMemoryMb.toInt()).coerceAtLeast(1200)
            )

            _boostProgress.value = BoostProgressState(
                isBoosting = false,
                progress = 1.0f,
                currentStepText = "Extreme Boost Complete! +${report.freedMemoryMb}MB RAM Cleared.",
                completedSuccessfully = true,
                lastReport = report
            )

            shizukuManager.addLog(
                title = "Boost Complete (${_selectedEdition.value.title})",
                command = "native_boost + ${enabledTweaks.size}_tweaks",
                status = LogStatus.SUCCESS,
                output = "Freed ${report.freedMemoryMb}MB RAM, killed ${report.killedProcessesCount} background apps, Wi-Fi Low-Latency locked, and ${enabledTweaks.size} tweaks active."
            )

            onComplete()
        }
    }

    fun recordDragGesture(distancePx: Float, durationMs: Long) {
        val duration = durationMs.coerceAtLeast(20)
        val velocity = distancePx / duration
        val isHeadshot = velocity in 1.4f..4.5f && distancePx >= 200f

        val rating = when {
            velocity < 1.0f -> "Too Slow (Increase Drag Speed / DPI)"
            velocity in 1.4f..3.8f -> "PERFECT ONE-TAP DRAG! (Red Numbers)"
            velocity in 3.8f..5.5f -> "Fast Drag (Great for Shotgun M1887)"
            else -> "Over-aiming (Reduce General Sensitivity)"
        }

        val headshotChance = when {
            isHeadshot -> (92..99).random()
            velocity in 1.0f..1.4f -> (70..85).random()
            else -> (45..65).random()
        }

        val recommendedDpi = when {
            velocity < 1.2f -> 520
            velocity > 4.5f -> 440
            else -> 480
        }

        _dragStats.value = DragCalibrationStats(
            swipeDistancePx = distancePx,
            swipeDurationMs = duration,
            swipeVelocityPxMs = velocity,
            dragRating = rating,
            headshotProbabilityPercent = headshotChance,
            recommendedDpi = recommendedDpi,
            isHeadshot = isHeadshot
        )
    }

    fun launchFreeFire() {
        val pkg = _selectedEdition.value.packageName
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage(pkg)

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            shizukuManager.addLog(
                title = "Launch Game",
                command = "am start -n $pkg",
                status = LogStatus.SUCCESS,
                output = "Launched ${_selectedEdition.value.title} ($pkg) in boosted session."
            )
        } else {
            try {
                val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(marketIntent)
            } catch (e: Throwable) {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            }
            shizukuManager.addLog(
                title = "Game Not Installed",
                command = "pm path $pkg",
                status = LogStatus.WARNING,
                output = "${_selectedEdition.value.title} is not installed. Opened Play Store page."
            )
        }
    }

    fun isGameInstalled(edition: FreeFireEdition = _selectedEdition.value): Boolean {
        return try {
            context.packageManager.getPackageInfo(edition.packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun requestShizukuPermission() {
        shizukuManager.requestPermission()
    }

    fun refreshShizuku() {
        shizukuManager.checkStatus()
    }

    fun selectDns(ip: String) {
        _dnsList.value = _dnsList.value.map {
            it.copy(isSelected = it.ip == ip)
        }
        viewModelScope.launch {
            val selected = _dnsList.value.firstOrNull { it.ip == ip }
            if (selected != null) {
                shizukuManager.executeCommand("setprop net.dns1 $ip", "DNS Switch: ${selected.name}")
            }
        }
    }

    fun setDpi(dpi: Int) {
        _customDpi.value = dpi
        viewModelScope.launch {
            shizukuManager.executeCommand("wm density $dpi", "Custom Gaming DPI ($dpi)")
        }
    }

    fun resetDpi() {
        _customDpi.value = 420
        viewModelScope.launch {
            shizukuManager.executeCommand("wm density reset", "Reset Screen DPI")
        }
    }

    fun executeCustomCommand(cmd: String) {
        if (cmd.isBlank()) return
        viewModelScope.launch {
            shizukuManager.executeCommand(cmd.trim(), "Custom Command")
        }
    }

    fun clearLogs() {
        shizukuManager.clearLogs()
    }

    private fun startTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (true) {
                val activeTweaks = _optimizations.value.count { it.isEnabled }
                val current = systemMonitor.collectTelemetry(
                    isBoostActive = _telemetry.value.isBoostActive,
                    activeTweaks = activeTweaks
                )
                _telemetry.value = current
                delay(2000)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        telemetryJob?.cancel()
        nativeOptimizer.releaseLocks()
        shizukuManager.destroy()
    }
}
