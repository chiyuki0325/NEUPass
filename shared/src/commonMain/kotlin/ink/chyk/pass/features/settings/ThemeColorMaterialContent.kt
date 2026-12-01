package ink.chyk.pass.features.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.BackNavigationBar
import ink.chyk.pass.resources.MR

@Composable
internal fun ThemeColorMaterialContent(state: ThemeColorUiState, actions: ThemeColorActions) {
  Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Spacer(Modifier.height(32.dp))
      BackNavigationBar(
        onBack = actions.onBack,
        title = stringResource(MR.strings.theme_colors),
        modifier = Modifier.absoluteOffset(x = (-8).dp),
      )

      state.dynamicColorAvailable?.let { available ->
        SettingsCard(
          name = stringResource(MR.strings.system_dynamic_color),
          description = stringResource(
            if (available) MR.strings.system_dynamic_color_description else MR.strings.system_dynamic_color_unavailable,
          ),
          icon = MR.images.ic_fluent_weather_sunny_low_24_regular,
          state = state.systemDynamicColor,
          enabled = available,
          onClick = { actions.onDynamicColorChanged(!state.systemDynamicColor) },
        )
      }
      Text(
        text = stringResource(state.description),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      ThemeColorPicker(state, actions, Modifier.fillMaxWidth().weight(1f))
      TextButton(
        onClick = actions.onRestoreDefault,
        enabled = state.canRestoreDefault,
        modifier = Modifier.align(Alignment.End),
      ) {
        Text(stringResource(MR.strings.restore_default_theme_color))
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
