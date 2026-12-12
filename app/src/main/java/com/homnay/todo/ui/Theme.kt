package com.homnay.todo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.homnay.todo.R

val Teal = Color(0xFF0B5D63)
val TealNight = Color(0xFF0F3B3F)
val Coral = Color(0xFFFF5A47)
val Amber = Color(0xFFF2A516)
val Sky = Color(0xFF3A9BD9)
val Ok = Color(0xFF0B8A6B)

fun priorityColor(p: Int) = when (p) { 3 -> Coral; 2 -> Amber; 1 -> Sky; else -> Color.Transparent }
val priorityName = listOf("Không", "Thấp", "Vừa", "Cao")

val Vietnam = FontFamily(
    Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro_extrabold, FontWeight.ExtraBold),
)

private val Light = lightColorScheme(
    primary = Teal, onPrimary = Color.White, secondary = Coral, onSecondary = Color.White,
    background = Color.White, onBackground = Color(0xFF14161A),
    surface = Color.White, onSurface = Color(0xFF14161A),
    surfaceVariant = Color(0xFFF2F6F6), onSurfaceVariant = Color(0xFF5D6770),
    surfaceContainer = Color(0xFFF5F8F8), surfaceContainerLow = Color(0xFFF5F8F8), surfaceContainerHigh = Color(0xFFEEF3F3),
    outline = Color(0xFFD5DDDF), outlineVariant = Color(0xFFE6EAEC), error = Coral,
)
private val Dark = darkColorScheme(
    primary = Color(0xFF5FC9CF), onPrimary = Color(0xFF00282B), secondary = Coral, onSecondary = Color.White,
    background = Color(0xFF0C1416), onBackground = Color(0xFFE9F0F0),
    surface = Color(0xFF0C1416), onSurface = Color(0xFFE9F0F0),
    surfaceVariant = Color(0xFF132024), onSurfaceVariant = Color(0xFF93A3A6),
    surfaceContainer = Color(0xFF132024), surfaceContainerLow = Color(0xFF132024), surfaceContainerHigh = Color(0xFF1A2A2E),
    outline = Color(0xFF2A3A3E), outlineVariant = Color(0xFF1F2C2F), error = Coral,
)

private fun t(size: Int, w: FontWeight = FontWeight.Normal, lh: Int = (size * 1.4).toInt()) =
    TextStyle(fontFamily = Vietnam, fontSize = size.sp, fontWeight = w, lineHeight = lh.sp)

private val Type = Typography(
    displaySmall = t(40, FontWeight.ExtraBold, 44),
    headlineMedium = t(28, FontWeight.ExtraBold, 32),
    titleLarge = t(20, FontWeight.SemiBold),
    titleMedium = t(17, FontWeight.SemiBold),
    titleSmall = t(15, FontWeight.SemiBold),
    bodyLarge = t(17), bodyMedium = t(15), bodySmall = t(13),
    labelLarge = t(15, FontWeight.SemiBold), labelMedium = t(13, FontWeight.SemiBold), labelSmall = t(12),
)

/** Màu dải đầu trang và widget trong app (đậm hơn một chút khi chế độ tối). */
@Composable
fun bandColor() = if (isSystemInDarkTheme()) TealNight else Teal

@Composable
fun HomNayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = Type, content = content)
}
