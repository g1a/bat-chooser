package io.g1a.batchooser

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A small, quiet "i" in a circle that opens the About screen. */
@Composable
fun AboutButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = colorResource(R.color.full_moon)
    val label = stringResource(R.string.about)
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(28.dp).border(2.dp, color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("i", color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** What the app is, who made it, and its privacy policy. */
@Composable
fun AboutScreen(version: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler(onBack = onClose)
    val color = colorResource(R.color.full_moon)
    val uris = LocalUriHandler.current

    @Composable
    fun Body(text: String, modifier: Modifier = Modifier) =
        Text(text, modifier, color = color, fontSize = 16.sp, lineHeight = 22.sp)

    @Composable
    fun Heading(text: String) = Text(
        text,
        Modifier.padding(top = 24.dp, bottom = 8.dp),
        color = color,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
    )

    @Composable
    fun Link(url: String) = Text(
        url,
        // There may be no browser to open it, so the address is shown too.
        Modifier.clickable { runCatching { uris.openUri(url) } }.padding(vertical = 12.dp),
        color = color,
        fontSize = 16.sp,
        textDecoration = TextDecoration.Underline,
    )

    Column(
        modifier
            .fillMaxSize()
            .background(colorResource(R.color.night_sky))
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            stringResource(R.string.app_name),
            color = color,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
        Body(stringResource(R.string.about_version, version))
        Body(stringResource(R.string.about_author))

        Heading(stringResource(R.string.about_contact_heading))
        Link(stringResource(R.string.about_contact_url))

        Heading(stringResource(R.string.about_license_heading))
        Body(stringResource(R.string.about_license))

        Heading(stringResource(R.string.about_privacy_heading))
        Body(stringResource(R.string.about_privacy))
        Link(stringResource(R.string.about_privacy_url))

        Text(
            stringResource(R.string.close),
            Modifier
                .padding(top = 24.dp)
                .border(2.dp, color, CircleShape)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClose)
                .padding(horizontal = 32.dp, vertical = 14.dp),
            color = color,
            fontSize = 16.sp,
        )
    }
}

@Preview
@Composable
private fun AboutButtonPreview() {
    AboutButton(onClick = {}, Modifier.background(colorResource(R.color.night_sky)))
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun AboutScreenPreview() {
    AboutScreen(version = "0.1", onClose = {})
}
