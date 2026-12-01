package ink.chyk.pass.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun SchoolTitleMaterial(title: String) {
  SchoolTitleLayout(Modifier.padding(vertical = 16.dp, horizontal = 8.dp)) {
    Text(title, style = MaterialTheme.typography.headlineSmall)
  }
}
