package ink.chyk.pass.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import ink.chyk.pass.resources.MR

@Composable
internal fun SchoolTitleLayout(modifier: Modifier, title: @Composable () -> Unit) {
  // 学校标题
  BoxWithConstraints(Modifier.fillMaxWidth().then(modifier)) {
    if (maxWidth < 280.dp) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SchoolLogo()
        title()
      }
    } else {
      Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SchoolLogo()
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { title() }
      }
    }
  }
}

@Composable
private fun SchoolLogo() {
  Image(
    painter = painterResource(
      // 根据白天 / 黑夜模式选择不同的图标
      if (isSystemInDarkTheme()) MR.images.logo_white else MR.images.logo_black,
    ),
    contentDescription = "School Logo",
    modifier = Modifier.height(32.dp),
    contentScale = ContentScale.Fit,
  )
}
