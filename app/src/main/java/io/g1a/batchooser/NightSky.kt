package io.g1a.batchooser

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

// Positions are fractions of the screen's width; so are the heights.
private val trees = listOf(
    0.10f to 0.34f,
    0.27f to 0.22f,
    0.72f to 0.26f,
    0.90f to 0.40f,
)

/** How far the trunks reach into the hill, so that no edge floats on a slope. */
private const val TREE_SINK = 0.012f

/** The background that fills the whole screen behind everything else. */
@Composable
fun NightSky(
    modifier: Modifier = Modifier,
    moon: Moon = Moon.Full,
    bats: () -> List<Bat> = { emptyList() },
) {
    val moonArt = rememberMoonArt()
    val treeArt = rememberTreeArt()
    val art = rememberBatArt()
    val hillColors = rememberHillColors()
    Canvas(modifier.fillMaxSize().background(colorResource(R.color.night_sky))) {
        val moonCenter = Offset(size.width * 0.5f, size.height * 0.22f)
        drawMoon(moon, moonArt, moonCenter, size.width * 0.2f)
        drawHill(hillColors)
        val hill = Hill(size.width, size.height)
        trees.forEachIndexed { i, (x, height) ->
            val base = Offset(size.width * x, hill.top(x) + size.width * TREE_SINK)
            drawTree(treeArt[i % treeArt.size], base, size.width * height)
        }
        // Read while drawing, so that a new frame only redraws.
        bats().forEach { drawBat(art, it) }
    }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun NightSkyPreview() {
    val flock = with(LocalDensity.current) {
        Flock(Random(1)).apply { resize(360.dp.toPx(), 780.dp.toPx()) }
    }
    NightSky(bats = { flock.bats })
}

/** Each piece of the scene, side by side. */
@Preview(widthDp = 360, heightDp = 100)
@Composable
private fun ScenePiecesPreview() {
    val moonArt = rememberMoonArt()
    val treeArt = rememberTreeArt()
    val art = rememberBatArt()
    Canvas(Modifier.fillMaxSize().background(colorResource(R.color.night_sky))) {
        val unit = size.width / 5
        val middle = size.height / 2
        drawMoon(Moon.Full, moonArt, Offset(unit * 0.5f, middle), unit * 0.35f)
        drawMoon(Moon(0f, waxing = false), moonArt, Offset(unit * 1.5f, middle), unit * 0.35f)
        treeArt.forEachIndexed { i, shape ->
            val base = Offset(unit * (i + 2.5f), size.height * 0.9f)
            drawTree(shape, base, size.height * 0.8f)
        }
        drawBat(art, Bat(Point(unit * 4.5f, middle), unit * 0.7f, heading = 1.57f, flap = 0f))
    }
}

/** Waning along the top, then waxing along the bottom. */
@Preview(widthDp = 360, heightDp = 144)
@Composable
private fun MoonPhasesPreview() {
    val moonArt = rememberMoonArt()
    Canvas(Modifier.fillMaxSize().background(colorResource(R.color.night_sky))) {
        val unit = size.width / 5
        listOf(false, true).forEachIndexed { row, waxing ->
            val fractions = listOf(1f, 0.75f, 0.5f, 0.25f, 0f)
            (if (waxing) fractions.reversed() else fractions).forEachIndexed { i, fraction ->
                val center = Offset(unit * (i + 0.5f), size.height * (0.25f + 0.5f * row))
                drawMoon(Moon(fraction, waxing), moonArt, center, unit * 0.4f)
            }
        }
    }
}

/** One wing beat from left to right. */
@Preview(widthDp = 360, heightDp = 60)
@Composable
private fun BatFlapPreview() {
    val art = rememberBatArt()
    Canvas(Modifier.fillMaxSize().background(colorResource(R.color.night_sky))) {
        val unit = size.width / 6
        repeat(6) {
            val position = Point(unit * (it + 0.5f), size.height / 2)
            drawBat(art, Bat(position, unit * 0.8f, heading = 1.57f, flap = it / 6f))
        }
    }
}
