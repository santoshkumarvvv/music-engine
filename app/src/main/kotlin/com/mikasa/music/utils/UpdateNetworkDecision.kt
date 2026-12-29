/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.mikasa.music.utils

enum class UpdateNetworkStatus {
    NO_CONNECTION,
    AUTOMATIC,
    ROAMING_CONFIRMATION_REQUIRED,
}

fun normalizeUpdateCountryCode(value: String?): String? = value
    ?.trim()
    ?.lowercase()
    ?.takeIf { it.length == 2 && it.all(Char::isLetter) }

fun classifyUpdateNetworkStatus(
    networkValidated: Boolean,
    isMetered: Boolean,
    networkIsCellular: Boolean,
    carrierReportsRoaming: Boolean,
    homeCountry: String?,
    networkCountry: String?,
): UpdateNetworkStatus {
    if (!networkValidated) return UpdateNetworkStatus.NO_CONNECTION
    if (!isMetered) return UpdateNetworkStatus.AUTOMATIC
    val normalizedHomeCountry = normalizeUpdateCountryCode(homeCountry)
    val normalizedNetworkCountry = normalizeUpdateCountryCode(networkCountry)
    val countryChanged = networkIsCellular && normalizedHomeCountry != null &&
        normalizedNetworkCountry != null && normalizedHomeCountry != normalizedNetworkCountry
    return if (carrierReportsRoaming || countryChanged) {
        UpdateNetworkStatus.ROAMING_CONFIRMATION_REQUIRED
    } else {
        UpdateNetworkStatus.AUTOMATIC
    }
}
