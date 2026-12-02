package ink.chyk.pass.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.rememberDynamicColorScheme
import ink.chyk.pass.repositories.SettingsRepository

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val useSystemDynamicColor by SettingsRepository.useSystemDynamicColor.collectAsState()
    val systemColorActive = useSystemDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = if (systemColorActive) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        rememberDynamicColorScheme(seedColor = materialThemeSeed(), isDark = darkTheme)
    }
    CompositionLocalProvider(LocalSystemColorActive provides systemColorActive) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
    }
}
