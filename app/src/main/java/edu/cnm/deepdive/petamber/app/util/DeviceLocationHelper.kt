package edu.cnm.deepdive.petamber.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

object DeviceLocationHelper {

    private const val LOCATION_TIMEOUT_MS = 6_000L

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return fine == PackageManager.PERMISSION_GRANTED ||
                coarse == PackageManager.PERMISSION_GRANTED
    }

    fun hasFineLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * Fetches the current device location with a bounded timeout, indoor network-provider
     * fallback, and last-known-location fallback. Returns a [CancellationSignal] callers
     * can cancel when their view is destroyed.
     */
    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(
        context: Context,
        onResult: (Pair<Double, Double>?) -> Unit
    ): CancellationSignal {
        val signal = CancellationSignal()
        if (!hasLocationPermission(context)) {
            onResult(null)
            return signal
        }

        val appContext = context.applicationContext
        val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val executor = ContextCompat.getMainExecutor(appContext)
        val mainHandler = Handler(Looper.getMainLooper())
        var completed = false

        fun finishWith(coords: Pair<Double, Double>?) {
            if (completed) return
            completed = true
            mainHandler.removeCallbacksAndMessages(null)
            onResult(coords)
        }

        val timeoutRunnable = Runnable {
            if (!completed) {
                signal.cancel()
                finishWith(readBestLastKnown(locationManager))
            }
        }
        mainHandler.postDelayed(timeoutRunnable, LOCATION_TIMEOUT_MS)

        val primaryProvider = when {
            hasFineLocationPermission(appContext) &&
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            else -> null
        }

        if (primaryProvider == null) {
            finishWith(readBestLastKnown(locationManager))
            return signal
        }

        LocationManagerCompat.getCurrentLocation(
            locationManager,
            primaryProvider,
            signal,
            executor
        ) { location: Location? ->
            if (completed) return@getCurrentLocation
            if (location != null) {
                finishWith(Pair(location.latitude, location.longitude))
            } else if (primaryProvider == LocationManager.GPS_PROVIDER &&
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            ) {
                LocationManagerCompat.getCurrentLocation(
                    locationManager,
                    LocationManager.NETWORK_PROVIDER,
                    signal,
                    executor
                ) { netLocation: Location? ->
                    finishWith(
                        netLocation?.let { Pair(it.latitude, it.longitude) }
                            ?: readBestLastKnown(locationManager)
                    )
                }
            } else {
                finishWith(readBestLastKnown(locationManager))
            }
        }

        return signal
    }

    @SuppressLint("MissingPermission")
    private fun readBestLastKnown(locationManager: LocationManager): Pair<Double, Double>? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val candidate = runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
            if (candidate != null && (best == null || candidate.time > best.time)) {
                best = candidate
            }
        }
        return best?.let { Pair(it.latitude, it.longitude) }
    }

    /**
     * Reverse-geocodes [latitude]/[longitude] into a concise street/locality string on [Dispatchers.IO].
     */
    suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching {
            val geocoder = Geocoder(context.applicationContext, Locale.getDefault())
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                    if (!cont.isActive) return@getFromLocation
                    val first = addresses.firstOrNull()
                    val formatted = first?.let { addr ->
                        (0..addr.maxAddressLineIndex)
                            .mapNotNull { idx -> addr.getAddressLine(idx)?.takeIf(String::isNotBlank) }
                            .joinToString(", ")
                            .ifBlank { null }
                    }
                    cont.resume(formatted)
                }
            }
        }.getOrNull()
    }

    fun createCameraImageUri(context: Context): Uri = ImageMediaHelper.createCameraImageUri(context)
}
