package com.faseed.linkguard.data.repository

import com.faseed.linkguard.data.model.GeoApiResponse
import com.faseed.linkguard.data.model.GeoLocation
import com.faseed.linkguard.data.model.LinkReport
import com.faseed.linkguard.data.model.SecurityRisk
import com.faseed.linkguard.data.network.NetworkClient
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import java.net.InetAddress
import java.net.URL

/**
 * Repository responsible for orchestrating all URL analysis operations.
 *
 * Performs HTTP status checks, redirect tracking, page title extraction,
 * IP resolution, geolocation lookup, and security risk assessment.
 */
class LinkAnalyzerRepository {

    private val gson = Gson()
    private val maxRedirects = 10

    /**
     * Analyzes the given URL and returns a comprehensive [LinkReport].
     */
    suspend fun analyzeUrl(urlString: String): Result<LinkReport> = withContext(Dispatchers.IO) {
        try {
            val normalizedUrl = normalizeUrl(urlString)

            // Step 1: Track redirects and measure response time
            val startTime = System.currentTimeMillis()
            val redirectResult = trackRedirects(normalizedUrl)
            val responseTimeMs = System.currentTimeMillis() - startTime

            // Step 2: Extract page title from final URL
            val pageTitle = fetchPageTitle(redirectResult.finalUrl)

            // Step 3: Resolve IP address of the final URL's host
            val host = try {
                URL(redirectResult.finalUrl).host
            } catch (e: Exception) {
                URL(normalizedUrl).host
            }
            val ipAddress = resolveIp(host)

            // Step 4: Fetch geolocation for the resolved IP
            val geoLocation = ipAddress?.let { fetchGeoLocation(it) }

            // Step 5: Assess security risk
            val isHttps = redirectResult.finalUrl.startsWith("https://", ignoreCase = true)
            val (risk, reasons) = assessSecurity(
                originalUrl = normalizedUrl,
                finalUrl = redirectResult.finalUrl,
                isHttps = isHttps,
                redirectCount = redirectResult.chain.size,
                redirectChain = redirectResult.chain,
                statusCode = redirectResult.statusCode
            )

            Result.success(
                LinkReport(
                    url = normalizedUrl,
                    httpStatusCode = redirectResult.statusCode,
                    statusMessage = getStatusMessage(redirectResult.statusCode),
                    isValid = redirectResult.statusCode in 200..399,
                    responseTimeMs = responseTimeMs,
                    pageTitle = pageTitle,
                    ipAddress = ipAddress,
                    geoLocation = geoLocation,
                    isHttps = isHttps,
                    redirectCount = redirectResult.chain.size,
                    redirectChain = redirectResult.chain,
                    finalUrl = redirectResult.finalUrl,
                    securityRisk = risk,
                    riskReasons = reasons
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── URL Normalization ──────────────────────────────────────────────────

    private fun normalizeUrl(url: String): String {
        val trimmed = url.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
    }

    // ── Redirect Tracking ──────────────────────────────────────────────────

    private data class RedirectResult(
        val statusCode: Int,
        val finalUrl: String,
        val chain: List<String>
    )

    private fun trackRedirects(url: String): RedirectResult {
        val chain = mutableListOf<String>()
        var currentUrl = url
        var statusCode = 0

        repeat(maxRedirects) {
            val request = Request.Builder()
                .url(currentUrl)
                .header("User-Agent", "LinkGuard/1.0 (Android URL Analyzer)")
                .build()

            val response = NetworkClient.client.newCall(request).execute()
            statusCode = response.code
            response.close()

            if (statusCode in 300..399) {
                val location = response.header("Location") ?: return RedirectResult(statusCode, currentUrl, chain)
                val resolvedLocation = resolveRedirectUrl(currentUrl, location)
                chain.add(resolvedLocation)
                currentUrl = resolvedLocation
            } else {
                return RedirectResult(statusCode, currentUrl, chain)
            }
        }

        return RedirectResult(statusCode, currentUrl, chain)
    }

    private fun resolveRedirectUrl(baseUrl: String, location: String): String {
        return if (location.startsWith("http://", ignoreCase = true) ||
            location.startsWith("https://", ignoreCase = true)
        ) {
            location
        } else {
            try {
                val base = URL(baseUrl)
                URL(base, location).toString()
            } catch (e: Exception) {
                location
            }
        }
    }

    // ── Page Title Extraction ──────────────────────────────────────────────

    private fun fetchPageTitle(url: String): String? {
        return try {
            val doc = Jsoup.connect(url)
                .userAgent("LinkGuard/1.0 (Android URL Analyzer)")
                .timeout(10_000)
                .followRedirects(true)
                .get()
            doc.title().takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    // ── IP Resolution ──────────────────────────────────────────────────────

    private fun resolveIp(host: String): String? {
        return try {
            InetAddress.getByName(host).hostAddress
        } catch (e: Exception) {
            null
        }
    }

    // ── Geolocation Lookup ─────────────────────────────────────────────────

    private fun fetchGeoLocation(ip: String): GeoLocation? {
        return try {
            val request = Request.Builder()
                .url("http://ip-api.com/json/$ip?fields=status,country,regionName,city,isp,query,lat,lon")
                .header("User-Agent", "LinkGuard/1.0")
                .build()

            val response = NetworkClient.redirectFollowingClient.newCall(request).execute()
            val body = response.body?.string()
            response.close()

            if (body != null) {
                val apiResponse = gson.fromJson(body, GeoApiResponse::class.java)
                if (apiResponse.status == "success") {
                    GeoLocation(
                        country = apiResponse.country,
                        region = apiResponse.regionName,
                        city = apiResponse.city,
                        isp = apiResponse.isp,
                        lat = apiResponse.lat,
                        lon = apiResponse.lon
                    )
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // ── Security Risk Assessment ───────────────────────────────────────────

    private fun assessSecurity(
        originalUrl: String,
        finalUrl: String,
        isHttps: Boolean,
        redirectCount: Int,
        redirectChain: List<String>,
        statusCode: Int
    ): Pair<SecurityRisk, List<String>> {
        val reasons = mutableListOf<String>()
        var riskScore = 0

        // Check HTTPS
        if (!isHttps) {
            riskScore += 3
            reasons.add("Connection is not encrypted (HTTP)")
        } else {
            reasons.add("✓ HTTPS encryption enabled")
        }

        // Check original URL protocol
        if (originalUrl.startsWith("http://", ignoreCase = true) && !isHttps) {
            riskScore += 1
            reasons.add("Original URL uses insecure HTTP")
        }

        // Redirect analysis
        when {
            redirectCount == 0 -> {
                reasons.add("✓ No redirects detected")
            }
            redirectCount in 1..2 -> {
                riskScore += 1
                reasons.add("$redirectCount redirect(s) detected")
            }
            redirectCount in 3..5 -> {
                riskScore += 2
                reasons.add("⚠ Excessive redirects ($redirectCount)")
            }
            redirectCount > 5 -> {
                riskScore += 3
                reasons.add("⚠ Suspicious redirect chain ($redirectCount redirects)")
            }
        }

        // Cross-domain redirect check
        if (redirectChain.isNotEmpty()) {
            try {
                val originalHost = URL(originalUrl).host.lowercase()
                val finalHost = URL(finalUrl).host.lowercase()
                if (originalHost != finalHost) {
                    riskScore += 2
                    reasons.add("⚠ Redirects to different domain ($finalHost)")
                } else {
                    reasons.add("✓ Redirects stay on same domain")
                }
            } catch (_: Exception) {}
        }

        // HTTP to HTTPS upgrade redirect (positive signal)
        if (originalUrl.startsWith("http://", ignoreCase = true) &&
            finalUrl.startsWith("https://", ignoreCase = true) &&
            redirectCount <= 1
        ) {
            riskScore -= 1
            reasons.add("✓ Upgrades to HTTPS automatically")
        }

        // Suspicious TLD check
        val suspiciousTlds = listOf(".tk", ".ml", ".ga", ".cf", ".gq", ".xyz", ".top", ".buzz", ".rest")
        val host = try { URL(finalUrl).host.lowercase() } catch (_: Exception) { "" }
        if (suspiciousTlds.any { host.endsWith(it) }) {
            riskScore += 2
            reasons.add("⚠ Suspicious top-level domain")
        }

        // Status code analysis
        if (statusCode in 400..499) {
            riskScore += 1
            reasons.add("Client error response ($statusCode)")
        } else if (statusCode in 500..599) {
            riskScore += 1
            reasons.add("Server error response ($statusCode)")
        } else if (statusCode in 200..299) {
            reasons.add("✓ Valid server response ($statusCode)")
        }

        val risk = when {
            riskScore >= 4 -> SecurityRisk.HIGH
            riskScore >= 2 -> SecurityRisk.MEDIUM
            else -> SecurityRisk.LOW
        }

        return Pair(risk, reasons)
    }

    // ── HTTP Status Messages ───────────────────────────────────────────────

    private fun getStatusMessage(code: Int): String {
        return when (code) {
            200 -> "OK"
            201 -> "Created"
            204 -> "No Content"
            301 -> "Moved Permanently"
            302 -> "Found"
            303 -> "See Other"
            307 -> "Temporary Redirect"
            308 -> "Permanent Redirect"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            403 -> "Forbidden"
            404 -> "Not Found"
            405 -> "Method Not Allowed"
            408 -> "Request Timeout"
            429 -> "Too Many Requests"
            500 -> "Internal Server Error"
            502 -> "Bad Gateway"
            503 -> "Service Unavailable"
            504 -> "Gateway Timeout"
            else -> "Status $code"
        }
    }
}
