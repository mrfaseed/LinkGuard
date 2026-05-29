package com.faseed.linkguard.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.faseed.linkguard.data.model.LinkReport
import com.faseed.linkguard.data.model.SecurityRisk
import com.faseed.linkguard.ui.theme.*

/**
 * Polished result card displaying the full URL analysis report.
 */
@Composable
fun ResultCard(
    report: LinkReport,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
    ) {
        // ── Status Header ──────────────────────────────────────────────
        StatusHeader(report = report)

        Spacer(modifier = Modifier.height(16.dp))

        // ── Metrics Grid ───────────────────────────────────────────────
        MetricsSection(report = report)

        Spacer(modifier = Modifier.height(16.dp))

        // ── Security Assessment ────────────────────────────────────────
        SecuritySection(report = report)
    }
}

// ── Status Header Card ─────────────────────────────────────────────────────

@Composable
private fun StatusHeader(report: LinkReport) {
    val bgColor = if (report.isValid) StatusGreenBg else StatusRedBg
    val textColor = if (report.isValid) StatusGreen else StatusRed
    val icon = if (report.isValid) Icons.Rounded.CheckCircle else Icons.Rounded.Error

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = textColor.copy(alpha = 0.15f))
            .clip(RoundedCornerShape(20.dp))
            .background(White)
            .padding(20.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Status icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(bgColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${report.httpStatusCode} ${report.statusMessage}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Text(
                        text = if (report.isValid) "URL is valid and reachable" else "URL returned an error",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Page title
            if (!report.pageTitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = LightGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Outlined.Subtitles,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Page Title",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary
                        )
                        Text(
                            text = report.pageTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ── Metrics Section ────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetricsSection(report: LinkReport) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(White)
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = "Connection Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                maxItemsInEachRow = 2
            ) {
                // Response Time
                MetricChip(
                    icon = Icons.Outlined.Speed,
                    label = "Response",
                    value = "${report.responseTimeMs}ms",
                    valueColor = when {
                        report.responseTimeMs < 500 -> StatusGreen
                        report.responseTimeMs < 2000 -> StatusAmber
                        else -> StatusRed
                    },
                    modifier = Modifier.weight(1f)
                )

                // Protocol
                MetricChip(
                    icon = if (report.isHttps) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    label = "Protocol",
                    value = if (report.isHttps) "HTTPS" else "HTTP",
                    valueColor = if (report.isHttps) StatusGreen else StatusRed,
                    modifier = Modifier.weight(1f)
                )

                // IP Address
                MetricChip(
                    icon = Icons.Outlined.Dns,
                    label = "IP Address",
                    value = report.ipAddress ?: "Unknown",
                    valueColor = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                // Redirects
                MetricChip(
                    icon = Icons.Outlined.Sync,
                    label = "Redirects",
                    value = report.redirectCount.toString(),
                    valueColor = when {
                        report.redirectCount == 0 -> StatusGreen
                        report.redirectCount <= 2 -> StatusAmber
                        else -> StatusRed
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Geolocation
            if (report.geoLocation != null) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = LightGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                val geo = report.geoLocation
                val locationParts = listOfNotNull(geo.city, geo.region, geo.country)
                val locationText = locationParts.joinToString(", ").ifBlank { "Unknown" }

                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Blue50, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Blue600,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Server Location",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary
                        )
                        Text(
                            text = locationText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        if (!geo.isp.isNullOrBlank()) {
                            Text(
                                text = geo.isp,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Final URL (if different from original)
            if (report.finalUrl != report.url) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = LightGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Final URL",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary
                        )
                        Text(
                            text = report.finalUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = Blue600,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ── Metric Chip ────────────────────────────────────────────────────────────

@Composable
private fun MetricChip(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(LightGray.copy(alpha = 0.6f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ── Security Assessment Section ────────────────────────────────────────────

@Composable
private fun SecuritySection(report: LinkReport) {
    val riskBg: Color
    val riskBorder: Color
    val riskText: Color
    val riskIcon: ImageVector

    when (report.securityRisk) {
        SecurityRisk.LOW -> {
            riskBg = RiskLowBg
            riskBorder = RiskLowBorder
            riskText = RiskLowText
            riskIcon = Icons.Rounded.CheckCircle
        }
        SecurityRisk.MEDIUM -> {
            riskBg = RiskMediumBg
            riskBorder = RiskMediumBorder
            riskText = RiskMediumText
            riskIcon = Icons.Rounded.Warning
        }
        SecurityRisk.HIGH -> {
            riskBg = RiskHighBg
            riskBorder = RiskHighBorder
            riskText = RiskHighText
            riskIcon = Icons.Rounded.Error
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(White)
            .padding(20.dp)
    ) {
        Column {
            // Risk badge header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Security Assessment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.weight(1f))

                // Risk level badge
                Box(
                    modifier = Modifier
                        .border(1.5.dp, riskBorder, RoundedCornerShape(20.dp))
                        .background(riskBg, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = riskIcon,
                            contentDescription = null,
                            tint = riskText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${report.securityRisk.name} RISK",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = riskText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = LightGray, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Risk reasons list
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                report.riskReasons.forEach { reason ->
                    val isPositive = reason.startsWith("✓")
                    val isWarning = reason.startsWith("⚠")
                    val color = when {
                        isPositive -> StatusGreen
                        isWarning -> StatusAmber
                        else -> TextSecondary
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(color, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isPositive) StatusGreen
                            else if (isWarning) StatusAmber
                            else TextSecondary
                        )
                    }
                }
            }
        }
    }
}
