package io.g1a.batchooser

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath

/**
 * A vector drawable with its paths built once rather than on every frame.
 * Only filled paths and groups are drawn.
 */
class VectorArt(image: ImageVector) {
    private sealed interface Node

    private class Shape(val path: Path, val vector: VectorPath) : Node

    private class Group(val vector: VectorGroup, val children: List<Node>) : Node

    val width = image.viewportWidth
    val height = image.viewportHeight
    private val root = convert(image.root)

    private fun convert(node: VectorNode): Node = when (node) {
        is VectorGroup -> Group(node, node.map(::convert))
        is VectorPath -> Shape(
            node.pathData.toPath().apply { fillType = node.pathFillType },
            node,
        )
    }

    /**
     * Draws in viewport units. [turn] gives extra degrees, clockwise about its
     * pivot, for the group with a given name.
     */
    fun DrawScope.draw(turn: (String) -> Float = { 0f }) {
        draw(root, turn)
    }

    private fun DrawScope.draw(node: Node, turn: (String) -> Float) {
        when (node) {
            is Shape -> node.vector.fill?.let {
                drawPath(node.path, it, node.vector.fillAlpha)
            }
            is Group -> with(node.vector) {
                val pivot = Offset(pivotX, pivotY)
                withTransform({
                    translate(translationX, translationY)
                    rotate(rotation + turn(name), pivot)
                    scale(scaleX, scaleY, pivot)
                }) {
                    node.children.forEach { draw(it, turn) }
                }
            }
        }
    }
}
