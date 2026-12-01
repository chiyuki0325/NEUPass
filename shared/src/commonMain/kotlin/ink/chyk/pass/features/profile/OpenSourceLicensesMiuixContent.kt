package ink.chyk.pass.features.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
internal fun OpenSourceLicensesMiuixContent(
  state: LicenseListState,
  actions: LicenseListActions,
  listState: LazyListState,
) {
  Scaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      MiuixPageTopBar(
        title = stringResource(MR.strings.open_source_licenses),
        onBack = actions.onBack,
      )
    },
  ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        state = listState,
        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          Text(
            stringResource(MR.strings.open_source_licenses_description),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(bottom = 12.dp),
          )
          TextField(
            value = state.query,
            onValueChange = actions.onQueryChange,
            label = stringResource(MR.strings.license_search),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        items(state.libraries, key = { it.library.uniqueId }) { entry ->
          val library = entry.library
          Card(Modifier.fillMaxWidth()) {
            ArrowPreference(
              title = library.name,
              summary = listOf(
                library.uniqueId,
                library.artifactVersion,
                entry.licenses.joinToString(" / ") { it.name },
              ).filter { it.isNotBlank() }.joinToString("\n"),
              onClick = { actions.onSelect(entry) },
            )
          }
        }
      }
    }
  }

  state.selected?.let { entry ->
    val library = entry.library
    WindowDialog(show = true, title = library.name, onDismissRequest = actions.onCloseDetails) {
      Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SelectionContainer(Modifier.weight(1f, fill = false)) {
          Column(
            Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (library.description.isNotBlank()) Text(library.description, style = MiuixTheme.textStyles.body2)
            library.notices.forEach { Text(it, style = MiuixTheme.textStyles.body2) }
            entry.licenses.forEach { license ->
              Text(license.name, style = MiuixTheme.textStyles.title4)
              Text(license.content, style = MiuixTheme.textStyles.footnote1)
            }
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (library.website.isNotBlank()) {
            TextButton(
              text = stringResource(MR.strings.license_project_source),
              onClick = { actions.onOpenWebsite(library.website) },
              modifier = Modifier.weight(1f),
            )
          }
          TextButton(
            text = stringResource(MR.strings.license_close),
            onClick = actions.onCloseDetails,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.textButtonColorsPrimary(),
          )
        }
      }
    }
  }
}
