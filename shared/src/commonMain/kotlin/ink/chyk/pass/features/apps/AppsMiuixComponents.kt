package ink.chyk.pass.features.apps

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.resources.MR
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.ArrowRight
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val LocalAppDetailsTextStyle = staticCompositionLocalOf<TextStyle?> { null }

internal object AppsMiuixComponents : AppsComponents() {
  @Composable
  override fun ECardSummary(
    subtitle: String,
    loading: Boolean,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppSummaryCard(details) {
      ArrowPreference(
        title = stringResource(MR.strings.ecard),
        summary = if (loading && details == null) stringResource(MR.strings.loading) else subtitle,
        startAction = { SummaryIcon(MR.images.ic_fluent_wallet_credit_card_24_regular) },
        onClick = onOpen,
      )
    }
  }

  @Composable
  override fun GatewaySummary(
    status: String,
    isOnline: Boolean?,
    enabled: Boolean,
    onToggle: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppSummaryCard(details?.let { content ->
      { CompositionLocalProvider(LocalAppDetailsTextStyle provides MiuixTheme.textStyles.footnote1, content = content) }
    }) {
      BasicComponent(
        title = stringResource(MR.strings.ip_gateway),
        summary = if (enabled && isOnline == false) stringResource(MR.strings.gateway_disconnected) else status,
        startAction = { SummaryIcon(MR.images.ic_fluent_desktop_signal_24_regular) },
        endActions = {
          // 网关按钮会改变连接状态，只有按到按钮才执行。
          TextButton(
            text = stringResource(if (isOnline == true) MR.strings.gateway_disconnect else MR.strings.gateway_connect),
            onClick = onToggle,
            enabled = enabled,
            modifier = Modifier.widthIn(min = 64.dp),
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            textStyle = MiuixTheme.textStyles.body2,
          )
        },
      )
    }
  }

  @Composable
  override fun CampusRunSummary(
    subtitle: String,
    enabled: Boolean,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppSummaryCard(details) {
      ArrowPreference(
        title = stringResource(MR.strings.campus_run),
        summary = subtitle,
        startAction = { SummaryIcon(MR.images.ic_fluent_run_48_regular) },
        onClick = onOpen,
        enabled = enabled,
      )
    }
  }

  @Composable
  override fun JwappSummary(
    subtitle: @Composable () -> Unit,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppSummaryCard(details) {
      // 原生箭头行的摘要只接收字符串，绩点和排名需要同一列内保留富文本和换行。
      BasicComponent(
        startAction = { SummaryIcon(MR.images.ic_fluent_hat_graduation_48_regular) },
        endActions = {
          val arrowScale = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
          Icon(
            MiuixIcons.Basic.ArrowRight,
            contentDescription = null,
            modifier = Modifier.size(10.dp, 16.dp).scale(scaleX = arrowScale, scaleY = 1f),
            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
          )
        },
        onClick = onOpen,
      ) {
        Text(stringResource(MR.strings.jwapp), style = MiuixTheme.textStyles.headline1)
        val subtitleStyle = MiuixTheme.textStyles.body2.copy(color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
        CompositionLocalProvider(LocalAppDetailsTextStyle provides subtitleStyle, content = subtitle)
      }
    }
  }

  @Composable
  override fun DetailsText(
    text: AnnotatedString,
    modifier: Modifier,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    lineHeight: TextUnit,
    textAlign: TextAlign?,
    maxLines: Int,
    softWrap: Boolean,
    overflow: TextOverflow,
    onTextLayout: (TextLayoutResult) -> Unit,
    style: TextStyle?,
  ) {
    Text(
      text = text, modifier = modifier, color = color, fontSize = fontSize, fontWeight = fontWeight,
      lineHeight = lineHeight, textAlign = textAlign, maxLines = maxLines, softWrap = softWrap, overflow = overflow,
      onTextLayout = onTextLayout, style = style ?: LocalAppDetailsTextStyle.current ?: MiuixTheme.textStyles.main,
    )
  }

  @Composable
  override fun detailsColor(secondary: Boolean): Color =
    with(MiuixTheme.colorScheme) { if (secondary) onSurfaceVariantSummary else onSurfaceContainer }

  @Composable
  override fun gradeColor(gpa: String): Color = with(MiuixTheme.colorScheme) {
    val dark = surface.luminance() < 0.5f
    when (gpa.firstOrNull()) {
      '4' -> if (dark) Color(0xFF91D88C) else Color(0xFF256B2C)
      '3' -> if (dark) Color(0xFFFFB86A) else Color(0xFF8B5000)
      '1', '2' -> error
      else -> onSurfaceContainer
    }
  }

  @Composable
  override fun tableTextStyle(secondary: Boolean): TextStyle =
    with(MiuixTheme.textStyles) { if (secondary) footnote1 else body2 }

  @Composable
  override fun TableDivider() { HorizontalDivider() }

  @Composable
  override fun RunProgress(progress: Float) { CircularProgressIndicator(progress = progress, size = 36.dp) }
}

@Composable
private fun AppSummaryCard(details: (@Composable () -> Unit)?, header: @Composable () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth().animateContentSize(),
    insideMargin = PaddingValues(0.dp),
  ) {
    header()
    if (details != null) {
      Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
        details()
      }
    }
  }
}

@Composable
private fun SummaryIcon(icon: ImageResource) {
  // 图标与标题和摘要组成的两行等高；摘要换行时仍沿用同一列宽。
  Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(36.dp))
}
