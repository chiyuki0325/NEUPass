package ink.chyk.pass.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun SchoolTitleMiuix(title: String) {
  SchoolTitleLayout(Modifier.padding(start = 8.dp, end = 8.dp, bottom = 16.dp)) {
    Text(title, style = MiuixTheme.textStyles.title2)
  }
}
