package io.g1a.batchooser

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlin.random.Random

/** The whole game: the night sky, with touches tracked on top of it. */
@Composable
fun GameScreen() {
    val game = remember {
        Game(Chooser(Random.Default, SystemClock::uptimeMillis), Flock(Random.Default))
    }
    var moon by remember { mutableStateOf(Moon.Full) }
    var bats by remember { mutableStateOf(emptyList<Bat>()) }
    var markers by remember { mutableStateOf(emptyList<Point>()) }

    var idle by remember { mutableStateOf(true) }
    var about by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(game) {
        var last = withFrameNanos { it }
        while (true) {
            val nanos = withFrameNanos { it }
            game.tick((nanos - last) / 1e9f)
            last = nanos
            bats = game.bats
            markers = game.candidates.values.toList()
            idle = game.state == ChooserState.Idle
            moon = moonFor(game.state, SystemClock.uptimeMillis())
        }
    }

    // Frames stop while the app is away, but the countdown's clock does not.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        game.reset()
        bats = game.bats
        markers = emptyList()
        moon = Moon.Full
        idle = true
    }

    if (about) {
        val context = LocalContext.current
        val version = remember {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        }
        AboutScreen(version, onClose = { about = false })
        return
    }

    Box(
        Modifier.fillMaxSize()
            .onSizeChanged { game.resize(it.width.toFloat(), it.height.toFloat()) }
            .pointerInput(game) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach {
                            game.pointer(
                                it.id.value.toInt(),
                                Point(it.position.x, it.position.y),
                                it.pressed,
                                // The button has had its chance to take a new touch.
                                claimed = !it.previousPressed && it.isConsumed,
                            )
                        }
                        markers = game.candidates.values.toList()
                        idle = game.state == ChooserState.Idle
                    }
                }
            },
    ) {
        NightSky(moon = moon, bats = { bats })
        TouchMarkers(markers)
        if (idle) {
            AboutButton(
                onClick = { about = true },
                modifier = Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(12.dp),
            )
        }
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
