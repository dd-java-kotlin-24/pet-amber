package edu.cnm.deepdive.petamber.app.controller

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.FragmentCreateAlertBinding
import edu.cnm.deepdive.petamber.app.service.session.SessionState
import edu.cnm.deepdive.petamber.app.util.DeviceLocationHelper
import edu.cnm.deepdive.petamber.app.util.ImageMediaHelper
import edu.cnm.deepdive.petamber.app.util.PermissionHelper
import edu.cnm.deepdive.petamber.app.viewmodel.AuthViewModel
import edu.cnm.deepdive.petamber.app.viewmodel.CreateAlertViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@AndroidEntryPoint
class CreateAlertFragment : Fragment() {

    private var _binding: FragmentCreateAlertBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateAlertViewModel by viewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private var locationSignal: CancellationSignal? = null

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            processAndPreviewPhoto(uri)
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val cameraUri = viewModel.pendingCameraUrl?.let(Uri::parse)
        viewModel.pendingCameraUrl = null
        if (success && cameraUri != null) {
            processAndPreviewPhoto(cameraUri)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            view?.let { root ->
                PermissionHelper.showDeniedWithSettingsAction(
                    fragment = this,
                    rootView = root,
                    messageRes = R.string.camera_permission_denied,
                    permission = Manifest.permission.CAMERA
                )
            }
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            fetchGps(showFeedback = true)
        } else {
            view?.let { root ->
                PermissionHelper.showDeniedWithSettingsAction(
                    fragment = this,
                    rootView = root,
                    messageRes = R.string.location_permission_denied,
                    permission = Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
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
        if (binding.lastSeenTimestampInput.text.isNullOrBlank()) {
            binding.lastSeenTimestampInput.setText(timestamp)
        }
        updateGpsPreview()

        viewModel.selectedPhotoUrl?.let { url ->
            binding.photoPreview.setImageURI(Uri.parse(url))
            binding.photoPreview.visibility = View.VISIBLE
        }

        if (DeviceLocationHelper.hasLocationPermission(requireContext()) &&
            viewModel.latitude == CreateAlertViewModel.DEFAULT_LATITUDE &&
            viewModel.longitude == CreateAlertViewModel.DEFAULT_LONGITUDE
        ) {
            fetchGps(showFeedback = false, overwriteAddress = false)
        }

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
                        1 -> PermissionHelper.ensureCameraPermission(
                            fragment = this,
                            launcher = cameraPermissionLauncher,
                            onGranted = ::launchCameraCapture
                        )
                    }
                }
                .show()
        }

        binding.btnUseGps.setOnClickListener {
            PermissionHelper.ensureLocationPermission(
                fragment = this,
                launcher = locationPermissionLauncher,
                onGranted = { fetchGps(showFeedback = true, overwriteAddress = true) }
            )
        }

        childFragmentManager.setFragmentResultListener(
            MapPickerDialogFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val lat = bundle.getDouble(MapPickerDialogFragment.EXTRA_LATITUDE)
            val lon = bundle.getDouble(MapPickerDialogFragment.EXTRA_LONGITUDE)
            viewModel.latitude = lat
            viewModel.longitude = lon
            updateGpsPreview()
            populateAddress(lat, lon, overwrite = true)
            Snackbar.make(binding.root, R.string.location_updated, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnPickOnMap.setOnClickListener {
            MapPickerDialogFragment.newInstance(viewModel.latitude, viewModel.longitude)
                .show(childFragmentManager, "create_alert_map_picker")
        }

        binding.btnSubmitAlert.setOnClickListener {
            if (authViewModel.sessionState.value !is SessionState.SignedIn) {
                Snackbar.make(view, "Please sign in with Google on the Profile tab before submitting an alert.", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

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
                latitude = viewModel.latitude,
                longitude = viewModel.longitude,
                photoUrl = viewModel.selectedPhotoUrl
            )
            Snackbar.make(view, "Alert submitted", Snackbar.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    private fun launchCameraCapture() {
        val uri = ImageMediaHelper.createCameraImageUri(requireContext())
        viewModel.pendingCameraUrl = uri.toString()
        takePictureLauncher.launch(uri)
    }

    private fun processAndPreviewPhoto(sourceUri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch {
            val processed = ImageMediaHelper.persistAndCompressImage(requireContext(), sourceUri)
            if (_binding == null) return@launch
            if (processed != null) {
                viewModel.selectedPhotoUrl = processed.toString()
                binding.photoPreview.setImageURI(processed)
                binding.photoPreview.visibility = View.VISIBLE
            } else {
                Snackbar.make(binding.root, R.string.photo_processing_failed, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchGps(showFeedback: Boolean, overwriteAddress: Boolean = true) {
        locationSignal?.cancel()
        locationSignal = DeviceLocationHelper.fetchCurrentLocation(requireContext()) { coords ->
            if (_binding == null) return@fetchCurrentLocation
            if (coords != null) {
                viewModel.latitude = coords.first
                viewModel.longitude = coords.second
                updateGpsPreview()
                populateAddress(coords.first, coords.second, overwrite = overwriteAddress)
                if (showFeedback) {
                    Snackbar.make(binding.root, R.string.location_updated, Snackbar.LENGTH_SHORT).show()
                }
            } else if (showFeedback) {
                Snackbar.make(binding.root, R.string.location_unavailable, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun populateAddress(lat: Double, lon: Double, overwrite: Boolean = false) {
        if (!overwrite && !binding.lastSeenAddressInput.text.isNullOrBlank()) return
        viewLifecycleOwner.lifecycleScope.launch {
            val address = DeviceLocationHelper.reverseGeocode(requireContext(), lat, lon)
            if (_binding != null && !address.isNullOrBlank() && (overwrite || binding.lastSeenAddressInput.text.isNullOrBlank())) {
                binding.lastSeenAddressInput.setText(address)
            }
        }
    }

    private fun updateGpsPreview() {
        binding.gpsPreviewText.text = String.format(Locale.US, "%.5f, %.5f", viewModel.latitude, viewModel.longitude)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationSignal?.cancel()
        locationSignal = null
        _binding = null
    }
}
