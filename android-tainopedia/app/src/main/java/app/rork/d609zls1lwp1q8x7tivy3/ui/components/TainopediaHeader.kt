package app.rork.d609zls1lwp1q8x7tivy3.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand

/**
 * The one header of the app: the owner's original emblem, its own lettering beside it, search and the menu.
 *
 * The app shell shows it above every destination, so screens never add a header of their own. Back
 * navigation belongs to the page below it. Both images are cut from the original logo by
 * scripts/extract-logo.py and must not be redrawn or replaced with typed text.
 *
 * [onSearch] and [onMenu] are null only before the content is ready. Their space stays reserved so the
 * logo does not move or resize when they appear.
 */
@Composable
fun TainopediaHeader(onSearch: (() -> Unit)?, onMenu: (() -> Unit)?, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier.fillMaxWidth().background(Brand.Ivory)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        val emblemWidth = (maxWidth * .165f).coerceIn(56.dp, 64.dp)
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(painterResource(R.drawable.logo_emblem), null, Modifier.width(emblemWidth), contentScale = ContentScale.FillWidth)
            Box(Modifier.weight(1f)) {
                Image(painterResource(R.drawable.logo_wordmark), "TAINOPEDIA", Modifier.widthIn(max = 260.dp).fillMaxWidth(), contentScale = ContentScale.FillWidth)
            }
            Row(Modifier.width(96.dp)) {
                if (onSearch != null) {
                    IconButton(onClick = onSearch, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Search, stringResource(R.string.search_app), Modifier.size(30.dp), tint = Brand.ForestDeep)
                    }
                }
                if (onMenu != null) {
                    IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Menu, stringResource(R.string.open_menu), Modifier.size(32.dp), tint = Brand.ForestDeep)
                    }
                }
            }
        }
    }
}
