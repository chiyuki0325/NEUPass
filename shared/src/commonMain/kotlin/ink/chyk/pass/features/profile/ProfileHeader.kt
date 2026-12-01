package ink.chyk.pass.features.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import ink.chyk.pass.api.portal.*
import ink.chyk.pass.components.*
import ink.chyk.pass.repositories.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*


@Composable
fun ProfileHeader(
  viewModel: ProfileViewModel,
  onAvatarSelected: () -> Unit,
) {
  // 大头，学号等

  val userInfo by viewModel.userInfo.collectAsState()
  val redactSensitiveInfo by SettingsRepository.redactSensitiveInfo.collectAsState()
  // 开发时用固定的姓名、学号和邮箱展示个人资料，便于截图时隐藏真实身份。
  val displayName = if (redactSensitiveInfo) "示例用户" else userInfo?.name.orEmpty()
  val displayStudentId = if (redactSensitiveInfo) "00000000" else userInfo?.xgh.orEmpty()
  val displayEmail = if (redactSensitiveInfo) "student@example.invalid" else userInfo?.email.orEmpty()

  // 头像由门户 API 拉取，字节统一在 common 解码。
  val avatar by produceState<ImageBitmap?>(null, userInfo?.avatar) {
    val path = userInfo?.avatar?.takeIf { it.isNotEmpty() } ?: return@produceState
    try {
      viewModel.loadAvatar(path).collect { result ->
        runCatching { result.value.decodeToImageBitmap() }.getOrNull()?.let { value = it }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // 网络失败时保留已解码的缓存或骨架。
    }
  }

  // 上传头像选择器
  val picker = rememberUploadAvatarPicker { byteArray, mimeType, fileName ->
    viewModel.setAvatarToUpload(byteArray, mimeType, fileName)
    onAvatarSelected()
  }

  val info = userInfo
  BoxWithConstraints(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
  ) {
    val avatarSize = minOf(120.dp, maxWidth * 0.45f)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      if (info == null) {
        AvatarSkeleton(Modifier.size(avatarSize))
      } else {
        Avatar(picker, avatar, Modifier.size(avatarSize))
      }
      Spacer(Modifier.width(16.dp))
      Column(Modifier.weight(1f)) {
        if (info == null) {
          ProfileDetailsSkeleton()
        } else {
          Text(
            text = displayName,
            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = "${info.depart} ${info.identity}\n学号: $displayStudentId\n邮箱: $displayEmail",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable {
              platformCopyText(info.xgh, info.xgh)
              platformNotify("已复制学号")
            },
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}


@Composable
private fun Avatar(
  picker: UploadAvatarPicker,
  avatar: ImageBitmap?,
  modifier: Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .clickable { picker.launch() }
  ) {
    if (avatar != null) {
      Image(
        bitmap = avatar,
        contentDescription = "Avatar",
        modifier = Modifier.matchParentSize(),
        contentScale = ContentScale.Fit,
      )
    } else {
      AvatarSkeleton(Modifier.matchParentSize())
    }
  }
}

@Composable
private fun ProfileDetailsSkeleton() {
  val nameStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
  val bodyStyle = MaterialTheme.typography.bodyMedium

  TextSkeleton(style = nameStyle, width = 120.dp)
  Spacer(Modifier.height(8.dp))
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    TextSkeleton(style = bodyStyle, widthFraction = 0.75f)
    TextSkeleton(style = bodyStyle, widthFraction = 0.5f)
    TextSkeleton(style = bodyStyle, widthFraction = 0.85f)
  }
}

@Composable
private fun AvatarSkeleton(modifier: Modifier) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .shimmerBackground()
  )
}
