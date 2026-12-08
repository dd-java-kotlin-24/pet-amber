package edu.cnm.deepdive.petamber.app.controller

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.adapter.SightingAdapter
import edu.cnm.deepdive.petamber.app.databinding.DialogReportSightingBinding
import edu.cnm.deepdive.petamber.app.databinding.DialogResolveAlertBinding
import edu.cnm.deepdive.petamber.app.databinding.FragmentAlertDetailBinding
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import edu.cnm.deepdive.petamber.app.util.DeviceLocationHelper
import edu.cnm.deepdive.petamber.app.util.ImageMediaHelper
import edu.cnm.deepdive.petamber.app.util.PermissionHelper
import edu.cnm.deepdive.petamber.app.viewmodel.AlertDetailViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@AndroidEntryPoint
class AlertDetailFragment : Fragment() {

    private var _binding: FragmentAlertDetailBinding? = null
    private val binding get() = _binding!!

    private val args: AlertDetailFragmentArgs by navArgs()
    private val viewModel: AlertDetailViewModel by viewModels()

    private var activeSightingDialogBinding: DialogReportSightingBinding? = null
    private var locationSignal: CancellationSignal? = null

    private val sightingPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            processAndPreviewSightingPhoto(uri)
        }
    }

    private val sightingCameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val cameraUri = viewModel.pendingCameraUrl?.let(Uri::parse)
        viewModel.pendingCameraUrl = null
        if (success && cameraUri != null) {
            processAndPreviewSightingPhoto(cameraUri)
        }
    }

    private val sightingCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSightingCameraCapture()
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

    private val sightingLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            fetchSightingGps(showFeedback = true)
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
        _binding = FragmentAlertDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeAlertDetails()
        observeSightings()
        setupMapPickerResultListener()
        setupReportSightingButton()
        setupResolveAlertButton()
    }

    private fun setupMapPickerResultListener() {
        childFragmentManager.setFragmentResultListener(
            MapPickerDialogFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val lat = bundle.getDouble(MapPickerDialogFragment.EXTRA_LATITUDE)
            val lon = bundle.getDouble(MapPickerDialogFragment.EXTRA_LONGITUDE)
            viewModel.sightingLat = lat
            viewModel.sightingLon = lon
            activeSightingDialogBinding?.let { dialogBinding ->
                updateSightingGpsPreview(dialogBinding)
                populateSightingAddressIfBlank(dialogBinding, lat, lon)
            }
        }
    }

    private fun setupRecyclerView() {
        binding.sightingsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.sightingsRecyclerView.adapter = SightingAdapter()
    }

    private fun observeAlertDetails() {
        viewModel.getAlert(args.alertKey).observe(viewLifecycleOwner) { alert ->
            alert?.let {
                val uri = it.photoUrl?.takeIf { url -> url.startsWith("content://") || url.startsWith("file://") }
                if (uri != null) {
                    binding.detailPetPhoto.visibility = View.VISIBLE
                    runCatching { binding.detailPetPhoto.setImageURI(Uri.parse(uri)) }
                        .onFailure { binding.detailPetPhoto.visibility = View.GONE }
                } else {
                    binding.detailPetPhoto.visibility = View.GONE
                }

                binding.detailPetName.text = it.petName
                binding.detailStatusChip.text = it.status.name
                binding.detailSpeciesBreed.text = listOfNotNull(it.species, it.breed?.takeIf(String::isNotBlank)).joinToString(" • ")
                binding.detailColorMarkings.text = it.colorMarkings
                val microchipLabel = if (it.isMicrochipped) "Microchipped" else "No microchip"
                binding.detailCollarMicrochip.text = listOfNotNull(it.collarDescription?.takeIf(String::isNotBlank), microchipLabel).joinToString(" • ")
                binding.detailLastSeen.text = "${it.lastSeenAddress ?: "${it.lastSeenLatitude}, ${it.lastSeenLongitude}"} (${it.lastSeenTimestamp})"

                binding.detailResolutionNotes.apply {
                    text = it.resolutionNotes
                    visibility = if (it.resolutionNotes.isNullOrBlank()) View.GONE else View.VISIBLE
                }

                val isResolved = it.status == AlertStatus.REUNITED || it.status == AlertStatus.CLOSED
                binding.btnResolveAlert.apply {
                    isEnabled = !isResolved
                    visibility = if (isResolved) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun observeSightings() {
        viewModel.getSightings(args.alertKey).observe(viewLifecycleOwner) { sightings ->
            (binding.sightingsRecyclerView.adapter as SightingAdapter).submitList(sightings)
            binding.noSightingsText.visibility = if (sightings.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupReportSightingButton() {
        binding.btnReportSighting.setOnClickListener {
            viewModel.resetSightingDraft()

            val dialogBinding = DialogReportSightingBinding.inflate(layoutInflater)
            activeSightingDialogBinding = dialogBinding
            updateSightingGpsPreview(dialogBinding)

            if (DeviceLocationHelper.hasLocationPermission(requireContext())) {
                fetchSightingGps(showFeedback = false)
            }

            val directions = TravelDirection.entries.map { it.name }
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                directions
            )
            dialogBinding.directionDropdown.setAdapter(adapter)
            dialogBinding.directionDropdown.setText(directions.first(), false)

            dialogBinding.btnSightingPhoto.setOnClickListener {
                val options = arrayOf(
                    getString(R.string.photo_source_gallery),
                    getString(R.string.photo_source_camera)
                )
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.photo_source_title)
                    .setItems(options) { _, which ->
                        when (which) {
                            0 -> sightingPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                            1 -> PermissionHelper.ensureCameraPermission(
                                fragment = this,
                                launcher = sightingCameraPermissionLauncher,
                                onGranted = ::launchSightingCameraCapture
                            )
                        }
                    }
                    .show()
            }

            dialogBinding.btnSightingGps.setOnClickListener {
                PermissionHelper.ensureLocationPermission(
                    fragment = this,
                    launcher = sightingLocationLauncher,
                    onGranted = { fetchSightingGps(showFeedback = true) }
                )
            }

            dialogBinding.btnSightingMapPicker.setOnClickListener {
                MapPickerDialogFragment.newInstance(viewModel.sightingLat, viewModel.sightingLon)
                    .show(childFragmentManager, "sighting_map_picker")
            }

            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.title_report_sighting)
                .setView(dialogBinding.root)
                .setPositiveButton(R.string.btn_submit_sighting) { _, _ ->
                    val selected = dialogBinding.directionDropdown.text?.toString().orEmpty()
                    val direction = runCatching { TravelDirection.valueOf(selected) }
                        .getOrDefault(TravelDirection.NORTH)
                    val directionNotes = dialogBinding.directionNotesInput.text?.toString()
                    val locationDescription = dialogBinding.locationDescriptionInput.text?.toString()
                    val notes = dialogBinding.sightingNotesInput.text?.toString()
                    viewModel.reportSighting(
                        alertKey = args.alertKey,
                        direction = direction,
                        directionNotes = directionNotes,
                        locationDescription = locationDescription,
                        notes = notes,
                        latitude = viewModel.sightingLat,
                        longitude = viewModel.sightingLon,
                        photoUrl = viewModel.pendingSightingPhotoUrl
                    )
                }
                .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .setOnDismissListener {
                    locationSignal?.cancel()
                    locationSignal = null
                    activeSightingDialogBinding = null
                }
                .show()
        }
    }

    private fun launchSightingCameraCapture() {
        val uri = ImageMediaHelper.createCameraImageUri(requireContext())
        viewModel.pendingCameraUrl = uri.toString()
        sightingCameraLauncher.launch(uri)
    }

    private fun processAndPreviewSightingPhoto(sourceUri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch {
            val processed = ImageMediaHelper.persistAndCompressImage(requireContext(), sourceUri)
            if (_binding == null) return@launch
            if (processed != null) {
                viewModel.pendingSightingPhotoUrl = processed.toString()
                activeSightingDialogBinding?.sightingPhotoPreview?.apply {
                    setImageURI(processed)
                    visibility = View.VISIBLE
                }
            } else {
                Snackbar.make(binding.root, R.string.photo_processing_failed, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchSightingGps(showFeedback: Boolean) {
        locationSignal?.cancel()
        locationSignal = DeviceLocationHelper.fetchCurrentLocation(requireContext()) { coords ->
            if (_binding == null) return@fetchCurrentLocation
            if (coords != null) {
                viewModel.sightingLat = coords.first
                viewModel.sightingLon = coords.second
                activeSightingDialogBinding?.let { dialogBinding ->
                    updateSightingGpsPreview(dialogBinding)
                    populateSightingAddressIfBlank(dialogBinding, coords.first, coords.second)
                }
            } else if (showFeedback) {
                view?.let {
                    Snackbar.make(it, R.string.location_unavailable, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun populateSightingAddressIfBlank(
        dialogBinding: DialogReportSightingBinding,
        lat: Double,
        lon: Double
    ) {
        if (!dialogBinding.locationDescriptionInput.text.isNullOrBlank()) return
        viewLifecycleOwner.lifecycleScope.launch {
            val address = DeviceLocationHelper.reverseGeocode(requireContext(), lat, lon)
            if (activeSightingDialogBinding === dialogBinding &&
                !address.isNullOrBlank() &&
                dialogBinding.locationDescriptionInput.text.isNullOrBlank()
            ) {
                dialogBinding.locationDescriptionInput.setText(address)
            }
        }
    }

    private fun updateSightingGpsPreview(dialogBinding: DialogReportSightingBinding) {
        dialogBinding.sightingGpsText.text = String.format(
            Locale.US,
            "%.5f, %.5f",
            viewModel.sightingLat,
            viewModel.sightingLon
        )
    }

    private fun setupResolveAlertButton() {
        binding.btnResolveAlert.setOnClickListener {
            val dialogBinding = DialogResolveAlertBinding.inflate(layoutInflater)

            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.btn_resolve_alert)
                .setView(dialogBinding.root)
                .setPositiveButton(R.string.btn_save_resolution) { _, _ ->
                    val status = if (dialogBinding.radioReunited.isChecked) AlertStatus.REUNITED else AlertStatus.CLOSED
                    val notes = dialogBinding.resolutionNotesInput.text?.toString()
                    viewModel.resolveAlert(args.alertKey, status, notes)
                }
                .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationSignal?.cancel()
        locationSignal = null
        activeSightingDialogBinding = null
        _binding = null
    }
}
