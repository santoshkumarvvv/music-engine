package com.metrolist.music.playback

import android.net.ConnectivityManager
import android.net.NetworkCapabilities

internal object VideoPlaybackPolicy {
    const val DEFAULT_HEIGHT = 480
    const val BUFFER_RECOVERY_WAIT_MS = 3_000L
    const val ADAPTIVE_UPGRADE_HEIGHT = 1080

    fun lowerHeight(height: Int): Int? = when {
        height > 1440 -> 1440
        height > 1080 -> 1080
        height > 720 -> 720
        height > 480 -> 480
        height > 360 -> 360
        height > 240 -> 240
        height > 144 -> 144
        else -> null
    }

    fun upgradeHeight(currentHeight: Int, isStrongNetwork: Boolean): Int? =
        if (isStrongNetwork && currentHeight < ADAPTIVE_UPGRADE_HEIGHT) ADAPTIVE_UPGRADE_HEIGHT else null

    fun isStrongNetwork(connectivityManager: ConnectivityManager): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        ) {
            return false
        }
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            capabilities.linkDownstreamBandwidthKbps >= 10_000
    }

    fun retryDelay(attempt: Int): Long? = when (attempt) {
        0 -> 500L
        1 -> 1_500L
        2 -> 3_000L
        else -> null
    }
}
