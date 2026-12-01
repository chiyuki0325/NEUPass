package ink.chyk.pass.features.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
internal fun SettingsMiuixContent(
  state: SettingsUiState,
  actions: SettingsActions,
  scrollState: ScrollState,
) {
  Scaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      SmallTopAppBar(
        title = stringResource(MR.strings.settings),
        navigationIcon = {
          IconButton(onClick = actions.onBack, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(MR.images.ic_fluent_chevron_left_20_filled), "Back")
          }
        },
      )
    },
  ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()
          .verticalScroll(scrollState).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Card(Modifier.fillMaxWidth()) {
          OverlayDropdownPreference(
            title = stringResource(MR.strings.ui_style),
            summary = stringResource(MR.strings.ui_style_description),
            items = UiStyle.entries.map { it.label },
            selectedIndex = state.uiStyle.ordinal,
            startAction = { SettingIcon(MR.images.ic_fluent_apps_24_filled) },
            onSelectedIndexChange = { actions.onSelectUiStyle(UiStyle.entries[it]) },
          )
        }

        Card(Modifier.fillMaxWidth()) {
          ArrowPreference(
            title = stringResource(MR.strings.theme_colors),
            summary = stringResource(MR.strings.theme_colors_description),
            startAction = { SettingIcon(MR.images.ic_fluent_calligraphy_pen_24_regular) },
            onClick = actions.onOpenThemeColors,
          )
          MiuixSettingSwitch(
            stringResource(MR.strings.raise_passcode_brightness),
            stringResource(MR.strings.raise_passcode_brightness_description),
            MR.images.ic_fluent_weather_sunny_24_regular,
            state.raiseECodeBrightness,
            actions.onToggleRaiseECodeBrightness,
          )
          MiuixSettingSwitch(
            stringResource(MR.strings.campus_running_always_dark),
            stringResource(MR.strings.campus_running_always_dark_description),
            MR.images.ic_fluent_weather_moon_24_regular,
            state.campusRunningAlwaysDark,
            actions.onToggleCampusRunningAlwaysDark,
          )
          actions.platformLinks.forEach { link ->
            ArrowPreference(
              title = link.title,
              summary = link.description,
              startAction = { SettingIcon(link.icon) },
              onClick = link.onClick,
            )
          }
        }

        if (state.showDebugSettings) {
          Card(Modifier.fillMaxWidth()) {
            MiuixSettingSwitch(
              stringResource(MR.strings.print_response_body),
              stringResource(MR.strings.print_response_body_description),
              MR.images.ic_fluent_code_circle_24_regular,
              state.printResponseBody,
              actions.onTogglePrintResponseBody,
            )
            MiuixSettingSwitch(
              stringResource(MR.strings.redact_sensitive_info),
              stringResource(MR.strings.redact_sensitive_info_description),
              MR.images.ic_fluent_eye_off_24_regular,
              state.redactSensitiveInfo,
              actions.onToggleRedactSensitiveInfo,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MiuixSettingSwitch(
  title: String,
  summary: String,
  icon: ImageResource,
  checked: Boolean,
  onToggle: () -> Unit,
) {
  SwitchPreference(
    title = title,
    summary = summary,
    checked = checked,
    onCheckedChange = { onToggle() },
    startAction = { SettingIcon(icon) },
  )
}

@Composable
private fun SettingIcon(icon: ImageResource) {
  Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
}
