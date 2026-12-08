package edu.cnm.deepdive.petamber.app.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.widget.doAfterTextChanged
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.ChipGroup
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.adapter.AlertAdapter
import edu.cnm.deepdive.petamber.app.databinding.FragmentAlertsFeedBinding
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.viewmodel.AlertsFeedViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AlertsFeedFragment : Fragment() {

    private var _binding: FragmentAlertsFeedBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AlertsFeedViewModel by viewModels()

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
        binding.alertsRecyclerView.adapter = adapter
        binding.alertsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        binding.fabCreateAlert.setOnClickListener {
            findNavController().navigate(
                AlertsFeedFragmentDirections.actionAlertsFeedToCreateAlert()
            )
        }

        binding.searchInput.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString().orEmpty())
        }

        binding.statusChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val status = when (checkedIds.firstOrNull()) {
                R.id.chip_all -> null
                R.id.chip_active_search -> AlertStatus.ACTIVE_SEARCH
                R.id.chip_reunited -> AlertStatus.REUNITED
                R.id.chip_closed -> AlertStatus.CLOSED
                else -> null
            }
            viewModel.setStatusFilter(status)
        }

        viewModel.filteredAlerts.observe(viewLifecycleOwner) { alerts ->
            adapter.submitList(alerts)
            binding.emptyView.visibility = if (alerts.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}