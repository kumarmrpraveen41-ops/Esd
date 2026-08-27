package com.example.data.model

data class OptimizationItem(
    val id: String,
    val title: String,
    val description: String,
    val category: OptimizationCategory,
    val commands: List<String>,
    val requiresShizuku: Boolean = true,
    val isRecommended: Boolean = true,
    val isEnabled: Boolean = true,
    val impactLevel: ImpactLevel = ImpactLevel.HIGH
)

enum class OptimizationCategory(val displayName: String) {
    PERFORMANCE("Performance & FPS"),
    LATENCY("Network & Latency"),
    DISPLAY_TOUCH("Display & Touch"),
    MEMORY("Memory & Cache"),
    BATTERY_THERMAL("Thermal & Power")
}

enum class ImpactLevel(val label: String) {
    MAXIMUM("Max Boost"),
    HIGH("High Impact"),
    BALANCED("Balanced")
}

enum class BoosterPreset(val displayName: String, val description: String) {
    EXTREME_FPS("Extreme 120 FPS", "Max GPU priority, zero animations, 120Hz peak refresh rate lock"),
    ULTRA_LOW_PING("Ultra Low Ping", "Aggressive TCP buffer tuning, DNS priority, Wi-Fi high perf"),
    BALANCED_PRO("Balanced Pro", "Optimal FPS stability with controlled thermal throttling"),
    CUSTOM("Custom Configuration", "User-selected fine-tuned Shizuku tweaks")
}

enum class FreeFireEdition(
    val title: String,
    val packageName: String,
    val label: String
) {
    STANDARD("Free Fire", "com.dts.freefireth", "Original Edition"),
    MAX("Free Fire MAX", "com.dts.freefiremax", "MAX High-Res Edition")
}
