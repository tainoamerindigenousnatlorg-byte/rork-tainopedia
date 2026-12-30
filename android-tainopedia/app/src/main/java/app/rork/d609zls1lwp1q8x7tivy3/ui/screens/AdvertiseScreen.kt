package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.currentLocale
import app.rork.d609zls1lwp1q8x7tivy3.ui.formatDateRange
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import coil3.compose.AsyncImage
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val linkTargets = listOf("learn-hub" to R.string.tab_learn, "directory" to R.string.tab_directory, "events" to R.string.tab_events, "highered" to R.string.higher_education)

private suspend fun imageSize(context: Context, uri: Uri): Pair<Int, Int>? = withContext(Dispatchers.IO) {
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth > 0) bounds.outWidth to bounds.outHeight else null
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }
}

private fun isWebAddress(value: String): Boolean {
    val uri = value.trim().toUri()
    return uri.scheme == "https" && uri.host.orEmpty().contains('.')
}

@Composable
fun AdvertiseScreen() {
    val app = LocalApp.current
    val context = LocalContext.current
    val campaigns = app.catalog.campaigns
    val today = remember { LocalDate.now() }
    var month by rememberSaveable { mutableStateOf(today) }
    var days by rememberSaveable { mutableStateOf(emptySet<LocalDate>()) }
    var banner by rememberSaveable { mutableStateOf<String?>(null) }
    var size by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var measured by remember { mutableStateOf(false) }
    var internal by rememberSaveable { mutableStateOf(false) }
    var address by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf<String?>(null) }
    var tried by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { if (it != null) banner = it.toString() }
    LaunchedEffect(banner) {
        measured = false
        size = banner?.let { imageSize(context, it.toUri()) }
        measured = banner != null
    }
    val bannerOk = size == (Advertising.BANNER_WIDTH to Advertising.BANNER_HEIGHT)
    val linkOk = if (internal) target != null else isWebAddress(address)
    val ready = days.isNotEmpty() && bannerOk && linkOk
    val locale = currentLocale()

    Page(stringResource(R.string.advertise), stringResource(R.string.ad_subtitle), showBack = true) {
        item { Notice(stringResource(R.string.ad_demo)) }
        item { SectionHeading(stringResource(R.string.ad_dates)) }
        item {
            CalendarCard(
                anchor = month, week = false, onAnchor = { month = it }, marked = { it in days }, selected = { it in days },
                enabled = { !it.isBefore(today) && Advertising.slotsLeft(campaigns, it) > 0 }, onDay = { days = if (it in days) days - it else days + it },
                describe = { stringResource(R.string.ad_slots_left, Advertising.slotsLeft(campaigns, it)) },
            )
        }
        item { Text(stringResource(R.string.ad_dates_note, Advertising.SAMPLE_DAILY_SLOTS), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft) }
        if (days.isNotEmpty()) item {
            Text(days.sorted().joinToString("\n") { "${formatDateRange(it, it, locale)}" }, style = MaterialTheme.typography.bodyMedium)
        }
        if (tried && days.isEmpty()) item { ErrorText(stringResource(R.string.ad_need_date)) }

        item { SectionHeading(stringResource(R.string.ad_banner)) }
        banner?.let { uri ->
            item { AsyncImage(uri, stringResource(R.string.ad_banner_preview), Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Fit) }
            if (measured) item {
                val dimensions = size
                when {
                    bannerOk -> Text(stringResource(R.string.ad_banner_ok), style = MaterialTheme.typography.bodyMedium)
                    dimensions != null -> ErrorText(stringResource(R.string.ad_banner_wrong, dimensions.first, dimensions.second))
                    else -> ErrorText(stringResource(R.string.ad_banner_unreadable))
                }
            }
        }
        item { SecondaryButton(stringResource(if (banner == null) R.string.ad_pick else R.string.ad_pick_other)) { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } }
        if (tried && banner == null) item { ErrorText(stringResource(R.string.ad_need_banner)) }

        item { SectionHeading(stringResource(R.string.ad_link)) }
        item { Segmented(listOf(false, true), internal, { stringResource(if (it) R.string.ad_link_internal else R.string.ad_link_external) }) { internal = it } }
        item {
            if (internal) FilterDropdown(stringResource(R.string.ad_choose_page), target, linkTargets.map { it.first to stringResource(it.second) }, { target = it }, Modifier.fillMaxWidth(), stringResource(R.string.ad_choose_page))
            else FormField(stringResource(R.string.ad_address), address, { address = it }, error = stringResource(R.string.ad_need_link).takeIf { tried && !linkOk }, keyboard = KeyboardOptions(keyboardType = KeyboardType.Uri))
        }
        if (tried && internal && !linkOk) item { ErrorText(stringResource(R.string.ad_need_page)) }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.ad_days, days.size, Advertising.DAILY_RATE.money()), style = MaterialTheme.typography.bodyLarge)
                    MoneyLine(stringResource(R.string.line_total), Advertising.total(days.size), strong = true)
                    Text(stringResource(R.string.ad_no_fee), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
                }
            }
        }
        item { PrimaryButton(stringResource(R.string.ad_check)) { tried = true } }
        if (tried && ready) item { Notice(stringResource(R.string.ad_done)) }
    }
}

@Composable
private fun ErrorText(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
