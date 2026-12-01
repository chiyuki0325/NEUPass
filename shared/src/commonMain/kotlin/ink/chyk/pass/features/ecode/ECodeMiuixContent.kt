package ink.chyk.pass.features.ecode

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ECodeMiuixContent(state: ECodeUiState, onRefresh: () -> Unit, onShowFakeECode: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        PullToRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
            refreshTexts = emptyList(),
        ) {
            ECodePanel(state, onRefresh, onShowFakeECode, MiuixTheme.colorScheme.outline,
                title = { Text("一码通", style = MiuixTheme.textStyles.title1) },
                description = { Text(it, style = MiuixTheme.textStyles.body2) },
                progress = { InfiniteProgressIndicator(color = MiuixTheme.colorScheme.primary) },
            )
        }
    }
}
