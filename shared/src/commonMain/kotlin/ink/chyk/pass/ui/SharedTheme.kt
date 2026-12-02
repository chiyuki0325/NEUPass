package ink.chyk.pass.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.materialkolor.rememberDynamicColorScheme
import ink.chyk.pass.PlatformTheme
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.utils.ColorUtils
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

internal val LocalSystemColorActive = compositionLocalOf { false }

@Composable
internal fun AppUiTheme(content: @Composable () -> Unit) {
    val style by SettingsRepository.uiStyle.collectAsState()
    PlatformTheme {
        // 在设置页切换风格时，当前页面和各个 Tab 的返回栈随内容一起保留。
        val appContent = remember { movableContentOf<@Composable () -> Unit> { it() } }
        CompositionLocalProvider(LocalUiStyle provides style) {
            when (style) {
                UiStyle.MATERIAL3 -> appContent(content)
                UiStyle.MIUIX -> AppMiuixTheme { appContent(content) }
            }
        }
    }
}

@Composable
internal fun AppMiuixTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val selection by SettingsRepository.themeColor.collectAsState()
    val customColor = if (LocalSystemColorActive.current) null else Color(selection.argb)
    val materialColors = MaterialTheme.colorScheme
    val defaultPrimary = materialColors.primary
    val defaultOnPrimary = materialColors.onPrimary
    val colors = remember(dark, customColor, defaultPrimary, defaultOnPrimary) {
        val base = if (dark) darkColorScheme() else lightColorScheme()
        val primary = customColor?.let { readableMiuixAccent(it, base.surface, dark) } ?: defaultPrimary
        val onPrimary = if (customColor == null) defaultOnPrimary
        else if (primary.luminance() >= 0.179f) Color.Black else Color.White
        base.copy(primary = primary, onPrimary = onPrimary)
    }
    MiuixTheme(colors = colors) {
        // miuix 0.9.4 的 colors 重载没有设置默认前景色，卡片外的文字会沿用黑色。
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
}

private fun readableMiuixAccent(color: Color, surface: Color, dark: Boolean): Color {
    // 主色还会用于文字，过亮或过暗的颜色只在当前主题下调整到可读的亮度。
    val surfaceLuminance = surface.luminance()
    fun contrast(candidate: Color): Float {
        val luminance = candidate.luminance()
        return (maxOf(luminance, surfaceLuminance) + 0.05f) / (minOf(luminance, surfaceLuminance) + 0.05f)
    }
    if (contrast(color) >= 4.5f) return color
    val target = if (dark) 1f else 0f
    fun mix(amount: Float) = Color(
        color.red + (target - color.red) * amount,
        color.green + (target - color.green) * amount,
        color.blue + (target - color.blue) * amount,
    )
    var lower = 0f
    var upper = 1f
    repeat(10) {
        val middle = (lower + upper) / 2f
        if (contrast(mix(middle)) >= 4.5f) upper = middle else lower = middle
    }
    return mix(upper)
}

@Composable
fun SharedAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    GeneratedAppTheme(materialThemeSeed(), darkTheme, content)
}

@Composable
internal fun materialThemeSeed(): Color {
    val selection by SettingsRepository.themeColor.collectAsState()
    return remember(selection.hue) {
        with(ColorUtils) { Color(SettingsRepository.DEFAULT_THEME_COLOR.argb.withHue(selection.hue)) }
    }
}

@Composable
fun GeneratedAppTheme(
    seedColor: Color,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = rememberDynamicColorScheme(seedColor = seedColor, isDark = darkTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
