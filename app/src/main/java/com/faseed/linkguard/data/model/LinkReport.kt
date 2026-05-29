package com.faseed.linkguard.data.model

/**
 * Complete analysis report for a scanned URL.
 */
data class LinkReport(
    val url: String,
    val httpStatusCode: Int,
    val statusMessage: String,
    val isValid: Boolean,
    val responseTimeMs: Long,
    val pageTitle: String?,
    val ipAddress: String?,
    val geoLocation: GeoLocation?,
    val isHttps: Boolean,
    val redirectCount: Int,
    val redirectChain: List<String>,
    val finalUrl: String,
    val securityRisk: SecurityRisk,
    val riskReasons: List<String>
)

/**
 * Geolocation data resolved from the target server's IP address.
 */
data class GeoLocation(
    val country: String?,
    val region: String?,
    val city: String?,
    val isp: String?,
    val lat: Double?,
    val lon: Double?
)

/**
 * Security risk levels based on URL heuristics analysis.
 */
enum class SecurityRisk {
    LOW,
    MEDIUM,
    HIGH
}

/**
 * Gson-compatible response model for ip-api.com.
 */
data class GeoApiResponse(
    val status: String?,
    val country: String?,
    val regionName: String?,
    val city: String?,
    val isp: String?,
    val query: String?,
    val lat: Double?,
    val lon: Double?
)
