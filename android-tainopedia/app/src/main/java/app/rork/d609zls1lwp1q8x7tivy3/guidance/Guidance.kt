package app.rork.d609zls1lwp1q8x7tivy3.guidance

import android.app.Activity
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import app.rork.d609zls1lwp1q8x7tivy3.Config
import app.rork.d609zls1lwp1q8x7tivy3.data.GeoPoint
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.RoutingOptions
import com.google.android.libraries.navigation.Waypoint
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** The owner's Google key. Without it the app offers the Google Maps app instead of guiding. */
object GuidanceKey {
    private val key = Config.allValues["RORK_PUBLIC_GOOGLE_MAPS_API_KEY"].orEmpty().trim()
    val isConnected: Boolean get() = key.isNotEmpty()

    /** Google allows this once per process, before any other navigation call. */
    fun install() {
        if (isConnected) NavigationApi.setApiKey(key)
    }
}

enum class GuidanceProblem { ADDRESS_NOT_FOUND, TERMS_DECLINED, NOT_AUTHORIZED, NETWORK, LOCATION_PERMISSION, LOCATION_OFF, LOCATION_UNKNOWN, NO_ROUTE, QUOTA, UNKNOWN }

enum class TravelMode { DRIVE, WALK }

class GuidanceException(val problem: GuidanceProblem) : Exception(problem.name)

/** Where the route ends, with the words the map matched so a wrong match can be noticed. */
data class Destination(val point: GeoPoint, val matched: String?)

/** Turns a typed or published address into a position, off the main thread. */
suspend fun findAddress(context: Context, address: String): Destination {
    if (!Geocoder.isPresent()) throw GuidanceException(GuidanceProblem.ADDRESS_NOT_FOUND)
    val geocoder = Geocoder(context, Locale.getDefault())
    val found: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine { waiting ->
                geocoder.getFromLocationName(address, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) { if (waiting.isActive) waiting.resume(Result.success(addresses.firstOrNull())) }
                    override fun onError(errorMessage: String?) { if (waiting.isActive) waiting.resume(Result.failure(GuidanceException(GuidanceProblem.NETWORK))) }
                })
            }
        }?.getOrThrow()
    } else {
        withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(address, 1)?.firstOrNull()
            } catch (_: IOException) {
                throw GuidanceException(GuidanceProblem.NETWORK)
            }
        }
    }
    if (found == null || !found.hasLatitude() || !found.hasLongitude()) throw GuidanceException(GuidanceProblem.ADDRESS_NOT_FOUND)
    return Destination(GeoPoint(found.latitude, found.longitude), found.getAddressLine(0))
}

/** Google requires each person to accept its navigation terms once. */
suspend fun acceptTerms(activity: Activity, appName: String) {
    if (NavigationApi.areTermsAccepted(activity.application)) return
    val accepted = suspendCancellableCoroutine { waiting ->
        NavigationApi.showTermsAndConditionsDialog(activity, appName) { yes -> if (waiting.isActive) waiting.resume(yes) }
    }
    if (!accepted) throw GuidanceException(GuidanceProblem.TERMS_DECLINED)
}

suspend fun openNavigator(activity: Activity): Navigator = suspendCancellableCoroutine<Result<Navigator>> { waiting ->
    NavigationApi.getNavigator(activity, object : NavigationApi.NavigatorListener {
        override fun onNavigatorReady(navigator: Navigator) { if (waiting.isActive) waiting.resume(Result.success(navigator)) }
        override fun onError(errorCode: Int) {
            val problem = when (errorCode) {
                NavigationApi.ErrorCode.NOT_AUTHORIZED -> GuidanceProblem.NOT_AUTHORIZED
                NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED -> GuidanceProblem.TERMS_DECLINED
                NavigationApi.ErrorCode.NETWORK_ERROR -> GuidanceProblem.NETWORK
                NavigationApi.ErrorCode.LOCATION_PERMISSION_MISSING -> GuidanceProblem.LOCATION_PERMISSION
                else -> GuidanceProblem.UNKNOWN
            }
            if (waiting.isActive) waiting.resume(Result.failure(GuidanceException(problem)))
        }
    })
}.getOrThrow()

/** Plans the route, waiting for the phone's first position fix when it has none yet, then starts spoken guidance. */
suspend fun Navigator.guideTo(destination: Destination, title: String, mode: TravelMode) {
    val waypoint = Waypoint.builder().setLatLng(destination.point.latitude, destination.point.longitude).setTitle(title).build()
    val options = RoutingOptions().travelMode(if (mode == TravelMode.WALK) RoutingOptions.TravelMode.WALKING else RoutingOptions.TravelMode.DRIVING)
    var status = route(waypoint, options)
    var tries = 0
    while (status == Navigator.RouteStatus.LOCATION_UNKNOWN && tries++ < 8) {
        delay(1_500)
        status = route(waypoint, options)
    }
    when (status) {
        Navigator.RouteStatus.OK -> Unit
        Navigator.RouteStatus.NO_ROUTE_FOUND, Navigator.RouteStatus.WAYPOINT_ERROR -> throw GuidanceException(GuidanceProblem.NO_ROUTE)
        Navigator.RouteStatus.NETWORK_ERROR -> throw GuidanceException(GuidanceProblem.NETWORK)
        Navigator.RouteStatus.QUOTA_CHECK_FAILED -> throw GuidanceException(GuidanceProblem.QUOTA)
        Navigator.RouteStatus.LOCATION_DISABLED -> throw GuidanceException(GuidanceProblem.LOCATION_OFF)
        Navigator.RouteStatus.LOCATION_UNKNOWN -> throw GuidanceException(GuidanceProblem.LOCATION_UNKNOWN)
        else -> throw GuidanceException(GuidanceProblem.UNKNOWN)
    }
    setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)
    setTaskRemovedBehavior(Navigator.TaskRemovedBehavior.QUIT_SERVICE)
    startGuidance()
}

private suspend fun Navigator.route(waypoint: Waypoint, options: RoutingOptions): Navigator.RouteStatus = suspendCancellableCoroutine { waiting ->
    setDestination(waypoint, options).setOnResultListener { status -> if (waiting.isActive) waiting.resume(status) }
}

fun Navigator.finish() {
    stopGuidance()
    clearDestinations()
    cleanup()
}
