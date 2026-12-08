package edu.cnm.deepdive.petamber.app.controller

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.FragmentCreateAlertBinding
import edu.cnm.deepdive.petamber.app.util.DeviceLocationHelper
import edu.cnm.deepdive.petamber.app.viewmodel.CreateAlertViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@AndroidEntryPoint
class CreateAlertFragment : Fragment() {

    private var _binding: FragmentCreateAlertBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateAlertViewModel by viewModels()

    private var selectedPhotoUri: Uri? = null
    private var pendingCameraUri: Uri? = null
    private var latitude: Double = 35.0844
    private var longitude: Double = -106.6504

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            binding.photoPreview.setImageURI(uri)
            binding.photoPreview.visibility = View.VISIBLE
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val cameraUri = pendingCameraUri
        if (success && cameraUri != null) {
            selectedPhotoUri = cameraUri
            binding.photoPreview.setImageURI(cameraUri)
            binding.photoPreview.visibility = View.VISIBLE
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            fetchGps()
        } else {
            Snackbar.make(binding.root, R.string.location_permission_denied, Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateAlertBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        binding.lastSeenTimestampInput.setText(timestamp)
        binding.gpsPreviewText.text = String.format(Locale.US, "%.5f, %.5f", latitude, longitude)

        binding.btnPickPhoto.setOnClickListener {
            val options = arrayOf(
                getString(R.string.photo_source_gallery),
                getString(R.string.photo_source_camera)
            )
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.photo_source_title)
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> pickPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                        1 -> {
                            val uri = DeviceLocationHelper.createCameraImageUri(requireContext())
                            pendingCameraUri = uri
                            takePictureLauncher.launch(uri)
                        }
                    }
                }
                .show()
        }

        binding.btnUseGps.setOnClickListener {
            if (DeviceLocationHelper.hasLocationPermission(requireContext())) {
                fetchGps()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        binding.btnSubmitAlert.setOnClickListener {
            val petName = binding.petNameInput.text?.toString()?.trim().orEmpty()
            val species = binding.speciesInput.text?.toString()?.trim().orEmpty()
            val colorMarkings = binding.colorMarkingsInput.text?.toString()?.trim().orEmpty()
            val lastSeenTimestamp = binding.lastSeenTimestampInput.text?.toString()?.trim().orEmpty()

            if (petName.isBlank() || species.isBlank() || colorMarkings.isBlank() || lastSeenTimestamp.isBlank()) {
                Snackbar.make(view, "Please fill in pet name, species, color/markings, and timestamp", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.submitAlert(
                petName = petName,
                species = species,
                breed = binding.breedInput.text?.toString()?.trim(),
                colorMarkings = colorMarkings,
                collarDescription = binding.collarInput.text?.toString()?.trim(),
                isMicrochipped = binding.microchippedSwitch.isChecked,
                lastSeenTimestamp = lastSeenTimestamp,
                lastSeenAddress = binding.lastSeenAddressInput.text?.toString()?.trim(),
                latitude = latitude,
                longitude = longitude,
                photoUrl = selectedPhotoUri?.toString()
            )
            Snackbar.make(view, "Alert submitted", Snackbar.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    private fun fetchGps() {
        DeviceLocationHelper.fetchCurrentLocation(requireContext()) { coords ->
            if (_binding == null) return@fetchCurrentLocation
            if (coords != null) {
                latitude = coords.first
                longitude = coords.second
                binding.gpsPreviewText.text = String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
                Snackbar.make(binding.root, R.string.location_updated, Snackbar.LENGTH_SHORT).show()
            } else {
                Snackbar.make(binding.root, R.string.location_unavailable, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
