package ink.chyk.pass.features.settings

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.utils.isDebug

@Composable
fun SettingsScreen(
  onBack: () -> Unit,
  onOpenUiStyles: () -> Unit,
  onOpenThemeColors: () -> Unit,
  onOpenWebPage: (String) -> Unit,
) {
  val uiStyle = LocalUiStyle.current
  val redactSensitiveInfo by SettingsRepository.redactSensitiveInfo.collectAsState()
  val printResponseBody by SettingsRepository.printResponseBody.collectAsState()
  var raiseECodeBrightness by remember {
    mutableStateOf(SettingsRepository.raiseECodeBrightness)
  }
  var campusRunningAlwaysDarkState by remember {
    mutableStateOf(SettingsRepository.campusRunningAlwaysDark)
  }

  val state = SettingsUiState(
    uiStyle = uiStyle,
    raiseECodeBrightness = raiseECodeBrightness,
    campusRunningAlwaysDark = campusRunningAlwaysDarkState,
    printResponseBody = printResponseBody,
    redactSensitiveInfo = redactSensitiveInfo,
    showDebugSettings = isDebug,
  )
  val actions = SettingsActions(
    onBack = onBack,
    onOpenUiStyles = onOpenUiStyles,
    onOpenThemeColors = onOpenThemeColors,
    onToggleRaiseECodeBrightness = {
      raiseECodeBrightness = !raiseECodeBrightness
      SettingsRepository.raiseECodeBrightness = raiseECodeBrightness
    },
    onToggleCampusRunningAlwaysDark = {
      campusRunningAlwaysDarkState = !campusRunningAlwaysDarkState
      SettingsRepository.campusRunningAlwaysDark = campusRunningAlwaysDarkState
    },
    onTogglePrintResponseBody = { SettingsRepository.setPrintResponseBody(!printResponseBody) },
    onToggleRedactSensitiveInfo = { SettingsRepository.setRedactSensitiveInfo(!redactSensitiveInfo) },
    platformLinks = platformSettingsLinks(onOpenWebPage),
  )
  val scrollState = rememberScrollState()
  when (uiStyle) {
    UiStyle.MATERIAL3 -> SettingsMaterialContent(state, actions, scrollState)
    UiStyle.MIUIX -> SettingsMiuixContent(state, actions, scrollState)
  }
}

internal data class SettingsUiState(
  val uiStyle: UiStyle,
  val raiseECodeBrightness: Boolean,
  val campusRunningAlwaysDark: Boolean,
  val printResponseBody: Boolean,
  val redactSensitiveInfo: Boolean,
  val showDebugSettings: Boolean,
)

internal data class SettingsActions(
  val onBack: () -> Unit,
  val onOpenUiStyles: () -> Unit,
  val onOpenThemeColors: () -> Unit,
  val onToggleRaiseECodeBrightness: () -> Unit,
  val onToggleCampusRunningAlwaysDark: () -> Unit,
  val onTogglePrintResponseBody: () -> Unit,
  val onToggleRedactSensitiveInfo: () -> Unit,
  val platformLinks: List<SettingsLink>,
)
