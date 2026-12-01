package ink.chyk.pass.features.apps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import kotlinx.coroutines.*
import kotlinx.serialization.*
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@ExperimentalSerializationApi
@Composable
fun AppsScreen(
  viewModel: AppsViewModel,
  innerPadding: PaddingValues,
  onOpenCampusRun: (String) -> Unit,
  onOpenJwapp: () -> Unit,
  onMoreApps: () -> Unit,
  onOpenECard: () -> Unit,
) {
  val appCardsOrder by viewModel.appCardsOrder.collectAsState()
  var showSortAppsDialog by remember { mutableStateOf(false) }
  var isRefreshing by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  val onRefresh: () -> Unit = {
    isRefreshing = true
    scope.launch {
      val backgroundJobs = mutableListOf<Deferred<Any>>()
      if (appCardsOrder.contains("campus_run" to true)) {
        viewModel.campusRun.refreshCampusRun()
      }
      if (appCardsOrder.contains("ip_gateway" to true)) {
        backgroundJobs.add(async { viewModel.ipgw.refreshIpGateway() })
      }
      if (appCardsOrder.contains("jwapp" to true)) {
        viewModel.jwapp.refreshJwapp()
      }
      if (appCardsOrder.contains("ecard" to true)) {
        viewModel.ecard.refresh()
      }
      isRefreshing = false
      backgroundJobs.awaitAll()
    }
  }
  val onSort = { showSortAppsDialog = true }
  val listState = rememberLazyListState()
  val visibleCards = appCardsOrder.filter { it.second }.map { it.first }
  val appCard: @Composable (AppsComponents, String, Modifier) -> Unit = { components, id, modifier ->
    AppCardImpl(components, id, viewModel, modifier, onOpenCampusRun, onOpenJwapp, onOpenECard)
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> AppsMaterialContent(
      visibleCards, listState, innerPadding, isRefreshing, onRefresh, onSort, onMoreApps, appCard,
    )
    UiStyle.MIUIX -> AppsMiuixContent(
      visibleCards, listState, innerPadding, isRefreshing, onRefresh, onSort, onMoreApps, appCard,
    )
  }

  if (showSortAppsDialog) {
    SortAppsDialog(viewModel, onDismiss = { showSortAppsDialog = false })
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppsMaterialContent(
  visibleCards: List<String>,
  listState: LazyListState,
  innerPadding: PaddingValues,
  isRefreshing: Boolean,
  onRefresh: () -> Unit,
  onSort: () -> Unit,
  onMoreApps: () -> Unit,
  appCard: @Composable (AppsComponents, String, Modifier) -> Unit,
) {
  PullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier
      .fillMaxSize()
      .padding(innerPadding)
      .padding(start = 16.dp, top = 16.dp, end = 16.dp),
  ) {
    LazyColumn(state = listState, modifier = Modifier.fillMaxHeight()) {
      item("header") {
        AppsMaterialHeader(onSort)
      }
      appCardItems(visibleCards) { id, modifier -> appCard(AppsMaterialComponents, id, modifier) }

      item("footer") {
        Spacer(modifier = Modifier.height(4.dp))
        TextButton(
          onClick = onMoreApps,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(MR.strings.more))
        }
      }
    }
  }
}

@Composable
private fun AppsMiuixContent(
  visibleCards: List<String>,
  listState: LazyListState,
  innerPadding: PaddingValues,
  isRefreshing: Boolean,
  onRefresh: () -> Unit,
  onSort: () -> Unit,
  onMoreApps: () -> Unit,
  appCard: @Composable (AppsComponents, String, Modifier) -> Unit,
) {
  MiuixScaffold(
    modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      MiuixPageTopBar(stringResource(MR.strings.apps_center)) {
        MiuixIconButton(onClick = onSort) {
          MiuixIcon(
            painterResource(MR.images.ic_fluent_arrow_sort_24_regular),
            stringResource(MR.strings.sort_apps),
          )
        }
      }
    },
  ) { padding ->
    MiuixPullToRefresh(
      isRefreshing = isRefreshing,
      onRefresh = onRefresh,
      modifier = Modifier.fillMaxSize().padding(padding),
      refreshTexts = emptyList(),
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
      ) {
        appCardItems(visibleCards, spaceBeforeFirst = false) { id, modifier ->
          appCard(AppsMiuixComponents, id, modifier)
        }
        item("footer") {
          if (visibleCards.isNotEmpty()) Spacer(Modifier.height(16.dp))
          MiuixTextButton(
            text = stringResource(MR.strings.more),
            onClick = onMoreApps,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

internal fun LazyListScope.appCardItems(
  ids: List<String>,
  spaceBeforeFirst: Boolean = true,
  appCard: @Composable (String, Modifier) -> Unit,
) {
  itemsIndexed(ids, key = { _, id -> id }) { index, id ->
    if (index != 0 || spaceBeforeFirst) Spacer(Modifier.height(16.dp))
    appCard(id, Modifier.animateItem())
  }
}

@ExperimentalSerializationApi
@Composable
internal fun AppCardImpl(
  components: AppsComponents,
  key: String,
  viewModel: AppsViewModel,
  modifier: Modifier,
  onOpenCampusRun: (String) -> Unit,
  onOpenJwapp: () -> Unit,
  onOpenECard: () -> Unit,
) {
  Box(modifier) {
    when (key) {
      "campus_run" -> CampusRunCard(components, viewModel.campusRun, onOpenCampusRun)
      "jwapp" -> JwappCard(components, viewModel.jwapp, onOpenJwapp)
      "ecard" -> ECardCard(components, viewModel.ecard, onOpenECard)
      // "mail_box" -> MailBoxCard(viewModel)
      "ip_gateway" -> IpGatewayCard(components, viewModel.ipgw)
    }
  }
}


@Composable
private fun AppsMaterialHeader(
  showSortAppsDialog: () -> Unit
) {
  // 顶部间距和标题
  Spacer(modifier = Modifier.height(32.dp))
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = stringResource(MR.strings.apps_center),
      style = MaterialTheme.typography.headlineLarge,
    )
    Spacer(modifier = Modifier.weight(1f))
    IconButton(
      onClick = showSortAppsDialog,
    ) {
      Icon(
        painter = painterResource(MR.images.ic_fluent_arrow_sort_24_regular),
        contentDescription = null,
      )
    }
  }
  Spacer(modifier = Modifier.height(16.dp))
}
