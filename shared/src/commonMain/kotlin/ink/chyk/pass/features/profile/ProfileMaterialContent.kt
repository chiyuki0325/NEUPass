package ink.chyk.pass.features.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.ImageResource
import ink.chyk.pass.components.TextSkeleton
import ink.chyk.pass.components.shimmerContent
import ink.chyk.pass.resources.MR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileMaterialContent(
  state: ProfileUiState,
  actions: ProfileActions,
  header: ProfileHeaderState,
  listState: LazyListState,
  innerPadding: PaddingValues,
) {
  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = actions.onRefresh,
    modifier = Modifier
      .fillMaxSize()
      .padding(innerPadding)
      .padding(top = 64.dp, start = 8.dp, end = 8.dp, bottom = 16.dp)
  ) {
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
    ) {
      // 头像、名称、学号等信息
      item("header") {
        ProfileHeaderMaterialContent(header)
        Spacer(modifier = Modifier.height(64.dp))
      }

      // 功能列表

      // 校园卡
      item("campus_card") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_contact_card_24_regular,
          text = stringResource(MR.strings.campus_card),
          content = state.cardBalance,
          contentModifier = Modifier.shimmerContent(
            isLoading = state.cardBalanceCached,
            durationMillis = 1000,
            sweepWidth = 1.5f,
          ),
          clickable = false
        )
      }

      item("net_balance") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_desktop_signal_24_regular,
          text = stringResource(MR.strings.network),
          content = state.netBalance,
          contentModifier = Modifier.shimmerContent(
            isLoading = state.netBalanceCached,
            durationMillis = 1000,
            sweepWidth = 1.5f,
          ),
          clickable = false
        )
      }

      item("recharge") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_payment_24_regular,
          text = stringResource(MR.strings.recharge),
          clickable = true,
          enabled = state.loadComplete,
          onClick = actions.onRecharge
        )
      }

      item("export_courses") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_calendar_24_regular,
          text = stringResource(MR.strings.export_courses),
          // content = stringResource(R.string.export_courses_description),
          clickable = true,
          onClick = actions.onExportCourses
        )
      }

      item("logout") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_person_swap_24_regular,
          text = stringResource(MR.strings.logout_account),
          clickable = true,
          onClick = actions.onLogout
        )
      }

      item("settings") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_settings_24_regular,
          text = stringResource(MR.strings.settings),
          clickable = true,
          onClick = {
            // 跳转到设置页面
            actions.onOpenSettings()
          }
        )
      }

      item("about") {
        ProfileMaterialRow(
          iconResource = MR.images.ic_fluent_book_information_24_regular,
          text = stringResource(MR.strings.about),
          clickable = true,
          onClick = actions.onAbout
        )
      }
    }
  }
}

@Composable
internal fun ProfileMaterialRow(
  iconResource: ImageResource,
  text: String,
  content: String? = null,
  // 如果为空字符串则使用骨架图
  clickable: Boolean = false,
  enabled: Boolean = true,
  contentModifier: Modifier = Modifier,
  onClick: () -> Unit = {}
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(48.dp)
      .padding(horizontal = 16.dp)
      .clip(RoundedCornerShape(8.dp))
      .then(if (clickable && enabled) Modifier.clickable(onClick = onClick) else Modifier),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Icon(
      painter = painterResource(iconResource),
      contentDescription = text
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(text)
    if (content != null) {
      Spacer(modifier = Modifier.width(8.dp))
      if (content.isEmpty()) {
        TextSkeleton(widthFraction = 0.4f)
      } else {
        Text(content, color = MaterialTheme.colorScheme.secondary, modifier = contentModifier)
      }
    }
    Spacer(modifier = Modifier.weight(1f))
    if (clickable) {
      Icon(
        painter = painterResource(MR.images.ic_fluent_chevron_right_20_filled),
        contentDescription = "前往",
        tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
      )
    } else {
      Box {}
    }
  }
}
