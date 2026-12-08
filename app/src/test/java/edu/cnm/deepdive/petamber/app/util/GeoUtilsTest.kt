package edu.cnm.deepdive.petamber.app.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GeoUtilsTest {

    @Test
    fun distanceMiles_sameCoordinates_returnsZero() {
        val dist = GeoUtils.distanceMiles(35.0844, -106.6504, 35.0844, -106.6504)
        assertEquals(0.0, dist, 1e-6)
    }

    @Test
    fun distanceMiles_albuquerqueToSantaFe_isExpectedRange() {
        val dist = GeoUtils.distanceMiles(35.0844, -106.6504, 35.6870, -105.9378)
        assertTrue(dist in 55.0..62.0, "Expected ~58 miles, got $dist")
    }

    @Test
    fun isWithinRadiusMiles_respectsBoundary() {
        assertTrue(GeoUtils.isWithinRadiusMiles(35.0844, -106.6504, 35.0944, -106.6604, 5.0))
        assertFalse(GeoUtils.isWithinRadiusMiles(35.0844, -106.6504, 35.6870, -105.9378, 10.0))
    }
}
