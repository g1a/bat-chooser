package io.g1a.batchooser

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview

/** The background that fills the whole screen behind everything else. */
@Composable
fun NightSky(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(colorResource(R.color.night_sky)))
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun NightSkyPreview() {
    NightSky()
}
