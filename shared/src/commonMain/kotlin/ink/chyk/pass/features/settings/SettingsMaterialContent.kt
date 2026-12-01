package ink.chyk.pass.features.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets

@Composable
internal fun SettingsMaterialContent(
  state: SettingsUiState,
  actions: SettingsActions,
  scrollState: ScrollState,
) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(scrollState).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Spacer(modifier = Modifier.height(32.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.absoluteOffset(x = (-8).dp)
      ) {
        IconButton(onClick = actions.onBack, modifier = Modifier.size(48.dp)) {
          Icon(painterResource(MR.images.ic_fluent_chevron_left_20_filled), "Back")
        }
        Text(stringResource(MR.strings.settings), style = MaterialTheme.typography.headlineLarge)
      }
      Card(Modifier.fillMaxWidth().padding(8.dp)) {
        AppearanceSettingsRow(
          name = stringResource(MR.strings.ui_style),
          description = stringResource(MR.strings.ui_style_description),
          icon = MR.images.ic_fluent_apps_24_filled,
          value = state.uiStyle.label,
          onClick = actions.onOpenUiStyles,
        )
        AppearanceSettingsRow(
          name = stringResource(MR.strings.theme_colors),
          description = stringResource(MR.strings.theme_colors_description),
          icon = MR.images.ic_fluent_calligraphy_pen_24_regular,
          onClick = actions.onOpenThemeColors,
        )
      }
      SettingsCard(
        stringResource(MR.strings.raise_passcode_brightness),
        stringResource(MR.strings.raise_passcode_brightness_description),
        MR.images.ic_fluent_weather_sunny_24_regular,
        state = state.raiseECodeBrightness,
        onClick = actions.onToggleRaiseECodeBrightness,
      )
      SettingsCard(
        stringResource(MR.strings.campus_running_always_dark),
        stringResource(MR.strings.campus_running_always_dark_description),
        MR.images.ic_fluent_weather_moon_24_regular,
        state = state.campusRunningAlwaysDark,
        onClick = actions.onToggleCampusRunningAlwaysDark,
      )

      if (state.showDebugSettings) {
        SettingsCard(
          stringResource(MR.strings.print_response_body),
          stringResource(MR.strings.print_response_body_description),
          MR.images.ic_fluent_code_circle_24_regular,
          state = state.printResponseBody,
          onClick = actions.onTogglePrintResponseBody,
        )
        SettingsCard(
          stringResource(MR.strings.redact_sensitive_info),
          stringResource(MR.strings.redact_sensitive_info_description),
          MR.images.ic_fluent_eye_off_24_regular,
          state = state.redactSensitiveInfo,
          onClick = actions.onToggleRedactSensitiveInfo,
        )
      }

      actions.platformLinks.forEach { link ->
        SettingsCard(link.title, link.description, link.icon, onClick = link.onClick)
      }
    }
  }
}

@Composable
private fun AppearanceSettingsRow(
  name: String,
  description: String,
  icon: ImageResource,
  value: String? = null,
  onClick: () -> Unit,
) {
  MaterialSettingsRow(
    name = name,
    description = description,
    icon = icon,
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    trailingContent = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (value != null) {
          Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(painterResource(MR.images.ic_fluent_chevron_right_20_filled), null, Modifier.size(20.dp))
      }
    },
  )
}

@Composable
fun SettingsCard(
  name: String,
  description: String,
  icon: ImageResource,
  state: Boolean? = null,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
  trailingContent: (@Composable () -> Unit)? = null,
  onClick: () -> Unit,
) {
  Card(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().padding(8.dp)) {
    MaterialSettingsRow(
      name,
      description,
      icon,
      trailingContent = if (state == null) trailingContent else {
        { Switch(checked = state, enabled = enabled, onCheckedChange = { onClick() }) }
      },
    )
  }
}

@Composable
private fun MaterialSettingsRow(
  name: String,
  description: String,
  icon: ImageResource,
  modifier: Modifier = Modifier,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier.fillMaxWidth().padding(16.dp).defaultMinSize(minHeight = 48.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Icon(painterResource(icon), name, modifier = Modifier.size(32.dp))
      Spacer(modifier = Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(name, fontWeight = FontWeight.Bold)
        Text(description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth(), softWrap = true)
      }
    }
    if (trailingContent != null) {
      Spacer(modifier = Modifier.width(16.dp))
      trailingContent()
    }
  }
}
