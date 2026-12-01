package ink.chyk.pass.features.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun ThemeColorPicker(state: ThemeColorUiState, actions: ThemeColorActions, modifier: Modifier) {
  BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
    val diameter = minOf(maxWidth, maxHeight, 360.dp)
    val canPick = !state.usesSystemDynamicColor
    if (diameter > 32.dp) {
      HueRingPicker(
        hue = state.hue,
        enabled = canPick,
        contentDescription = stringResource(MR.strings.theme_color_palette),
        onHueChanged = actions.onHueChanged,
        modifier = Modifier.size(diameter).alpha(if (canPick) 1f else 0.38f),
      )
    }
  }
}

@Composable
private fun HueRingPicker(
  hue: Float,
  enabled: Boolean,
  contentDescription: String,
  onHueChanged: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val hueColors = remember {
    listOf(
      Color.Red,
      Color.Yellow,
      Color.Green,
      Color.Cyan,
      Color.Blue,
      Color.Magenta,
      Color.Red,
    )
  }
  Canvas(
    modifier = modifier
      .semantics { this.contentDescription = contentDescription }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val center = Offset(size.width / 2f, size.height / 2f)
          down.consume()
          onHueChanged(down.position.hueAround(center))
          do {
            val event = awaitPointerEvent()
            event.changes.forEach { change ->
              if (change.pressed) {
                onHueChanged(change.position.hueAround(center))
              }
              change.consume()
            }
          } while (event.changes.any { it.pressed })
        }
      },
  ) {
    val ringWidth = 32.dp.toPx()
    val ringRadius = size.minDimension / 2f - ringWidth / 2f
    drawCircle(
      brush = Brush.sweepGradient(hueColors, center),
      radius = ringRadius,
      style = Stroke(ringWidth),
    )

    val angle = hue / 180f * PI.toFloat()
    val indicatorCenter = center + Offset(
      x = cos(angle) * ringRadius,
      y = sin(angle) * ringRadius,
    )
    drawCircle(Color.White, radius = 10.dp.toPx(), center = indicatorCenter)
    drawCircle(
      color = Color.Black.copy(alpha = 0.55f),
      radius = 10.dp.toPx(),
      center = indicatorCenter,
      style = Stroke(2.dp.toPx()),
    )
  }
}

private fun Offset.hueAround(center: Offset): Float {
  val degrees = atan2(y - center.y, x - center.x) * 180f / PI.toFloat()
  return (degrees + 360f) % 360f
}
