package ink.chyk.pass.features.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.LoadingState
import ink.chyk.pass.components.shimmerContent
import ink.chyk.pass.models.StoredGrade
import ink.chyk.pass.repositories.CacheResult
import ink.chyk.pass.resources.MR

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun JwappCard(components: AppsComponents, mgr: JwappManager, onOpenJwapp: () -> Unit) {
  LaunchedEffect(Unit) {
    mgr.initJwapp()
  }

  val loadingState by mgr.loadingState.collectAsState()
  val gpaSummary by mgr.gpaSummary.collectAsState()
  val grades by mgr.grades.collectAsState()
  val summary = gpaSummary?.value
  val isLoading = loadingState == LoadingState.LOADING || gpaSummary is CacheResult.Cached
  val subtitle = when (loadingState) {
    LoadingState.LOADING, LoadingState.PARTIAL_SUCCESS -> AnnotatedString(stringResource(MR.strings.loading))
    LoadingState.FAILED -> AnnotatedString(stringResource(MR.strings.not_campus_network))
    LoadingState.SUCCESS -> AnnotatedString("")
  }

  components.JwappSummary(
    subtitle = {
      if (summary != null) {
        FlowRow(
          modifier = Modifier.shimmerContent(
            isLoading = isLoading,
            durationMillis = 1000,
            sweepWidth = 1.5f,
          ),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // 窗口窄时，标签和对应数字一起换行，保留完整绩点和排名。
          components.DetailsText(
            text = buildAnnotatedString {
              append("绩点 ")
              withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(summary.averageGpa)
              }
            },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alignByBaseline(),
          )
          components.DetailsText(
            text = buildAnnotatedString {
              append("专业排名 ")
              withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(summary.averageGpaRank)
              }
            },
            modifier = Modifier.alignByBaseline(),
            maxLines = 1,
            softWrap = false,
          )
        }
      } else {
        components.DetailsText(
          text = subtitle,
          modifier = Modifier.shimmerContent(
            isLoading = isLoading,
            durationMillis = 1000,
            sweepWidth = 1.5f,
          ),
        )
      }
    },
    onOpen = onOpenJwapp,
    details = if (grades.isNotEmpty()) {
      { JwappRecentGrades(components, grades) }
    } else null,
  )
}

@Composable
private fun JwappRecentGrades(components: AppsComponents, grades: List<StoredGrade>) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    JwappGradeRow(
      components = components,
      courseName = "课程",
      credits = "学分",
      totalGrade = "成绩",
      gpa = "绩点",
      color = components.detailsColor(secondary = true),
    )
    grades.take(4).forEach { stored ->
      val grade = stored.grade
      JwappGradeRow(
        components = components,
        courseName = grade.courseName,
        credits = grade.credits.toString().removeSuffix(".0"),
        totalGrade = grade.totalGrade,
        gpa = grade.gpa,
        color = components.detailsColor(),
        gpaColor = components.gradeColor(grade.gpa),
      )
    }
  }
}

@Composable
private fun JwappGradeRow(
  components: AppsComponents,
  courseName: String,
  credits: String,
  totalGrade: String,
  gpa: String,
  color: Color,
  gpaColor: Color = color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    components.DetailsText(
      text = courseName,
      color = color,
      fontSize = 15.sp,
      lineHeight = 18.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f).alignByBaseline(),
    )
    listOf(credits, totalGrade, gpa).forEachIndexed { index, value ->
      components.DetailsText(
        text = value,
        color = if (index == 2) gpaColor else color,
        fontSize = 15.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(48.dp).alignByBaseline(),
      )
    }
  }
}
