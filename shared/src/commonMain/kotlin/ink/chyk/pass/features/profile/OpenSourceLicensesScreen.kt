package ink.chyk.pass.features.profile

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalUriHandler
import com.tencent.tmm.kmmresource.compose.fileTextResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val licenseCatalogJson = Json { ignoreUnknownKeys = true }

@Composable
fun OpenSourceLicensesScreen(onBack: () -> Unit) {
  val resourceText = fileTextResource(MR.files.open_source_licenses)
  val catalog = remember(resourceText) {
    licenseCatalogJson.decodeFromString<LicenseCatalog>(resourceText)
  }
  val entries = remember(catalog) {
    catalog.libraries.map { library ->
      LicenseListEntry(library, library.licenses.mapNotNull { catalog.licenses[it] })
    }
  }
  var selected by remember { mutableStateOf<LicenseListEntry?>(null) }
  var query by remember { mutableStateOf("") }
  val libraries = remember(entries, query) {
    entries.filter { (library) ->
      library.name.contains(query, ignoreCase = true) || library.uniqueId.contains(query, ignoreCase = true)
    }
  }
  val uriHandler = LocalUriHandler.current
  val listState = rememberLazyListState()
  val state = LicenseListState(query, libraries, selected)
  val actions = LicenseListActions(
    onBack = onBack,
    onQueryChange = { query = it },
    onSelect = { selected = it },
    onCloseDetails = { selected = null },
    onOpenWebsite = uriHandler::openUri,
  )
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> OpenSourceLicensesMaterialContent(state, actions, listState)
    UiStyle.MIUIX -> OpenSourceLicensesMiuixContent(state, actions, listState)
  }
}

internal data class LicenseListEntry(val library: LicensedLibrary, val licenses: List<LicenseDocument>)

internal data class LicenseListState(
  val query: String,
  val libraries: List<LicenseListEntry>,
  val selected: LicenseListEntry?,
)

internal data class LicenseListActions(
  val onBack: () -> Unit,
  val onQueryChange: (String) -> Unit,
  val onSelect: (LicenseListEntry) -> Unit,
  val onCloseDetails: () -> Unit,
  val onOpenWebsite: (String) -> Unit,
)

@Serializable
internal data class LicenseCatalog(
  val libraries: List<LicensedLibrary>,
  val licenses: Map<String, LicenseDocument>,
)

@Serializable
internal data class LicensedLibrary(
  val uniqueId: String,
  val name: String,
  val artifactVersion: String = "",
  val website: String = "",
  val description: String = "",
  val licenses: List<String> = emptyList(),
  val notices: List<String> = emptyList(),
)

@Serializable
internal data class LicenseDocument(
  val name: String,
  val content: String,
)
