package com.example.data.model

data class TelemetryData(
    val pingMs: Int = 32,
    val jitterMs: Int = 3,
    val packetLossPercent: Float = 0.0f,
    val estimatedFps: Int = 120,
    val targetFps: Int = 120,
    val ramUsedMb: Long = 2800,
    val ramTotalMb: Long = 6000,
    val batteryTempC: Float = 33.5f,
    val cpuUsagePercent: Int = 28,
    val thermalStatus: ThermalStatus = ThermalStatus.OPTIMAL,
    val isBoostActive: Boolean = false,
    val lastBoostTime: Long? = null,
    val activeTweaksCount: Int = 8
) {
    val ramUsagePercent: Int
        get() = if (ramTotalMb > 0) ((ramUsedMb.toDouble() / ramTotalMb) * 100).toInt() else 0
}

enum class ThermalStatus(val label: String) {
    COOL("Cool (Optimal)"),
    OPTIMAL("Normal (< 38°C)"),
    WARM("Warm (38°C - 42°C)"),
    THROTTLING("Hot - Throttle Risk")
}

data class BoostLog(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val command: String,
    val status: LogStatus,
    val output: String = ""
)

enum class LogStatus {
    SUCCESS,
    WARNING,
    ERROR,
    INFO
}

data class SensitivityPreset(
    val name: String,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val recommendedDpi: Int,
    val note: String
)
