package ink.chyk.pass.features.settings

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.repositories.ThemeColorSelection
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle

@Composable
fun ThemeColorScreen(onBack: () -> Unit) {
  val style = LocalUiStyle.current
  val selection by SettingsRepository.themeColor.collectAsState()
  val systemDynamicColor by SettingsRepository.useSystemDynamicColor.collectAsState()
  val state = ThemeColorUiState(
    hue = selection.hue,
    color = Color(selection.argb),
    hasCustomColor = selection != SettingsRepository.DEFAULT_THEME_COLOR,
    systemDynamicColor = systemDynamicColor,
    dynamicColorAvailable = platformDynamicColorAvailable(),
  )
  val actions = ThemeColorActions(
    onBack = onBack,
    onDynamicColorChanged = SettingsRepository::setUseSystemDynamicColor,
    onHueChanged = SettingsRepository::setThemeHue,
    onColorChanged = { hue, color -> SettingsRepository.setThemeColor(ThemeColorSelection(hue, color.toArgb())) },
    onRestoreDefault = { SettingsRepository.setThemeColor(SettingsRepository.DEFAULT_THEME_COLOR) },
  )
  when (style) {
    UiStyle.MATERIAL3 -> ThemeColorMaterialContent(state, actions)
    UiStyle.MIUIX -> ThemeColorMiuixContent(state, actions)
  }
}

internal data class ThemeColorUiState(
  val hue: Float,
  val color: Color,
  val hasCustomColor: Boolean,
  val systemDynamicColor: Boolean,
  val dynamicColorAvailable: Boolean?,
) {
  val usesSystemDynamicColor get() = dynamicColorAvailable == true && systemDynamicColor
  val canRestoreDefault get() = !usesSystemDynamicColor && hasCustomColor
  val description get() = if (usesSystemDynamicColor) {
    MR.strings.disable_system_dynamic_color_hint
  } else {
    MR.strings.custom_theme_color_description
  }
}

internal data class ThemeColorActions(
  val onBack: () -> Unit,
  val onDynamicColorChanged: (Boolean) -> Unit,
  val onHueChanged: (Float) -> Unit,
  val onColorChanged: (Float, Color) -> Unit,
  val onRestoreDefault: () -> Unit,
)
