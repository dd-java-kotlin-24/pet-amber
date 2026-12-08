package edu.cnm.deepdive.petamber.app.controller

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.DialogMapPickerBinding
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.util.Locale

class MapPickerDialogFragment : DialogFragment() {

    private var _binding: DialogMapPickerBinding? = null
    private val binding get() = _binding!!

    private var selectedLat: Double = DEFAULT_LAT
    private var selectedLon: Double = DEFAULT_LON

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedLat = savedInstanceState?.getDouble(KEY_LAT)
            ?: arguments?.getDouble(ARG_INITIAL_LAT)
            ?: DEFAULT_LAT
        selectedLon = savedInstanceState?.getDouble(KEY_LON)
            ?: arguments?.getDouble(ARG_INITIAL_LON)
            ?: DEFAULT_LON
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val ctx = requireContext()
        Configuration.getInstance().userAgentValue = ctx.packageName

        _binding = DialogMapPickerBinding.inflate(layoutInflater)
        val initialPoint = GeoPoint(selectedLat, selectedLon)
        updateCoordsText(selectedLat, selectedLon)

        val mapView = binding.pickerMapView
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(15.0)
        mapView.controller.setCenter(initialPoint)

        val marker = Marker(mapView).apply {
            position = initialPoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            isDraggable = true
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDrag(marker: Marker) {}
                override fun onMarkerDragStart(marker: Marker) {}
                override fun onMarkerDragEnd(marker: Marker) {
                    selectedLat = marker.position.latitude
                    selectedLon = marker.position.longitude
                    updateCoordsText(selectedLat, selectedLon)
                }
            })
        }

        val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                selectedLat = p.latitude
                selectedLon = p.longitude
                marker.position = p
                updateCoordsText(selectedLat, selectedLon)
                mapView.invalidate()
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        })

        mapView.overlays.add(eventsOverlay)
        mapView.overlays.add(marker)

        return MaterialAlertDialogBuilder(ctx)
            .setTitle(R.string.title_pick_location_on_map)
            .setView(binding.root)
            .setPositiveButton(R.string.btn_confirm_location) { _, _ ->
                parentFragmentManager.setFragmentResult(
                    REQUEST_KEY,
                    bundleOf(
                        EXTRA_LATITUDE to selectedLat,
                        EXTRA_LONGITUDE to selectedLon
                    )
                )
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putDouble(KEY_LAT, selectedLat)
        outState.putDouble(KEY_LON, selectedLon)
    }

    override fun onResume() {
        super.onResume()
        _binding?.pickerMapView?.onResume()
    }

    override fun onPause() {
        _binding?.pickerMapView?.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        _binding?.pickerMapView?.onDetach()
        _binding = null
        super.onDestroyView()
    }

    private fun updateCoordsText(lat: Double, lon: Double) {
        _binding?.pickerCoordsText?.text = String.format(Locale.US, "%.5f, %.5f", lat, lon)
    }

    companion object {
        const val REQUEST_KEY = "map_picker_result"
        const val EXTRA_LATITUDE = "extra_latitude"
        const val EXTRA_LONGITUDE = "extra_longitude"
        private const val ARG_INITIAL_LAT = "arg_initial_lat"
        private const val ARG_INITIAL_LON = "arg_initial_lon"
        private const val KEY_LAT = "key_lat"
        private const val KEY_LON = "key_lon"
        private const val DEFAULT_LAT = 35.0844
        private const val DEFAULT_LON = -106.6504

        fun newInstance(initialLat: Double, initialLon: Double): MapPickerDialogFragment =
            MapPickerDialogFragment().apply {
                arguments = bundleOf(
                    ARG_INITIAL_LAT to initialLat,
                    ARG_INITIAL_LON to initialLon
                )
            }
    }
}
