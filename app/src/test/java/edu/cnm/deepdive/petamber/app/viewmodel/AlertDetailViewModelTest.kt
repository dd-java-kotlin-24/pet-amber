package edu.cnm.deepdive.petamber.app.viewmodel

import android.annotation.SuppressLint
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import androidx.lifecycle.SavedStateHandle
import edu.cnm.deepdive.petamber.app.service.UiRepository
import edu.cnm.deepdive.petamber.app.service.api.AuthInterceptor
import edu.cnm.deepdive.petamber.app.service.api.PetAmberApiService
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy

@SuppressLint("RestrictedApi")
class AlertDetailViewModelTest {

    @BeforeEach
    fun setUpExecutor() {
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread(): Boolean = true
        })
    }

    @AfterEach
    fun tearDownExecutor() {
        ArchTaskExecutor.getInstance().setDelegate(null)
    }

    private fun fakeRepository(): UiRepository {
        val apiService = Proxy.newProxyInstance(
            PetAmberApiService::class.java.classLoader,
            arrayOf(PetAmberApiService::class.java)
        ) { _, _, _ -> null } as PetAmberApiService
        return UiRepository(apiService, AuthInterceptor())
    }

    @Test
    fun savedStateHandle_persistsAndResetsSightingDraft() {
        val handle = SavedStateHandle()
        val viewModel = AlertDetailViewModel(fakeRepository(), handle)

        viewModel.pendingSightingPhotoUrl = "content://example/pet_photos/s1.jpg"
        viewModel.pendingCameraUrl = "content://example/camera_photos/c1.jpg"
        viewModel.sightingLat = 35.22222
        viewModel.sightingLon = -106.33333

        val restored = AlertDetailViewModel(fakeRepository(), handle)
        assertEquals("content://example/pet_photos/s1.jpg", restored.pendingSightingPhotoUrl)
        assertEquals("content://example/camera_photos/c1.jpg", restored.pendingCameraUrl)
        assertEquals(35.22222, restored.sightingLat, 1e-6)
        assertEquals(-106.33333, restored.sightingLon, 1e-6)

        restored.resetSightingDraft()
        assertNull(restored.pendingSightingPhotoUrl)
        assertNull(restored.pendingCameraUrl)
        assertEquals(AlertDetailViewModel.DEFAULT_LATITUDE, restored.sightingLat, 1e-6)
        assertEquals(AlertDetailViewModel.DEFAULT_LONGITUDE, restored.sightingLon, 1e-6)
    }
}
