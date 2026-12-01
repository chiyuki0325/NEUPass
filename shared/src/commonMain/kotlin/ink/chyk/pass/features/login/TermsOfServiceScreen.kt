package ink.chyk.pass.features.login

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun TermsOfServiceScreen(onAccept: () -> Unit = {}) {
  val scrollState = rememberScrollState()
  var countdown by remember { mutableIntStateOf(10) }
  var readToEnd by remember { mutableStateOf(false) }
  val checked = remember { mutableStateListOf(false, false, false) }

  LaunchedEffect(Unit) {
    while (countdown > 0) { delay(1.seconds); countdown-- }
  }
  LaunchedEffect(scrollState.canScrollForward) {
    if (!scrollState.canScrollForward) readToEnd = true
  }

  val state = TermsOfServiceUiState(countdown, checked.toList(), readToEnd && countdown == 0 && checked.all { it })
  val onCheckedChange: (Int, Boolean) -> Unit = { index, value -> checked[index] = value }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> TermsOfServiceMaterialContent(state, scrollState, onCheckedChange, onAccept)
    UiStyle.MIUIX -> TermsOfServiceMiuixContent(state, scrollState, onCheckedChange, onAccept)
  }
}

internal data class TermsOfServiceUiState(val countdown: Int, val checked: List<Boolean>, val canAccept: Boolean)

internal val TermsOfServiceConfirmations
  get() = listOf(
    MR.strings.tos_v220_checkbox_1,
    MR.strings.tos_v220_checkbox_2,
    MR.strings.tos_v220_checkbox_3,
  )
