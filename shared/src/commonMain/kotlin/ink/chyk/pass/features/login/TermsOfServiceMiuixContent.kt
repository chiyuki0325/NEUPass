package ink.chyk.pass.features.login

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun TermsOfServiceMiuixContent(
  state: TermsOfServiceUiState,
  scrollState: ScrollState,
  onCheckedChange: (Int, Boolean) -> Unit,
  onAccept: () -> Unit,
) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { padding ->
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        Modifier.widthIn(max = 720.dp).fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(painterResource(MR.images.ic_fluent_book_information_24_regular), null, Modifier.size(24.dp))
          Text(stringResource(MR.strings.tos_title), style = MiuixTheme.textStyles.title2)
        }
        Text(stringResource(MR.strings.tos_read_carefully), style = MiuixTheme.textStyles.body1)
        Card(Modifier.fillMaxWidth().weight(1f)) {
          Text(
            stringResource(MR.strings.tos_v400),
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(16.dp),
            style = MiuixTheme.textStyles.body2,
          )
        }
        Column {
          TermsOfServiceConfirmations.forEachIndexed { index, label ->
            val checked = state.checked[index]
            Row(
              Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(checked, role = Role.Checkbox) { onCheckedChange(index, it) }
                .padding(horizontal = 8.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(state = ToggleableState(checked), onClick = null)
              Text(stringResource(label), modifier = Modifier.weight(1f), style = MiuixTheme.textStyles.body2)
            }
          }
        }
        TextButton(
          text = if (state.countdown == 0) stringResource(MR.strings.tos_confirm) else "${state.countdown}s",
          onClick = onAccept,
          modifier = Modifier.fillMaxWidth(),
          enabled = state.canAccept,
          colors = ButtonDefaults.textButtonColorsPrimary(),
        )
      }
    }
  }
}
