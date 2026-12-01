package ink.chyk.pass.features.login

import androidx.compose.runtime.*
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.api.portal.login.LoginApi.LoginState
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle

@Composable
fun LoginScreen(viewModel: LoginViewModel, openMainPage: () -> Unit = {}) {
  // 登录窗口
  val step by viewModel.step.collectAsState()
  val uiState by viewModel.uiState.collectAsState()
  var studentId by remember { mutableStateOf(viewModel.savedStudentId) }
  var password by remember { mutableStateOf(viewModel.savedPassword) }
  var passwordVisible by remember { mutableStateOf(false) }
  var smsCode by remember { mutableStateOf("") }
  val showSmsCode = step is LoginState.SmsCodeSent
  val loading = uiState == LoginUiState.Running

  val studentIdFillsRequirement by remember { derivedStateOf { studentId.length in 5..8 } }
  // 研✌️的学号可能是6/7位
  // 保险起见 5-8位都接受
  val loginEnabled = studentIdFillsRequirement && studentId.isNotEmpty() &&
    password.isNotEmpty() && (!showSmsCode || smsCode.length == 6) && !loading

  LaunchedEffect(uiState) { if (uiState == LoginUiState.Completed) openMainPage() }

  val errorMessage = (uiState as? LoginUiState.Failed)?.let { error ->
    when (error.kind) {
      LoginErrorKind.LOGIN_FAILED -> error.message ?: stringResource(MR.strings.login_failed)
      LoginErrorKind.REQUEST_FAILED -> stringResource(MR.strings.request_error_content)
      LoginErrorKind.OTHER -> error.message.orEmpty()
    }
  }

  val state = LoginFormState(studentId, password, passwordVisible, smsCode, showSmsCode, loading, loginEnabled, errorMessage)
  val actions = LoginFormActions(
    onStudentIdChange = { if (it.length <= 8) studentId = it },
    onPasswordChange = { password = it },
    onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
    onSmsCodeChange = { if (it.length <= 6) smsCode = it },
    onLogin = {
      if (showSmsCode) viewModel.submitSmsCode(smsCode)
      else viewModel.login(studentId, password)
    },
    onDismissError = viewModel::dismissError,
  )
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> LoginMaterialContent(state, actions)
    UiStyle.MIUIX -> LoginMiuixContent(state, actions)
  }
}

internal data class LoginFormState(
  val studentId: String,
  val password: String,
  val passwordVisible: Boolean,
  val smsCode: String,
  val showSmsCode: Boolean,
  val loading: Boolean,
  val loginEnabled: Boolean,
  val errorMessage: String?,
)

internal data class LoginFormActions(
  val onStudentIdChange: (String) -> Unit,
  val onPasswordChange: (String) -> Unit,
  val onTogglePasswordVisibility: () -> Unit,
  val onSmsCodeChange: (String) -> Unit,
  val onLogin: () -> Unit,
  val onDismissError: () -> Unit,
)
