package com.faseed.linkguard.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.faseed.linkguard.ui.theme.Blue600
import com.faseed.linkguard.ui.theme.ShimmerBase
import com.faseed.linkguard.ui.theme.ShimmerHighlight
import com.faseed.linkguard.ui.theme.TextSecondary
import com.faseed.linkguard.ui.theme.White

/**
 * Animated loading indicator with pulsing shimmer skeleton and progress spinner.
 */
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = Blue600,
            strokeWidth = 4.dp,
            trackColor = Blue600.copy(alpha = 0.12f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Analyzing URL...",
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
            modifier = Modifier.alpha(alpha)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Checking status, resolving IP, scanning security",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Shimmer skeleton placeholders
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerLine(widthFraction = 0.7f, alpha = alpha)
            ShimmerLine(widthFraction = 1f, alpha = alpha)
            ShimmerLine(widthFraction = 0.85f, alpha = alpha)
            ShimmerLine(widthFraction = 0.6f, alpha = alpha)
        }
    }
}

@Composable
private fun ShimmerLine(widthFraction: Float, alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(14.dp)
            .alpha(alpha)
            .clip(RoundedCornerShape(7.dp))
            .background(ShimmerBase)
    )
}
