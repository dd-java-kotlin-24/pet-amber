package edu.cnm.deepdive.petamber.app.controller

import android.os.Bundle
import android.os.CancellationSignal
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.widget.doAfterTextChanged
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.adapter.AlertAdapter
import edu.cnm.deepdive.petamber.app.databinding.FragmentAlertsFeedBinding
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.util.DeviceLocationHelper
import edu.cnm.deepdive.petamber.app.viewmodel.AlertsFeedViewModel

@AndroidEntryPoint
class AlertsFeedFragment : Fragment() {

    private var _binding: FragmentAlertsFeedBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AlertsFeedViewModel by viewModels()
    private var alertAdapter: AlertAdapter? = null
    private var locationSignal: CancellationSignal? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlertsFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = AlertAdapter { alert ->
            findNavController().navigate(
                AlertsFeedFragmentDirections.actionAlertsFeedToAlertDetail(alert.externalKey)
            )
        }
        alertAdapter = adapter
        binding.alertsRecyclerView.adapter = adapter
        binding.alertsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        applyPreferences()

        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshAlerts()
        }

        binding.fabCreateAlert.setOnClickListener {
            findNavController().navigate(
                AlertsFeedFragmentDirections.actionAlertsFeedToCreateAlert()
            )
        }

        binding.searchInput.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString().orEmpty())
        }

        binding.statusChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val status = when (checkedIds.firstOrNull()) {
                R.id.chip_all -> null
                R.id.chip_active_search -> AlertStatus.ACTIVE_SEARCH
                R.id.chip_reunited -> AlertStatus.REUNITED
                R.id.chip_closed -> AlertStatus.CLOSED
                else -> null
            }
            viewModel.setStatusFilter(status)
        }

        binding.chipRadiusFilter.setOnCheckedChangeListener { _, _ ->
            applyPreferences()
        }

        if (DeviceLocationHelper.hasLocationPermission(requireContext())) {
            locationSignal = DeviceLocationHelper.fetchCurrentLocation(requireContext()) { coords ->
                if (_binding != null && coords != null) {
                    viewModel.setReferenceLocation(coords.first, coords.second)
                }
            }
        }

        viewModel.filteredAlerts.observe(viewLifecycleOwner) { alerts ->
            adapter.submitList(alerts)
            binding.emptyView.visibility = if (alerts.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isRefreshing.observe(viewLifecycleOwner) { refreshing ->
            binding.swipeRefreshLayout.isRefreshing = refreshing
        }

        viewModel.syncError.observe(viewLifecycleOwner) { error ->
            binding.offlineBanner.visibility = if (error.isNullOrBlank()) View.GONE else View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            applyPreferences()
        }
    }

    private fun applyPreferences() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        val compactCards = prefs.getBoolean("pref_compact_cards", false)
        val searchRadius = prefs.getString("pref_search_radius", "5")?.toDoubleOrNull() ?: 5.0
        alertAdapter?.setCompactMode(compactCards)
        binding.chipRadiusFilter.text = getString(R.string.map_filter_radius, searchRadius.toInt())
        viewModel.setSearchRadiusMiles(if (binding.chipRadiusFilter.isChecked) searchRadius else null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationSignal?.cancel()
        locationSignal = null
        alertAdapter = null
        _binding = null
    }
}