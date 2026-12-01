package ink.chyk.pass.features.ecode

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ECodeMaterialContent(state: ECodeUiState, onRefresh: () -> Unit, onShowFakeECode: () -> Unit) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        ECodePanel(state, onRefresh, onShowFakeECode, Color.Gray,
            title = { Text("一码通", style = MaterialTheme.typography.headlineLarge) },
            description = { Text(it, style = MaterialTheme.typography.bodyMedium) },
            progress = { CircularProgressIndicator() },
        )
    }
}
