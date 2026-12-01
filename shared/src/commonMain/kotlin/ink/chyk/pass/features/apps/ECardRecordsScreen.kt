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
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.api.ecard.ECardWallet
import ink.chyk.pass.components.BackNavigationBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ECardRecordsScreen(
  viewModel: ECardRecordsViewModel,
  innerPadding: PaddingValues,
  onBack: () -> Unit,
) {
  val state by viewModel.state.collectAsState()
  val listState = key(state.wallet) { rememberLazyListState() }
  LaunchedEffect(listState, state.isLoading, state.failed, state.hasMore, state.records.size) {
    if (state.isLoading || state.failed || !state.hasMore) return@LaunchedEffect
    snapshotFlow {
      val layout = listState.layoutInfo
      layout.visibleItemsInfo.lastOrNull()?.index == layout.totalItemsCount - 1
    }.collect { atBottom ->
      if (atBottom) viewModel.loadMore()
    }
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ECardRecordsMaterialContent(
      state, listState, innerPadding, onBack, viewModel::selectWallet, viewModel::loadMore,
    )
    UiStyle.MIUIX -> ECardRecordsMiuixContent(
      state, listState, innerPadding, onBack, viewModel::selectWallet, viewModel::loadMore,
    )
  }
}

@Composable
private fun ECardRecordsMaterialContent(
  state: ECardRecordsState,
  listState: LazyListState,
  innerPadding: PaddingValues,
  onBack: () -> Unit,
  onSelectWallet: (ECardWallet) -> Unit,
  onRetry: () -> Unit,
) {
  Column(
    Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Spacer(Modifier.height(24.dp))
    BackNavigationBar(onBack = onBack, title = stringResource(MR.strings.ecard_records))
    PrimaryTabRow(selectedTabIndex = state.wallet.ordinal) {
      ECardWallet.entries.forEach { wallet ->
        Tab(
          selected = state.wallet == wallet,
          onClick = { onSelectWallet(wallet) },
          text = { Text(walletLabel(wallet)) },
        )
      }
    }

    ECardTableContainer(Modifier.weight(1f)) {
      ECardRecordsList(AppsMaterialComponents, state, listState, Modifier.weight(1f)) {
        when {
          state.isLoading -> CircularProgressIndicator()
          state.failed -> {
            Text(stringResource(MR.strings.ecard_records_failed))
            TextButton(onClick = onRetry) {
              Text(stringResource(MR.strings.retry))
            }
          }
          state.records.isEmpty() -> Text(stringResource(MR.strings.ecard_records_empty))
          !state.hasMore -> Text(
            stringResource(MR.strings.ecard_records_end),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ECardRecordsMiuixContent(
  state: ECardRecordsState,
  listState: LazyListState,
  innerPadding: PaddingValues,
  onBack: () -> Unit,
  onSelectWallet: (ECardWallet) -> Unit,
  onRetry: () -> Unit,
) {
  MiuixScaffold(
    modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = { MiuixPageTopBar(stringResource(MR.strings.ecard_records), onBack) },
  ) { padding ->
    Column(
      Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MiuixTabRow(
        tabs = ECardWallet.entries.map { walletLabel(it) },
        selectedTabIndex = state.wallet.ordinal,
        onTabSelected = { onSelectWallet(ECardWallet.entries[it]) },
      )
      MiuixCard(Modifier.fillMaxWidth().weight(1f)) {
        ECardRecordsList(AppsMiuixComponents, state, listState, Modifier.weight(1f)) {
          when {
            state.isLoading -> MiuixCircularProgressIndicator()
            state.failed -> {
              MiuixText(stringResource(MR.strings.ecard_records_failed))
              MiuixTextButton(stringResource(MR.strings.retry), onClick = onRetry)
            }
            state.records.isEmpty() -> MiuixText(stringResource(MR.strings.ecard_records_empty))
            !state.hasMore -> MiuixText(
              stringResource(MR.strings.ecard_records_end),
              color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun walletLabel(wallet: ECardWallet): String =
  stringResource(if (wallet == ECardWallet.MAIN) MR.strings.ecard_main_wallet else MR.strings.ecard_subsidy_wallet)

@Composable
private fun ECardRecordsList(
  components: AppsComponents,
  state: ECardRecordsState,
  listState: LazyListState,
  modifier: Modifier,
  footer: @Composable () -> Unit,
) {
  ECardTableHeader(components)
  LazyColumn(
    state = listState,
    modifier = modifier,
    contentPadding = PaddingValues(vertical = 8.dp),
  ) {
    items(state.records) { record ->
      ECardTableRecord(components, record)
    }
    item {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = { footer() },
      )
    }
  }
}
