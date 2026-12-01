package ink.chyk.pass.features.apps

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import ink.chyk.pass.*
import ink.chyk.pass.api.ipgw.IpgwOnlineInfo
import ink.chyk.pass.resources.MR
import com.tencent.tmm.kmmresource.compose.stringResource
import com.tencent.tmm.kmmresource.resource.StringResource
import kotlinx.serialization.*
import androidx.compose.ui.text.font.*

private fun Long.toMB(): String {
  // 将字节转换为 MB
  return "${formatTwoDecimals(this / 1024.0 / 1024.0)} MB"
}

private fun formatTwoDecimals(value: Double): String {
  val scaled = kotlin.math.round(value * 100).toLong()
  return "${scaled / 100}.${kotlin.math.abs(scaled % 100).toString().padStart(2, '0')}"
}

@ExperimentalSerializationApi
@Composable
internal fun IpGatewayCard(
  components: AppsComponents,
  mgr: IpGatewayManager
) {
  // 深澜网关认证卡片

  val loadingState by mgr.ipGatewayState.collectAsState()
  val gatewayInfo by mgr.gatewayInfo.collectAsState()
  val isOnline = gatewayInfo?.isOnline

  LaunchedEffect(Unit) {
    // 加载网关数据
    mgr.initIpGateway()
  }

  // 监听 isConnected 状态，变化时 initIpGateway
  PlatformNetworkReconnectEffect { mgr.initIpGateway() }

  val status = when (loadingState) {
    LoadingState.LOADING -> stringResource(MR.strings.loading)
    LoadingState.FAILED -> stringResource(MR.strings.not_campus_network)
    LoadingState.SUCCESS -> when (isOnline) {
      true -> {
        val ip = gatewayInfo?.onlineInfo?.onlineIp ?: stringResource(MR.strings.loading)
        "${stringResource(MR.strings.current_online_ip)}: $ip"
      }
      false -> stringResource(MR.strings.gateway_logged_out)
      null -> stringResource(MR.strings.request_failed_title)
    }
    LoadingState.PARTIAL_SUCCESS -> stringResource(MR.strings.failed_to_fetch_user_data)
  }

  components.GatewaySummary(
    status = status,
    isOnline = isOnline,
    enabled = loadingState == LoadingState.SUCCESS,
    onToggle = {
      if (isOnline == true) {
        // 断开网关
        mgr.logoutIpGateway()
      } else {
        // 登录网关
        mgr.loginIpGateway()
      }
    },
    details = if (loadingState == LoadingState.SUCCESS && isOnline == true) {
      { GatewayDetails(components, gatewayInfo?.onlineInfo) }
    } else null,
  )
}

@Composable
private fun GatewayDetails(components: AppsComponents, info: IpgwOnlineInfo?) {
  val onlineDevices = info?.onlineDeviceTotal?.toIntOrNull() ?: 0
  Column(Modifier.fillMaxWidth().animateContentSize()) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      InfoLine(
        components,
        MR.strings.traffic_used,
        info?.sumBytes?.toMB() ?: stringResource(MR.strings.loading),
        modifier = Modifier.alignByBaseline(),
      )
      InfoLine(
        components,
        MR.strings.traffic_left,
        info?.remainBytes?.toMB() ?: stringResource(MR.strings.loading),
        modifier = Modifier.alignByBaseline(),
      )
    }
    InfoLine(
      components,
      MR.strings.network_balance,
      "${formatTwoDecimals(info?.userBalance ?: 0.0)} ${stringResource(MR.strings.yuan)}",
    )
    components.DetailsText(text = info?.billingName.orEmpty())

    if (onlineDevices > 1) {
      // 共几台设备在线
      components.DetailsText(buildAnnotatedString {
        append(stringResource(MR.strings.devices_online_1))
        append(' ')
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
          append(onlineDevices.toString())
        }
        append(' ')
        append(stringResource(MR.strings.devices_online_2))
      })
    }
  }
}

// 一行信息
@Composable
private fun InfoLine(components: AppsComponents, k: StringResource, v: String, modifier: Modifier = Modifier) {
  components.DetailsText(buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(stringResource(k)) }
    append(" ")
    append(v)
  }, modifier = modifier)
}
