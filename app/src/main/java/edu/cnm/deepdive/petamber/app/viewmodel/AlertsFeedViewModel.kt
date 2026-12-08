package edu.cnm.deepdive.petamber.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository
import edu.cnm.deepdive.petamber.app.util.AlertFilter
import javax.inject.Inject

@HiltViewModel
class AlertsFeedViewModel @Inject constructor(private val repository: UiRepository) : ViewModel() {

    private val searchQuery = MutableLiveData("")
    private val statusFilter = MutableLiveData<AlertStatus?>(null)
    private val searchRadiusMiles = MutableLiveData<Double?>(null)
    private val customCenter = MutableLiveData<Pair<Double, Double>?>(null)

    val isRefreshing: LiveData<Boolean> = repository.isRefreshing
    val syncError: LiveData<String?> = repository.syncError

    val filteredAlerts: LiveData<List<AlertUiModel>> = MediatorLiveData<List<AlertUiModel>>().apply {
        fun recompute() {
            val (centerLat, centerLon) = resolveCenter()
            value = AlertFilter.filter(
                alerts = repository.alerts.value,
                query = searchQuery.value,
                status = statusFilter.value,
                centerLat = centerLat,
                centerLon = centerLon,
                radiusMiles = searchRadiusMiles.value
            )
        }
        addSource(repository.alerts) { recompute() }
        addSource(repository.profile) { recompute() }
        addSource(searchQuery) { recompute() }
        addSource(statusFilter) { recompute() }
        addSource(searchRadiusMiles) { recompute() }
        addSource(customCenter) { recompute() }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setStatusFilter(status: AlertStatus?) {
        statusFilter.value = status
    }

    fun setSearchRadiusMiles(radiusMiles: Double?) {
        searchRadiusMiles.value = radiusMiles
    }

    fun setReferenceLocation(lat: Double, lon: Double) {
        customCenter.value = lat to lon
    }

    fun refreshAlerts() {
        repository.refreshAlerts()
    }

    private fun resolveCenter(): Pair<Double, Double> {
        customCenter.value?.let { return it }
        val profile = repository.profile.value
        val lat = profile?.homeLatitude ?: DEFAULT_LAT
        val lon = profile?.homeLongitude ?: DEFAULT_LON
        return lat to lon
    }

    companion object {
        const val DEFAULT_LAT = 35.0844
        const val DEFAULT_LON = -106.6504
    }
}