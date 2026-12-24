package com.example.binaryflash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.binaryflash.ui.GameScreen

private val Gray = Color(0xFF2A2A2A)
private val LightGray = Color(0xFFBBBBBB)

private val Monochrome = darkColorScheme(
    primary = Color.White, onPrimary = Color.Black,
    primaryContainer = Color.White, onPrimaryContainer = Color.Black,
    secondary = Color.White, onSecondary = Color.Black,
    secondaryContainer = Gray, onSecondaryContainer = Color.White,
    tertiary = Color.White, onTertiary = Color.Black,
    background = Color.Black, onBackground = Color.White,
    surface = Color.Black, onSurface = Color.White,
    surfaceVariant = Gray, onSurfaceVariant = LightGray,
    surfaceContainerHighest = Gray,
    outline = Color(0xFF777777), outlineVariant = Gray,
    error = Color.White, onError = Color.Black,
    errorContainer = Gray, onErrorContainer = Color.White,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = Monochrome) {
                Surface { Box(Modifier.safeDrawingPadding()) { GameScreen() } }
            }
        }
    }
}