package io.g1a.batchooser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.res.vectorResource

/** The bat vector, with its paths built once rather than on every frame. */
class BatArt(image: ImageVector) {
    private sealed interface Node

    private class Shape(val path: Path, val vector: VectorPath) : Node

    private class Group(val vector: VectorGroup, val children: List<Node>) : Node

    private val width = image.viewportWidth
    private val height = image.viewportHeight
    private val root = convert(image.root)

    private fun convert(node: VectorNode): Node = when (node) {
        is VectorGroup -> Group(node, node.map(::convert))
        is VectorPath -> Shape(
            node.pathData.toPath().apply { fillType = node.pathFillType },
            node,
        )
    }

    fun DrawScope.draw(bat: Bat) {
        val pose = batPose(bat)
        val scale = bat.span / width
        withTransform({
            translate(bat.position.x, bat.position.y + pose.bob)
            rotate(pose.lean, Offset.Zero)
            scale(scale, scale, Offset.Zero)
            translate(-width / 2, -height / 2)
        }) {
            draw(root, pose.wingLift)
        }
    }

    private fun DrawScope.draw(node: Node, wingLift: Float) {
        when (node) {
            is Shape -> node.vector.fill?.let {
                drawPath(node.path, it, node.vector.fillAlpha)
            }
            is Group -> with(node.vector) {
                // Clockwise raises a left wing and lowers a right one.
                val flap = when (name) {
                    "left_wing" -> wingLift
                    "right_wing" -> -wingLift
                    else -> 0f
                }
                val pivot = Offset(pivotX, pivotY)
                withTransform({
                    translate(translationX, translationY)
                    rotate(rotation + flap, pivot)
                    scale(scaleX, scaleY, pivot)
                }) {
                    node.children.forEach { draw(it, wingLift) }
                }
            }
        }
    }
}

@Composable
fun rememberBatArt(): BatArt {
    val image = ImageVector.vectorResource(R.drawable.bat)
    return remember(image) { BatArt(image) }
}

fun DrawScope.drawBat(art: BatArt, bat: Bat) {
    with(art) { draw(bat) }
}
