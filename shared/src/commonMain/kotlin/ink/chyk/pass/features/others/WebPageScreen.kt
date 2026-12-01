package ink.chyk.pass.features.others

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import ink.chyk.pass.web.CustomWebView
import ink.chyk.pass.web.rememberWebViewState
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold

@Composable
fun WebPageScreen(
  url: String,
  scripts: String? = null,
  cookies: String? = null,
  onBack: () -> Unit,
) {
  val state = rememberWebViewState()
  // 桌面可以从另一扇窗口切换风格；已打开的网页继续使用同一个 WebView。
  val page = remember { movableContentOf<@Composable () -> Unit> { it() } }
  val content: @Composable (PaddingValues) -> Unit = { innerPadding ->
    page {
      CustomWebView(
        url = url,
        state = state,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        finish = onBack,
        cookies = listOfNotNull(cookies),
        extraScripts = scripts,
      )
    }
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> WebPageMaterialContent(content)
    UiStyle.MIUIX -> WebPageMiuixContent(content)
  }
}

@Composable
private fun WebPageMaterialContent(content: @Composable (PaddingValues) -> Unit) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets(), content = content)
}

@Composable
private fun WebPageMiuixContent(content: @Composable (PaddingValues) -> Unit) {
  MiuixScaffold(contentWindowInsets = platformScaffoldContentWindowInsets(), content = content)
}
