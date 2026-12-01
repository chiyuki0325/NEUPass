package ink.chyk.pass.features.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.SchoolTitleMaterial
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.isWideWidth
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets

@Composable
internal fun LoginMaterialContent(state: LoginFormState, actions: LoginFormActions) {
  val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
  val cardModifier = if (windowSizeClass.isWideWidth) {
    Modifier.widthIn(max = 500.dp).fillMaxWidth()
  } else {
    Modifier.fillMaxWidth()
  }

  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { innerPadding ->
    Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
      Card(cardModifier.padding(horizontal = 16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
          SchoolTitleMaterial(stringResource(MR.strings.uniform_auth))
          StudentIdInput(state.studentId, actions.onStudentIdChange)
          PasswordInput(state.password, actions.onPasswordChange, state.passwordVisible, actions.onTogglePasswordVisibility)
          if (state.showSmsCode) {
            SmsCodeInput(state.smsCode, actions.onSmsCodeChange)
            Text(
              stringResource(MR.strings.sms_code_sent),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(bottom = 8.dp),
            )
          }
          LoginButton(state.loading, state.loginEnabled, actions.onLogin)
        }
      }
    }
  }

  state.errorMessage?.let { ErrorDialog(it, actions.onDismissError) }
}

@Composable
private fun StudentIdInput(studentId: String, onStudentIdChange: (String) -> Unit) {
  // 学号输入框
  OutlinedTextField(
    value = studentId, onValueChange = onStudentIdChange,
    label = { Text(stringResource(MR.strings.student_id)) },
    leadingIcon = { Icon(painterResource(MR.images.ic_fluent_person_24_filled), "Student ID") },
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
  )
}

@Composable
private fun PasswordInput(password: String, onPasswordChange: (String) -> Unit, passwordVisible: Boolean, onPasswordVisibleChange: () -> Unit) {
  // 密码输入框
  OutlinedTextField(
    value = password, onValueChange = onPasswordChange,
    label = { Text(stringResource(MR.strings.password)) },
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
    leadingIcon = { Icon(painterResource(MR.images.ic_fluent_password_24_filled), "Password") },
    trailingIcon = {
      val icon = if (passwordVisible) MR.images.ic_fluent_eye_24_filled else MR.images.ic_fluent_eye_off_24_filled
      val description = stringResource(if (passwordVisible) MR.strings.password_hide else MR.strings.password_show)
      IconButton(onClick = onPasswordVisibleChange) { Icon(painterResource(icon), description) }
    }, singleLine = true,
  )
}

@Composable
private fun SmsCodeInput(smsCode: String, onSmsCodeChange: (String) -> Unit) {
  // 短信验证码输入框
  OutlinedTextField(
    value = smsCode, onValueChange = onSmsCodeChange,
    label = { Text(stringResource(MR.strings.sms_code)) },
    leadingIcon = { Icon(painterResource(MR.images.ic_fluent_clipboard_number_123_24_regular), "SMS Code") },
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
  )
}

@Composable
private fun LoginButton(loading: Boolean, enabled: Boolean, onClick: () -> Unit) {
  // 登录按钮
  Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
    Button(onClick = onClick, enabled = enabled) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (loading) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp,
          )
          Spacer(Modifier.width(8.dp))
        }
        Text(stringResource(MR.strings.login))
      }
    }
  }
}

@Composable
private fun ErrorDialog(errorMessage: String, onDismissRequest: () -> Unit = {}) {
  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = { Text(stringResource(MR.strings.login_failed)) }, text = { Text(errorMessage) },
    confirmButton = { Button(onClick = onDismissRequest) { Text(stringResource(MR.strings.confirm)) } },
  )
}
