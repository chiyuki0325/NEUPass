package ink.chyk.pass.features.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.utils.ColorUtils
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixColorPalette(
  color: Color,
  hue: Float,
  enabled: Boolean,
  onColorChanged: (Float, Color) -> Unit,
) {
  var selection by remember { mutableStateOf(color.paletteColor(hue)) }
  var hex by remember { mutableStateOf(color.hexString()) }
  val focusManager = LocalFocusManager.current

  LaunchedEffect(color, hue) {
    // RGB 只有 8 位，拖动时保留色盘的连续位置，包括灰阶时的色相。
    if (color.toArgb() != selection.color.toArgb() || hue != selection.hue) {
      selection = color.paletteColor(hue)
      hex = color.hexString()
    }
  }

  fun pick(color: PaletteColor) {
    val selectedColor = color.color
    selection = color
    hex = selectedColor.hexString()
    onColorChanged(color.hue, selectedColor)
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    val paletteLabel = stringResource(MR.strings.theme_color_palette)
    val hueLabel = stringResource(MR.strings.theme_color_hue)
    val fieldAlpha = if (enabled) 1f else 0.38f
    val hueBrush = remember {
      Brush.horizontalGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red))
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      val height = (maxWidth * 0.58f).coerceIn(100.dp, 224.dp)
      Canvas(
        Modifier.fillMaxWidth().height(height).alpha(fieldAlpha)
          .semantics {
            contentDescription = paletteLabel
            if (!enabled) disabled()
          }
          .colorPointer(enabled) { x, y -> pick(selection.copy(saturation = x, value = 1f - y)) },
      ) {
        val corners = CornerRadius(8.dp.toPx())
        drawRoundRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(selection.hue % 360f, 1f, 1f))), cornerRadius = corners)
        drawRoundRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)), cornerRadius = corners)
        val marker = Offset(selection.saturation * size.width, (1f - selection.value) * size.height)
        drawCircle(Color.Black.copy(alpha = 0.60f), 10.dp.toPx(), marker, style = Stroke(3.dp.toPx()))
        drawCircle(Color.White, 10.dp.toPx(), marker, style = Stroke(1.5.dp.toPx()))
      }
    }
    Canvas(
      Modifier.fillMaxWidth().height(44.dp).alpha(fieldAlpha)
        .semantics {
          contentDescription = hueLabel
          progressBarRangeInfo = ProgressBarRangeInfo(selection.hue, 0f..360f)
          if (!enabled) disabled()
          else setProgress { nextHue ->
            pick(selection.copy(hue = nextHue.coerceIn(0f, 360f)))
            true
          }
        }
        .colorPointer(enabled) { x, _ -> pick(selection.copy(hue = x * 360f)) },
    ) {
      val trackHeight = 12.dp.toPx()
      drawRoundRect(
        hueBrush,
        topLeft = Offset(0f, center.y - trackHeight / 2),
        size = Size(size.width, trackHeight),
        cornerRadius = CornerRadius(trackHeight / 2),
      )
      val thumbSize = Size(12.dp.toPx(), 24.dp.toPx())
      val thumbOffset = Offset(selection.hue / 360f * size.width - thumbSize.width / 2, center.y - thumbSize.height / 2)
      val thumbCorners = CornerRadius(thumbSize.width / 2)
      drawRoundRect(Color.White, thumbOffset, thumbSize, thumbCorners)
      drawRoundRect(Color.Black.copy(alpha = 0.55f), thumbOffset, thumbSize, thumbCorners, style = Stroke(1.dp.toPx()))
    }
    TextField(
      value = hex,
      onValueChange = { input ->
        val digits = input.removePrefix("#")
        if (digits.length <= 6 && digits.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
          hex = input.uppercase()
          if (digits.length == 6) {
            val argb = 0xFF000000.toInt() or digits.toInt(16)
            val enteredColor = Color(argb)
            val next = enteredColor.paletteColor(with(ColorUtils) { argb.toHSL()[0] })
            selection = if (next.saturation == 0f) next.copy(hue = selection.hue) else next
            onColorChanged(selection.hue, enteredColor)
          }
        }
      },
      modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) hex = color.hexString() },
      label = "HEX",
      enabled = enabled,
      singleLine = true,
      textStyle = MiuixTheme.textStyles.main.copy(fontFamily = FontFamily.Monospace),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
      keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
      leadingIcon = {
        Box(
          Modifier.padding(start = 12.dp, end = 10.dp).size(26.dp).background(color, CircleShape)
            .border(1.dp, MiuixTheme.colorScheme.dividerLine, CircleShape),
        )
      },
    )
  }
}

@Composable
private fun Modifier.colorPointer(enabled: Boolean, onPick: (Float, Float) -> Unit): Modifier {
  val currentOnPick by rememberUpdatedState(onPick)
  return pointerInput(enabled) {
    if (!enabled) return@pointerInput
    awaitEachGesture {
      val down = awaitFirstDown()
      fun pick(position: Offset) {
        currentOnPick(
          (position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
          (position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f),
        )
      }
      down.consume()
      pick(down.position)
      while (true) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
        if (!change.pressed) break
        change.consume()
        pick(change.position)
      }
    }
  }
}

private data class PaletteColor(val hue: Float, val saturation: Float, val value: Float) {
  val color get() = Color.hsv(hue % 360f, saturation, value)
}

private fun Color.paletteColor(hue: Float): PaletteColor {
  val value = maxOf(red, green, blue)
  val saturation = if (value == 0f) 0f else (value - minOf(red, green, blue)) / value
  return PaletteColor(hue, saturation, value)
}

private fun Color.hexString() = "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()
