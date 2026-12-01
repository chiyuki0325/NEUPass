package ink.chyk.pass.features.apps

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.DialogTitle
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import kotlinx.serialization.ExperimentalSerializationApi
import sh.calvin.reorderable.*
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@ExperimentalSerializationApi
@Composable
internal fun SortAppsDialog(
  viewModel: AppsViewModel,
  onDismiss: () -> Unit,
) {
  // github.com/Calvin-LL/Reorderable
  var list by remember { mutableStateOf(viewModel.getAppCardsOrder()) }
  val listState = rememberLazyListState()
  val reorderState = rememberReorderableLazyListState(listState) { from, to ->
    list = list.toMutableList().apply {
      add(to.index, removeAt(from.index))
    }
    viewModel.setAppCardsOrder(list)
  }
  val onSetEnabled: (String, Boolean) -> Unit = { id, newEnabled ->
    list = list.toMutableList().apply {
      val index = indexOfFirst { it.first == id }
      if (index != -1) {
        this[index] = id to newEnabled
      }
    }
    viewModel.setAppCardsOrder(list)
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> SortAppsMaterialContent(list, listState, reorderState, onSetEnabled, onDismiss)
    UiStyle.MIUIX -> SortAppsMiuixContent(list, listState, reorderState, onSetEnabled, onDismiss)
  }
}

@Composable
private fun SortAppsMaterialContent(
  list: List<Pair<String, Boolean>>,
  listState: LazyListState,
  reorderState: ReorderableLazyListState,
  onSetEnabled: (String, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      shape = RoundedCornerShape(16.dp),
    ) {
      Column(Modifier.padding(16.dp).clip(RoundedCornerShape(8.dp))) {
        DialogTitle(
          MR.images.ic_fluent_arrow_sort_24_regular,
          stringResource(MR.strings.sort_apps),
        )
        Spacer(Modifier.height(16.dp))
        SortAppsList(list, listState, reorderState) { id, enabled, isDragging, handle ->
          val elevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)
          Surface(
            shadowElevation = elevation,
            modifier = Modifier.fillMaxWidth(),
            color = Color.Transparent,
            shape = RoundedCornerShape(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = handle,
              // .padding(8.dp)
            ) {
              Checkbox(checked = enabled, onCheckedChange = { onSetEnabled(id, it) })
              Icon(painterResource(appIcon(id)), null, Modifier.size(24.dp))
              Text(appName(id))
            }
          }
        }
        Spacer(Modifier.height(8.dp))

        // 提示文字
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(stringResource(MR.strings.reorder_details_1), style = MaterialTheme.typography.bodyMedium)
          Text(stringResource(MR.strings.reorder_details_2), style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
          Text(stringResource(MR.strings.done))
        }
      }
    }
  }
}

@Composable
private fun SortAppsMiuixContent(
  list: List<Pair<String, Boolean>>,
  listState: LazyListState,
  reorderState: ReorderableLazyListState,
  onSetEnabled: (String, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  WindowDialog(show = true, title = stringResource(MR.strings.sort_apps), onDismissRequest = onDismiss) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      SortAppsList(list, listState, reorderState, Modifier.weight(1f, fill = false)) { id, enabled, _, handle ->
        MiuixCard(Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            MiuixCheckbox(
              state = if (enabled) ToggleableState.On else ToggleableState.Off,
              onClick = { onSetEnabled(id, !enabled) },
            )
            MiuixIcon(painterResource(appIcon(id)), null, Modifier.size(24.dp))
            MiuixText(appName(id), modifier = Modifier.weight(1f))
            MiuixIcon(
              painterResource(MR.images.ic_fluent_arrow_sort_24_regular),
              contentDescription = null,
              modifier = handle.size(32.dp).padding(6.dp),
            )
          }
        }
      }
      Column {
        MiuixText(stringResource(MR.strings.reorder_details_1), style = MiuixTheme.textStyles.footnote1)
        MiuixText(stringResource(MR.strings.reorder_details_2), style = MiuixTheme.textStyles.footnote1)
      }
      MiuixTextButton(
        text = stringResource(MR.strings.done),
        onClick = onDismiss,
        colors = MiuixButtonDefaults.textButtonColorsPrimary(),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun SortAppsList(
  list: List<Pair<String, Boolean>>,
  listState: LazyListState,
  reorderState: ReorderableLazyListState,
  modifier: Modifier = Modifier,
  row: @Composable (id: String, enabled: Boolean, isDragging: Boolean, handle: Modifier) -> Unit,
) {
  LazyColumn(
    state = listState,
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(list, key = { it.first }) { (id, enabled) ->
      ReorderableItem(reorderState, key = id) { isDragging ->
        row(id, enabled, isDragging, Modifier.draggableHandle())
      }
    }
  }
}

@Composable
private fun appName(appId: String): String = when (appId) {
  "campus_run" -> stringResource(MR.strings.campus_run)
  "jwapp" -> stringResource(MR.strings.jwapp)
  "ecard" -> stringResource(MR.strings.ecard)
  "mail_box" -> stringResource(MR.strings.student_mailbox)
  "ip_gateway" -> stringResource(MR.strings.ip_gateway)
  else -> ""
}

private fun appIcon(appId: String): ImageResource = when (appId) {
  "campus_run" -> MR.images.ic_fluent_run_48_regular
  "jwapp" -> MR.images.ic_fluent_hat_graduation_48_regular
  "ecard" -> MR.images.ic_fluent_wallet_credit_card_24_regular
  "mail_box" -> MR.images.ic_fluent_mail_48_regular
  "ip_gateway" -> MR.images.ic_fluent_desktop_signal_24_regular
  else -> MR.images.ic_fluent_arrow_sort_24_regular
}
