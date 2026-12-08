package edu.cnm.deepdive.petamber.app.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ImageMediaHelperTest {

    @Test
    fun calculateInSampleSize_smallImage_returnsOne() {
        assertEquals(1, ImageMediaHelper.calculateInSampleSize(800, 600, 1280))
    }

    @Test
    fun calculateInSampleSize_large4kImage_returnsPowerOfTwo() {
        assertEquals(2, ImageMediaHelper.calculateInSampleSize(4032, 3024, 1280))
    }

    @Test
    fun calculateInSampleSize_hugeImage_subsamplesDown() {
        assertEquals(4, ImageMediaHelper.calculateInSampleSize(8192, 6144, 1280))
    }
}
