package ink.chyk.pass.features.others

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun RequestErrorMiuixContent(isConnected: Boolean, onRetry: () -> Unit) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { padding ->
    Box(Modifier.fillMaxSize().padding(padding).padding(16.dp), contentAlignment = Alignment.Center) {
      Column(
        Modifier.widthIn(max = 360.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Image(
            painter = painterResource(MR.images.no_internet),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
          )
          Text(stringResource(MR.strings.request_failed_title), style = MiuixTheme.textStyles.title2)
        }
        Text(
          stringResource(MR.strings.request_failed_content),
          color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
          textAlign = TextAlign.Center,
        )
        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(12.dp)) {
          Image(
            painterResource(MR.images.potato_server),
            contentDescription = "土豆服务器",
            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
          )
        }
        TextButton(
          text = stringResource(MR.strings.retry),
          onClick = onRetry,
          enabled = isConnected,
          colors = ButtonDefaults.textButtonColorsPrimary(),
        )
      }
    }
  }
}
