package io.g1a.batchooser

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** The whole game: the night sky, with touches tracked on top of it. */
@Composable
fun GameScreen() {
    val game = remember { Game(Chooser(Random.Default, SystemClock::uptimeMillis)) }
    var moon by remember { mutableStateOf(Moon.Full) }
    var seconds by remember { mutableFloatStateOf(0f) }
    var touches by remember { mutableStateOf(emptyMap<Int, Point>()) }

    LaunchedEffect(game) {
        while (true) {
            val nanos = withFrameNanos { it }
            // Wrapped so that a Float stays precise however long the app runs.
            seconds = (nanos % 60_000_000_000L) / 1e9f
            game.tick()
            moon = moonFor(game.state, SystemClock.uptimeMillis())
        }
    }

    Box(
        Modifier.fillMaxSize().pointerInput(game) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent().changes.forEach {
                        game.pointer(
                            it.id.value.toInt(),
                            Point(it.position.x, it.position.y),
                            it.pressed,
                        )
                    }
                    touches = game.touches
                }
            }
        },
    ) {
        NightSky(moon = moon, seconds = { seconds })
        TouchMarkers(touches.values)
    }
}

/** A temporary ring around each finger, wide enough to show past the fingertip. */
@Composable
fun TouchMarkers(points: Collection<Point>, modifier: Modifier = Modifier) {
    val color = colorResource(R.color.full_moon)
    Canvas(modifier.fillMaxSize()) {
        points.forEach {
            drawCircle(color, 48.dp.toPx(), Offset(it.x, it.y), style = Stroke(4.dp.toPx()))
        }
    }
}

@Preview(widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF4C5060)
@Composable
private fun TouchMarkersPreview() {
    TouchMarkers(listOf(Point(250f, 600f), Point(700f, 1400f)))
}
