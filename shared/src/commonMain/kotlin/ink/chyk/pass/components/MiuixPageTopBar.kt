package ink.chyk.pass.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixPageTopBar(
  title: String,
  onBack: (() -> Unit)? = null,
  color: Color = MiuixTheme.colorScheme.surface,
  titleColor: Color = MiuixTheme.colorScheme.onSurface,
  defaultWindowInsetsPadding: Boolean = true,
  actions: @Composable RowScope.() -> Unit = {},
) {
  SmallTopAppBar(
    title = title,
    color = color,
    titleColor = titleColor,
    defaultWindowInsetsPadding = defaultWindowInsetsPadding,
    navigationIconPadding = 4.dp,
    navigationIcon = {
      if (onBack != null) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
          Icon(
            painterResource(MR.images.ic_fluent_chevron_left_20_filled),
            stringResource(MR.strings.license_back),
            // Fluent 的路径中心略偏左，图形在点击区域内对齐时需要补偿这段留白。
            modifier = Modifier.size(20.dp).offset(x = 1.dp),
            tint = titleColor,
          )
        }
      }
    },
    actions = actions,
  )
}
