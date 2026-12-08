package edu.cnm.deepdive.petamber.app.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.location.LocationManagerCompat
import java.io.File

object DeviceLocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return fine == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                coarse == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(
        context: Context,
        onResult: (Pair<Double, Double>?) -> Unit
    ) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val executor = ContextCompat.getMainExecutor(context)

        LocationManagerCompat.getCurrentLocation(
            locationManager,
            LocationManager.GPS_PROVIDER,
            null as CancellationSignal?,
            executor
        ) { location: Location? ->
            if (location != null) {
                onResult(Pair(location.latitude, location.longitude))
            } else {
                // Fallback to last known locations
                val fallbackProviders = listOf(
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
                )
                var fallbackLocation: Location? = null
                for (provider in fallbackProviders) {
                    fallbackLocation = locationManager.getLastKnownLocation(provider)
                    if (fallbackLocation != null) break
                }
                if (fallbackLocation != null) {
                    onResult(Pair(fallbackLocation.latitude, fallbackLocation.longitude))
                } else {
                    onResult(null)
                }
            }
        }
    }

    fun createCameraImageUri(context: Context): Uri {
        val imagesDir = File(context.cacheDir, "images")
        if (!imagesDir.exists()) {
            imagesDir.mkdirs()
        }
        val tempFile = File.createTempFile("IMG_", ".jpg", imagesDir)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }
}