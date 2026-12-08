package edu.cnm.deepdive.petamber.app.controller

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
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
import edu.cnm.deepdive.petamber.app.viewmodel.AlertDetailViewModel
import java.util.Locale

@AndroidEntryPoint
class AlertDetailFragment : Fragment() {

    private var _binding: FragmentAlertDetailBinding? = null
    private val binding get() = _binding!!

    private val args: AlertDetailFragmentArgs by navArgs()
    private val viewModel: AlertDetailViewModel by viewModels()

    private var activeSightingDialogBinding: DialogReportSightingBinding? = null
    private var pendingSightingPhotoUri: Uri? = null
    private var pendingCameraUri: Uri? = null
    private var sightingLat: Double = 35.0844
    private var sightingLon: Double = -106.6504

    private val sightingPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingSightingPhotoUri = uri
            activeSightingDialogBinding?.sightingPhotoPreview?.apply {
                setImageURI(uri)
                visibility = View.VISIBLE
            }
        }
    }

    private val sightingCameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val cameraUri = pendingCameraUri
        if (success && cameraUri != null) {
            pendingSightingPhotoUri = cameraUri
            activeSightingDialogBinding?.sightingPhotoPreview?.apply {
                setImageURI(cameraUri)
                visibility = View.VISIBLE
            }
        }
    }

    private val sightingLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            fetchSightingGps()
        } else {
            view?.let {
                Snackbar.make(it, R.string.location_permission_denied, Snackbar.LENGTH_SHORT).show()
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
        setupReportSightingButton()
        setupResolveAlertButton()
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
            pendingSightingPhotoUri = null
            sightingLat = 35.0844
            sightingLon = -106.6504

            val dialogBinding = DialogReportSightingBinding.inflate(layoutInflater)
            activeSightingDialogBinding = dialogBinding
            dialogBinding.sightingGpsText.text = String.format(Locale.US, "%.5f, %.5f", sightingLat, sightingLon)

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
                            1 -> {
                                val uri = DeviceLocationHelper.createCameraImageUri(requireContext())
                                pendingCameraUri = uri
                                sightingCameraLauncher.launch(uri)
                            }
                        }
                    }
                    .show()
            }

            dialogBinding.btnSightingGps.setOnClickListener {
                if (DeviceLocationHelper.hasLocationPermission(requireContext())) {
                    fetchSightingGps()
                } else {
                    sightingLocationLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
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
                        latitude = sightingLat,
                        longitude = sightingLon,
                        photoUrl = pendingSightingPhotoUri?.toString()
                    )
                }
                .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .setOnDismissListener { activeSightingDialogBinding = null }
                .show()
        }
    }

    private fun fetchSightingGps() {
        DeviceLocationHelper.fetchCurrentLocation(requireContext()) { coords ->
            if (coords != null) {
                sightingLat = coords.first
                sightingLon = coords.second
                activeSightingDialogBinding?.sightingGpsText?.text =
                    String.format(Locale.US, "%.5f, %.5f", sightingLat, sightingLon)
            } else {
                view?.let {
                    Snackbar.make(it, R.string.location_unavailable, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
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
        activeSightingDialogBinding = null
        _binding = null
    }
}
