package ink.chyk.pass.features.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.SchoolTitleMiuix
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
internal fun LoginMiuixContent(state: LoginFormState, actions: LoginFormActions) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { padding ->
    Box(Modifier.fillMaxSize().padding(padding).imePadding(), contentAlignment = Alignment.Center) {
      Card(
        modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth().padding(16.dp),
        insideMargin = PaddingValues(16.dp),
      ) {
        Column(
          Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SchoolTitleMiuix(stringResource(MR.strings.uniform_auth))
          TextField(
            value = state.studentId,
            onValueChange = actions.onStudentIdChange,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(MR.strings.student_id),
            leadingIcon = { LoginFieldIcon(MR.images.ic_fluent_person_24_filled) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
          )
          TextField(
            value = state.password,
            onValueChange = actions.onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(MR.strings.password),
            leadingIcon = { LoginFieldIcon(MR.images.ic_fluent_password_24_filled) },
            trailingIcon = {
              val icon = if (state.passwordVisible) MR.images.ic_fluent_eye_24_filled else MR.images.ic_fluent_eye_off_24_filled
              val label = if (state.passwordVisible) MR.strings.password_hide else MR.strings.password_show
              IconButton(onClick = actions.onTogglePasswordVisibility) {
                Icon(painterResource(icon), stringResource(label), Modifier.size(24.dp))
              }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
          )
          if (state.showSmsCode) {
            TextField(
              value = state.smsCode,
              onValueChange = actions.onSmsCodeChange,
              modifier = Modifier.fillMaxWidth(),
              label = stringResource(MR.strings.sms_code),
              leadingIcon = { LoginFieldIcon(MR.images.ic_fluent_clipboard_number_123_24_regular) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
            )
            Text(
              stringResource(MR.strings.sms_code_sent),
              style = MiuixTheme.textStyles.footnote1,
              color = MiuixTheme.colorScheme.primary,
            )
          }
          Button(
            onClick = actions.onLogin,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.loginEnabled,
            colors = ButtonDefaults.buttonColorsPrimary(),
          ) {
            if (state.loading) {
              InfiniteProgressIndicator(size = 18.dp, strokeWidth = 2.dp, color = MiuixTheme.colorScheme.disabledOnPrimaryButton)
              Spacer(Modifier.width(8.dp))
            }
            Text(stringResource(MR.strings.login), style = MiuixTheme.textStyles.button)
          }
        }
      }
    }
  }
  WindowDialog(
    show = state.errorMessage != null,
    title = stringResource(MR.strings.login_failed),
    summary = state.errorMessage,
    onDismissRequest = actions.onDismissError,
  ) {
    TextButton(
      text = stringResource(MR.strings.confirm),
      onClick = actions.onDismissError,
      modifier = Modifier.fillMaxWidth(),
      colors = ButtonDefaults.textButtonColorsPrimary(),
    )
  }
}

@Composable
private fun LoginFieldIcon(icon: ImageResource) {
  Icon(painterResource(icon), null, Modifier.padding(start = 12.dp, end = 8.dp).size(20.dp))
}
