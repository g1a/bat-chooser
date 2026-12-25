package io.g1a.batchooser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource

/** The different tree shapes. */
@Composable
fun rememberTreeArt(): List<VectorArt> =
    listOf(R.drawable.tree_forked, R.drawable.tree_crooked).map {
        val image = ImageVector.vectorResource(it)
        remember(image) { VectorArt(image) }
    }

/** A tree [height] tall standing on [base]. */
fun DrawScope.drawTree(art: VectorArt, base: Offset, height: Float) {
    val scale = height / art.height
    withTransform({
        translate(base.x - art.width * scale / 2, base.y - height)
        scale(scale, scale, Offset.Zero)
    }) {
        with(art) { draw() }
    }
}
