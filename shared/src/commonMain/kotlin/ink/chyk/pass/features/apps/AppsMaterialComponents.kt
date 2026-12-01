package ink.chyk.pass.features.apps

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.shimmerContent
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.success
import ink.chyk.pass.ui.warning

internal object AppsMaterialComponents : AppsComponents() {
  @Composable
  override fun ECardSummary(
    subtitle: String,
    loading: Boolean,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppCard(
      icon = MR.images.ic_fluent_wallet_credit_card_24_regular,
      title = stringResource(MR.strings.ecard),
      subtitleContent = {
        DetailsText(
          subtitle,
          modifier = Modifier.shimmerContent(isLoading = loading, durationMillis = 1000, sweepWidth = 1.5f),
        )
      },
      jumpButtonIcon = MR.images.ic_fluent_chevron_right_20_filled,
      jumpButtonClick = onOpen,
    ) {
      if (details != null) {
        Spacer(Modifier.height(12.dp))
        details()
      }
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
    AppCard(
      icon = MR.images.ic_fluent_desktop_signal_24_regular,
      title = stringResource(MR.strings.ip_gateway),
      subtitle = status,
      jumpButtonIcon = if (isOnline == true) MR.images.ic_fluent_link_dismiss_24_filled
      else MR.images.ic_fluent_link_add_24_filled,
      jumpButtonClick = onToggle,
      jumpButtonEnabled = enabled,
    ) {
      if (details != null) {
        Spacer(Modifier.height(8.dp))
        ProvideTextStyle(LocalTextStyle.current.copy(fontSize = 15.sp), content = details)
      }
    }
  }

  @Composable
  override fun CampusRunSummary(
    subtitle: String,
    enabled: Boolean,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppCard(
      icon = MR.images.ic_fluent_run_48_regular,
      title = stringResource(MR.strings.campus_run),
      subtitle = subtitle,
      // 还在 go 还在 go
      jumpButtonIcon = MR.images.ic_golang,
      jumpButtonEnabled = enabled,
      jumpButtonClick = onOpen,
    ) {
      if (details != null) {
        Spacer(Modifier.height(8.dp))
        details()
      }
    }
  }

  @Composable
  override fun JwappSummary(
    subtitle: @Composable () -> Unit,
    onOpen: () -> Unit,
    details: (@Composable () -> Unit)?,
  ) {
    AppCard(
      icon = MR.images.ic_fluent_hat_graduation_48_regular,
      title = stringResource(MR.strings.jwapp),
      subtitleContent = subtitle,
      jumpButtonIcon = MR.images.ic_fluent_home_more_48_regular,
      jumpButtonClick = onOpen,
    ) {
      if (details != null) {
        Spacer(Modifier.height(8.dp))
        details()
      }
    }
  }

  @Composable
  private fun AppCard(
    icon: ImageResource,
    title: String,
    subtitle: String = "",
    jumpButtonEnabled: Boolean = true,
    jumpButtonIcon: ImageResource,
    jumpButtonClick: () -> Unit,
    subtitleContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
  ) {
    val colors = MaterialTheme.colorScheme
    Card(
      colors = if (isSystemInDarkTheme()) CardDefaults.cardColors()
      else CardDefaults.cardColors(containerColor = colors.surfaceContainer),
      modifier = Modifier.animateContentSize(),
    ) {
      Column(Modifier.padding(16.dp).fillMaxWidth()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // 应用图标
          Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(48.dp))
          Column(Modifier.weight(1f)) {
            // 应用标题
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            // 第二行 下面的灰字
            if (subtitleContent != null) {
              ProvideTextStyle(MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, fontSize = 15.sp)) {
                subtitleContent()
              }
            } else {
              Text(
                subtitle,
                color = colors.onSurface,
                fontSize = 15.sp,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          key(jumpButtonEnabled) {
            IconButton(
              enabled = jumpButtonEnabled,
              onClick = jumpButtonClick,
              colors = IconButtonColors(
                contentColor = colors.onPrimary,
                containerColor = colors.primary,
                disabledContentColor = colors.onSecondary,
                disabledContainerColor = colors.secondary,
              ),
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                painterResource(jumpButtonIcon),
                contentDescription = title,
                modifier = Modifier.size(32.dp),
              )
            }
          }
          // 第一行结束
        }
        // 第二行开始为各个应用的内容
        content()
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
      onTextLayout = onTextLayout, style = style ?: LocalTextStyle.current,
    )
  }

  @Composable
  override fun detailsColor(secondary: Boolean): Color =
    with(MaterialTheme.colorScheme) { if (secondary) onSurfaceVariant else onSurface }

  @Composable
  override fun gradeColor(gpa: String): Color = with(MaterialTheme.colorScheme) {
    when (gpa.firstOrNull()) {
      '4' -> success
      '3' -> warning
      '1', '2' -> error
      else -> onSurface
    }
  }

  @Composable
  override fun tableTextStyle(secondary: Boolean): TextStyle =
    with(MaterialTheme.typography) { if (secondary) bodySmall else bodyMedium }

  @Composable
  override fun TableDivider() { HorizontalDivider() }

  @Composable
  override fun RunProgress(progress: Float) { CircularProgressIndicator(progress = { progress }) }
}
