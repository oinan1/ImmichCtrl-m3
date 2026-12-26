package com.oinanleo.immichctrl.m3.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.oinanleo.immichctrl.m3.data.settings.ThemeChoice

/**
 * 标准 Material Design 3 主题。配色全部来自 MaterialTheme.colorScheme（跟随系统的动态取色或基线配色），
 * 不再有自研调色板、毛玻璃与壁纸辉光。
 *
 * 为了少动界面代码，保留 [CtrlColors] / [CtrlShapes] / [CtrlType] 三个兼容层，
 * 把旧的调用点映射到标准 M3 角色上；旧的自定义视觉（玻璃、Pulse 辉光）已在界面层移除。
 */

/** 当前是否为深色（由 [ImmichCtrlTheme] / [CtrlDarkTheme] 提供）。 */
val LocalDark = staticCompositionLocalOf { false }

/** 旧的 CtrlColors.X 调用点：全部映射到标准 M3 colorScheme 角色。 */
object CtrlColors {
    val Accent: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
    val OnAccent: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimary
    val Background: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background
    val Surface: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerLow
    val Raised: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHigh
    val CardBorder: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outlineVariant
    val ControlBorder: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline
    val Divider: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outlineVariant
    val Text: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface
    val Muted: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val Stopped: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline
    val AccentText: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
    val Error: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.error
    val OnError: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onError
    val ErrorContainer: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.errorContainer
    val SwitchTrackOff: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHighest
    val SwitchKnobOff: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline
    val ProgressTrack: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHighest
    val PinEmpty: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outlineVariant
    val isDark: Boolean @Composable @ReadOnlyComposable get() = LocalDark.current
}

/** 旧的 LocalCtrlColors 调用点：直接走 CtrlColors（颜色都从 MaterialTheme 读）。 */
val LocalCtrlColors = staticCompositionLocalOf { 0 } // 兼容占位，不应再被读取

/** 系统字体：所有界面文字与标题（照衣橱样板，不打包字体）。 */
val SystemSans: FontFamily = FontFamily.Default

/** 等宽字体：地址、规则、ID 等代码样文字。 */
val JetBrainsMono: FontFamily = FontFamily.Monospace

private val AppTypography = Typography()

/** 补充字型（Material 标准字阶之外的应用内样式）。 */
object CtrlType {
    /** 分区标题。 */
    val Label = TextStyle(fontFamily = SystemSans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.em)
    /** 小号等宽数据：ID、数量、地址、状态。 */
    val Mono = TextStyle(fontFamily = SystemSans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal)
    /** 字标。 */
    val Wordmark = TextStyle(fontFamily = SystemSans, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.em)
    /** 大数字读数。 */
    val Readout = TextStyle(fontFamily = SystemSans, fontSize = 64.sp, lineHeight = 58.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.05).em)
    /** 主界面的大标题。 */
    val Hero = TextStyle(fontFamily = SystemSans, fontSize = 56.sp, lineHeight = 54.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.04).em)
}

/** 圆角：M3 Expressive 风格。 */
object CtrlShapes {
    val Card = RoundedCornerShape(16.dp)
    val Hero = RoundedCornerShape(28.dp)
    val Control = RoundedCornerShape(16.dp)
    val Button = RoundedCornerShape(percent = 50)
    val Field = RoundedCornerShape(16.dp)
    val Badge = RoundedCornerShape(10.dp)
    val Dot = RoundedCornerShape(percent = 50)
    val Tile = RoundedCornerShape(12.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

private val AppShapes = Shapes()

/** 页面水平边距。 */
val Gutter = 20.dp

/** 纯黑主题：深色方案基础上把背景层压到纯黑。 */
private fun blackScheme(s: androidx.compose.material3.ColorScheme) = s.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF1A1A1A),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color.Black,
    surfaceContainer = Color(0xFF0E0E0E),
    surfaceContainerHigh = Color(0xFF161616),
    surfaceContainerHighest = Color(0xFF1F1F1F),
)

/**
 * 应用主题：按用户选择（跟随系统 / 深色 / 浅色 / 纯黑）与「壁纸取色」开关给出标准 M3 配色。
 */
@Composable
fun ImmichCtrlTheme(choice: ThemeChoice = ThemeChoice.SYSTEM, dynamic: Boolean = false, content: @Composable () -> Unit) {
    val dark = when (choice) {
        ThemeChoice.SYSTEM -> isSystemInDarkTheme()
        ThemeChoice.DARK -> true
        ThemeChoice.LIGHT -> false
        ThemeChoice.BLACK -> true
    }
    val context = LocalContext.current
    val base = when {
        dynamic && dark -> runCatching { dynamicDarkColorScheme(context) }.getOrDefault(darkColorScheme())
        dynamic -> runCatching { dynamicLightColorScheme(context) }.getOrDefault(lightColorScheme())
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    val scheme = if (choice == ThemeChoice.BLACK) blackScheme(base) else base
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

/** 始终深色：照片查看器、幻灯片与编辑器。[dynamic]=true 时跟随壁纸动态取色。 */
@Composable
fun CtrlDarkTheme(dynamic: Boolean = false, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scheme = if (dynamic) runCatching { dynamicDarkColorScheme(context) }.getOrDefault(darkColorScheme()) else darkColorScheme()
    CompositionLocalProvider(LocalDark provides true) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
