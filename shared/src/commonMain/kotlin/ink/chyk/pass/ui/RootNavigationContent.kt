package ink.chyk.pass.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ink.chyk.pass.RootSection
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem

@Composable
internal fun RootNavigationBar(selected: RootSection, onSelect: (RootSection) -> Unit) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> NavigationBar(windowInsets = platformNavigationBarWindowInsets()) {
      Row(Modifier.padding(horizontal = 8.dp)) {
        RootSection.entries.forEach { item ->
          NavigationBarItem(
            selected = item == selected,
            label = { Text(item.label) },
            icon = { Icon(item.icon, contentDescription = null) },
            onClick = { onSelect(item) },
          )
        }
      }
    }

    UiStyle.MIUIX -> MiuixNavigationBar {
      RootSection.entries.forEach { item ->
        MiuixNavigationBarItem(
          selected = item == selected,
          label = item.label,
          icon = item.icon,
          onClick = { onSelect(item) },
        )
      }
    }
  }
}

@Composable
internal fun RootNavigationRail(selected: RootSection, onSelect: (RootSection) -> Unit) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> NavigationRail(modifier = Modifier.padding(top = 8.dp)) {
      RootSection.entries.forEachIndexed { index, item ->
        NavigationRailItem(
          selected = item == selected,
          label = { Text(item.label) },
          icon = { Icon(item.icon, contentDescription = null) },
          alwaysShowLabel = true,
          onClick = { onSelect(item) },
        )
        if (index != RootSection.entries.lastIndex) {
          Spacer(Modifier.weight(1f, fill = false).heightIn(max = 16.dp))
        }
      }
    }

    UiStyle.MIUIX -> MiuixNavigationRail {
      RootSection.entries.forEach { item ->
        MiuixNavigationRailItem(
          selected = item == selected,
          label = item.label,
          icon = item.icon,
          onClick = { onSelect(item) },
        )
      }
    }
  }
}
