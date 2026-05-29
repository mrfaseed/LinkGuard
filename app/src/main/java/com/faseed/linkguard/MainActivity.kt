package com.faseed.linkguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.faseed.linkguard.ui.screen.LinkAnalyzerScreen
import com.faseed.linkguard.ui.theme.LinkGuardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LinkGuardTheme {
                LinkAnalyzerScreen()
            }
        }
    }
}