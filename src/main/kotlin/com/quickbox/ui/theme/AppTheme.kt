package com.quickbox.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.intellij.ui.JBColor

// Dynamic theme colors
object AppTheme {
    val isDark: Boolean get() = !JBColor.isBright()
    val bg @Composable get() = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg @Composable get() = if (isDark) Color(0xFF262626) else Color.White
    val border @Composable get() = if (isDark) Color(0xFF3F3F3F) else Color(0xFFDEDEDE)
    val textPrimary @Composable get() = if (isDark) Color.White else Color(0xFF1A1A1A)
    val textSecondary @Composable get() = if (isDark) Color(0xFFA0A0A0) else Color(0xFF707070)
    val inputBg @Composable get() = if (isDark) Color(0xFF2D2D2D) else Color(0xFFFFFFFF)
    val actionBg @Composable get() = if (isDark) Color(0xFF333333) else Color(0xFFE8E8E8)
    val accent = Color(0xFF3574F0)
}
