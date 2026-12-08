package edu.cnm.deepdive.petamber.app.controller

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.preference.PreferenceManager
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.FragmentMapBinding
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.util.AlertFilter
import edu.cnm.deepdive.petamber.app.util.DeviceLocationHelper
import edu.cnm.deepdive.petamber.app.viewmodel.AlertsFeedViewModel
import edu.cnm.deepdive.petamber.app.viewmodel.MapViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import androidx.activity.result.contract.ActivityResultContracts
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MapViewModel by viewModels()
    private var searchRadiusMiles: Int = 5
    private var customCenter: Pair<Double, Double>? = null
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                centerOnDeviceLocation()
            }
            else -> Toast.makeText(requireContext(), R.string.location_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Configuration.getInstance().userAgentValue = requireContext().packageName
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMapView()
        applyRadiusPreference()
        setupObservers()
        setupFabMyLocation()
    }

    private fun setupMapView() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapView.setMultiTouchControls(true)
        binding.mapView.controller.setZoom(13.5)
        binding.mapView.controller.setCenter(GeoPoint(35.0844, -106.6504))
    }

    private fun setupObservers() {
        viewModel.alerts.observe(viewLifecycleOwner) { alerts ->
            updateMap(alerts)
        }
        viewModel.profile.observe(viewLifecycleOwner) {
            updateMap(viewModel.alerts.value.orEmpty())
        }
        binding.chipActiveOnly.setOnCheckedChangeListener { _, _ ->
            updateMap(viewModel.alerts.value.orEmpty())
        }
        binding.chipShowTrails.setOnCheckedChangeListener { _, _ ->
            updateMap(viewModel.alerts.value.orEmpty())
        }
        binding.chipRadiusFilter.setOnCheckedChangeListener { _, _ ->
            updateMap(viewModel.alerts.value.orEmpty())
        }
    }

    private fun applyRadiusPreference() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        searchRadiusMiles = prefs.getString("pref_search_radius", "5")?.toIntOrNull() ?: 5
        binding.chipRadiusFilter.text = getString(R.string.map_filter_radius, searchRadiusMiles)
    }

    private fun resolveCenter(): Pair<Double, Double> {
        customCenter?.let { return it }
        val profile = viewModel.profile.value
        val lat = profile?.homeLatitude ?: AlertsFeedViewModel.DEFAULT_LAT
        val lon = profile?.homeLongitude ?: AlertsFeedViewModel.DEFAULT_LON
        return lat to lon
    }

    private fun updateMap(alerts: List<AlertUiModel>) {
        binding.mapView.overlays.clear()
        val activeOnly = binding.chipActiveOnly.isChecked
        val showTrails = binding.chipShowTrails.isChecked
        val applyRadius = binding.chipRadiusFilter.isChecked
        val (centerLat, centerLon) = resolveCenter()

        val filteredAlerts = AlertFilter.filter(
            alerts = alerts,
            status = if (activeOnly) AlertStatus.ACTIVE_SEARCH else null,
            centerLat = if (applyRadius) centerLat else null,
            centerLon = if (applyRadius) centerLon else null,
            radiusMiles = if (applyRadius) searchRadiusMiles.toDouble() else null
        )

        filteredAlerts.forEach { alert ->
            val marker = Marker(binding.mapView)
            marker.position = GeoPoint(alert.lastSeenLatitude, alert.lastSeenLongitude)
            marker.title = alert.petName
            marker.snippet = "${alert.species} - ${alert.status.name}"
            marker.setOnMarkerClickListener { _, _ ->
                showSelectedAlertCard(alert)
                true
            }
            binding.mapView.overlays.add(marker)

            if (showTrails) {
                val sightings = viewModel.getSightingsSnapshot(alert.externalKey)
                if (sightings.isNotEmpty()) {
                    val points = mutableListOf(GeoPoint(alert.lastSeenLatitude, alert.lastSeenLongitude))
                    sightings.forEach { sighting ->
                        points.add(GeoPoint(sighting.latitude, sighting.longitude))
                        val sightingMarker = Marker(binding.mapView)
                        sightingMarker.position = GeoPoint(sighting.latitude, sighting.longitude)
                        sightingMarker.title = "Sighting: ${sighting.direction.name}"
                        sightingMarker.snippet = sighting.locationDescription ?: sighting.notes ?: ""
                        binding.mapView.overlays.add(sightingMarker)
                    }
                    val polyline = Polyline()
                    polyline.outlinePaint.color = Color.parseColor("#E65100")
                    polyline.outlinePaint.strokeWidth = 6f
                    polyline.setPoints(points)
                    binding.mapView.overlays.add(polyline)
                }
            }
        }
        binding.mapView.invalidate()
    }

    private fun showSelectedAlertCard(alert: AlertUiModel) {
        binding.selectedAlertCard.visibility = View.VISIBLE
        binding.selectedPetName.text = "${alert.petName} (${alert.species})"
        binding.selectedStatusChip.text = alert.status.name
        binding.selectedLastSeen.text = alert.lastSeenAddress ?: "Lat: ${alert.lastSeenLatitude}, Lng: ${alert.lastSeenLongitude}"
        binding.selectedSightingsCount.text = getString(R.string.map_sightings_count, viewModel.getSightingsSnapshot(alert.externalKey).size)
        binding.btnViewAlertDetail.setOnClickListener {
            findNavController().navigate(MapFragmentDirections.actionMapToAlertDetail(alert.externalKey))
        }
    }

    private fun setupFabMyLocation() {
        binding.fabMyLocation.setOnClickListener {
            if (DeviceLocationHelper.hasLocationPermission(requireContext())) {
                centerOnDeviceLocation()
            } else {
                requestPermissionLauncher.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
            }
        }
    }

    private fun centerOnDeviceLocation() {
        DeviceLocationHelper.fetchCurrentLocation(requireContext()) { coords ->
            if (coords != null) {
                customCenter = coords
                binding.mapView.controller.animateTo(GeoPoint(coords.first, coords.second))
                binding.mapView.controller.setZoom(15.0)
                updateMap(viewModel.alerts.value.orEmpty())
                Toast.makeText(requireContext(), R.string.location_updated, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), R.string.location_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        _binding?.mapView?.onResume()
        if (_binding != null) {
            applyRadiusPreference()
            updateMap(viewModel.alerts.value.orEmpty())
        }
    }

    override fun onPause() {
        _binding?.mapView?.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}