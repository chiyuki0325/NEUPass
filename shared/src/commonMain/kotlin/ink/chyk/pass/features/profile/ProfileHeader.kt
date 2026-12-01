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
import ink.chyk.pass.components.*
import ink.chyk.pass.repositories.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme


@Composable
internal fun rememberProfileHeaderState(
  viewModel: ProfileViewModel,
  onAvatarSelected: () -> Unit,
): ProfileHeaderState {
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
  return ProfileHeaderState(
    isLoading = info == null,
    name = displayName,
    details = info?.let { "${it.depart} ${it.identity}\n学号: $displayStudentId\n邮箱: $displayEmail" }.orEmpty(),
    avatar = avatar,
    onChooseAvatar = picker::launch,
    onCopyStudentId = {
      if (info != null) {
        platformCopyText(info.xgh, info.xgh)
        platformNotify("已复制学号")
      }
    },
  )
}

internal data class ProfileHeaderState(
  val isLoading: Boolean,
  val name: String,
  val details: String,
  val avatar: ImageBitmap?,
  val onChooseAvatar: () -> Unit,
  val onCopyStudentId: () -> Unit,
)

@Composable
internal fun ProfileHeaderMaterialContent(state: ProfileHeaderState) {
  val nameStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
  val bodyStyle = MaterialTheme.typography.bodyMedium
  ProfileHeaderLayout(state, Modifier.padding(horizontal = 16.dp)) {
    if (state.isLoading) {
      ProfileDetailsSkeleton(nameStyle, bodyStyle)
    } else {
      Text(text = state.name, style = nameStyle)
      Spacer(Modifier.height(8.dp))
      Text(
        text = state.details,
        style = bodyStyle,
        modifier = Modifier.clickable(onClick = state.onCopyStudentId),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun ProfileHeaderMiuixContent(state: ProfileHeaderState) {
  val nameStyle = MiuixTheme.textStyles.title2
  val bodyStyle = MiuixTheme.textStyles.body2
  ProfileHeaderLayout(state) {
    if (state.isLoading) {
      ProfileDetailsSkeleton(nameStyle, bodyStyle)
    } else {
      MiuixText(text = state.name, style = nameStyle)
      Spacer(Modifier.height(8.dp))
      MiuixText(
        text = state.details,
        style = bodyStyle,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        modifier = Modifier.clickable(onClick = state.onCopyStudentId),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ProfileHeaderLayout(
  state: ProfileHeaderState,
  modifier: Modifier = Modifier,
  details: @Composable ColumnScope.() -> Unit,
) {
  BoxWithConstraints(Modifier.fillMaxWidth().then(modifier)) {
    val avatarSize = minOf(120.dp, maxWidth * 0.45f)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      if (state.isLoading) {
        AvatarSkeleton(Modifier.size(avatarSize))
      } else {
        Avatar(state.onChooseAvatar, state.avatar, Modifier.size(avatarSize))
      }
      Spacer(Modifier.width(16.dp))
      Column(Modifier.weight(1f), content = details)
    }
  }
}

@Composable
private fun Avatar(
  onChooseAvatar: () -> Unit,
  avatar: ImageBitmap?,
  modifier: Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onChooseAvatar)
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
private fun ProfileDetailsSkeleton(nameStyle: TextStyle, bodyStyle: TextStyle) {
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
