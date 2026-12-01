package ink.chyk.pass.features.courses

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import com.tencent.tmm.kmmresource.compose.*
import com.tencent.tmm.kmmresource.resource.*
import ink.chyk.pass.components.*
import ink.chyk.pass.models.*
import ink.chyk.pass.resources.*
import ink.chyk.pass.ui.*
import ink.chyk.pass.utils.*
import kotlinx.coroutines.flow.*
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import kotlinx.datetime.*
import kotlin.math.*

@Composable
fun DailyCoursesView(
  viewModel: CoursesViewModel,
  dateState: StateFlow<LocalDate>,
  switchView: (CurrentCourseView) -> Unit,
  isActive: Boolean,
  onEditCourse: (String) -> Unit,
  onImportCourses: () -> Unit,
) {
  var showWeekJumpDialog by remember { mutableStateOf(false) }
  val navigation by viewModel.pagerNavigation.collectAsState()
  val selectedCourse by viewModel.selectedCourse.collectAsState()
  val date by dateState.collectAsState()
  val today by viewModel.today.collectAsState()
  val termStart = viewModel.termStartDate.collectAsState().value
  val termEnd = viewModel.termEndDate.collectAsState().value
  val coursesByDate by viewModel.coursesByDate.collectAsState()
  val quote = Hitokoto.getQuote()

  val pagerState = if (termStart != null && termEnd != null && date in termStart..termEnd) {
    rememberCoursesPagerState(viewModel, termStart, daysPerPage = 1, isActive = isActive)
  } else {
    null
  }
  val state = DailyCoursesUiState(
    date = date,
    today = today,
    termStart = termStart,
    coursesByDate = coursesByDate,
    weekDates = viewModel.thisWeekDates(date),
    weekNumber = if (termStart != null) viewModel.thisWeek(date) else 1,
    previousWeek = viewModel.previousWeekOrNull(date),
    nextWeek = viewModel.nextWeekOrNull(date),
    pagerState = pagerState,
    userScrollEnabled = isActive && navigation.userScrollEnabled,
    userDateChangeEnabled = isActive && navigation.dateChangeEnabled,
    quote = quote,
  )
  val actions = DailyCoursesActions(
    onSwitchView = switchView,
    onImportCourses = onImportCourses,
    onCourseClick = viewModel::showCourseDetailDialog,
    onSelectDate = viewModel::navigateTo,
    onBackToday = viewModel::backToday,
    onShowJumpDialog = { showWeekJumpDialog = true },
  )

  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> DailyCoursesMaterialContent(state, actions)
    UiStyle.MIUIX -> DailyCoursesMiuixContent(state, actions)
  }

  // 日期跳转对话框
  if (showWeekJumpDialog) {
    WeekJumpDialog(
      onDismissRequest = { showWeekJumpDialog = false },
      userDateChangeEnabled = state.userDateChangeEnabled,
      isDateInTerm = viewModel::isDateInTerm,
      onSelectDate = viewModel::navigateTo,
      onBackToday = viewModel::backToday,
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

internal data class DailyCoursesUiState(
  val date: LocalDate,
  val today: LocalDate,
  val termStart: LocalDate?,
  val coursesByDate: Map<LocalDate, List<RenderedCourse>>,
  val weekDates: List<LocalDate>,
  val weekNumber: Int,
  val previousWeek: LocalDate?,
  val nextWeek: LocalDate?,
  val pagerState: PagerState?,
  val userScrollEnabled: Boolean,
  val userDateChangeEnabled: Boolean,
  val quote: Pair<String, String>?,
)

internal data class DailyCoursesActions(
  val onSwitchView: (CurrentCourseView) -> Unit,
  val onImportCourses: () -> Unit,
  val onCourseClick: (String) -> Unit,
  val onSelectDate: (LocalDate) -> Unit,
  val onBackToday: () -> Unit,
  val onShowJumpDialog: () -> Unit,
)

@Composable
private fun DailyCoursesMaterialContent(state: DailyCoursesUiState, actions: DailyCoursesActions) {
  DailyCoursesContent(
    state,
    actions,
    title = { TodayTitle(state.date, actions.onSwitchView, MaterialTheme.typography.headlineMedium) },
    daySelector = { MaterialDaySelector(state, actions) },
  )
}

@Composable
private fun DailyCoursesMiuixContent(state: DailyCoursesUiState, actions: DailyCoursesActions) {
  DailyCoursesContent(
    state,
    actions,
    title = { TodayTitle(state.date, actions.onSwitchView, MiuixTheme.textStyles.title2) },
    daySelector = { MiuixCourseDateStrip(state, actions) },
  )
}

@Composable
private fun DailyCoursesContent(
  state: DailyCoursesUiState,
  actions: DailyCoursesActions,
  title: @Composable () -> Unit,
  daySelector: @Composable () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize()
  ) {
    Column(
      modifier = Modifier.weight(1f)
    ) {
      // 日期和每日一言
      title()
      Spacer(modifier = Modifier.height(8.dp))
      state.quote?.let { FoldInTextAnimation(it) }
      Spacer(modifier = Modifier.height(16.dp))

      // 课程卡片封装组件
      CoursesCardOuter(state, actions)
    }
    // 底部选择器
    Spacer(modifier = Modifier.height(12.dp))
    daySelector()
  }
}

@Composable
private fun CoursesCardOuter(
  state: DailyCoursesUiState,
  actions: DailyCoursesActions,
) {
  val pagerState = state.pagerState
  val termStartDate = state.termStart
  if (pagerState == null || termStartDate == null) {
    // 无法获取学期开始日，即用户未导入课表
    // 用户日期超出第21周，跳导入
    CoursesCard(
      onImportCourses = actions.onImportCourses,
      onCourseClick = actions.onCourseClick,
      date = state.date,
      today = state.today,
      courses = emptyList(),
      modifier = Modifier.fillMaxSize(),
    )
    return
  }

  HorizontalPager(
    state = pagerState,
    modifier = Modifier.fillMaxSize(),
    userScrollEnabled = state.userScrollEnabled,
    pageSpacing = 4.dp,
    beyondViewportPageCount = 1,
    verticalAlignment = Alignment.Top,
    flingBehavior = PagerDefaults.flingBehavior(
      state = pagerState,
      pagerSnapDistance = PagerSnapDistance.atMost(1),
    ),
    key = { page -> termStartDate.plus(page, DateTimeUnit.DAY).toEpochDays() },
  ) { page ->
    val pageDate = termStartDate.plus(page, DateTimeUnit.DAY)
    CoursesCard(
      onImportCourses = actions.onImportCourses,
      onCourseClick = actions.onCourseClick,
      date = pageDate,
      today = state.today,
      courses = state.coursesByDate[pageDate].orEmpty(),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun TodayTitle(
  date: LocalDate,
  switchView: (CurrentCourseView) -> Unit,
  titleStyle: TextStyle,
) {
  val textMeasurer = rememberTextMeasurer()
  val fullTitle = stringResource(
    MR.strings.date,
    date.month.number,
    date.day,
    DateTimeUtils.displayName(date.dayOfWeek, short = false),
  )
  val shortTitle = stringResource(
    MR.strings.date,
    date.month.number,
    date.day,
    DateTimeUtils.displayName(date.dayOfWeek, short = true),
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    BoxWithConstraints(modifier = Modifier.weight(1f)) {
      val fullTitleWidth = textMeasurer.measure(
        text = fullTitle,
        style = titleStyle,
        softWrap = false,
        maxLines = 1,
      ).size.width
      val displayedTitle = if (fullTitleWidth <= constraints.maxWidth) fullTitle else shortTitle
      val autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = titleStyle.fontSize)
      when (LocalUiStyle.current) {
        UiStyle.MATERIAL3 -> Text(
          displayedTitle, style = titleStyle, maxLines = 1, softWrap = false,
          overflow = TextOverflow.Ellipsis, autoSize = autoSize,
        )
        UiStyle.MIUIX -> MiuixText(
          displayedTitle, style = titleStyle, maxLines = 1, softWrap = false,
          overflow = TextOverflow.Ellipsis, autoSize = autoSize,
        )
      }
    }
    CourseIconButton(MR.images.ic_fluent_calligraphy_pen_24_regular, "考试视图", {
      switchView(CurrentCourseView.EXAMS)
    })
    CourseIconButton(MR.images.ic_fluent_calendar_month_24_regular, "周视图", {
      switchView(CurrentCourseView.WEEK)
    })
  }
}

@Composable
private fun CoursesCard(
  onImportCourses: () -> Unit,
  onCourseClick: (String) -> Unit,
  date: LocalDate,
  today: LocalDate,
  courses: List<RenderedCourse>,
  modifier: Modifier = Modifier,
) {
  // 课表卡片
  CoursePanel(
    modifier = modifier
      .fillMaxWidth()
      .padding(0.dp),
  ) {
    Column(
      modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth()
    ) {
      if (courses.isEmpty()) {
        if (date == today) {
          // 今天没有课
          NoCoursesSplash(date, stringResource(MR.strings.no_course_today), onImportCourses)
        } else {
          NoCoursesSplash(date, stringResource(MR.strings.no_course_other_day), onImportCourses)
        }
      } else {
        TodayCoursesList(onCourseClick, courses)
      }
    }
  }
}

@Composable
fun FoldInTextAnimation(quote: Pair<String, String>) {
  var isVisible by remember { mutableStateOf(false) }

  // 触发动画
  LaunchedEffect(Unit) {
    isVisible = true
  }

  Column(
    modifier = Modifier.fillMaxWidth()
  ) {
    AnimatedVisibility(
      visible = isVisible,
      enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start), // 从左往右展开
      exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start) // 从右往左折叠
    ) {
      CourseItemText(
        text = quote.first,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.animateContentSize() // 内容大小变化的动画
      )
    }

    AnimatedVisibility(
      visible = isVisible,
      enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
      exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start)
    ) {
      CourseItemText(
        text = "—— ${quote.second}",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.Gray,
        modifier = Modifier.animateContentSize()
      )
    }
  }
}

@Composable
private fun TodayCoursesList(
  onCourseClick: (String) -> Unit,
  todayCourses: List<RenderedCourse>,
  dark: Boolean = isSystemInDarkTheme()
) {
  var previousPeriod: CoursePeriod? = null  // 用于判断是否需要显示早午晚标题

  var lastEnd = -1

  LazyColumn(
    modifier = Modifier.fillMaxWidth()
  ) {
    todayCourses.forEach {
      if (it.period != previousPeriod) {
        // 课程区间变化了，显示早午晚标题
        item {
          ColumnSeparator(
            when (it.period) {
              CoursePeriod.MORNING -> stringResource(MR.strings.morning_courses)
              CoursePeriod.AFTERNOON -> stringResource(MR.strings.afternoon_courses)
              CoursePeriod.EVENING -> stringResource(MR.strings.evening_courses)
            },
            dark
          )
        }
        previousPeriod = it.period
      }

      val isOverlapped = it.startSection <= lastEnd

      item {
        CourseItem(
          it,
          modifier = Modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .clickable { onCourseClick(it.key) },
          isOverlapped
        )
        Spacer(modifier = Modifier.height(8.dp))
      }

      lastEnd = it.endSection
    }
  }
}

@Composable
fun CourseItem(
  it: RenderedCourse,
  modifier: Modifier = Modifier,
  isOverlapped: Boolean = false,
) {
  val isMiuix = LocalUiStyle.current == UiStyle.MIUIX
  val colorBarHeight = 40.dp

  Box(
    modifier = modifier
      .height(64.dp)
      .fillMaxWidth()
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxSize(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        // 课程开始和结束时间。miuix 的行高更紧，时间列至少和色条一样高，以保留两端的对齐。
        Column(
          modifier = Modifier.width(IntrinsicSize.Min)
            .then(if (isMiuix) Modifier.heightIn(min = colorBarHeight) else Modifier),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          CourseItemText(
            it.start,
            fontFamily = fontFamilyResource(MR.fonts.roboto_numeric.roboto_numeric),
            fontWeight = FontWeight.Medium,
            color = if (isOverlapped) Color.Red else Color.Unspecified
          )
          CourseItemText(
            it.end,
            fontFamily = fontFamilyResource(MR.fonts.roboto_numeric.roboto_numeric),
            fontWeight = FontWeight.Medium,
            color = if (isOverlapped) Color.Red else Color.Unspecified
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        // 课程颜色
        Surface(
          modifier = Modifier
            .width(4.dp)
            .height(colorBarHeight)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp)),
          // color = Color(HashColorHelper.calcColor(it.name))
          color = Color(ColorUtils.toBlockColor(it.color))
        ) {}
        Spacer(modifier = Modifier.width(8.dp))
        // 使用剩余权重，截断多余文本，显示省略号
        Column(modifier = Modifier.weight(1f)) {
          // 课程名称
          CourseItemText(
            (if (isOverlapped) stringResource(MR.strings.course_overlapped) + " " else "") + it.name,
            style = TextStyle(
              fontWeight = if (isOverlapped) FontWeight.ExtraBold else FontWeight.Bold,
              fontSize = 20.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          // 课程地点，教师
          CourseItemText(
            buildItemRowAnnotated(it.location, it.teacher, it.campus),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
      Spacer(modifier = Modifier.width(8.dp))
      val icon = painterResource(it.genre.iconResource)
      if (isMiuix) {
        MiuixIcon(icon, "Course Genre Icon")
      } else {
        Icon(icon, "Course Genre Icon")
      }
    }
  }
}

@Composable
private fun MaterialDaySelector(
  state: DailyCoursesUiState,
  actions: DailyCoursesActions,
  dark: Boolean = isSystemInDarkTheme(),
) {
  val isWideWidth = currentWindowAdaptiveInfo().windowSizeClass.isWideWidth
  val selectedIndex = state.weekDates.indexOf(state.date)
  val highlightColor = if (dark) Color.DarkGray else Color.LightGray

  val density = LocalDensity.current
  val interactionSource = remember { MutableInteractionSource() }

  Column(
    modifier = Modifier
      .fillMaxWidth()
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxWidth()
    ) {
      val fullWidth = constraints.maxWidth
      val itemSizePx = fullWidth / 7f
      val itemSizeDp = with(density) { itemSizePx.toDp() }
      // 只限制日期行的高度，宽屏下保留下方的翻周导航
      val itemHeight = if (isWideWidth) minOf(itemSizeDp, 48.dp) else itemSizeDp

      // 高亮层偏移量（动画驱动）
      val highlightOffset by animateFloatAsState(
        targetValue = selectedIndex * itemSizePx,
        animationSpec = tween(durationMillis = 200),
        label = "DaySelectorHighlightOffset"
      )

      // 背景高亮块
      Box(
        modifier = Modifier
          .size(width = itemSizeDp, height = itemHeight)
          .offset { IntOffset(highlightOffset.roundToInt(), 0) }
          .padding(2.dp)
          .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
          .background(highlightColor)
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        state.weekDates.forEach { thatDate ->
          val courseCount = state.coursesByDate[thatDate].orEmpty().size

          Box(
            modifier = Modifier
              .weight(1f)
              .height(itemHeight)
              .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
              .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = state.userDateChangeEnabled,
              ) {
                actions.onSelectDate(thatDate)
              },
            contentAlignment = Alignment.Center
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              CourseItemText(
                thatDate.day.toString(),
                style = MaterialTheme.typography.bodyMedium,
              )
              CourseItemText(
                "${
                  DateTimeUtils.displayName(thatDate.dayOfWeek, short = true)
                } $courseCount",
                style = TextStyle(fontSize = 8.sp)
              )
            }
          }
        }
      }
    }
    CourseWeekNavigation(state, actions)
  }
}

@Composable
internal fun CourseWeekNavigation(state: DailyCoursesUiState, actions: DailyCoursesActions) {
  val isToday = state.date == state.today
  val primary = when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> MaterialTheme.colorScheme.secondary
    UiStyle.MIUIX -> MiuixTheme.colorScheme.primary
  }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    PrevNextButton(
      icon = MR.images.ic_fluent_chevron_left_20_filled,
      enabled = state.userDateChangeEnabled && state.previousWeek != null,
      onClick = { state.previousWeek?.let(actions.onSelectDate) }
    )
    WeekNavigationAction(
      enabled = state.userDateChangeEnabled,
      onClick = actions.onShowJumpDialog,
    ) {
      CourseItemText(
        stringResource(
          if (isToday) MR.strings.current_week else MR.strings.current_week_navigated,
          state.weekNumber,
        ),
      )
    }

    if (!isToday) {
      WeekNavigationAction(
        enabled = state.userDateChangeEnabled,
        onClick = actions.onBackToday,
      ) {
        CourseItemText(
          text = stringResource(MR.strings.week_jump_today),
          color = primary,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    PrevNextButton(
      icon = MR.images.ic_fluent_chevron_right_20_filled,
      enabled = state.userDateChangeEnabled && state.nextWeek != null,
      onClick = { state.nextWeek?.let(actions.onSelectDate) }
    )
  }
}

@Composable
private fun WeekNavigationAction(
  enabled: Boolean,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = Modifier.heightIn(min = 36.dp)
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
      .padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
private fun PrevNextButton(icon: ImageResource, enabled: Boolean, onClick: () -> Unit) {
  CourseIconButton(icon, "Prev/Next Button", onClick, enabled = enabled, keepDisabledTint = true)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeekJumpDialog(
  onDismissRequest: () -> Unit,
  userDateChangeEnabled: Boolean,
  isDateInTerm: (LocalDate) -> Boolean,
  onSelectDate: (LocalDate) -> Unit,
  onBackToday: () -> Unit,
) {
  val datePickerState = rememberDatePickerState(
    selectableDates = object : SelectableDates {
      override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val selectedDate = DateTimeUtils.localDateFromUtcMilliseconds(utcTimeMillis)
        return isDateInTerm(selectedDate)
      }
    }
  )
  val selectedDate = datePickerState.selectedDateMillis?.let {
    DateTimeUtils.localDateFromUtcMilliseconds(it)
  }

  val onConfirm = {
    if (selectedDate != null && isDateInTerm(selectedDate)) onSelectDate(selectedDate)
    onDismissRequest()
  }

  // 切换至第几周的对话框
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> WeekJumpMaterialContent(
      datePickerState, onDismissRequest, userDateChangeEnabled, onBackToday, onConfirm,
    )
    UiStyle.MIUIX -> WeekJumpMiuixContent(
      datePickerState, onDismissRequest, userDateChangeEnabled, onBackToday, onConfirm,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeekJumpMaterialContent(
  datePickerState: DatePickerState,
  onDismissRequest: () -> Unit,
  userDateChangeEnabled: Boolean,
  onBackToday: () -> Unit,
  onConfirm: () -> Unit,
) {
  Dialog(
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismissRequest
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth(),
      shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    ) {
      Column(
        modifier = Modifier
          .padding(16.dp)
          .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
      ) {
        DialogTitle(
          MR.images.ic_fluent_calendar_24_regular,
          stringResource(MR.strings.week_jump)
        )

        Spacer(modifier = Modifier.height(8.dp))

        DatePicker(
          state = datePickerState,
          showModeToggle = false,
          modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
        )


        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(
            enabled = userDateChangeEnabled,
            onClick = {
              onBackToday()
              onDismissRequest()
            }
          ) {
            Text(stringResource(MR.strings.week_jump_today))
          }
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(
            onClick = {
              onDismissRequest()
            }
          ) {
            Text(stringResource(MR.strings.cancel))
          }
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(
            enabled = userDateChangeEnabled,
            onClick = onConfirm,
          ) {
            Text(stringResource(MR.strings.confirm))
          }
        }
      }
    }
  }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeekJumpMiuixContent(
  datePickerState: DatePickerState,
  onDismissRequest: () -> Unit,
  userDateChangeEnabled: Boolean,
  onBackToday: () -> Unit,
  onConfirm: () -> Unit,
) {
  WindowDialog(
    show = true,
    title = stringResource(MR.strings.week_jump),
    onDismissRequest = onDismissRequest,
    maxWidth = 460.dp,
    insideMargin = DpSize(12.dp, 16.dp),
  ) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
      // miuix 没有日历选择器，沿用现有的学期日期限制与日历交互。
      DatePicker(
        state = datePickerState,
        showModeToggle = false,
        modifier = Modifier.fillMaxWidth(),
        colors = DatePickerDefaults.colors(containerColor = Color.Transparent),
      )
      CourseActionButton(
        text = stringResource(MR.strings.week_jump_today),
        onClick = {
          onBackToday()
          onDismissRequest()
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = userDateChangeEnabled,
      )
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CourseActionButton(
          text = stringResource(MR.strings.cancel),
          onClick = onDismissRequest,
          modifier = Modifier.weight(1f),
        )
        CourseActionButton(
          text = stringResource(MR.strings.confirm),
          onClick = onConfirm,
          modifier = Modifier.weight(1f),
          enabled = userDateChangeEnabled,
          primary = true,
        )
      }
    }
  }
}

fun buildItemRowAnnotated(location: String, teacher: String, campus: String?): AnnotatedString {
  return buildAnnotatedString {
    withStyle(style = SpanStyle(fontSize = 14.sp)) {
      withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
        append(location)
      }
      if (teacher.isNotEmpty()) {
        append(" - ")
        append(teacher)
      }
    }
    if (campus != null) {
      withStyle(
        style = SpanStyle(
          fontSize = 14.sp,
          color = Color.Gray
        )
      ) {
        append("（")
        append(campus)
        append("）")
      }
    }
  }
}
