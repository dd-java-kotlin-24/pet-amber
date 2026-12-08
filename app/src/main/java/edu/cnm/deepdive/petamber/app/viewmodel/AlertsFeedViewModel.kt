package edu.cnm.deepdive.petamber.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository
import javax.inject.Inject

@HiltViewModel
class AlertsFeedViewModel @Inject constructor(private val repository: UiRepository) : ViewModel() {

    private val searchQuery = MutableLiveData<String>("")
    private val statusFilter = MutableLiveData<AlertStatus?>(null)

    val filteredAlerts: LiveData<List<AlertUiModel>> = MediatorLiveData<List<AlertUiModel>>().apply {
        addSource(repository.alerts) { alerts ->
            value = filterAlerts(alerts, searchQuery.value, statusFilter.value)
        }
        addSource(searchQuery) { query ->
            value = filterAlerts(repository.alerts.value, query, statusFilter.value)
        }
        addSource(statusFilter) { status ->
            value = filterAlerts(repository.alerts.value, searchQuery.value, status)
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setStatusFilter(status: AlertStatus?) {
        statusFilter.value = status
    }

    private fun filterAlerts(
        alerts: List<AlertUiModel>?,
        query: String?,
        status: AlertStatus?
    ): List<AlertUiModel> {
        return alerts?.filter { alert ->
            val matchesStatus = status == null || alert.status == status
            val matchesSearch = query.isNullOrBlank() || listOfNotNull(
                alert.petName,
                alert.species,
                alert.breed,
                alert.colorMarkings,
                alert.lastSeenAddress
            ).any { it.contains(query, ignoreCase = true) }
            matchesStatus && matchesSearch
        } ?: emptyList()
    }
}