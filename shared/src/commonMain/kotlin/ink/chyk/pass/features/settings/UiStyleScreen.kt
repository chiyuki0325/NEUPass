package ink.chyk.pass.features.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.StringResource
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle

private val defaultDemo = UiStyleDemoState(
  preset = UiStyleDemoPreset.READING.ordinal,
  minutes = UiStyleDemoPreset.READING.minutes,
  reminder = true,
)

@Composable
internal fun UiStyleScreen(onBack: () -> Unit) {
  var materialPreset by rememberSaveable { mutableIntStateOf(defaultDemo.preset) }
  var materialMinutes by rememberSaveable { mutableFloatStateOf(defaultDemo.minutes) }
  var materialReminder by rememberSaveable { mutableStateOf(defaultDemo.reminder) }
  var miuixPreset by rememberSaveable { mutableIntStateOf(defaultDemo.preset) }
  var miuixMinutes by rememberSaveable { mutableFloatStateOf(defaultDemo.minutes) }
  var miuixReminder by rememberSaveable { mutableStateOf(defaultDemo.reminder) }
  val selected = LocalUiStyle.current
  val state = UiStylePageState(
    selected,
    materialDemo = UiStyleDemoState(materialPreset, materialMinutes, materialReminder),
    miuixDemo = UiStyleDemoState(miuixPreset, miuixMinutes, miuixReminder),
  )
  val actions = UiStylePageActions(
    onBack = onBack,
    onSelect = SettingsRepository::setUiStyle,
    onDemoChange = { style, demo ->
      when (style) {
        UiStyle.MATERIAL3 -> {
          materialPreset = demo.preset
          materialMinutes = demo.minutes
          materialReminder = demo.reminder
        }
        UiStyle.MIUIX -> {
          miuixPreset = demo.preset
          miuixMinutes = demo.minutes
          miuixReminder = demo.reminder
        }
      }
    },
  )
  val scrollState = rememberScrollState()
  when (selected) {
    UiStyle.MATERIAL3 -> UiStyleMaterialContent(state, actions, scrollState)
    UiStyle.MIUIX -> UiStyleMiuixContent(state, actions, scrollState)
  }
}

internal data class UiStylePageState(
  val selected: UiStyle,
  val materialDemo: UiStyleDemoState,
  val miuixDemo: UiStyleDemoState,
)

internal data class UiStyleDemoState(val preset: Int, val minutes: Float, val reminder: Boolean)

internal enum class UiStyleDemoPreset(val title: StringResource, val minutes: Float) {
  READING(MR.strings.ui_style_demo_reading, 25f),
  STUDY(MR.strings.ui_style_demo_study, 45f),
  BREAK(MR.strings.ui_style_demo_break, 10f),
}

internal data class UiStylePageActions(
  val onBack: () -> Unit,
  val onSelect: (UiStyle) -> Unit,
  val onDemoChange: (UiStyle, UiStyleDemoState) -> Unit,
)

@Composable
internal fun UiStyleChoices(
  state: UiStylePageState,
  actions: UiStylePageActions,
  scrollState: ScrollState,
  modifier: Modifier,
  choice: @Composable (String, String, Boolean, () -> Unit) -> Unit,
) {
  BoxWithConstraints(modifier.fillMaxSize()) {
    val demoHeight = maxHeight / 3
    Column(
      modifier = Modifier.fillMaxWidth().verticalScroll(scrollState).selectableGroup().padding(bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      UiStyle.entries.forEach { style ->
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          val (description, demo) = when (style) {
            UiStyle.MATERIAL3 -> MR.strings.ui_style_material_description to state.materialDemo
            UiStyle.MIUIX -> MR.strings.ui_style_miuix_description to state.miuixDemo
          }
          Box(Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            choice(style.label, stringResource(description), style == state.selected) { actions.onSelect(style) }
          }
          val onChange: (UiStyleDemoState) -> Unit = { actions.onDemoChange(style, it) }
          val onPresetChange: (Int) -> Unit = { index ->
            onChange(demo.copy(preset = index, minutes = UiStyleDemoPreset.entries[index].minutes))
          }
          val onReset = { onChange(defaultDemo) }
          when (style) {
            UiStyle.MATERIAL3 -> MaterialStyleDemo(demo, demoHeight, onPresetChange, onChange, onReset)
            UiStyle.MIUIX -> MiuixStyleDemo(demo, demoHeight, onPresetChange, onChange, onReset)
          }
        }
      }
    }
  }
}

@Composable
internal fun UiStyleDemoPanel(
  minHeight: Dp,
  color: Color,
  content: @Composable ColumnScope.() -> Unit,
) {
  val density = LocalDensity.current
  // 像在更小的显示密度下展示页面：文字、间距和控件一起缩放，页面外壳不受影响。
  val demoDensity = remember(density) { Density(density.density * 0.85f, density.fontScale) }
  Box(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    Box(Modifier.widthIn(max = 520.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(color)) {
      CompositionLocalProvider(LocalDensity provides demoDensity) {
        Column(
          modifier = Modifier.fillMaxWidth().heightIn(min = minHeight).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
          content = content,
        )
      }
    }
  }
}

@Composable
internal fun UiStyleOptionRow(
  selected: Boolean,
  onSelect: () -> Unit,
  radio: @Composable () -> Unit,
  labels: @Composable () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
      .selectable(selected, role = Role.RadioButton, onClick = onSelect)
      .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      labels()
    }
    Box(Modifier.size(24.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
      radio()
    }
  }
}
