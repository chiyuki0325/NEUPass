package ink.chyk.pass.features.settings

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.utils.ColorUtils

@Composable
fun ThemeColorScreen(onBack: () -> Unit) {
  val storedSeedColor by SettingsRepository.themeSeedColor.collectAsState()
  val defaultHsl = remember {
    with(ColorUtils) { SettingsRepository.DEFAULT_THEME_SEED_COLOR.toHSL() }
  }
  val selectedHue = with(ColorUtils) { storedSeedColor.toHSL()[0] }
  val systemDynamicColor by SettingsRepository.useSystemDynamicColor.collectAsState()
  val state = ThemeColorUiState(
    hue = selectedHue,
    hasCustomColor = storedSeedColor != SettingsRepository.DEFAULT_THEME_SEED_COLOR,
    systemDynamicColor = systemDynamicColor,
    dynamicColorAvailable = platformDynamicColorAvailable(),
  )
  val actions = ThemeColorActions(
    onBack = onBack,
    onDynamicColorChanged = SettingsRepository::setUseSystemDynamicColor,
    onHueChanged = { hue ->
      SettingsRepository.setThemeSeedColor(
        Color.hsl(
          hue = hue,
          saturation = defaultHsl[1],
          lightness = defaultHsl[2],
        ).toArgb(),
      )
    },
    onRestoreDefault = { SettingsRepository.setThemeSeedColor(SettingsRepository.DEFAULT_THEME_SEED_COLOR) },
  )
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ThemeColorMaterialContent(state, actions)
    UiStyle.MIUIX -> ThemeColorMiuixContent(state, actions)
  }
}

internal data class ThemeColorUiState(
  val hue: Float,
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
  val onRestoreDefault: () -> Unit,
)
