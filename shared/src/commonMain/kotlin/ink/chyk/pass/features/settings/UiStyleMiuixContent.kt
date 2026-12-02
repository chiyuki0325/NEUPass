package ink.chyk.pass.features.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.AppMiuixTheme
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

@Composable
internal fun UiStyleMiuixContent(
  state: UiStylePageState,
  actions: UiStylePageActions,
  scrollState: ScrollState,
) {
  Scaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = { MiuixPageTopBar(stringResource(MR.strings.ui_style), onBack = actions.onBack) },
  ) { padding ->
    UiStyleChoices(state, actions, scrollState, Modifier.padding(padding)) { title, description, selected, onSelect ->
      UiStyleOptionRow(selected, onSelect, radio = { MiuixStyleRadioIndicator(selected) }) {
        Text(title, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.SemiBold)
        Text(description, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
      }
    }
  }
}

@Composable
private fun MiuixStyleRadioIndicator(selected: Boolean) {
  val colors = MiuixTheme.colorScheme
  val tint = if (selected) colors.primary else colors.onSurfaceVariantSummary
  // miuix 的单选控件未选中时不画图标；这里需要两项都明确可选。
  Box(Modifier.size(22.dp).border(2.dp, tint, CircleShape), contentAlignment = Alignment.Center) {
    if (selected) Box(Modifier.size(10.dp).background(tint, CircleShape))
  }
}

@Composable
internal fun MiuixStyleDemo(
  demo: UiStyleDemoState,
  minHeight: Dp,
  onPresetChange: (Int) -> Unit,
  onChange: (UiStyleDemoState) -> Unit,
  onReset: () -> Unit,
) {
  AppMiuixTheme {
    val colors = MiuixTheme.colorScheme
    UiStyleDemoPanel(minHeight, colors.surfaceContainer) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(stringResource(MR.strings.ui_style_demo_focus), style = MiuixTheme.textStyles.title2)
        TextButton(
          text = stringResource(MR.strings.ui_style_demo_reset),
          onClick = onReset,
          insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        )
      }
      val rowMargin = PaddingValues(vertical = 12.dp)
      val duration = stringResource(MR.strings.ui_style_demo_duration)
      Column {
        // 窗口下拉不依赖 miuix Scaffold，Material 3 页面中的预览也能弹出菜单。
        WindowDropdownPreference(
          title = stringResource(MR.strings.ui_style_demo_preset),
          items = UiStyleDemoPreset.entries.map { stringResource(it.title) },
          selectedIndex = demo.preset,
          insideMargin = rowMargin,
          onSelectedIndexChange = onPresetChange,
        )
        SwitchPreference(
          title = stringResource(MR.strings.ui_style_demo_reminder),
          checked = demo.reminder,
          onCheckedChange = { onChange(demo.copy(reminder = it)) },
          insideMargin = rowMargin,
        )
        BasicComponent(
          title = duration,
          insideMargin = rowMargin,
          endActions = {
            Text(
              stringResource(MR.strings.ui_style_demo_minutes, demo.minutes.roundToInt()),
              style = MiuixTheme.textStyles.body2,
              color = colors.onSurfaceVariantSummary,
            )
          },
          bottomAction = {
            Slider(
              value = demo.minutes,
              onValueChange = { onChange(demo.copy(minutes = it)) },
              valueRange = 5f..60f,
              steps = 10,
              modifier = Modifier.fillMaxWidth().padding(top = 6.dp).semantics { contentDescription = duration },
            )
          },
        )
      }
    }
  }
}
