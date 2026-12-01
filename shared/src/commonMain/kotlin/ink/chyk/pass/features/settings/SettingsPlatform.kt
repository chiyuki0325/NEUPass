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

@Composable
expect fun PlatformDynamicColorSetting(): Boolean
