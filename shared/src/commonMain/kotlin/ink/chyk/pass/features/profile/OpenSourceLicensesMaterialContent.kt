package ink.chyk.pass.features.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets

@Composable
internal fun OpenSourceLicensesMaterialContent(
  state: LicenseListState,
  actions: LicenseListActions,
  listState: LazyListState,
) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { innerPadding ->
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        Spacer(Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = actions.onBack) {
            Icon(
              painterResource(MR.images.ic_fluent_chevron_left_20_filled),
              stringResource(MR.strings.license_back),
            )
          }
          Text(
            stringResource(MR.strings.open_source_licenses),
            style = MaterialTheme.typography.headlineLarge,
          )
        }
        Text(
          stringResource(MR.strings.open_source_licenses_description),
          modifier = Modifier.padding(vertical = 16.dp),
          style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
          value = state.query,
          onValueChange = actions.onQueryChange,
          label = { Text(stringResource(MR.strings.license_search)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
      items(state.libraries, key = { it.library.uniqueId }) { entry ->
        val library = entry.library
        Card(onClick = { actions.onSelect(entry) }, modifier = Modifier.fillMaxWidth()) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(library.name, style = MaterialTheme.typography.titleMedium)
            Text(library.uniqueId, style = MaterialTheme.typography.bodySmall)
            Text(library.artifactVersion, style = MaterialTheme.typography.bodySmall)
            Text(
              entry.licenses.joinToString(" / ") { it.name },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  state.selected?.let { entry ->
    val library = entry.library
    AlertDialog(
      onDismissRequest = actions.onCloseDetails,
      title = { Text(library.name) },
      text = {
        SelectionContainer {
          Column(
            Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            if (library.description.isNotBlank()) Text(library.description)
            library.notices.forEach { Text(it) }
            entry.licenses.forEach { license ->
              Text(license.name, style = MaterialTheme.typography.titleSmall)
              Text(license.content, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = actions.onCloseDetails) {
          Text(stringResource(MR.strings.license_close))
        }
      },
      dismissButton = {
        if (library.website.isNotBlank()) {
          TextButton(onClick = { actions.onOpenWebsite(library.website) }) {
            Text(stringResource(MR.strings.license_project_source))
          }
        }
      },
    )
  }
}
