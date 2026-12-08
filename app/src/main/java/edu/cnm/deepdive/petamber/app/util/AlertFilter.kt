package edu.cnm.deepdive.petamber.app.util

import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel

object AlertFilter {

    fun filter(
        alerts: List<AlertUiModel>?,
        query: String? = null,
        status: AlertStatus? = null,
        centerLat: Double? = null,
        centerLon: Double? = null,
        radiusMiles: Double? = null
    ): List<AlertUiModel> {
        return alerts?.filter { alert ->
            val matchesStatus = status == null || alert.status == status
            val matchesSearch = query.isNullOrBlank() || listOfNotNull(
                alert.petName,
                alert.species,
                alert.breed,
                alert.colorMarkings,
                alert.lastSeenAddress
            ).any { it.contains(query, ignoreCase = true) }
            val matchesRadius = if (centerLat != null && centerLon != null && radiusMiles != null && radiusMiles > 0) {
                GeoUtils.isWithinRadiusMiles(
                    centerLat = centerLat,
                    centerLon = centerLon,
                    targetLat = alert.lastSeenLatitude,
                    targetLon = alert.lastSeenLongitude,
                    radiusMiles = radiusMiles
                )
            } else {
                true
            }
            matchesStatus && matchesSearch && matchesRadius
        } ?: emptyList()
    }
}
