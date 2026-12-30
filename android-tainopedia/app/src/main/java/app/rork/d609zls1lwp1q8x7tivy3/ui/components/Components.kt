package app.rork.d609zls1lwp1q8x7tivy3.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.Art
import app.rork.d609zls1lwp1q8x7tivy3.data.CulturalEvent
import app.rork.d609zls1lwp1q8x7tivy3.data.GeoPoint
import app.rork.d609zls1lwp1q8x7tivy3.data.Listing
import app.rork.d609zls1lwp1q8x7tivy3.data.SitePhoto
import app.rork.d609zls1lwp1q8x7tivy3.data.Verification
import app.rork.d609zls1lwp1q8x7tivy3.domain.CatalogItem
import app.rork.d609zls1lwp1q8x7tivy3.domain.placeName
import app.rork.d609zls1lwp1q8x7tivy3.domain.toItem
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.currentLocale
import app.rork.d609zls1lwp1q8x7tivy3.ui.directionsRoute
import app.rork.d609zls1lwp1q8x7tivy3.ui.drawable
import app.rork.d609zls1lwp1q8x7tivy3.ui.formatDateRange
import app.rork.d609zls1lwp1q8x7tivy3.ui.isScene
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand

/** Standard scrolling page: one readable column that stays centered on wide screens. */
@Composable
fun Page(title: String? = null, subtitle: String? = null, showBack: Boolean = false, onBack: (() -> Unit)? = null, content: LazyListScope.() -> Unit) {
    val app = LocalApp.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (showBack) item(key = "page-back") { BackLink(onBack ?: app.back) }
            if (title != null) item(key = "page-title") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, color = Brand.ForestDeep)
                    if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Brand.InkSoft)
                }
            }
            content()
        }
    }
}

@Composable
fun BackLink(onBack: () -> Unit) {
    Row(
        Modifier.clip(CircleShape).clickableRole(onBack).heightIn(min = 48.dp).padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = Brand.Forest)
        Text(stringResource(R.string.back), style = MaterialTheme.typography.labelLarge, color = Brand.Forest)
    }
}

@Composable
fun ArtImage(art: Art, modifier: Modifier = Modifier, contentScale: ContentScale = if (art.isScene) ContentScale.Crop else ContentScale.Fit) {
    AsyncImage(model = art.drawable, contentDescription = null, modifier = modifier, contentScale = contentScale)
}

/** A photograph of the real place, always with its credit and license. */
@Composable
fun CreditedPhoto(photo: SitePhoto, name: String) {
    val app = LocalApp.current
    Column {
        AsyncImage(model = photo.drawable, contentDescription = stringResource(R.string.photo_of, name), modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
        Text(stringResource(R.string.photo_credit, photo.credit), Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            listOf(photo.license to photo.licenseUrl, stringResource(R.string.photo_source) to photo.sourceUrl).forEach { (words, url) ->
                Box(Modifier.clickableRole { app.openLink(url) }.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
                    Text(words, style = MaterialTheme.typography.bodySmall, color = Brand.Turquoise, textDecoration = TextDecoration.Underline)
                }
            }
        }
    }
}

/** A street address that opens guidance inside the app. */
@Composable
fun AddressLink(address: String, name: String? = null, point: GeoPoint? = null) {
    val app = LocalApp.current
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(role = Role.Button, onClickLabel = stringResource(R.string.get_directions)) { app.go(directionsRoute(address, name, point)) }.heightIn(min = 48.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Filled.Place, null, Modifier.size(20.dp), tint = Brand.Turquoise)
        Text(address, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Brand.Turquoise, textDecoration = TextDecoration.Underline)
    }
}

/** The street address on a details page, or a plain statement that none was provided. */
@Composable
fun AddressCard(address: String?, name: String, point: GeoPoint? = null, source: String? = null) {
    val app = LocalApp.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (address == null) {
                Fact(stringResource(R.string.street_address), null)
            } else {
                Text(stringResource(R.string.street_address), style = MaterialTheme.typography.labelSmall, color = Brand.InkSoft)
                AddressLink(address, name, point)
                if (source != null) Text(stringResource(R.string.address_source, source), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
                PrimaryButton(stringResource(R.string.get_directions)) { app.go(directionsRoute(address, name, point)) }
            }
        }
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, color: Color = Brand.Paper, content: @Composable ColumnScope.() -> Unit) {
    val shape = MaterialTheme.shapes.medium
    val border = BorderStroke(1.dp, Brand.Hairline)
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = shape, color = color, border = border, shadowElevation = 1.5.dp) { Column(content = content) }
    } else {
        Surface(modifier = modifier, shape = shape, color = color, border = border, shadowElevation = 1.dp) { Column(content = content) }
    }
}

@Composable
fun SectionHeading(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = Brand.ForestDeep)
        if (action != null) {
            Row(Modifier.clip(CircleShape).clickableRole(onAction).heightIn(min = 48.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(action, style = MaterialTheme.typography.labelMedium, color = Brand.Turquoise)
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(20.dp), tint = Brand.Turquoise)
            }
        }
    }
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier.fillMaxWidth(), singleLine = true,
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Brand.ForestDeep) },
        trailingIcon = if (value.isNotEmpty()) {
            { IconButton(onClick = { onChange("") }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear_search)) } }
        } else null,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Brand.Paper, unfocusedContainerColor = Brand.Field, unfocusedBorderColor = Brand.Hairline, focusedBorderColor = Brand.Forest),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
    )
}

/** Looks like the search field and opens the search screen. */
@Composable
fun SearchLauncher(placeholder: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = Brand.Field, border = BorderStroke(1.dp, Brand.Hairline), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.heightIn(min = 54.dp).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Outlined.Search, null, tint = Brand.ForestDeep)
            Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = Brand.InkSoft)
        }
    }
}

@Composable
fun <T> ChipRow(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val isSelected = option == selected
            val fill by animateColorAsState(if (isSelected) Brand.ForestDeep else Brand.Paper, label = "chip")
            Surface(
                onClick = { onSelect(option) }, shape = CircleShape, color = fill,
                border = if (isSelected) null else BorderStroke(1.dp, Brand.Hairline),
                modifier = Modifier.semantics { this.selected = isSelected },
            ) {
                Box(Modifier.heightIn(min = 44.dp).padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                    Text(label(option), style = MaterialTheme.typography.labelMedium, color = if (isSelected) Brand.Paper else Brand.Ink)
                }
            }
        }
    }
}

/** Two or more equal choices, such as Month and Week. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    Surface(shape = CircleShape, color = Brand.Paper, border = BorderStroke(1.dp, Brand.Hairline)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup()) {
            options.forEach { option ->
                val on = option == selected
                val fill by animateColorAsState(if (on) Brand.Leaf else Color.Transparent, label = "segment")
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(CircleShape).background(fill).selectable(selected = on, role = Role.RadioButton) { onSelect(option) }.heightIn(min = 50.dp).padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(label(option), style = MaterialTheme.typography.labelLarge, color = if (on) Brand.ForestDeep else Brand.InkSoft, textAlign = TextAlign.Center) }
            }
        }
    }
}

/** [options] pairs a stable value with the words shown for it. */
@Composable
fun FilterDropdown(label: String, value: String?, options: List<Pair<String, String>>, onChange: (String?) -> Unit, modifier: Modifier = Modifier, anyLabel: String = stringResource(R.string.any)) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Surface(onClick = { open = true }, shape = MaterialTheme.shapes.small, color = if (value != null) Brand.Leaf else Brand.Paper, border = BorderStroke(1.dp, Brand.Hairline), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.heightIn(min = 50.dp).padding(start = 12.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(options.firstOrNull { it.first == value }?.second ?: label, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Outlined.KeyboardArrowDown, null, Modifier.size(22.dp))
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Brand.Paper) {
            DropdownMenuItem(text = { Text(anyLabel) }, onClick = { onChange(null); open = false }, trailingIcon = if (value == null) { { Icon(Icons.Outlined.Check, null) } } else null)
            options.forEach { (key, words) ->
                DropdownMenuItem(text = { Text(words) }, onClick = { onChange(key); open = false }, trailingIcon = if (value == key) { { Icon(Icons.Outlined.Check, null) } } else null)
            }
        }
    }
}

@Composable
fun Tag(text: String, color: Color = Brand.Leaf, modifier: Modifier = Modifier) {
    Text(text, modifier.background(color, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = Brand.Ink)
}

@Composable
fun VerificationTag(verification: Verification) = Tag(verification.label.text(), if (verification == Verification.PENDING) Brand.Field else Brand.Leaf)

@Composable
fun BookmarkButton(itemKey: String, title: String, modifier: Modifier = Modifier) {
    val app = LocalApp.current
    val saved = itemKey in app.saved
    val tint by animateColorAsState(if (saved) Brand.Forest else Brand.Ink, label = "bookmark")
    IconButton(onClick = { app.toggleSaved(itemKey) }, modifier = modifier.size(48.dp)) {
        Icon(if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, stringResource(if (saved) R.string.remove_saved else R.string.save_item, title), Modifier.size(28.dp), tint = tint)
    }
}

@Composable
fun ListingCard(listing: Listing) {
    val app = LocalApp.current
    Card(Modifier.fillMaxWidth(), onClick = { app.go("listing/${listing.id}") }) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (listing.photo != null) {
                AsyncImage(model = listing.photo.drawable, contentDescription = null, modifier = Modifier.size(104.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
            } else {
                Box(Modifier.size(104.dp).clip(CircleShape).background(Brand.Field).padding(10.dp), contentAlignment = Alignment.Center) { ArtImage(listing.category.art, Modifier.fillMaxSize()) }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(listing.name.text(), style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
                Text(listing.category.label.text(), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
                if (listing.address != null) AddressLink(listing.address, listing.name.text(), listing.point) else PlaceLine(listing.placeName.text())
                if (listing.isDemo) Tag(stringResource(R.string.demo_listing), Brand.GoldSoft) else VerificationTag(listing.verification)
            }
            BookmarkButton(listing.toItem().key, listing.name.text(), Modifier.align(Alignment.Top))
        }
    }
}

@Composable
fun EventCard(event: CulturalEvent) {
    val app = LocalApp.current
    Card(Modifier.fillMaxWidth(), onClick = { app.go("event/${event.id}") }) {
        Box(Modifier.fillMaxWidth().heightIn(min = 150.dp)) {
            ArtImage(event.art, Modifier.fillMaxWidth().matchParentSize())
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag(event.status.label.text())
                if (event.isDemo) Tag(stringResource(R.string.demo), Brand.GoldSoft)
            }
            Surface(Modifier.align(Alignment.TopEnd).padding(10.dp), shape = CircleShape, color = Brand.Paper) { BookmarkButton(event.toItem().key, event.title.text()) }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(event.title.text(), style = MaterialTheme.typography.headlineSmall, color = Brand.ForestDeep)
            EventFacts(event)
        }
    }
}

/** Generic row for search, saved items and lists. */
@Composable
fun ItemRow(item: CatalogItem, subtitle: String = item.subtitle.text(), tag: (@Composable () -> Unit)? = null) {
    val app = LocalApp.current
    LinkRow(item.art, item.title.text(), subtitle, onClick = { app.go(item.route) }, tag = tag) { BookmarkButton(item.key, item.title.text()) }
}

@Composable
fun LinkRow(art: Art?, title: String, subtitle: String? = null, onClick: () -> Unit, tag: (@Composable () -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Card(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (art != null) ArtImage(art, Modifier.size(width = if (art.isScene) 84.dp else 64.dp, height = 64.dp).clip(RoundedCornerShape(10.dp)))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Brand.ForestDeep)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
                tag?.invoke()
            }
            trailing()
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.InkSoft)
        }
    }
}

@Composable
fun Notice(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().background(Brand.GoldSoft.copy(alpha = .55f), MaterialTheme.shapes.small).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Outlined.Info, null, Modifier.size(22.dp), tint = Brand.Clay)
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun PrimaryButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = CircleShape) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(text: String, external: Boolean = false, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = CircleShape, border = BorderStroke(1.dp, Brand.Forest)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
        if (external) Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, Modifier.padding(start = 8.dp).size(18.dp))
    }
}

@Composable
fun EmptyState(title: String, body: String, art: Art = Art.CEIBA, action: String? = null, onAction: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ArtImage(art, Modifier.size(130.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Brand.InkSoft, textAlign = TextAlign.Center)
        if (action != null) SecondaryButton(action, onClick = onAction)
    }
}

@Composable
fun Fact(label: String, value: String?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Brand.InkSoft)
        Text(value ?: stringResource(R.string.not_provided), style = MaterialTheme.typography.bodyMedium, color = if (value == null) Brand.InkSoft else Brand.Ink)
    }
}

@Composable
fun FactCard(facts: List<Pair<String, String?>>) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { facts.forEach { Fact(it.first, it.second) } } }
}

@Composable
fun IconLine(icon: ImageVector, text: String, tint: Color = Brand.Forest) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(21.dp), tint = tint)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun FormField(label: String, value: String, onChange: (String) -> Unit, lines: Int = 1, error: String? = null, keyboard: KeyboardOptions = KeyboardOptions.Default) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), minLines = lines, singleLine = lines == 1,
        isError = error != null, supportingText = error?.let { { Text(it) } }, shape = MaterialTheme.shapes.small, keyboardOptions = keyboard,
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Brand.Paper, unfocusedContainerColor = Brand.Paper, errorContainerColor = Brand.Paper),
    )
}

@Composable
fun EventFacts(event: CulturalEvent) {
    IconLine(Icons.Outlined.CalendarMonth, formatDateRange(event.start, event.end, currentLocale()))
    IconLine(Icons.Outlined.Place, event.location.text(), Brand.Turquoise)
    IconLine(Icons.Outlined.Group, stringResource(R.string.hosted_by, event.host.text()))
}

@Composable
fun PlaceLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Filled.Place, null, Modifier.size(18.dp), tint = Brand.Turquoise)
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

fun Modifier.clickableRole(onClick: () -> Unit): Modifier = clickable(role = Role.Button, onClick = onClick)
