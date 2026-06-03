package com.opnsense.wol.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF1A6B3C),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFA0F0B3),
    secondary = androidx.compose.ui.graphics.Color(0xFF4E6354),
    tertiary = androidx.compose.ui.graphics.Color(0xFF3E6471)
)

private val DarkColorScheme = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF83D499),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF003919),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF00522A),
    secondary = androidx.compose.ui.graphics.Color(0xFFB8CCBC),
    tertiary = androidx.compose.ui.graphics.Color(0xFFB1CBD8)
)

@Composable
fun OpnsenseWolTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()

    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        else -> if (darkTheme) DarkColorScheme else LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}