package ink.chyk.pass.features.settings

import androidx.compose.runtime.Composable
import com.tencent.tmm.kmmresource.resource.ImageResource

internal data class SettingsLink(
  val title: String,
  val description: String,
  val icon: ImageResource,
  val onClick: () -> Unit,
)

@Composable
internal expect fun platformSettingsLinks(onOpenWebPage: (String) -> Unit): List<SettingsLink>

// null 表示当前平台没有系统取色入口；Android 旧版本仍显示禁用的设置项。
internal expect fun platformDynamicColorAvailable(): Boolean?
