package ink.chyk.pass.ui

import androidx.compose.runtime.compositionLocalOf

enum class UiStyle(val id: String, val label: String) {
  MATERIAL3("material3", "Material 3"),
  MIUIX("miuix", "Miuix"),
}

internal val LocalUiStyle = compositionLocalOf { UiStyle.MATERIAL3 }
