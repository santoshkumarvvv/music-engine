package com.metrolist.innertube.kizzy

import com.metrolist.innertube.TrackItem

/**
 * Minimal StarSound kizzy Discord RPC bridge stub so StarSound RPC hooks resolve cleanly.
 */
object KizzyRpcBridge {
    @Volatile
    var isEnabled: Boolean = false

    fun updatePresence(track: TrackItem?, isPlaying: Boolean) {
        if (!isEnabled || track == null || !isPlaying) return
    }

    fun clearPresence() = Unit
}
