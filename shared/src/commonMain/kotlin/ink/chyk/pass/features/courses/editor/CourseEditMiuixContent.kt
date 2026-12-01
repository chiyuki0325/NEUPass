package ink.chyk.pass.features.courses.editor

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.features.courses.CourseActionButton
import ink.chyk.pass.models.Campus
import ink.chyk.pass.models.CourseGenre
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.RangeSlider
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
internal fun CourseEditMiuixContent(
  state: CourseEditUiState,
  actions: CourseEditActions,
  scrollState: ScrollState,
) {
  Scaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      MiuixPageTopBar(
        title = stringResource(state.title),
        onBack = actions.onBack,
        actions = {
          // 状态只占标题栏右侧，显示前后标题仍按同样的可用宽度测量。
          val visibility = if (state.valueChanged) Modifier else Modifier.alpha(0f).clearAndSetSemantics {}
          Text(
            text = stringResource(MR.strings.course_unsaved),
            modifier = visibility,
            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.68f),
            style = MiuixTheme.textStyles.footnote1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
      )
    },
  ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        Modifier.widthIn(max = 672.dp).fillMaxWidth().verticalScroll(scrollState)
          .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CourseEditBasicInfo(state, actions)
        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(12.dp)) {
          WeekSelector(state.weeks, actions.onToggleWeek)
          Spacer(Modifier.height(4.dp))
          WeekDeltaSelector(state.weekDayDelta, actions.onDayChange)
        }
        CourseEditSectionPicker(state, actions.onSectionRangeChange)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (state.hasExistingCourse) {
            CourseActionButton(
              stringResource(MR.strings.delete),
              actions.onShowDeleteDialog,
              Modifier.weight(1f),
              enabled = !state.saving,
            )
          }
          TextButton(
            text = stringResource(MR.strings.save),
            onClick = actions.onSave,
            modifier = Modifier.weight(1f),
            enabled = state.canSave && !state.saving,
            colors = ButtonDefaults.textButtonColorsPrimary(
              disabledColor = MiuixTheme.colorScheme.surfaceContainerHigh,
              disabledTextColor = MiuixTheme.colorScheme.onSurfaceContainerHigh,
            ),
          )
        }
      }
    }
  }
}

private val courseEditRowPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)

@Composable
private fun CourseEditSectionPicker(
  state: CourseEditUiState,
  onChange: (ClosedFloatingPointRange<Float>) -> Unit,
) {
  val colors = MiuixTheme.colorScheme
  val timeStyle = MiuixTheme.textStyles.footnote1
  val sliderHeight = SliderDefaults.MinHeight
  val startLabel = stringResource(MR.strings.course_start)
  val endLabel = stringResource(MR.strings.course_end)
  Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(12.dp)) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      // 时间和标签用同一套 UI 字体排版，避免独立数字字体的基线差。
      Text(
        text = "$startLabel ${state.startTime ?: "--:--"}",
        modifier = Modifier.alignByBaseline(),
        style = timeStyle,
        color = colors.onSurfaceVariantSummary,
        maxLines = 1,
      )
      Text(
        text = "${state.endTime ?: "--:--"} $endLabel",
        modifier = Modifier.alignByBaseline(),
        style = timeStyle,
        color = colors.onSurfaceVariantSummary,
        maxLines = 1,
      )
    }
    Spacer(Modifier.height(4.dp))
    RangeSlider(
      value = (state.start - 1).toFloat()..state.end.toFloat(),
      onValueChange = onChange,
      modifier = Modifier.fillMaxWidth(),
      valueRange = 0f..12f,
      steps = 11,
      height = sliderHeight,
      colors = SliderDefaults.sliderColors(
        keyPointColor = colors.onSurface.copy(alpha = 0.22f),
        keyPointForegroundColor = colors.onPrimary.copy(alpha = 0.42f),
      ),
      showKeyPoints = true,
    )
    Spacer(Modifier.height(4.dp))
    // 节次数字标的是两个边界之间的区间，需扣掉滑块两端各半个滑轨高度。
    SectionLabels(state.start, state.end, Modifier.padding(horizontal = sliderHeight / 2))
  }
}

@Composable
private fun CourseEditBasicInfo(state: CourseEditUiState, actions: CourseEditActions) {
  val campuses = listOf(Campus.NANHU, Campus.HUNNAN, null)
  Card(Modifier.fillMaxWidth()) {
    CourseEditField(
      state.name, actions.onNameChange, stringResource(MR.strings.course_name),
      MR.images.ic_fluent_book_information_24_regular,
      singleLine = false,
    )
    WindowDropdownPreference(
      title = stringResource(MR.strings.course_icon),
      items = CourseGenre.entries.map { it.displayName },
      selectedIndex = state.genre.ordinal,
      startAction = { CourseEditRowIcon(state.genre.iconResource) },
      insideMargin = courseEditRowPadding,
      onSelectedIndexChange = { actions.onGenreChange(CourseGenre.entries[it]) },
    )
    CourseEditField(
      state.location, actions.onRoomChange, stringResource(MR.strings.course_location),
      MR.images.ic_fluent_location_24_regular,
    )
    CourseEditField(
      state.teacher, actions.onTeacherChange, stringResource(MR.strings.course_teacher),
      MR.images.ic_fluent_person_note_24_regular,
    )
    CourseEditField(
      state.credit, actions.onCreditChange, stringResource(MR.strings.course_credit),
      MR.images.ic_fluent_ribbon_star_24_regular,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
    WindowDropdownPreference(
      title = stringResource(MR.strings.campus),
      items = listOf(Campus.NANHU.campusName, Campus.HUNNAN.campusName, stringResource(MR.strings.unknown)),
      selectedIndex = campuses.indexOf(state.campus).takeIf { it >= 0 } ?: campuses.lastIndex,
      startAction = { CourseEditRowIcon(MR.images.ic_fluent_building_home_24_regular) },
      insideMargin = courseEditRowPadding,
      onSelectedIndexChange = { actions.onCampusChange(campuses[it]) },
    )
  }
}

@Composable
private fun CourseEditRowIcon(icon: ImageResource) {
  Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
}

@Composable
private fun CourseEditField(
  value: String,
  onChange: (String) -> Unit,
  label: String,
  icon: ImageResource,
  singleLine: Boolean = true,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
  val colors = MiuixTheme.colorScheme
  val focusManager = LocalFocusManager.current
  val interactionSource = remember { MutableInteractionSource() }
  val focused by interactionSource.collectIsFocusedAsState()
  BasicTextField(
    value = value,
    onValueChange = onChange,
    modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }
      .onPreviewKeyEvent {
        if (it.key != Key.Tab) return@onPreviewKeyEvent false
        if (it.type == KeyEventType.KeyDown) {
          focusManager.moveFocus(if (it.isShiftPressed) FocusDirection.Previous else FocusDirection.Next)
        }
        true
      },
    textStyle = MiuixTheme.textStyles.main.copy(color = colors.onSurface),
    cursorBrush = SolidColor(colors.primary),
    interactionSource = interactionSource,
    keyboardOptions = keyboardOptions,
    singleLine = singleLine,
  ) { input ->
    // 输入项和下拉项用同一个 miuix 行布局，图标与文字共用列线。
    BasicComponent(
      modifier = if (focused) Modifier.background(colors.primary.copy(alpha = 0.08f)) else Modifier,
      startAction = { CourseEditRowIcon(icon) },
      insideMargin = courseEditRowPadding,
    ) {
      // 标签单独占一行，多行课程名切换焦点时不会被浮动标签裁掉。
      Text(
        label,
        modifier = Modifier.clearAndSetSemantics {},
        style = MiuixTheme.textStyles.footnote2,
        color = if (focused) colors.primary else colors.onSurface.copy(alpha = 0.68f),
      )
      Spacer(Modifier.height(2.dp))
      input()
    }
  }
}

@Composable
internal fun DeleteCourseMiuixContent(onDismiss: () -> Unit, onDelete: () -> Unit) {
  WindowDialog(
    show = true,
    title = stringResource(MR.strings.delete_course),
    summary = stringResource(MR.strings.delete_course_confirm),
    onDismissRequest = onDismiss,
  ) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      CourseActionButton(stringResource(MR.strings.cancel), onDismiss, Modifier.weight(1f))
      TextButton(
        text = stringResource(MR.strings.delete),
        onClick = onDelete,
        modifier = Modifier.weight(1f),
        colors = ButtonDefaults.textButtonColors(
          color = MiuixTheme.colorScheme.errorContainer,
          textColor = MiuixTheme.colorScheme.onErrorContainer,
        ),
      )
    }
  }
}
