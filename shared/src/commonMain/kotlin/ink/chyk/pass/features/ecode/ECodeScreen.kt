package ink.chyk.pass.features.ecode

import androidx.compose.runtime.*
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.LoadingState
import ink.chyk.pass.repositories.SettingsRepository
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext

@Composable
fun ECodeScreen(viewModel: ECodeViewModel, onShowFakeECode: () -> Unit) {
    // 进入界面时调整亮度，退出时恢复；具体窗口实现由平台提供
    PlatformECodeEffects(viewModel.shouldRaiseBrightness())
    val loadingState by viewModel.loadingState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val code by viewModel.code.collectAsState()
    val userInfo by viewModel.userInfo.collectAsState()
    val redactSensitiveInfo by SettingsRepository.redactSensitiveInfo.collectAsState()
    // 开发时用固定学号和带星号的姓名展示一码通身份信息，沿用一码通的姓名遮掩样式。
    val userDescription = userInfo?.let {
        val studentId = if (redactSensitiveInfo) "20241024" else it.userCode
        val name = if (redactSensitiveInfo) "董*敏" else it.userName
        "$studentId | $name | ${it.unitName}"
    }
    val timeDescription by viewModel.timeDescription.collectAsState()
    val hasCode = loadingState == LoadingState.SUCCESS && !code.isNullOrEmpty()
    // 优化：在后台线程计算，不阻塞 UI
    val qrMatrix by produceState<QrMatrix?>(null, code) {
        value = code?.takeIf { it.isNotEmpty() }?.let { withContext(Dispatchers.IO) { createQrMatrix(it) } }
    }

    val state = ECodeUiState(
        isRefreshing = isRefreshing,
        loading = loadingState == LoadingState.LOADING,
        hasCode = hasCode,
        matrix = qrMatrix,
        userDescription = userDescription ?: if (loadingState == LoadingState.LOADING) {
            stringResource(MR.strings.loading)
        } else {
            stringResource(MR.strings.user_info_load_failed)
        },
        timeDescription = when {
            // 成功 有二维码
            hasCode -> stringResource(MR.strings.generate_time, timeDescription ?: "")
            // 响应成功 但是没有二维码
            loadingState == LoadingState.SUCCESS -> stringResource(MR.strings.generate_failed_unknown_server)
            // 连接失败
            loadingState == LoadingState.FAILED -> stringResource(MR.strings.generate_failed_network)
            // 加载中
            else -> ""
        },
    )
    when (LocalUiStyle.current) {
        UiStyle.MATERIAL3 -> ECodeMaterialContent(state, viewModel::refreshQRCode, onShowFakeECode)
        UiStyle.MIUIX -> ECodeMiuixContent(state, viewModel::refreshQRCode, onShowFakeECode)
    }

    // 启动二维码刷新协程
    LaunchedEffect(viewModel) {
        // 协程会在页面离开组合时自动取消
        viewModel.startAutoRefreshQRCodeLoop().collect()
    }
}

internal data class ECodeUiState(
    val isRefreshing: Boolean,
    val loading: Boolean,
    val hasCode: Boolean,
    val matrix: QrMatrix?,
    val userDescription: String,
    val timeDescription: String,
)

@Composable
expect fun PlatformECodeEffects(raiseBrightness: Boolean)
