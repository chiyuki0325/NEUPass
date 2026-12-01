package ink.chyk.pass.features.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.BackNavigationBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import kotlin.math.roundToInt

@Composable
internal fun UiStyleMaterialContent(
  state: UiStylePageState,
  actions: UiStylePageActions,
  scrollState: ScrollState,
) {
  Scaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      BackNavigationBar(
        title = stringResource(MR.strings.ui_style),
        onBack = actions.onBack,
        modifier = Modifier.padding(start = 8.dp, top = 56.dp, end = 16.dp, bottom = 8.dp),
      )
    },
  ) { padding ->
    UiStyleChoices(state, actions, scrollState, Modifier.padding(padding)) { title, description, selected, onSelect ->
      UiStyleOptionRow(selected, onSelect, radio = { RadioButton(selected = selected, onClick = null) }) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
internal fun MaterialStyleDemo(
  demo: UiStyleDemoState,
  minHeight: Dp,
  onPresetChange: (Int) -> Unit,
  onChange: (UiStyleDemoState) -> Unit,
  onReset: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  UiStyleDemoPanel(minHeight, colors.surfaceContainer) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(stringResource(MR.strings.ui_style_demo_focus), style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
      TextButton(onClick = onReset) {
        Text(stringResource(MR.strings.ui_style_demo_reset))
      }
    }
    MaterialPresetDropdown(demo.preset, onPresetChange)
    Row(
      modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        .toggleable(demo.reminder, role = Role.Switch, onValueChange = { onChange(demo.copy(reminder = it)) })
        .padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        stringResource(MR.strings.ui_style_demo_reminder),
        Modifier.weight(1f),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurface,
      )
      Switch(checked = demo.reminder, onCheckedChange = null)
    }
    val duration = stringResource(MR.strings.ui_style_demo_duration)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(duration, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
      Text(
        stringResource(MR.strings.ui_style_demo_minutes, demo.minutes.roundToInt()),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
      )
    }
    Slider(
      value = demo.minutes,
      onValueChange = { onChange(demo.copy(minutes = it)) },
      valueRange = 5f..60f,
      steps = 10,
      modifier = Modifier.fillMaxWidth().semantics { contentDescription = duration },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialPresetDropdown(preset: Int, onPresetChange: (Int) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  val presets = UiStyleDemoPreset.entries
  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = it },
    modifier = Modifier.fillMaxWidth(),
  ) {
    OutlinedTextField(
      value = stringResource(presets[preset].title),
      onValueChange = {},
      readOnly = true,
      label = { Text(stringResource(MR.strings.ui_style_demo_preset)) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
      singleLine = true,
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      presets.forEachIndexed { index, option ->
        DropdownMenuItem(
          text = { Text(stringResource(option.title)) },
          onClick = {
            expanded = false
            onPresetChange(index)
          },
        )
      }
    }
  }
}
