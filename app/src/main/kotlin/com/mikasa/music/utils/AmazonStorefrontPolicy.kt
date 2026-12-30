package com.mikasa.music.utils

object AmazonStorefrontPolicy {
    private val regionalDomains = setOf(
        "AE", "DE", "EG", "ES", "FR", "IE", "IN", "IT", "NL", "PL", "SA", "SE", "SG", "TR",
    )

    fun domain(country: String, language: String): String {
        val storefrontCountry = country.ifEmpty { if (language == "it") "IT" else "" }
        return when (storefrontCountry) {
            "AU" -> "amazon.com.au"
            "BE" -> "amazon.com.be"
            "BR" -> "amazon.com.br"
            "CA" -> "amazon.ca"
            "GB" -> "amazon.co.uk"
            "JP" -> "amazon.co.jp"
            "MX" -> "amazon.com.mx"
            "ZA" -> "amazon.co.za"
            in regionalDomains -> "amazon.${storefrontCountry.lowercase()}"
            else -> "amazon.com"
        }
    }
}
