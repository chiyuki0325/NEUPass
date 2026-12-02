package ink.chyk.pass.features.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.utils.ColorUtils
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ThemeColorMiuixContent(state: ThemeColorUiState, actions: ThemeColorActions) {
  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      MiuixPageTopBar(
        title = stringResource(MR.strings.theme_colors),
        onBack = actions.onBack,
      )
    },
  ) { padding ->
    val colors = MiuixTheme.colorScheme
    val systemColor = state.usesSystemDynamicColor
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState())
          .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        state.dynamicColorAvailable?.let { available ->
          Card(Modifier.fillMaxWidth()) {
            SwitchPreference(
              title = stringResource(MR.strings.system_dynamic_color),
              summary = stringResource(
                if (available) MR.strings.system_dynamic_color_description else MR.strings.system_dynamic_color_unavailable,
              ),
              checked = state.systemDynamicColor,
              enabled = available,
              onCheckedChange = actions.onDynamicColorChanged,
              startAction = {
                Icon(
                  painterResource(MR.images.ic_fluent_weather_sunny_low_24_regular),
                  contentDescription = null,
                  modifier = Modifier.size(24.dp),
                )
              },
            )
          }
        }
        if (systemColor) {
          Text(
            text = stringResource(MR.strings.disable_system_dynamic_color_hint),
            style = MiuixTheme.textStyles.body2,
            color = colors.onSurfaceVariantSummary,
          )
        }
        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
          MiuixColorPalette(
            color = if (systemColor) colors.primary else state.color,
            hue = if (systemColor) with(ColorUtils) { colors.primary.toArgb().toHSL()[0] } else state.hue,
            enabled = !systemColor,
            onColorChanged = actions.onColorChanged,
          )
        }
        TextButton(
          text = stringResource(MR.strings.restore_default_theme_color),
          onClick = actions.onRestoreDefault,
          enabled = state.canRestoreDefault,
          modifier = Modifier.align(Alignment.End),
        )
      }
    }
  }
}
