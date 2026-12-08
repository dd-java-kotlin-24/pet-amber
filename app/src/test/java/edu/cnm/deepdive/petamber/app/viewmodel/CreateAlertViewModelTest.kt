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
class CreateAlertViewModelTest {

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
    fun savedStateHandle_defaultsAndPersistsDraftFields() {
        val handle = SavedStateHandle()
        val viewModel = CreateAlertViewModel(fakeRepository(), handle)

        assertNull(viewModel.selectedPhotoUrl)
        assertNull(viewModel.pendingCameraUrl)
        assertEquals(CreateAlertViewModel.DEFAULT_LATITUDE, viewModel.latitude, 1e-6)
        assertEquals(CreateAlertViewModel.DEFAULT_LONGITUDE, viewModel.longitude, 1e-6)

        viewModel.selectedPhotoUrl = "content://edu.cnm.deepdive.petamber.app.fileprovider/pet_photos/test.jpg"
        viewModel.pendingCameraUrl = "content://edu.cnm.deepdive.petamber.app.fileprovider/camera_photos/tmp.jpg"
        viewModel.latitude = 35.12345
        viewModel.longitude = -106.54321

        val restored = CreateAlertViewModel(fakeRepository(), handle)
        assertEquals(
            "content://edu.cnm.deepdive.petamber.app.fileprovider/pet_photos/test.jpg",
            restored.selectedPhotoUrl
        )
        assertEquals(
            "content://edu.cnm.deepdive.petamber.app.fileprovider/camera_photos/tmp.jpg",
            restored.pendingCameraUrl
        )
        assertEquals(35.12345, restored.latitude, 1e-6)
        assertEquals(-106.54321, restored.longitude, 1e-6)
    }
}
