package com.faseed.linkguard.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faseed.linkguard.ui.components.LoadingIndicator
import com.faseed.linkguard.ui.components.ResultCard
import com.faseed.linkguard.ui.components.UrlInputSection
import com.faseed.linkguard.ui.theme.Blue50
import com.faseed.linkguard.ui.theme.Blue600
import com.faseed.linkguard.ui.theme.OffWhite
import com.faseed.linkguard.ui.theme.StatusRed
import com.faseed.linkguard.ui.theme.StatusRedBg
import com.faseed.linkguard.ui.theme.TextSecondary
import com.faseed.linkguard.ui.theme.TextTertiary
import com.faseed.linkguard.ui.theme.White
import com.faseed.linkguard.ui.viewmodel.LinkAnalyzerViewModel
import com.faseed.linkguard.ui.viewmodel.UiState

/**
 * Main screen of LinkGuard — single-screen layout with input, loading, and result sections.
 */
@Composable
fun LinkAnalyzerScreen(
    viewModel: LinkAnalyzerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val urlInput by viewModel.urlInput.collectAsState()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Show error in snackbar
    LaunchedEffect(uiState) {
        if (uiState is UiState.Error) {
            snackbarHostState.showSnackbar((uiState as UiState.Error).message)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── App Header ─────────────────────────────────────────────
            AppHeader(
                showReset = uiState is UiState.Success || uiState is UiState.Error,
                onReset = { viewModel.reset() }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── URL Input ──────────────────────────────────────────────
            UrlInputSection(
                url = urlInput,
                onUrlChange = { viewModel.onUrlChange(it) },
                onScan = { viewModel.scanUrl() },
                isLoading = uiState is UiState.Loading
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Content Area ───────────────────────────────────────────

            // Loading State
            AnimatedVisibility(
                visible = uiState is UiState.Loading,
                enter = fadeIn() + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                ),
                exit = fadeOut()
            ) {
                LoadingIndicator()
            }

            // Success State
            AnimatedVisibility(
                visible = uiState is UiState.Success,
                enter = fadeIn() + slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
                exit = fadeOut()
            ) {
                if (uiState is UiState.Success) {
                    ResultCard(report = (uiState as UiState.Success).report)
                }
            }

            // Idle State — Help text
            AnimatedVisibility(
                visible = uiState is UiState.Idle,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IdleHint()
            }
        }

        // Snackbar for errors
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(12.dp),
                containerColor = StatusRedBg,
                contentColor = StatusRed
            )
        }
    }
}

// ── App Header ─────────────────────────────────────────────────────────────

@Composable
private fun AppHeader(
    showReset: Boolean,
    onReset: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(8.dp, CircleShape, ambientColor = Blue600.copy(alpha = 0.2f))
                .clip(CircleShape)
                .background(Blue600),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "LinkGuard",
                tint = White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "LinkGuard",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Analyze any URL instantly",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        if (showReset) {
            Spacer(modifier = Modifier.height(12.dp))
            IconButton(
                onClick = onReset,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Blue50)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Reset",
                    tint = Blue600,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ── Idle Hint ──────────────────────────────────────────────────────────────

@Composable
private fun IdleHint() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp)
    ) {
        Text(
            text = "🔍",
            style = MaterialTheme.typography.displaySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Enter a URL above to get started",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "LinkGuard will check HTTP status, response time,\npage title, IP geolocation, and security risk",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
            textAlign = TextAlign.Center
        )
    }
}
