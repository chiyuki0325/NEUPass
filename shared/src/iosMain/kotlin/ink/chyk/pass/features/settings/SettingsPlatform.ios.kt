package ink.chyk.pass.features.settings

import androidx.compose.runtime.Composable

@Composable
internal actual fun platformSettingsLinks(onOpenWebPage: (String) -> Unit): List<SettingsLink> = emptyList()

@Composable
actual fun PlatformDynamicColorSetting(): Boolean = false
