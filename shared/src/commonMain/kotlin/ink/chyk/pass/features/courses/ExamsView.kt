package ink.chyk.pass.features.courses

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.tencent.tmm.kmmresource.compose.*
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.models.*
import ink.chyk.pass.resources.*
import ink.chyk.pass.utils.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.*
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme


@Composable
fun ExamsView(
  viewModel: CoursesViewModel,
  dateState: StateFlow<LocalDate>,
  switchView: (CurrentCourseView) -> Unit,
  onImportCourses: () -> Unit,
) {
  // 我的考试主组件
  val date by dateState.collectAsState()
  val exams by viewModel.exams.collectAsState()

  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ExamsMaterialContent(date, exams, switchView, onImportCourses)
    UiStyle.MIUIX -> ExamsMiuixContent(date, exams, switchView, onImportCourses)
  }
}

@Composable
private fun ExamsMaterialContent(
  date: LocalDate,
  exams: ExamState,
  switchView: (CurrentCourseView) -> Unit,
  onImportCourses: () -> Unit,
) {
  ExamsContent(date, exams, switchView, onImportCourses) { modifier ->
    Text(
      stringResource(MR.strings.my_exams_title),
      modifier = modifier,
      style = MaterialTheme.typography.headlineMedium,
    )
  }
}

@Composable
private fun ExamsMiuixContent(
  date: LocalDate,
  exams: ExamState,
  switchView: (CurrentCourseView) -> Unit,
  onImportCourses: () -> Unit,
) {
  ExamsContent(date, exams, switchView, onImportCourses) { modifier ->
    MiuixText(
      stringResource(MR.strings.my_exams_title),
      modifier = modifier,
      style = MiuixTheme.textStyles.title2,
    )
  }
}

@Composable
private fun ExamsContent(
  date: LocalDate,
  exams: ExamState,
  switchView: (CurrentCourseView) -> Unit,
  onImportCourses: () -> Unit,
  title: @Composable (Modifier) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize()
  ) {
    ExamTitle(switchView, title)
    ExamSubtitle(
      exams.done.size,
      exams.todo.size
    )
    Spacer(modifier = Modifier.height(24.dp))

    if (exams.size > 0) {
      CoursePanel(
        modifier = Modifier.fillMaxWidth(),
      ) {
        ExamList(exams)
      }
    } else {
      NoCoursesSplash(date, stringResource(MR.strings.no_exams), onImportCourses)
    }
  }
}


@Composable
private fun ExamTitle(
  switchView: (CurrentCourseView) -> Unit,
  title: @Composable (Modifier) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    title(Modifier.weight(1f))
    CourseIconButton(MR.images.ic_fluent_calendar_today_24_regular, "日视图", {
      switchView(CurrentCourseView.TODAY)
    })
    CourseIconButton(MR.images.ic_fluent_calendar_month_24_regular, "周视图", {
      switchView(CurrentCourseView.WEEK)
    })
  }
}


@Composable
fun ExamList(
  exams: ExamState,
  dark: Boolean = isSystemInDarkTheme()
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    // verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    if (exams.todo.isNotEmpty()) {
      // 有未考试科目
      item { ColumnSeparator(stringResource(MR.strings.todo_exams), dark) }
      items(exams.todo) {
        ExamItem(it, dark)
      }
    }
    if (exams.done.isNotEmpty()) {
      // 有已考试科目
      item { ColumnSeparator(stringResource(MR.strings.done_exams), dark) }
      items(exams.done) {
        ExamItem(it, dark)
      }
    }
  }
}

@Composable
private fun ExamItem(it: RenderedExam, dark: Boolean) {
  Box(
    modifier = Modifier
      .height(88.dp)
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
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
        // 考试开始和结束时间
        Column(
          modifier = Modifier
            .width(IntrinsicSize.Min)
            .height(68.dp)
        ) {
          CourseItemText(
            it.start.time.format(DateTimeUtils.timeMinutesFormat),
            fontFamily = fontFamilyResource(MR.fonts.roboto_numeric.roboto_numeric),
            fontWeight = FontWeight.Medium
          )
          Spacer(
            modifier = Modifier.weight(1f)
          )
          CourseItemText(
            it.end.time.format(DateTimeUtils.timeMinutesFormat),
            fontFamily = fontFamilyResource(MR.fonts.roboto_numeric.roboto_numeric),
            fontWeight = FontWeight.Medium
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        // 课程颜色
        Surface(
          modifier = Modifier
            .width(4.dp)
            .height(60.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp)),
          color = Color(ColorUtils.toForegroundColor(it.color, dark))
        ) {}
        Spacer(modifier = Modifier.width(8.dp))
        // 使用剩余权重，截断多余文本，显示省略号
        Column(modifier = Modifier.weight(1f)) {
          Row {
            Column(modifier = Modifier.weight(1f)) {
              // 课程名称
              CourseItemText(
                it.name,
                style = TextStyle(
                  fontWeight = FontWeight.Bold,
                  fontSize = 20.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              // 考试日期
              CourseItemText(
                buildAnnotatedString {
                  append(it.date.toString())
                  append(" ")
                  withStyle(SpanStyle(color = Color.Gray)) {
                    append(it.type)
                  }
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val icon = painterResource(it.genre.iconResource)
            if (LocalUiStyle.current == UiStyle.MIUIX) {
              MiuixIcon(icon, "Course Genre Icon")
            } else {
              Icon(icon, "Course Genre Icon")
            }
          }
          // 考试地点
          CourseItemText(
            buildAnnotatedString {
              // 地点
              append(it.location + " - ")

              // 座位号（加粗 + 特定字体）
              withStyle(
                style = SpanStyle(
                  fontWeight = FontWeight.Bold,
                )
              ) {
                append(it.seat)
              }

              append(" 号座")

              // 号座 + 备注
              if (it.remark != null) {
                withStyle(SpanStyle(color = Color.Gray)) {
                  append(" - " + it.remark)
                }
              }
            },
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
private fun ExamSubtitle(
  doneCount: Int,
  todoCount: Int
) {
  var isVisible by remember { mutableStateOf(false) }

  // 触发动画
  LaunchedEffect(Unit) {
    isVisible = true
  }

  AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
    exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start)
  ) {
    // 内容大小变化的动画
    val modifier = Modifier.animateContentSize()
    val text = stringResource(MR.strings.exams_subtitle, doneCount, todoCount)
    when (LocalUiStyle.current) {
      UiStyle.MATERIAL3 -> Text(text, style = MaterialTheme.typography.bodyMedium, modifier = modifier)
      UiStyle.MIUIX -> MiuixText(text, style = MiuixTheme.textStyles.body2, modifier = modifier)
    }
  }
}
