package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object ThemeManager {

    val ThemeList = listOf("Aero Mint", "Warm Peach", "Lavender Mist", "Amber Gold", "Midnight Rose")

    fun getColorScheme(themeChoice: String, isDark: Boolean): ColorScheme {
        return if (isDark) {
            when (themeChoice) {
                "Warm Peach" -> darkColorScheme(
                    primary = Color(0xFFFFB596),
                    onPrimary = Color(0xFF652200),
                    primaryContainer = Color(0xFF8E3400),
                    secondary = Color(0xFFE6BEAD),
                    background = Color(0xFF22130A),
                    surface = Color(0xFF2E1C12),
                    onBackground = Color(0xFFF4EBE6),
                    onSurface = Color(0xFFF4EBE6),
                    surfaceVariant = Color(0xFF3D2A20)
                )
                "Lavender Mist" -> darkColorScheme(
                    primary = Color(0xFFE6B8FF),
                    onPrimary = Color(0xFF45196B),
                    primaryContainer = Color(0xFF5D3284),
                    secondary = Color(0xFFCFC0D9),
                    background = Color(0xFF1B1123),
                    surface = Color(0xFF281C33),
                    onBackground = Color(0xFFEEE5F2),
                    onSurface = Color(0xFFEEE5F2),
                    surfaceVariant = Color(0xFF362842)
                )
                "Amber Gold" -> darkColorScheme(
                    primary = Color(0xFFF7BD3E),
                    onPrimary = Color(0xFF412D00),
                    primaryContainer = Color(0xFF5D4200),
                    secondary = Color(0xFFD9C39B),
                    background = Color(0xFF1E190E),
                    surface = Color(0xFF2C2415),
                    onBackground = Color(0xFFF5EFEB),
                    onSurface = Color(0xFFF5EFEB),
                    surfaceVariant = Color(0xFF3B3221)
                )
                "Midnight Rose" -> darkColorScheme(
                    primary = Color(0xFFFFB1C5),
                    onPrimary = Color(0xFF66002D),
                    primaryContainer = Color(0xFF8C0A42),
                    secondary = Color(0xFFE2BDC8),
                    background = Color(0xFF251117),
                    surface = Color(0xFF341A21),
                    onBackground = Color(0xFFFDECEF),
                    onSurface = Color(0xFFFDECEF),
                    surfaceVariant = Color(0xFF391C24)
                )
                else -> // "Aero Mint" (Default)
                    darkColorScheme(
                        primary = Color(0xFF84D6C3),
                        onPrimary = Color(0xFF003730),
                        primaryContainer = Color(0xFF005046),
                        secondary = Color(0xFFB1CCBE),
                        background = Color(0xFF101E1B),
                        surface = Color(0xFF192A26),
                        onBackground = Color(0xFFE5ECE8),
                        onSurface = Color(0xFFE5ECE8),
                        surfaceVariant = Color(0xFF1E302C)
                    )
            }
        } else {
            when (themeChoice) {
                "Warm Peach" -> lightColorScheme(
                    primary = Color(0xFFB94500),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFFFDBCF),
                    secondary = Color(0xFF775747),
                    background = Color(0xFFFFF8F6),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF221A16),
                    onSurface = Color(0xFF221A16),
                    surfaceVariant = Color(0xFFF5DED5)
                )
                "Lavender Mist" -> lightColorScheme(
                    primary = Color(0xFF744A9C),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFF1DBFF),
                    secondary = Color(0xFF655A70),
                    background = Color(0xFFFAF7FD),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF1E1925),
                    onSurface = Color(0xFF1E1925),
                    surfaceVariant = Color(0xFFEADDEE)
                )
                "Amber Gold" -> lightColorScheme(
                    primary = Color(0xFF765600),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFFFDF94),
                    secondary = Color(0xFF6A5D44),
                    background = Color(0xFFFFFBEE),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF201B11),
                    onSurface = Color(0xFF201B11),
                    surfaceVariant = Color(0xFFEDE1C9)
                )
                "Midnight Rose" -> lightColorScheme(
                    primary = Color(0xFFB02256),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFFFD9DF),
                    secondary = Color(0xFF735661),
                    background = Color(0xFFFFF7F8),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF25191C),
                    onSurface = Color(0xFF25191C),
                    surfaceVariant = Color(0xFFF2DDE2)
                )
                else -> // "Aero Mint"
                    lightColorScheme(
                        primary = Color(0xFF006B5E),
                        onPrimary = Color(0xFFFFFFFF),
                        primaryContainer = Color(0xFFBCF2E1),
                        secondary = Color(0xFF4A635D),
                        background = Color(0xFFF3FAF7),
                        surface = Color(0xFFFFFFFF),
                        onBackground = Color(0xFF191F1D),
                        onSurface = Color(0xFF191F1D),
                        surfaceVariant = Color(0xFFDAE5E1)
                    )
            }
        }
    }
}
