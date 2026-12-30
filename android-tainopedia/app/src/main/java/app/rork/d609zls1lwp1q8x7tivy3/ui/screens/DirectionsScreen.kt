package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentCallbacks2
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.GeoPoint
import app.rork.d609zls1lwp1q8x7tivy3.guidance.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import com.google.android.gms.maps.GoogleMap
import com.google.android.libraries.navigation.NavigationView
import com.google.android.libraries.navigation.Navigator
import kotlinx.coroutines.CancellationException

private sealed interface Phase {
    data object Form : Phase
    data object Preparing : Phase
    data class Guiding(val navigator: Navigator, val matched: String?) : Phase
    data class Failed(val problem: GuidanceProblem) : Phase
}

fun parsePoint(text: String?): GeoPoint? {
    val parts = text.orEmpty().split('_').mapNotNull { it.toDoubleOrNull() }
    return if (parts.size == 2) GeoPoint(parts[0], parts[1]) else null
}

/** Guides to an address inside the app. Arriving from a tapped address starts at once; the menu entry starts empty. */
@Composable
fun DirectionsScreen(startAddress: String = "", name: String = "", point: GeoPoint? = null) {
    val app = LocalApp.current
    val context = LocalContext.current
    val activity = LocalActivity.current
    val focus = LocalFocusManager.current
    val appName = stringResource(R.string.app_name_navigation)
    var address by rememberSaveable { mutableStateOf(startAddress) }
    var modeName by rememberSaveable { mutableStateOf(TravelMode.DRIVE.name) }
    val mode = TravelMode.valueOf(modeName)
    // Survives rotation, so a trip in progress resumes instead of returning to the form.
    var wanted by rememberSaveable { mutableStateOf(startAddress.isNotBlank() && GuidanceKey.isConnected) }
    var attempt by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf<Phase>(if (wanted) Phase.Preparing else Phase.Form) }
    var arrived by rememberSaveable { mutableStateOf(false) }
    val typedAddress = address.trim()
    // The published name and position belong to the published address only.
    val isPublished = typedAddress == startAddress.trim()
    val title = if (isPublished && name.isNotBlank()) name else typedAddress

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { answers ->
        val allowed = answers[Manifest.permission.ACCESS_FINE_LOCATION] ?: context.has(Manifest.permission.ACCESS_FINE_LOCATION)
        if (allowed) attempt++ else { wanted = false; phase = Phase.Failed(GuidanceProblem.LOCATION_PERMISSION) }
    }

    fun start() {
        focus.clearFocus()
        arrived = false
        wanted = true
        phase = Phase.Preparing
        attempt++
    }

    fun stop() {
        (phase as? Phase.Guiding)?.navigator?.finish()
        wanted = false
        phase = Phase.Form
    }

    LaunchedEffect(attempt) {
        if (!wanted || activity == null) return@LaunchedEffect
        if (!context.has(Manifest.permission.ACCESS_FINE_LOCATION)) {
            permission.launch(
                buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
                }.toTypedArray(),
            )
            return@LaunchedEffect
        }
        var navigator: Navigator? = null
        try {
            val destination = point.takeIf { isPublished }?.let { Destination(it, null) } ?: findAddress(context, typedAddress)
            acceptTerms(activity, appName)
            navigator = openNavigator(activity)
            navigator.guideTo(destination, title, mode)
            phase = Phase.Guiding(navigator, destination.matched)
        } catch (e: CancellationException) {
            if (!activity.isChangingConfigurations) navigator?.finish()
            throw e
        } catch (e: GuidanceException) {
            navigator?.finish()
            wanted = false
            phase = Phase.Failed(e.problem)
        }
    }

    val googleMaps = {
        val destination = if (isPublished && name.isNotBlank()) "$name, $typedAddress" else typedAddress
        app.openLink("https://www.google.com/maps/dir/?api=1&destination=${Uri.encode(destination)}&travelmode=${if (mode == TravelMode.WALK) "walking" else "driving"}")
    }

    when (val current = phase) {
        is Phase.Guiding -> GuidanceMap(current, title, typedAddress, arrived, onArrived = { arrived = true }, onStop = ::stop)
        Phase.Preparing -> Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BackLink { wanted = false; app.back() }
            Column(Modifier.fillMaxWidth().padding(top = 48.dp).semantics { liveRegion = LiveRegionMode.Polite }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                CircularProgressIndicator(color = Brand.Forest)
                Text(stringResource(R.string.directions_preparing), style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
                Text(title, style = MaterialTheme.typography.bodyLarge)
            }
        }
        else -> Page(stringResource(R.string.directions), name.takeIf { it.isNotBlank() && isPublished }, showBack = true) {
            if (!GuidanceKey.isConnected) item { Notice(stringResource(R.string.directions_no_key)) }
            if (current is Phase.Failed) {
                item { Box(Modifier.semantics { liveRegion = LiveRegionMode.Assertive }) { Notice(stringResource(current.problem.message)) } }
                if (current.problem == GuidanceProblem.LOCATION_PERMISSION) item {
                    SecondaryButton(stringResource(R.string.open_phone_settings), external = true) {
                        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
                    }
                }
            }
            item {
                FormField(stringResource(R.string.field_address), address, { address = it }, keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done))
            }
            item { Segmented(TravelMode.entries, mode, { stringResource(if (it == TravelMode.DRIVE) R.string.travel_drive else R.string.travel_walk) }) { modeName = it.name } }
            if (GuidanceKey.isConnected) {
                item { PrimaryButton(stringResource(R.string.directions_start), enabled = typedAddress.isNotEmpty(), onClick = ::start) }
                if (typedAddress.isNotEmpty()) item { SecondaryButton(stringResource(R.string.open_google_maps), external = true, onClick = googleMaps) }
            } else {
                item { PrimaryButton(stringResource(R.string.open_google_maps), enabled = typedAddress.isNotEmpty(), onClick = googleMaps) }
            }
            item { Text(stringResource(R.string.directions_privacy), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft) }
        }
    }
}

private val GuidanceProblem.message: Int
    get() = when (this) {
        GuidanceProblem.ADDRESS_NOT_FOUND -> R.string.directions_not_found
        GuidanceProblem.TERMS_DECLINED -> R.string.directions_terms
        GuidanceProblem.NOT_AUTHORIZED -> R.string.directions_not_authorized
        GuidanceProblem.NETWORK -> R.string.directions_network
        GuidanceProblem.LOCATION_PERMISSION -> R.string.directions_permission
        GuidanceProblem.LOCATION_OFF -> R.string.directions_location_off
        GuidanceProblem.LOCATION_UNKNOWN -> R.string.directions_location_unknown
        GuidanceProblem.NO_ROUTE -> R.string.directions_no_route
        GuidanceProblem.QUOTA -> R.string.directions_quota
        GuidanceProblem.UNKNOWN -> R.string.directions_failed
    }

private fun android.content.Context.has(permission: String) = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

/** Google's own navigation map: route, turns, lanes, spoken directions and automatic rerouting. */
@SuppressLint("MissingPermission") // Guidance only starts after precise location was allowed.
@Composable
private fun GuidanceMap(guiding: Phase.Guiding, title: String, address: String, arrived: Boolean, onArrived: () -> Unit, onStop: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val navigator = guiding.navigator
    val currentOnArrived by rememberUpdatedState(onArrived)
    val view = remember(navigator) { NavigationView(context) }

    DisposableEffect(view) {
        // The view arrives after the page has started, so each step it missed is replayed in order.
        var level = 0
        fun moveTo(target: Int) {
            while (level < target) {
                level++
                when (level) {
                    1 -> { view.onCreate(null); view.setNavigationUiEnabled(true); view.getMapAsync { it.followMyLocation(GoogleMap.CameraPerspective.TILTED) } }
                    2 -> view.onStart()
                    3 -> view.onResume()
                }
            }
            while (level > target) {
                when (level) {
                    3 -> view.onPause()
                    2 -> view.onStop()
                    1 -> { view.onSaveInstanceState(Bundle()); view.onDestroy() }
                }
                level--
            }
        }
        moveTo(1)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_PAUSE -> moveTo(2)
                Lifecycle.Event.ON_RESUME -> moveTo(3)
                Lifecycle.Event.ON_STOP -> moveTo(1)
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        val callbacks = object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) = view.onConfigurationChanged(newConfig)
            override fun onTrimMemory(level: Int) = view.onTrimMemory(level)
            @Deprecated("Required by the interface")
            override fun onLowMemory() = Unit
        }
        context.registerComponentCallbacks(callbacks)
        val arrival = Navigator.ArrivalListener { event -> if (event.isFinalDestination) { navigator.stopGuidance(); currentOnArrived() } }
        navigator.addArrivalListener(arrival)
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            navigator.removeArrivalListener(arrival)
            context.unregisterComponentCallbacks(callbacks)
            lifecycle.removeObserver(observer)
            // Leaving the page ends the trip; turning the phone does not.
            if (activity?.isChangingConfigurations != true) navigator.finish()
            moveTo(0)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Brand.Ivory).padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading(); liveRegion = LiveRegionMode.Polite }) {
                Text(if (arrived) stringResource(R.string.directions_arrived, title) else title, style = MaterialTheme.typography.titleMedium, color = Brand.ForestDeep, maxLines = 2, overflow = TextOverflow.Ellipsis)
                // The matched address lets the traveler catch a wrong match before setting off.
                Text(guiding.matched?.let { stringResource(R.string.directions_matched, it) } ?: address, style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            TextButton(onClick = onStop, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(if (arrived) R.string.directions_done else R.string.directions_end), style = MaterialTheme.typography.labelLarge, color = Brand.Clay) }
        }
        AndroidView(factory = { view }, modifier = Modifier.weight(1f).fillMaxWidth())
    }
}
