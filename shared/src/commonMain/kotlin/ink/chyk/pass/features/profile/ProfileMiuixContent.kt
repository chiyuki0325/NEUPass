package ink.chyk.pass.features.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.TextSkeleton
import ink.chyk.pass.components.shimmerContent
import ink.chyk.pass.resources.MR
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ProfileMiuixContent(
  state: ProfileUiState,
  actions: ProfileActions,
  header: ProfileHeaderState,
  listState: LazyListState,
  innerPadding: PaddingValues,
) {
  Surface(Modifier.fillMaxSize().padding(innerPadding), color = MiuixTheme.colorScheme.surface) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = actions.onRefresh,
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
        refreshTexts = emptyList(),
      ) {
        LazyColumn(
          state = listState,
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item("header") {
            ProfileHeaderMiuixContent(header)
          }
          item("balances") {
            Card(Modifier.fillMaxWidth()) {
              ProfileMiuixBalance(
                MR.images.ic_fluent_contact_card_24_regular,
                stringResource(MR.strings.campus_card),
                state.cardBalance,
                state.cardBalanceCached,
              )
              ProfileMiuixBalance(
                MR.images.ic_fluent_desktop_signal_24_regular,
                stringResource(MR.strings.network),
                state.netBalance,
                state.netBalanceCached,
              )
              ProfileMiuixArrow(
                MR.images.ic_fluent_payment_24_regular,
                stringResource(MR.strings.recharge),
                onClick = actions.onRecharge,
                enabled = state.loadComplete,
              )
            }
          }
          item("actions") {
            Card(Modifier.fillMaxWidth()) {
              ProfileMiuixArrow(
                MR.images.ic_fluent_calendar_24_regular,
                stringResource(MR.strings.export_courses),
                onClick = actions.onExportCourses,
              )
              ProfileMiuixArrow(
                MR.images.ic_fluent_person_swap_24_regular,
                stringResource(MR.strings.logout_account),
                onClick = actions.onLogout,
              )
              ProfileMiuixArrow(
                MR.images.ic_fluent_settings_24_regular,
                stringResource(MR.strings.settings),
                onClick = actions.onOpenSettings,
              )
              ProfileMiuixArrow(
                MR.images.ic_fluent_book_information_24_regular,
                stringResource(MR.strings.about),
                onClick = actions.onAbout,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileMiuixBalance(icon: ImageResource, title: String, balance: String, cached: Boolean) {
  BasicComponent(
    title = title,
    startAction = { ProfileMiuixIcon(icon) },
    bottomAction = {
      val style = MiuixTheme.textStyles.body2
      if (balance.isEmpty()) {
        TextSkeleton(style = style, widthFraction = 0.4f)
      } else {
        Text(
          text = balance,
          style = style,
          color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
          modifier = Modifier.shimmerContent(isLoading = cached, durationMillis = 1000, sweepWidth = 1.5f),
        )
      }
    },
  )
}

@Composable
internal fun ProfileMiuixArrow(icon: ImageResource, title: String, onClick: () -> Unit, enabled: Boolean = true) {
  ArrowPreference(
    title = title,
    startAction = { ProfileMiuixIcon(icon) },
    onClick = onClick,
    enabled = enabled,
  )
}

@Composable
private fun ProfileMiuixIcon(icon: ImageResource) {
  Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
}
