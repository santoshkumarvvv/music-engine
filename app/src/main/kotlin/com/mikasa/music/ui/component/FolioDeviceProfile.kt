package com.mikasa.music.ui.component

import com.mikasa.music.shared.logic.FolioPerformancePolicy

data class FolioDeviceProfile(
    val lowRam: Boolean,
    val supportsFullMotion: Boolean,
) {
    val defaultLightweightMode: Boolean get() = false
    val recommendedLowPowerMode: Boolean
        get() = FolioPerformancePolicy.recommendsLightweightMode(lowRam, supportsFullMotion)
    val needsIntroduction: Boolean get() = recommendedLowPowerMode

    fun lightweight(preference: Boolean): Boolean = preference
}
