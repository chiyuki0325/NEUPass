package ink.chyk.pass.features.apps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.api.CampusApp
import ink.chyk.pass.components.BackNavigationBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import kotlinx.serialization.ExperimentalSerializationApi
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalSerializationApi::class)
@Composable
fun MoreAppsScreen(
  viewModel: AppsViewModel,
  innerPadding: PaddingValues,
  onOpenCampusRun: (String) -> Unit,
  onBack: () -> Unit,
  onOpenJwapp: () -> Unit,
  onOpenECard: () -> Unit,
) {
  val appCardsOrder by viewModel.appCardsOrder.collectAsState()
  // 被隐藏的小程序应用卡片
  val hiddenCards = appCardsOrder.filterNot { it.second }.map { it.first }
  val listState = rememberLazyListState()
  val appCard: @Composable (AppsComponents, String, Modifier) -> Unit = { components, id, modifier ->
    AppCardImpl(components, id, viewModel, modifier, onOpenCampusRun, onOpenJwapp, onOpenECard)
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> MoreAppsMaterialContent(
      hiddenCards, AppLinks.links, listState, innerPadding, onBack, viewModel::openWebApp, appCard,
    )
    UiStyle.MIUIX -> MoreAppsMiuixContent(
      hiddenCards, AppLinks.links, listState, innerPadding, onBack, viewModel::openWebApp, appCard,
    )
  }
}

@Composable
private fun MoreAppsMaterialContent(
  hiddenCards: List<String>,
  links: List<AppLinks>,
  listState: LazyListState,
  innerPadding: PaddingValues,
  onBack: () -> Unit,
  onOpenWebApp: (CampusApp) -> Unit,
  appCard: @Composable (AppsComponents, String, Modifier) -> Unit,
) {
  val chunkedAppLinks = links.chunked(4)

  Column(
    Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Spacer(Modifier.height(24.dp))
    BackNavigationBar(
      onBack = onBack,
      title = stringResource(MR.strings.more_apps),
    )

    LazyColumn(state = listState) {
      appCardItems(hiddenCards) { id, modifier -> appCard(AppsMaterialComponents, id, modifier) }
      item { Spacer(Modifier.height(24.dp)) }
      item {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
          Text(
            stringResource(MR.strings.web_apps_vpn),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
      item { Spacer(Modifier.height(16.dp)) }
      items(chunkedAppLinks) { rowAppLinks ->
        Row(
          Modifier.fillMaxWidth().padding(horizontal = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          rowAppLinks.forEach { app ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              IconButton(
                onClick = { onOpenWebApp(app.app) },
                colors = IconButtonColors(
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  containerColor = MaterialTheme.colorScheme.primary,
                  disabledContentColor = MaterialTheme.colorScheme.onSecondary,
                  disabledContainerColor = MaterialTheme.colorScheme.secondary,
                ),
                modifier = Modifier.size(56.dp),
              ) {
                Icon(painterResource(app.icon), stringResource(app.name), Modifier.size(32.dp))
              }
              Spacer(Modifier.height(4.dp))
              Text(stringResource(app.name), style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun MoreAppsMiuixContent(
  hiddenCards: List<String>,
  links: List<AppLinks>,
  listState: LazyListState,
  innerPadding: PaddingValues,
  onBack: () -> Unit,
  onOpenWebApp: (CampusApp) -> Unit,
  appCard: @Composable (AppsComponents, String, Modifier) -> Unit,
) {
  MiuixScaffold(
    modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = { MiuixPageTopBar(stringResource(MR.strings.more_apps), onBack) },
  ) { padding ->
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
    ) {
      appCardItems(hiddenCards, spaceBeforeFirst = false) { id, modifier ->
        appCard(AppsMiuixComponents, id, modifier)
      }
      item("web-apps") {
        if (hiddenCards.isNotEmpty()) Spacer(Modifier.height(16.dp))
        MiuixText(
          text = stringResource(MR.strings.web_apps_vpn),
          style = MiuixTheme.textStyles.footnote1,
          color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
          modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
        )
        MiuixCard(Modifier.fillMaxWidth()) {
          links.forEach { app ->
            ArrowPreference(
              title = stringResource(app.name),
              startAction = { MiuixIcon(painterResource(app.icon), null, Modifier.size(24.dp)) },
              onClick = { onOpenWebApp(app.app) },
            )
          }
        }
      }
    }
  }
}
