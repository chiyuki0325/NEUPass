package ink.chyk.pass.features.courses

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.BackgroundCard
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun CoursePanel(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> BackgroundCard(modifier, content)
    UiStyle.MIUIX -> MiuixCard(modifier, insideMargin = PaddingValues(0.dp), content = content)
  }
}

@Composable
internal fun CourseIconButton(
  icon: ImageResource,
  description: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  keepDisabledTint: Boolean = false,
) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> IconButton(
      onClick = onClick,
      enabled = enabled,
      modifier = modifier,
      colors = if (keepDisabledTint) {
        IconButtonDefaults.iconButtonColors(disabledContentColor = LocalContentColor.current)
      } else {
        IconButtonDefaults.iconButtonColors()
      },
    ) {
      Icon(painterResource(icon), description)
    }
    UiStyle.MIUIX -> MiuixIconButton(
      onClick = onClick,
      enabled = enabled,
      modifier = modifier,
      minWidth = 40.dp,
      minHeight = 48.dp,
    ) {
      val tint = if (enabled || keepDisabledTint) MiuixTheme.colorScheme.onSurface
      else MiuixTheme.colorScheme.disabledOnSurface
      MiuixIcon(painterResource(icon), description, tint = tint)
    }
  }
}

@Composable
internal fun CourseActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  primary: Boolean = false,
) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> if (primary) {
      Button(onClick, modifier, enabled) { Text(text) }
    } else {
      TextButton(onClick, modifier, enabled) { Text(text) }
    }
    UiStyle.MIUIX -> MiuixTextButton(
      text = text,
      onClick = onClick,
      modifier = modifier,
      enabled = enabled,
      colors = if (primary) MiuixButtonDefaults.textButtonColorsPrimary()
      else MiuixButtonDefaults.textButtonColors(),
    )
  }
}

@Composable
internal fun CourseItemText(
  text: String,
  modifier: Modifier = Modifier,
  style: TextStyle? = null,
  color: Color = Color.Unspecified,
  fontFamily: FontFamily? = null,
  fontWeight: FontWeight? = null,
  maxLines: Int = Int.MAX_VALUE,
  overflow: TextOverflow = TextOverflow.Clip,
) {
  CourseItemText(AnnotatedString(text), modifier, style, color, fontFamily, fontWeight, maxLines, overflow)
}

@Composable
internal fun CourseItemText(
  text: AnnotatedString,
  modifier: Modifier = Modifier,
  style: TextStyle? = null,
  color: Color = Color.Unspecified,
  fontFamily: FontFamily? = null,
  fontWeight: FontWeight? = null,
  maxLines: Int = Int.MAX_VALUE,
  overflow: TextOverflow = TextOverflow.Clip,
) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> Text(
      text = text, modifier = modifier, color = color, fontFamily = fontFamily,
      fontWeight = fontWeight, maxLines = maxLines, overflow = overflow,
      style = style ?: androidx.compose.material3.LocalTextStyle.current,
    )
    UiStyle.MIUIX -> MiuixText(
      text = text, modifier = modifier, color = color, fontFamily = fontFamily,
      fontWeight = fontWeight, maxLines = maxLines, overflow = overflow,
      style = if (style == null) MiuixTheme.textStyles.body2 else MiuixTheme.textStyles.body2.merge(style),
    )
  }
}
