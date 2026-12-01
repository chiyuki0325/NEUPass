package ink.chyk.pass.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.materialkolor.rememberDynamicColorScheme
import ink.chyk.pass.PlatformTheme
import ink.chyk.pass.repositories.SettingsRepository
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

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
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val colors = remember(dark, primary, onPrimary) {
        if (dark) darkColorScheme(primary = primary, onPrimary = onPrimary)
        else lightColorScheme(primary = primary, onPrimary = onPrimary)
    }
    MiuixTheme(colors = colors) {
        // miuix 0.9.4 的 colors 重载没有设置默认前景色，卡片外的文字会沿用黑色。
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
}

@Composable
fun SharedAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val seedColor by SettingsRepository.themeSeedColor.collectAsState()
    GeneratedAppTheme(Color(seedColor), darkTheme, content)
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
