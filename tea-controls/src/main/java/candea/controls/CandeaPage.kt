package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaPage.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/**
 * A full-screen page: small uppercase app title, large lowercase page title, your content,
 * and an optional app bar at the bottom, with [appBarMenu] items under its buttons when expanded.
 */
@Composable
fun CandeaPage(
    appTitle: String,
    title: String,
    titleMaxLines: Int = 1,
    appBar: (@Composable RowScope.() -> Unit)? = null,
    appBarMenu: List<CandeaMenuItem> = emptyList(),
    /** The app's own picture behind the page (an album's cover), as a panorama has. */
    backdrop: PanoramaBackdrop? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(CandeaTheme.colors.background)) {
        if (backdrop != null) PanoramaBackdropLayer(backdrop, { 0f }, 1)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Text(
                text = appTitle,
                fontFamily = CandeaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = CandeaTheme.colors.textPrimary,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp),
            )
            Text(
                text = title,
                fontFamily = CandeaFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                style = CandeaTheme.colors.gradientText(CandeaTheme.colors.textPrimary),
                maxLines = titleMaxLines,
                modifier = Modifier.padding(start = 14.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
            )
            content()
            if (appBar != null || appBarMenu.isNotEmpty()) CandeaAppBar(appBar ?: {}, appBarMenu)
        }
    }
}

private val LocalAppBarExpanded = compositionLocalOf { false }
private val LocalAppBarCollapse = compositionLocalOf { {} }

/**
 * Bottom app bar: icon buttons; the ••• button reveals their labels and the [menu] items (lowercase
 * text actions, as the classic app bar menu). Put [CandeaAppBarButton]s in it.
 */
@Composable
fun CandeaAppBar(buttons: @Composable RowScope.() -> Unit, menu: List<CandeaMenuItem> = emptyList()) {
    var expanded by remember { mutableStateOf(false) }
    BackHandler(enabled = expanded) { expanded = false }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(CandeaTheme.colors.chrome)
            .animateContentSize(tween(150)),
    ) {
        CompositionLocalProvider(
            LocalAppBarExpanded provides expanded,
            LocalAppBarCollapse provides { expanded = false },
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 7.dp, bottom = if (expanded) 10.dp else 7.dp)
                        // Room for the dots when the bar has no buttons.
                        .heightIn(min = 34.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    content = buttons,
                )
                if (expanded) {
                    menu.forEach { item ->
                        Text(
                            text = item.label,
                            fontFamily = CandeaFontFamily,
                            fontSize = 20.sp,
                            color = if (item.enabled) CandeaTheme.colors.textPrimary else CandeaTheme.colors.textTertiary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = item.enabled) { expanded = false; item.onClick() }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                    if (menu.isNotEmpty()) Spacer(Modifier.height(8.dp))
                }
            }
        }
        val moreLabel = stringResource(R.string.candea_more)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clickable(onClickLabel = if (expanded) stringResource(R.string.candea_hide_labels) else stringResource(R.string.candea_show_labels)) { expanded = !expanded }
                .semantics { contentDescription = moreLabel }
                .padding(start = 24.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        // The "more" dots. candea-check: allow rounded-corners
                        .background(CandeaTheme.colors.textPrimary, CircleShape),
                )
            }
        }
    }
}

/** A round icon button for [CandeaAppBar]. [label] shows only while the bar is expanded. */
@Composable
fun CandeaAppBarButton(icon: Int, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    val showLabel = LocalAppBarExpanded.current
    val collapse = LocalAppBarCollapse.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(enabled = enabled) {
                collapse()
                onClick()
            },
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                // App bar buttons are the design's one round thing. candea-check: allow rounded-corners
                .border(2.dp, CandeaTheme.colors.textPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = CandeaTheme.colors.textPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
        if (showLabel) {
            Text(
                text = label,
                fontFamily = CandeaFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                color = CandeaTheme.colors.textPrimary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
