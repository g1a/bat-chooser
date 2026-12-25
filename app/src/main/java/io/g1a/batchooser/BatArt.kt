package io.g1a.batchooser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource

@Composable
fun rememberBatArt(): VectorArt {
    val image = ImageVector.vectorResource(R.drawable.bat)
    return remember(image) { VectorArt(image) }
}

fun DrawScope.drawBat(art: VectorArt, bat: Bat) {
    val pose = batPose(bat)
    val scale = bat.span / art.width
    withTransform({
        translate(bat.position.x, bat.position.y + pose.bob)
        rotate(pose.lean, Offset.Zero)
        scale(scale, scale, Offset.Zero)
        translate(-art.width / 2, -art.height / 2)
    }) {
        with(art) {
            // Clockwise raises a left wing and lowers a right one.
            draw { group ->
                when (group) {
                    "left_wing" -> pose.wingLift
                    "right_wing" -> -pose.wingLift
                    else -> 0f
                }
            }
        }
    }
}
