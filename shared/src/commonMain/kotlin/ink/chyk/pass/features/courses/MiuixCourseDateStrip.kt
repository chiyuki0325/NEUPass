package ink.chyk.pass.features.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.isWideWidth
import ink.chyk.pass.utils.DateTimeUtils
import kotlinx.datetime.number
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixCourseDateStrip(state: DailyCoursesUiState, actions: DailyCoursesActions) {
  val isWideWidth = currentWindowAdaptiveInfo().windowSizeClass.isWideWidth
  val colors = MiuixTheme.colorScheme
  Column(Modifier.fillMaxWidth()) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      val dayWidth = maxWidth / 7
      val dayHeight = if (isWideWidth) minOf(dayWidth, 48.dp) else dayWidth
      val diameter = minOf(26.dp, (dayHeight - 10.dp).coerceAtLeast(0.dp))
      Row(Modifier.fillMaxWidth().selectableGroup()) {
        state.weekDates.forEach { date ->
          val selected = date == state.date
          val weekday = DateTimeUtils.displayName(date.dayOfWeek, short = true)
          val courseCount = state.coursesByDate[date].orEmpty().size
          val label = stringResource(
            MR.strings.course_calendar_day_description, date.month.number, date.day, weekday, courseCount,
          )
          val interaction = remember { MutableInteractionSource() }
          val hovered by interaction.collectIsHoveredAsState()
          Box(
            modifier = Modifier.weight(1f).height(dayHeight).selectable(
              selected = selected,
              interactionSource = interaction,
              indication = null,
              enabled = state.userDateChangeEnabled,
              role = Role.Tab,
              onClick = { actions.onSelectDate(date) },
            ),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              modifier = Modifier.clearAndSetSemantics { contentDescription = label },
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              val marker = when {
                selected -> Modifier.background(colors.primary, CircleShape)
                hovered -> Modifier.background(colors.surfaceContainerHigh, CircleShape)
                else -> Modifier
              }
              Box(Modifier.size(diameter).then(marker), contentAlignment = Alignment.Center) {
                Text(
                  date.day.toString(),
                  color = if (selected) colors.onPrimary else colors.onSurface,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                  fontSize = 14.sp,
                  lineHeight = 16.sp,
                  maxLines = 1,
                )
              }
              Text(
                "$weekday $courseCount",
                // 日期列整体居中，圆圈直径增加 2 dp 时，小字的起点自然下移 1 dp。
                modifier = Modifier.offset(y = 2.dp),
                color = colors.onSurfaceVariantSummary,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
    CourseWeekNavigation(state, actions)
  }
}
