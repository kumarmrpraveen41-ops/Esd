package com.example.data.shizuku

import com.example.data.model.FreeFireEdition
import com.example.data.model.ImpactLevel
import com.example.data.model.OptimizationCategory
import com.example.data.model.OptimizationItem

object AdbCommands {

    fun getDefaultOptimizations(edition: FreeFireEdition): List<OptimizationItem> {
        val pkg = edition.packageName
        return listOf(
            OptimizationItem(
                id = "game_mode",
                title = "Android Game Mode Injection",
                description = "Force Android OS to switch the target game process to Performance Game Mode (Mode 2) for maximum scheduler priority.",
                category = OptimizationCategory.PERFORMANCE,
                commands = listOf("cmd game set --mode 2 $pkg"),
                impactLevel = ImpactLevel.MAXIMUM,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "disable_hw_overlays",
                title = "Disable HW Overlays (Force GPU Compositing)",
                description = "Forces the GPU to composite all UI layers directly. Eliminates Free Fire micro-stutters and frame drops during intense combat.",
                category = OptimizationCategory.PERFORMANCE,
                commands = listOf(
                    "service call SurfaceFlinger 1008 i32 1",
                    "setprop debug.sf.hw 1"
                ),
                impactLevel = ImpactLevel.MAXIMUM,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "peak_refresh_rate",
                title = "Force Peak 120Hz/90Hz Display Refresh",
                description = "Locks the display panel to peak refresh rate (120Hz/90Hz) preventing dynamic downclocking to 60Hz during gameplay.",
                category = OptimizationCategory.DISPLAY_TOUCH,
                commands = listOf(
                    "settings put system peak_refresh_rate 120.0",
                    "settings put system min_refresh_rate 120.0",
                    "settings put system user_refresh_rate 120"
                ),
                impactLevel = ImpactLevel.MAXIMUM,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "touch_response",
                title = "Ultra-Fast Touch Sampling & Latency",
                description = "Reduces touch input latency, accelerates tap response and reduces view scroll friction for rapid drag headshots.",
                category = OptimizationCategory.DISPLAY_TOUCH,
                commands = listOf(
                    "settings put secure long_press_timeout 200",
                    "settings put secure multi_press_timeout 200",
                    "setprop touch.pressure.scale 0.001",
                    "setprop view.scroll_friction 0"
                ),
                impactLevel = ImpactLevel.HIGH,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "tcp_low_latency",
                title = "Low-Latency TCP & Wi-Fi Buffer Tuning",
                description = "Optimizes Linux TCP socket buffer sizes for instant UDP/TCP packet transmission, cutting ping spikes in battle royale matches.",
                category = OptimizationCategory.LATENCY,
                commands = listOf(
                    "setprop net.tcp.buffersize.wifi 524288,1048576,2097152,262144,524288,1048576",
                    "setprop net.tcp.buffersize.default 4096,87380,524288,4096,16384,524288",
                    "settings put global wifi_sleep_policy 2"
                ),
                impactLevel = ImpactLevel.MAXIMUM,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "ram_cache_trim",
                title = "RAM Cache Purge & Trim Memory",
                description = "Trims memory from running background apps and flushes system buffer cache before launching Free Fire.",
                category = OptimizationCategory.MEMORY,
                commands = listOf(
                    "am trim-memory $pkg RUNNING_CRITICAL",
                    "am trim-memory com.google.android.gms RUNNING_MODERATE"
                ),
                impactLevel = ImpactLevel.HIGH,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "battery_doze_whitelist",
                title = "Bypass Battery Optimization (Doze Whitelist)",
                description = "Whitelists Free Fire from background power restrictions so the CPU will never throttle FPS during low battery states.",
                category = OptimizationCategory.BATTERY_THERMAL,
                commands = listOf("dumpsys deviceidle whitelist +$pkg"),
                impactLevel = ImpactLevel.HIGH,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "animation_zero",
                title = "Zero Window & Transition Animation Delay",
                description = "Sets system window and transition animations to 0.0x for instant rendering and frame pipeline efficiency.",
                category = OptimizationCategory.PERFORMANCE,
                commands = listOf(
                    "settings put global window_animation_scale 0.0",
                    "settings put global transition_animation_scale 0.0",
                    "settings put global animator_duration_scale 0.0"
                ),
                impactLevel = ImpactLevel.BALANCED,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "kill_background_hogs",
                title = "Background Process Suppressor",
                description = "Stops non-essential background processes and tasks to free up CPU cores for the Free Fire rendering thread.",
                category = OptimizationCategory.MEMORY,
                commands = listOf(
                    "am kill-all",
                    "cmd device_config put activity_manager max_phantom_processes 2147483647"
                ),
                impactLevel = ImpactLevel.HIGH,
                isRecommended = true,
                isEnabled = true
            ),
            OptimizationItem(
                id = "renderer_vulkan_skia",
                title = "SkiaGL Render Pipeline & HWUI Thread Boost",
                description = "Instructs HWUI to prioritize Skia rendering pipeline and disables render thread delays.",
                category = OptimizationCategory.PERFORMANCE,
                commands = listOf(
                    "setprop debug.hwui.renderer skiagl",
                    "setprop debug.hwui.profile false"
                ),
                impactLevel = ImpactLevel.HIGH,
                isRecommended = true,
                isEnabled = false
            )
        )
    }

    fun getSensitivityPresets(): List<com.example.data.model.SensitivityPreset> {
        return listOf(
            com.example.data.model.SensitivityPreset(
                name = "One-Tap Headshot Pro",
                general = 98,
                redDot = 95,
                scope2x = 90,
                scope4x = 88,
                sniperScope = 65,
                freeLook = 80,
                recommendedDpi = 480,
                note = "Optimal for fast upward drag aiming on SMGs (MP40/UMP) and Shotguns (M1887)."
            ),
            com.example.data.model.SensitivityPreset(
                name = "Ultra Smooth (High DPI)",
                general = 100,
                redDot = 100,
                scope2x = 95,
                scope4x = 92,
                sniperScope = 70,
                freeLook = 85,
                recommendedDpi = 540,
                note = "Maximum drag sensitivity for fast 360-degree gloo wall placement and quick movements."
            ),
            com.example.data.model.SensitivityPreset(
                name = "Competitive Rank (Recoil Control)",
                general = 90,
                redDot = 85,
                scope2x = 80,
                scope4x = 75,
                sniperScope = 55,
                freeLook = 70,
                recommendedDpi = 420,
                note = "Steady crosshair precision for mid-to-long range AR spray control in Clash Squad & BR Ranked."
            )
        )
    }
}
