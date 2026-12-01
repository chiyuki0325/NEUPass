package ink.chyk.pass.features.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.DialogTitle
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.utils.platformVersionName
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
internal fun LogoutConfirmationDialog(
  showDialog: MutableState<Boolean>,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  if (showDialog.value) {
    ProfileConfirmationDialog(
      icon = MR.images.ic_fluent_person_swap_24_regular,
      title = "登出",
      message = "确定要登出当前的账号吗？",
      confirm = "确认",
      cancel = "取消",
      onDismiss = onDismiss,
      onConfirm = {
        onConfirm()
        showDialog.value = false // 关闭对话框
      },
      onCancel = {
        onDismiss()
        showDialog.value = false // 关闭对话框
      },
    )
  }
}

@Composable
internal fun UploadAvatarConfirmDialog(
  showDialog: MutableState<Boolean>,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  if (showDialog.value) {
    ProfileConfirmationDialog(
      icon = MR.images.ic_fluent_person_swap_24_regular,
      title = stringResource(MR.strings.upload_avatar),
      message = stringResource(MR.strings.upload_avatar_confirm),
      confirm = stringResource(MR.strings.confirm),
      cancel = stringResource(MR.strings.cancel),
      onDismiss = onDismiss,
      onConfirm = {
        onConfirm()
        showDialog.value = false // 关闭对话框
      },
      onCancel = {
        onDismiss()
        showDialog.value = false // 关闭对话框
      },
    )
  }
}

@Composable
private fun ProfileConfirmationDialog(
  icon: ImageResource,
  title: String,
  message: String,
  confirm: String,
  cancel: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  onCancel: () -> Unit,
) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ProfileConfirmationMaterialContent(icon, title, message, confirm, cancel, onDismiss, onConfirm, onCancel)
    UiStyle.MIUIX -> ProfileConfirmationMiuixContent(icon, title, message, confirm, cancel, onDismiss, onConfirm, onCancel)
  }
}

@Composable
private fun ProfileConfirmationMaterialContent(
  icon: ImageResource,
  title: String,
  message: String,
  confirm: String,
  cancel: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  onCancel: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = {
      // 当点击外部区域或返回键时关闭对话框
      onDismiss()
    },
    title = { DialogTitle(icon, title) },
    text = { Text(message) },
    confirmButton = { Button(onClick = onConfirm) { Text(confirm) } },
    dismissButton = { Button(onClick = onCancel) { Text(cancel) } },
  )
}

@Composable
private fun ProfileConfirmationMiuixContent(
  icon: ImageResource,
  title: String,
  message: String,
  confirm: String,
  cancel: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  onCancel: () -> Unit,
) {
  WindowDialog(show = true, onDismissRequest = onDismiss) {
    ProfileMiuixDialogTitle(icon, title)
    Spacer(Modifier.height(12.dp))
    MiuixText(text = message, style = MiuixTheme.textStyles.body2)
    Spacer(Modifier.height(20.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MiuixTextButton(text = cancel, onClick = onCancel, modifier = Modifier.weight(1f))
      MiuixTextButton(
        text = confirm,
        onClick = onConfirm,
        modifier = Modifier.weight(1f),
        colors = MiuixButtonDefaults.textButtonColorsPrimary(),
      )
    }
  }
}

@Composable
internal fun AboutDialog(
  showDialog: MutableState<Boolean>,
  onDismiss: () -> Unit,
  onOpenLicenses: () -> Unit,
) {
  if (!showDialog.value) return
  val versionName = platformVersionName()
  val uriHandler = LocalUriHandler.current
  val sourceUrl = stringResource(MR.strings.source_url)
  val version = stringResource(MR.strings.about_version).replace("%1\$s", versionName)
  val onOpenSource = {
    uriHandler.openUri(sourceUrl)
    onDismiss()
  }
  val onShowLicenses = {
    onDismiss()
    onOpenLicenses()
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> AboutMaterialContent(version, onDismiss, onOpenSource, onShowLicenses)
    UiStyle.MIUIX -> AboutMiuixContent(version, onDismiss, onOpenSource, onShowLicenses)
  }
}

@Composable
private fun AboutMaterialContent(
  version: String,
  onDismiss: () -> Unit,
  onOpenSource: () -> Unit,
  onOpenLicenses: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      shape = RoundedCornerShape(16.dp),
    ) {
      Column(
        modifier = Modifier
          .padding(16.dp)
          .clip(RoundedCornerShape(8.dp))
      ) {
        DialogTitle(
          MR.images.ic_fluent_book_information_24_regular,
          stringResource(MR.strings.about)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(MR.strings.about_content_1),
          style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = version,
          style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_code_24_regular,
          text = stringResource(MR.strings.about_content_source),
          clickable = true,
          onClick = onOpenSource
        )
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_book_information_24_regular,
          text = stringResource(MR.strings.open_source_licenses),
          clickable = true,
          onClick = onOpenLicenses
        )
      }
    }
  }
}

@Composable
private fun AboutMiuixContent(
  version: String,
  onDismiss: () -> Unit,
  onOpenSource: () -> Unit,
  onOpenLicenses: () -> Unit,
) {
  WindowDialog(show = true, onDismissRequest = onDismiss) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      ProfileMiuixDialogTitle(MR.images.ic_fluent_book_information_24_regular, stringResource(MR.strings.about))
      MiuixText(stringResource(MR.strings.about_content_1), style = MiuixTheme.textStyles.body2)
      MiuixText(version, style = MiuixTheme.textStyles.body2)
      MiuixCard(Modifier.fillMaxWidth()) {
        ProfileMiuixArrow(
          MR.images.ic_fluent_code_24_regular,
          stringResource(MR.strings.about_content_source),
          onClick = onOpenSource,
        )
        ProfileMiuixArrow(
          MR.images.ic_fluent_book_information_24_regular,
          stringResource(MR.strings.open_source_licenses),
          onClick = onOpenLicenses,
        )
      }
    }
  }
}

@Composable
private fun ProfileMiuixDialogTitle(icon: ImageResource, title: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    MiuixIcon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
    MiuixText(title, style = MiuixTheme.textStyles.title3)
  }
}
