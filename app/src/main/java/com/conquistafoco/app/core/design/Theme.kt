package com.conquistafoco.app.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = Color(0xFF356859),
    secondary = Color(0xFF9EC5A3),
    background = Color(0xFFF4ECDD),
    surface = Color(0xFFFFF9EF),
    tertiary = Color(0xFFE7B665),
    onBackground = Color(0xFF24312C),
    error = Color(0xFFB95F55),
)

@Composable
fun ConquistaFocoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}

