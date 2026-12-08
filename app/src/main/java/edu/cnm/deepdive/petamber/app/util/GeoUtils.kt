package edu.cnm.deepdive.petamber.app.util

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object GeoUtils {

    private const val EARTH_RADIUS_MILES = 3958.7613

    fun distanceMiles(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)

        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_MILES * c
    }

    fun isWithinRadiusMiles(
        centerLat: Double,
        centerLon: Double,
        targetLat: Double,
        targetLon: Double,
        radiusMiles: Double
    ): Boolean = distanceMiles(centerLat, centerLon, targetLat, targetLon) <= radiusMiles
}
