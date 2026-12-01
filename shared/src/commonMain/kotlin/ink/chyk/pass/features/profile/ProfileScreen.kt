package ink.chyk.pass.features.profile

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.*
import ink.chyk.pass.features.others.RequestErrorScreen
import ink.chyk.pass.repositories.CacheResult
import ink.chyk.pass.repositories.CourseRepository
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.utils.AppLog
import kotlinx.coroutines.*

@Composable
fun ProfileScreen(
  viewModel: ProfileViewModel,
  innerPadding: PaddingValues,
  onLogout: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenLicenses: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val exportFailed = stringResource(MR.strings.export_failed)
  val cardBalanceResult by viewModel.cardBalance.collectAsState()
  val netBalanceResult by viewModel.netBalance.collectAsState()
  val cardBalance = cardBalanceResult?.value
  val netBalance = netBalanceResult?.value
  val netBalanceFloat = netBalance?.valueString?.toFloatOrNull()

  val loadingState by viewModel.loadingState.collectAsState()

  val showLogoutDialog = remember { mutableStateOf(false) }
  val showAboutDialog = remember { mutableStateOf(false) }
  val showUploadAvatarDialog = remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.refreshUserInfo()
  }

  if (loadingState == LoadingState.FAILED) {
    val networkAvailability = rememberNetworkAvailability()
    var observedOffline by remember { mutableStateOf(false) }
    var retriedAfterRecovery by remember { mutableStateOf(false) }

    LaunchedEffect(networkAvailability) {
      when (networkAvailability) {
        NetworkAvailability.Unavailable -> observedOffline = true
        NetworkAvailability.Available -> {
          if (observedOffline && !retriedAfterRecovery) {
            retriedAfterRecovery = true
            viewModel.refreshUserInfo()
          }
        }
        NetworkAvailability.Unknown -> Unit
      }
    }

    RequestErrorScreen(
      isConnected = networkAvailability == NetworkAvailability.Available,
      onRetry = viewModel::refreshUserInfo,
    )
    return
  }

  var isRefreshing by remember { mutableStateOf(false) }
  val loadComplete = loadingState == LoadingState.SUCCESS
  val state = ProfileUiState(
    cardBalance = if (cardBalance != null) {
      "${stringResource(MR.strings.campus_card_balance)} ${cardBalance.valueString} ${cardBalance.unit}"
    } else "",
    netBalance = if (netBalance != null) {
      val amount = netBalanceFloat?.let {
        // 保留两位小数
        if (it < 0) stringResource(MR.strings.lack_balance) else formatTwoDecimals(it.toDouble())
      }
      "${stringResource(MR.strings.network_balance)} $amount ${netBalance.unit}"
    } else "",
    cardBalanceCached = cardBalanceResult is CacheResult.Cached,
    netBalanceCached = netBalanceResult is CacheResult.Cached,
    loadComplete = loadComplete,
    isRefreshing = isRefreshing,
  )
  val actions = ProfileActions(
    onRefresh = {
      isRefreshing = true
      viewModel.refreshUserInfo { isRefreshing = false }
    },
    onRecharge = viewModel::recharge,
    onExportCourses = {
      scope.launch {
        try {
          platformExportCourses(CourseRepository.exportCalendarString())
        } catch (error: CancellationException) {
          throw error
        } catch (error: Exception) {
          AppLog.e("CourseCalendar", "导出课表失败：${error.message}")
          platformNotify(exportFailed)
        }
      }
    },
    onLogout = { showLogoutDialog.value = true },
    onOpenSettings = onOpenSettings,
    onAbout = { showAboutDialog.value = true },
  )
  val header = rememberProfileHeaderState(viewModel) { showUploadAvatarDialog.value = true }
  val listState = rememberLazyListState()
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ProfileMaterialContent(state, actions, header, listState, innerPadding)
    UiStyle.MIUIX -> ProfileMiuixContent(state, actions, header, listState, innerPadding)
  }

  LogoutConfirmationDialog(
    showDialog = showLogoutDialog,
    onConfirm = {
      viewModel.logout()
      onLogout()
    },
    onDismiss = { showLogoutDialog.value = false }
  )

  AboutDialog(
    showDialog = showAboutDialog,
    onDismiss = { showAboutDialog.value = false },
    onOpenLicenses = onOpenLicenses,
  )

  UploadAvatarConfirmDialog(
    showDialog = showUploadAvatarDialog,
    onDismiss = { showUploadAvatarDialog.value = false },
    onConfirm = {
      platformNotify("上传中…")
      showUploadAvatarDialog.value = false
      try {
        viewModel.uploadAvatar {
          platformNotify("上传完成，请等待审核通过。")
        }
      } catch (e: Exception) {
        platformNotify("上传失败。")
      }
    }
  )
}

internal data class ProfileUiState(
  val cardBalance: String,
  val netBalance: String,
  val cardBalanceCached: Boolean,
  val netBalanceCached: Boolean,
  val loadComplete: Boolean,
  val isRefreshing: Boolean,
)

internal data class ProfileActions(
  val onRefresh: () -> Unit,
  val onRecharge: () -> Unit,
  val onExportCourses: () -> Unit,
  val onLogout: () -> Unit,
  val onOpenSettings: () -> Unit,
  val onAbout: () -> Unit,
)

private fun formatTwoDecimals(value: Double): String {
  val scaled = kotlin.math.round(value * 100).toLong()
  return "${scaled / 100}.${kotlin.math.abs(scaled % 100).toString().padStart(2, '0')}"
}
