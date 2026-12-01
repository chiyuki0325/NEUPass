package ink.chyk.pass.features.apps

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.StringResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import ink.chyk.pass.web.CustomWebView
import ink.chyk.pass.web.rememberWebViewState
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun CampusRunningScreen(url: String?, onBack: () -> Unit) {
  val permissionGranted = url != null && rememberLocationPermissionGranted()
  val error = when {
    url == null -> CampusRunningError(MR.strings.args_error, MR.strings.args_error_content)
    !permissionGranted -> CampusRunningError(
      MR.strings.location_permission_required, MR.strings.location_permission_required_content,
    )
    else -> null
  }
  val webView = if (url != null && permissionGranted) {
    val webViewState = rememberWebViewState()
    val dark = SettingsRepository.campusRunningAlwaysDark || isSystemInDarkTheme()
    // 校园跑网页在两套 Scaffold 之间移动时保留 WebView 和其中的页面状态。
    val content = remember {
      movableContentOf<@Composable (Modifier) -> Unit, Modifier> { web, modifier -> web(modifier) }
    }
    val page: @Composable (Modifier) -> Unit = { modifier ->
      CustomWebView(
        url,
        state = webViewState,
        modifier = modifier,
        listenBack = false,
        finish = onBack,
        isDarkMode = dark,
      )
    }
    val display: @Composable (Modifier) -> Unit = { content(page, it) }
    display
  } else {
    null
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> CampusRunningMaterialContent(error, url == null, webView)
    UiStyle.MIUIX -> CampusRunningMiuixContent(error, onBack, webView)
  }
}

private data class CampusRunningError(val title: StringResource, val content: StringResource)

@Composable
private fun CampusRunningMaterialContent(
  error: CampusRunningError?,
  missingUrl: Boolean,
  webView: (@Composable (Modifier) -> Unit)?,
) {
  if (missingUrl && error != null) {
    CampusRunningMaterialErrorContent(error)
    return
  }
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { innerPadding ->
    val modifier = Modifier.padding(innerPadding)
    if (error != null) CampusRunningMaterialErrorContent(error, modifier)
    else webView?.invoke(modifier)
  }
}

@Composable
private fun CampusRunningMiuixContent(
  error: CampusRunningError?,
  onBack: () -> Unit,
  webView: (@Composable (Modifier) -> Unit)?,
) {
  MiuixScaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      if (error != null) MiuixPageTopBar(stringResource(MR.strings.campus_run), onBack)
    },
  ) { padding ->
    val modifier = Modifier.padding(padding)
    if (error != null) {
      CampusRunningErrorLayout(modifier) {
        MiuixText(stringResource(error.title), style = MiuixTheme.textStyles.headline2, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        MiuixText(stringResource(error.content), textAlign = TextAlign.Center)
      }
    } else {
      webView?.invoke(modifier)
    }
  }
}

@Composable
private fun CampusRunningMaterialErrorContent(
  error: CampusRunningError,
  modifier: Modifier = Modifier,
) {
  CampusRunningErrorLayout(modifier) {
    Text(stringResource(error.title), style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(4.dp))
    Text(stringResource(error.content), textAlign = TextAlign.Center)
  }
}

@Composable
private fun CampusRunningErrorLayout(
  modifier: Modifier,
  message: @Composable () -> Unit,
) {
  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Image(painterResource(MR.images.neko1), "Neko")
    Spacer(Modifier.height(32.dp))
    message()
  }
}

@Composable
expect fun rememberLocationPermissionGranted(): Boolean
