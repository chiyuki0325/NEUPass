package ink.chyk.pass.features.apps

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

internal abstract class AppsComponents {
  @Composable
  abstract fun ECardSummary(
    subtitle: String,
    loading: Boolean,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  )

  @Composable
  abstract fun GatewaySummary(
    status: String,
    isOnline: Boolean?,
    enabled: Boolean,
    onToggle: () -> Unit,
    details: (@Composable () -> Unit)?,
  )

  @Composable
  abstract fun CampusRunSummary(
    subtitle: String,
    enabled: Boolean,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  )

  @Composable
  abstract fun JwappSummary(
    subtitle: @Composable () -> Unit,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  )

  @Composable
  fun DetailsText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    style: TextStyle? = null,
  ) {
    DetailsText(
      text = AnnotatedString(text), modifier = modifier, color = color, fontSize = fontSize, fontWeight = fontWeight,
      lineHeight = lineHeight, textAlign = textAlign, maxLines = maxLines, softWrap = softWrap, overflow = overflow,
      style = style,
    )
  }

  @Composable
  abstract fun DetailsText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle? = null,
  )

  @Composable
  abstract fun detailsColor(secondary: Boolean = false): Color

  @Composable
  abstract fun gradeColor(gpa: String): Color

  @Composable
  abstract fun tableTextStyle(secondary: Boolean = false): TextStyle

  @Composable
  abstract fun TableDivider()

  @Composable
  abstract fun RunProgress(progress: Float)
}
