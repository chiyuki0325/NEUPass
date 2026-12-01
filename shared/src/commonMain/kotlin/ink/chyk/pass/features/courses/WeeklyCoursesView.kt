package ink.chyk.pass.features.courses

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.ctrip.flight.mmkv.*
import com.tencent.tmm.kmmresource.compose.*
import ink.chyk.pass.components.*
import ink.chyk.pass.models.*
import ink.chyk.pass.resources.*
import ink.chyk.pass.utils.*
import kotlinx.coroutines.flow.*
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import kotlinx.datetime.*
import kotlin.math.*

private const val DEFAULT_GRID_HEIGHT_PERCENT = 8
private const val MIN_GRID_HEIGHT_PERCENT = 4
private const val MAX_GRID_HEIGHT_PERCENT = 20

@Composable
fun WeeklyCoursesView(
  viewModel: CoursesViewModel,
  dateState: StateFlow<LocalDate>,
  switchView: (CurrentCourseView) -> Unit,
  isActive: Boolean,
  onEditCourse: (String) -> Unit,
  onImportCourses: () -> Unit,
  onCreateCourse: (dayIndex: Int, week: Int) -> Unit,
) {
  val gridHeightPercent = rememberGridHeightPercent()
  var showGridHeightDialog by remember { mutableStateOf(false) }
  val selectedCourse by viewModel.selectedCourse.collectAsState()
  val date by dateState.collectAsState()
  val today by viewModel.today.collectAsState()
  val termStart = viewModel.termStartDate.collectAsState().value
  val termEnd = viewModel.termEndDate.collectAsState().value
  val coursesByDate by viewModel.coursesByDate.collectAsState()
  val navigation by viewModel.pagerNavigation.collectAsState()
  val dateInTerm = termStart != null && termEnd != null && date in termStart..termEnd
  val pagerState = if (dateInTerm) {
    rememberCoursesPagerState(viewModel, checkNotNull(termStart), daysPerPage = 7, isActive = isActive)
  } else {
    null
  }

  val state = WeeklyCoursesUiState(
    date = date,
    today = today,
    termStart = termStart,
    coursesByDate = coursesByDate,
    weekNumber = if (termStart != null) viewModel.thisWeek(date) else 1,
    gridHeightPercent = gridHeightPercent.value,
    pagerState = pagerState,
    userScrollEnabled = isActive && navigation.userScrollEnabled,
  )
  val actions = WeeklyCoursesActions(
    onSwitchView = switchView,
    onEditGridHeight = { showGridHeightDialog = true },
    onImportCourses = onImportCourses,
    onCreateCourse = onCreateCourse,
    onCourseClick = viewModel::showCourseDetailDialog,
  )
  val scrollState = rememberScrollState()

  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> WeeklyCoursesMaterialContent(state, actions, scrollState)
    UiStyle.MIUIX -> WeeklyCoursesMiuixContent(state, actions, scrollState)
  }

  // 编辑行高对话框
  if (showGridHeightDialog) {
    EditGridHeightDialog(
      onDismissRequest = { showGridHeightDialog = false },
      gridHeightPercent = gridHeightPercent.value,
      onGridHeightChange = { gridHeightPercent.value = it },
    )
  }

  // 课程详情对话框
  selectedCourse?.let { course ->
    CourseDetailDialog(
      course,
      onDismissRequest = viewModel::hideCourseDetailDialog,
      onEdit = onEditCourse,
    )
  }
}

private data class WeeklyCoursesUiState(
  val date: LocalDate,
  val today: LocalDate,
  val termStart: LocalDate?,
  val coursesByDate: Map<LocalDate, List<RenderedCourse>>,
  val weekNumber: Int,
  val gridHeightPercent: Int,
  val pagerState: PagerState?,
  val userScrollEnabled: Boolean,
)

private data class WeeklyCoursesActions(
  val onSwitchView: (CurrentCourseView) -> Unit,
  val onEditGridHeight: () -> Unit,
  val onImportCourses: () -> Unit,
  val onCreateCourse: (Int, Int) -> Unit,
  val onCourseClick: (String) -> Unit,
)

@Composable
private fun WeeklyCoursesMaterialContent(
  state: WeeklyCoursesUiState,
  actions: WeeklyCoursesActions,
  scrollState: ScrollState,
) {
  WeeklyCoursesContent(state, actions, scrollState) { modifier ->
    val style = MaterialTheme.typography.headlineMedium
    Text(
      stringResource(MR.strings.current_week_overview, state.weekNumber),
      style = style,
      modifier = modifier,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = style.fontSize),
    )
  }
}

@Composable
private fun WeeklyCoursesMiuixContent(
  state: WeeklyCoursesUiState,
  actions: WeeklyCoursesActions,
  scrollState: ScrollState,
) {
  WeeklyCoursesContent(state, actions, scrollState) { modifier ->
    val style = MiuixTheme.textStyles.title2
    MiuixText(
      stringResource(MR.strings.current_week_overview, state.weekNumber),
      style = style,
      modifier = modifier,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = style.fontSize),
    )
  }
}

@Composable
private fun WeeklyCoursesContent(
  state: WeeklyCoursesUiState,
  actions: WeeklyCoursesActions,
  scrollState: ScrollState,
  title: @Composable (Modifier) -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val gridHeight = maxHeight * (state.gridHeightPercent / 100f)
    val pageWidth = maxWidth

    Column(Modifier.fillMaxSize()) {
      WeekTitle(actions, title)
      Spacer(Modifier.height(8.dp))
      WeekCoursesGridOuter(state, actions, scrollState, pageWidth, gridHeight)
    }
  }
}

@Composable
private fun EditGridHeightDialog(
  onDismissRequest: () -> Unit,
  gridHeightPercent: Int,
  onGridHeightChange: (Int) -> Unit,
) {
  var inputValue by remember { mutableStateOf(gridHeightPercent.toString()) }
  val newValue = inputValue.toIntOrNull()?.takeIf { it in MIN_GRID_HEIGHT_PERCENT..MAX_GRID_HEIGHT_PERCENT }
  val isValid = newValue != null
  val onInputChange: (String) -> Unit = { inputValue = it.filter(Char::isDigit) }
  val onConfirm: () -> Unit = {
    newValue?.let {
      onGridHeightChange(it)
      onDismissRequest()
    }
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> GridHeightMaterialContent(
      inputValue, onInputChange, isValid, onConfirm, onDismissRequest,
    )
    UiStyle.MIUIX -> GridHeightMiuixContent(
      inputValue, onInputChange, isValid, onConfirm, onDismissRequest,
    )
  }
}

@Composable
private fun GridHeightMaterialContent(
  inputValue: String,
  onInputChange: (String) -> Unit,
  isValid: Boolean,
  onConfirm: () -> Unit,
  onDismissRequest: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = { DialogTitle(MR.images.ic_fluent_resize_table_24_regular, "编辑单元格高度") },
    text = {
      OutlinedTextField(
        value = inputValue,
        onValueChange = onInputChange,
        label = { Text("页面高度百分比") },
        suffix = { Text("%") },
        supportingText = {
          if (!isValid) {
            Text("请输入 $MIN_GRID_HEIGHT_PERCENT 至 $MAX_GRID_HEIGHT_PERCENT")
          }
        },
        isError = !isValid,
        singleLine = true
      )
    },
    confirmButton = {
      TextButton(
        onClick = onConfirm,
        enabled = isValid,
      ) {
        Text("确定")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismissRequest) {
        Text("取消")
      }
    }
  )
}

@Composable
private fun GridHeightMiuixContent(
  inputValue: String,
  onInputChange: (String) -> Unit,
  isValid: Boolean,
  onConfirm: () -> Unit,
  onDismissRequest: () -> Unit,
) {
  WindowDialog(show = true, title = "编辑单元格高度", onDismissRequest = onDismissRequest) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      MiuixTextField(
        value = inputValue,
        onValueChange = onInputChange,
        label = "页面高度百分比",
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        trailingIcon = { MiuixText("%") },
      )
      if (!isValid) {
        MiuixText(
          "请输入 $MIN_GRID_HEIGHT_PERCENT 至 $MAX_GRID_HEIGHT_PERCENT",
          color = MiuixTheme.colorScheme.error,
        )
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CourseActionButton("取消", onDismissRequest, Modifier.weight(1f))
        CourseActionButton("确定", onConfirm, Modifier.weight(1f), enabled = isValid, primary = true)
      }
    }
  }
}

@Composable
private fun WeekTitle(
  actions: WeeklyCoursesActions,
  title: @Composable (Modifier) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    title(Modifier.weight(1f))
    CourseIconButton(MR.images.ic_fluent_resize_table_24_regular, "编辑格子高度", actions.onEditGridHeight)
    CourseIconButton(MR.images.ic_fluent_calligraphy_pen_24_regular, "考试视图", {
      actions.onSwitchView(CurrentCourseView.EXAMS)
    })
    CourseIconButton(MR.images.ic_fluent_calendar_today_24_regular, "日视图", {
      actions.onSwitchView(CurrentCourseView.TODAY)
    })
  }
}

@Composable
private fun WeekCoursesGridOuter(
  state: WeeklyCoursesUiState,
  actions: WeeklyCoursesActions,
  scrollState: ScrollState,
  widthDp: Dp,
  gridHeight: Dp,
) {
  val termStartDate = state.termStart
  val pagerState = state.pagerState

  if (termStartDate == null || pagerState == null) {
    WeekCoursesGrid(
      state, actions, scrollState, state.date, state.weekNumber, widthDp, gridHeight,
      showImportGuide = true,
    )
    return
  }

  val selectedDayOffset = termStartDate.daysUntil(state.date) % 7
  HorizontalPager(
    state = pagerState,
    modifier = Modifier.width(widthDp).fillMaxHeight(),
    userScrollEnabled = state.userScrollEnabled,
    pageSpacing = 4.dp,
    beyondViewportPageCount = 1,
    verticalAlignment = Alignment.Top,
    flingBehavior = PagerDefaults.flingBehavior(
      state = pagerState,
      pagerSnapDistance = PagerSnapDistance.atMost(1),
    ),
    key = { page -> termStartDate.plus(page, DateTimeUnit.WEEK).toEpochDays() },
  ) { page ->
    val date = termStartDate.plus(page * 7 + selectedDayOffset, DateTimeUnit.DAY)
    WeekCoursesGrid(
      state, actions, scrollState, date, page + 1, widthDp, gridHeight,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun WeekCoursesGrid(
  state: WeeklyCoursesUiState,
  actions: WeeklyCoursesActions,
  scrollState: ScrollState,
  date: LocalDate,
  weekNumber: Int,
  widthDp: Dp,
  gridHeight: Dp,
  modifier: Modifier = Modifier,
  showImportGuide: Boolean = false,
) {
  // 本周课程表格
  val thisWeekDates = courseWeekDates(date)
  val thisWeekCourses = if (showImportGuide) {
    List(7) { emptyList<RenderedCourse>() }
  } else {
    thisWeekDates.map { state.coursesByDate[it].orEmpty() }
  }
  val isDark = isSystemInDarkTheme()

  val interactionSource = remember { MutableInteractionSource() }

  Column(
    modifier = modifier.width(widthDp)
  ) {
    Row(
      modifier = Modifier.width(widthDp),
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      // 表头：几月几日\n星期几
      thisWeekDates.forEach {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = DateTimeUtils.displayName(it.dayOfWeek, short = true),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (it == date) FontWeight.Bold else FontWeight.Normal,
          )
          Text(
            text = "${it.month.number}/${it.day}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (it == date) FontWeight.Bold else FontWeight.Normal,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (showImportGuide || thisWeekCourses.all { it.isEmpty() }) {
      // 无课程
      if (state.today in thisWeekDates) {
        NoCoursesSplash(date, stringResource(MR.strings.no_course_this_week), actions.onImportCourses)
      } else {
        NoCoursesSplash(date, stringResource(MR.strings.no_course_other_week), actions.onImportCourses)
      }
      return
    }

    Row(
      modifier = Modifier
        .width(widthDp)
        .verticalScroll(scrollState),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.Top
    ) {
      thisWeekCourses.forEachIndexed { index, _courses ->
        WeekCoursesColumn(
          actions.onCourseClick, _courses, gridHeight, isDark,
          modifier = Modifier
            .weight(1f)
            .clickable(
              interactionSource = interactionSource,
              indication = null
            ) {
              actions.onCreateCourse(index, weekNumber /* 1-52 */)
            }
        )
      }
    }
  }
}

@Composable
private fun WeekCoursesColumn(
  onCourseClick: (String) -> Unit,
  courses: List<RenderedCourse>,
  gridHeight: Dp,
  isDark: Boolean,
  modifier: Modifier = Modifier,
) {
  val layout by remember(courses) { mutableStateOf(preprocessDayCourses(courses)) }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    var lastEnd = 0

    layout.groups.forEach { group ->
      if (group.startSection > lastEnd + 1) {
        Spacer(
          modifier = Modifier.height(
            gridHeight * (group.startSection - lastEnd - 1) +
                2.dp * (group.startSection - lastEnd - 2)
          )
        )
      }

      val groupHeight =
        gridHeight * (group.endSection - group.startSection + 1) +
            2.dp * (group.endSection - group.startSection)

      if (group.laneCount == 1) {
        CourseColumnItem(onCourseClick, group.items.first().course, gridHeight, isDark)
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(groupHeight),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.Top
        ) {
          repeat(group.laneCount) { laneIndex ->
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              var laneLastEnd = group.startSection - 1
              group.items
                .filter { it.laneIndex == laneIndex }
                .forEach { laneItem ->
                  val course = laneItem.course
                  if (course.startSection > laneLastEnd + 1) {
                    Spacer(
                      modifier = Modifier.height(
                        gridHeight * (course.startSection - laneLastEnd - 1) +
                            2.dp * (course.startSection - laneLastEnd - 2)
                      )
                    )
                  }
                  CourseColumnItem(onCourseClick, course, gridHeight, isDark)
                  laneLastEnd = course.endSection
                }
            }
          }
        }
      }

      lastEnd = group.endSection
    }

    if (lastEnd < 12) {
      Spacer(modifier = Modifier.height(gridHeight * (12 - lastEnd) + 2.dp * (12 - lastEnd - 1)))
    }
  }
}

@Composable
private fun CourseColumnItem(
  onCourseClick: (String) -> Unit,
  course: RenderedCourse,
  gridHeight: Dp,
  isDark: Boolean,
) {
  // 课程单元格
  val textStyle = if (LocalUiStyle.current == UiStyle.MIUIX) MiuixTheme.textStyles.footnote1
  else MaterialTheme.typography.bodySmall
  Box(
    modifier = Modifier
      .height((gridHeight) * (course.endSection - course.startSection + 1) + (2.dp) * (course.endSection - course.startSection))
      .fillMaxWidth()
      .background(
        color = Color(ColorUtils.toBackgroundColor(course.color, isDark)),
        shape = RoundedCornerShape(4.dp)
      )
      .clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
      .clickable { onCourseClick(course.key) },
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(4.dp),
      verticalArrangement = Arrangement.Top,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = course.name,
        style = textStyle,
        fontWeight = FontWeight.Bold,
        color = Color(ColorUtils.toForegroundColor(course.color, isDark)),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = course.location,
        style = textStyle,
        color = Color(ColorUtils.toForegroundColor(course.color, isDark)),
      )
    }
  }
}

@Composable
fun rememberGridHeightPercent(): MutableState<Int> {
  val kv = defaultMMKV()
  val storedValue = kv.getInt("grid_height_percent", DEFAULT_GRID_HEIGHT_PERCENT)
    .coerceIn(MIN_GRID_HEIGHT_PERCENT, MAX_GRID_HEIGHT_PERCENT)
  val state = remember { mutableIntStateOf(storedValue) }

  // 同步写入
  LaunchedEffect(state.intValue) {
    kv["grid_height_percent"] = state.intValue
  }

  return state
}

private data class DayLayoutGroup(
  val startSection: Int,
  val endSection: Int,
  val laneCount: Int,
  val items: List<GroupCourseItem>,
)

private data class GroupCourseItem(
  val course: RenderedCourse,
  val laneIndex: Int,
)

private data class DayLayout(
  val groups: List<DayLayoutGroup>,
)

private fun preprocessDayCourses(courses: List<RenderedCourse>): DayLayout {
  if (courses.isEmpty()) return DayLayout(emptyList())

  val sorted = courses.sortedWith(
    compareBy<RenderedCourse> { it.startSection }
      .thenBy { it.endSection }
      .thenBy { it.name }
  )

  val groups = mutableListOf<DayLayoutGroup>()
  var current = mutableListOf<RenderedCourse>()
  var currentGroupEnd = -1

  sorted.forEach { course ->
    if (current.isEmpty()) {
      current.add(course)
      currentGroupEnd = course.endSection
    } else if (course.startSection <= currentGroupEnd) {
      current.add(course)
      currentGroupEnd = max(currentGroupEnd, course.endSection)
    } else {
      groups.add(buildLayoutGroup(current))
      current = mutableListOf(course)
      currentGroupEnd = course.endSection
    }
  }

  if (current.isNotEmpty()) {
    groups.add(buildLayoutGroup(current))
  }

  return DayLayout(groups)
}

private fun buildLayoutGroup(courses: List<RenderedCourse>): DayLayoutGroup {
  val sorted = courses.sortedWith(
    compareBy<RenderedCourse> { it.startSection }
      .thenBy { it.endSection }
      .thenBy { it.name }
  )

  val laneEnds = mutableListOf<Int>()
  val items = mutableListOf<GroupCourseItem>()

  sorted.forEach { course ->
    var laneIndex = -1
    for (i in laneEnds.indices) {
      if (course.startSection > laneEnds[i]) {
        laneIndex = i
        break
      }
    }

    if (laneIndex == -1) {
      laneIndex = laneEnds.size
      laneEnds.add(course.endSection)
    } else {
      laneEnds[laneIndex] = course.endSection
    }

    items.add(GroupCourseItem(course, laneIndex))
  }

  return DayLayoutGroup(
    startSection = sorted.minOf { it.startSection },
    endSection = sorted.maxOf { it.endSection },
    laneCount = laneEnds.size,
    items = items,
  )
}
