package edu.cnm.deepdive.petamber.app.service

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.model.SightingUiModel
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel
import edu.cnm.deepdive.petamber.app.service.api.AuthInterceptor
import edu.cnm.deepdive.petamber.app.service.api.PetAmberApiService
import edu.cnm.deepdive.petamber.app.service.dto.CreateAlertRequest
import edu.cnm.deepdive.petamber.app.service.dto.CreateSightingRequest
import edu.cnm.deepdive.petamber.app.service.dto.ResolveAlertRequest
import edu.cnm.deepdive.petamber.app.service.dto.UpdateProfileRequest
import edu.cnm.deepdive.petamber.app.service.dto.toUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UiRepository @Inject constructor(
    private val apiService: PetAmberApiService,
    private val authInterceptor: AuthInterceptor
) {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _alerts = MutableLiveData<List<AlertUiModel>>()
    val alerts: LiveData<List<AlertUiModel>> = _alerts

    private val _profile = MutableLiveData<UserProfileUiModel>()
    val profile: LiveData<UserProfileUiModel> = _profile

    private val _syncError = MutableLiveData<String?>(null)
    val syncError: LiveData<String?> = _syncError

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _alertMap = mutableMapOf<String, AlertUiModel>()
    private val _sightingsMap = mutableMapOf<String, MutableList<SightingUiModel>>()

    init {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val buddy = AlertUiModel(
            externalKey = UUID.randomUUID().toString(),
            petName = "Buddy",
            species = "Dog",
            breed = "Golden Retriever",
            colorMarkings = "Golden with white spots",
            collarDescription = "Red collar with blue tag",
            isMicrochipped = true,
            photoUrl = "https://example.com/buddy.jpg",
            lastSeenTimestamp = LocalDateTime.now().minusDays(2).format(formatter),
            lastSeenLatitude = 35.0844,
            lastSeenLongitude = -106.6504,
            lastSeenAddress = "123 Main St, Albuquerque, NM",
            status = AlertStatus.ACTIVE_SEARCH,
            resolutionNotes = null
        )
        val whiskers = AlertUiModel(
            externalKey = UUID.randomUUID().toString(),
            petName = "Whiskers",
            species = "Cat",
            breed = "Siamese",
            colorMarkings = "White with blue eyes",
            collarDescription = "Blue collar with green tag",
            isMicrochipped = false,
            photoUrl = "https://example.com/whiskers.jpg",
            lastSeenTimestamp = LocalDateTime.now().minusDays(1).format(formatter),
            lastSeenLatitude = 35.0744,
            lastSeenLongitude = -106.6404,
            lastSeenAddress = "456 Elm St, Albuquerque, NM",
            status = AlertStatus.ACTIVE_SEARCH,
            resolutionNotes = null
        )
        val luna = AlertUiModel(
            externalKey = UUID.randomUUID().toString(),
            petName = "Luna",
            species = "Rabbit",
            breed = "Dutch",
            colorMarkings = "Gray with black spots",
            collarDescription = "Green collar with red tag",
            isMicrochipped = true,
            photoUrl = "https://example.com/luna.jpg",
            lastSeenTimestamp = LocalDateTime.now().minusDays(3).format(formatter),
            lastSeenLatitude = 35.0944,
            lastSeenLongitude = -106.6604,
            lastSeenAddress = "789 Oak St, Albuquerque, NM",
            status = AlertStatus.ACTIVE_SEARCH,
            resolutionNotes = null
        )

        _alertMap[buddy.externalKey] = buddy
        _alertMap[whiskers.externalKey] = whiskers
        _alertMap[luna.externalKey] = luna

        _sightingsMap[buddy.externalKey] = mutableListOf(
            SightingUiModel(
                externalKey = UUID.randomUUID().toString(),
                alertKey = buddy.externalKey,
                photoUrl = "https://example.com/buddy_sighting_1.jpg",
                sightingTimestamp = LocalDateTime.now().minusHours(5).format(formatter),
                latitude = 35.0844,
                longitude = -106.6504,
                locationDescription = "Near the park",
                direction = TravelDirection.NORTH,
                directionNotes = "Walking towards the north",
                notes = "He seemed scared"
            ),
            SightingUiModel(
                externalKey = UUID.randomUUID().toString(),
                alertKey = buddy.externalKey,
                photoUrl = "https://example.com/buddy_sighting_2.jpg",
                sightingTimestamp = LocalDateTime.now().minusHours(3).format(formatter),
                latitude = 35.0944,
                longitude = -106.6604,
                locationDescription = "By the river",
                direction = TravelDirection.EAST,
                directionNotes = "Heading east",
                notes = "No sign of fear"
            )
        )

        _profile.value = UserProfileUiModel(
            displayName = "John Doe",
            email = "johndoe@example.com",
            phoneNumber = "555-1234",
            homeLatitude = 35.0844,
            homeLongitude = -106.6504
        )

        _alerts.value = _alertMap.values.toList()
    }

    fun getAlertByKey(alertKey: String): LiveData<AlertUiModel?> {
        val liveData = MediatorLiveData<AlertUiModel?>()
        liveData.addSource(_alerts) {
            liveData.value = _alertMap[alertKey]
        }
        return liveData
    }

    fun getSightingsForAlert(alertKey: String): LiveData<List<SightingUiModel>> {
        val liveData = MediatorLiveData<List<SightingUiModel>>()
        liveData.addSource(_alerts) {
            liveData.value = _sightingsMap[alertKey] ?: emptyList()
        }
        return liveData
    }

    fun getSightingsSnapshot(alertKey: String): List<SightingUiModel> =
        _sightingsMap[alertKey]?.toList() ?: emptyList()

    fun addAlert(
        petName: String,
        species: String,
        breed: String?,
        colorMarkings: String,
        collarDescription: String?,
        isMicrochipped: Boolean,
        lastSeenTimestamp: String,
        lastSeenAddress: String?,
        latitude: Double,
        longitude: Double,
        photoUrl: String? = null
    ): AlertUiModel {
        val alert = AlertUiModel(
            externalKey = UUID.randomUUID().toString(),
            petName = petName,
            species = species,
            breed = breed,
            colorMarkings = colorMarkings,
            collarDescription = collarDescription,
            isMicrochipped = isMicrochipped,
            photoUrl = photoUrl,
            lastSeenTimestamp = lastSeenTimestamp,
            lastSeenLatitude = latitude,
            lastSeenLongitude = longitude,
            lastSeenAddress = lastSeenAddress,
            status = AlertStatus.ACTIVE_SEARCH,
            resolutionNotes = null
        )
        val existing = _alertMap.toMap()
        _alertMap.clear()
        _alertMap[alert.externalKey] = alert
        _alertMap.putAll(existing)
        _sightingsMap[alert.externalKey] = mutableListOf()
        _alerts.value = _alertMap.values.toList()
        ioScope.launch {
            runCatching {
                apiService.createAlert(
                    CreateAlertRequest(
                        petName = petName,
                        species = species,
                        breed = breed,
                        colorMarkings = colorMarkings,
                        collarDescription = collarDescription,
                        isMicrochipped = isMicrochipped,
                        photoUrl = photoUrl,
                        initialSighting = CreateSightingRequest(
                            timestamp = Instant.now().toString(),
                            latitude = latitude,
                            longitude = longitude,
                            address = lastSeenAddress,
                            photoUrl = photoUrl
                        )
                    )
                )
            }.onSuccess { remote ->
                val mapped = remote.toUiModel()
                _alertMap.remove(alert.externalKey)
                _sightingsMap.remove(alert.externalKey)
                _alertMap[mapped.externalKey] = mapped
                _sightingsMap[mapped.externalKey] = remote.sightings?.map { it.toUiModel(mapped.externalKey) }?.toMutableList() ?: mutableListOf()
                _alerts.postValue(_alertMap.values.toList())
                _syncError.postValue(null)
            }.onFailure { err ->
                Log.w("UiRepository", "Offline/fallback createAlert: ${err.message}")
                _syncError.postValue(err.message)
            }
        }
        return alert
    }

    fun resolveAlert(alertKey: String, status: AlertStatus, resolutionNotes: String?) {
        _alertMap[alertKey]?.let { existing ->
            _alertMap[alertKey] = existing.copy(status = status, resolutionNotes = resolutionNotes)
            _alerts.value = _alertMap.values.toList()
        }
        ioScope.launch {
            runCatching {
                apiService.resolveAlert(alertKey, ResolveAlertRequest(status.name, resolutionNotes))
            }.onSuccess { remote ->
                _alertMap[remote.externalKey] = remote.toUiModel()
                _alerts.postValue(_alertMap.values.toList())
                _syncError.postValue(null)
            }.onFailure { err ->
                Log.w("UiRepository", "Offline/fallback resolveAlert: ${err.message}")
                _syncError.postValue(err.message)
            }
        }
    }

    fun addSighting(
        alertKey: String,
        direction: TravelDirection,
        directionNotes: String?,
        locationDescription: String?,
        notes: String?,
        latitude: Double = 35.0844,
        longitude: Double = -106.6504,
        photoUrl: String? = null
    ) {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val timestamp = LocalDateTime.now().format(formatter)
        val isoTimestamp = Instant.now().toString()
        val sighting = SightingUiModel(
            externalKey = UUID.randomUUID().toString(),
            alertKey = alertKey,
            photoUrl = photoUrl,
            sightingTimestamp = timestamp,
            latitude = latitude,
            longitude = longitude,
            locationDescription = locationDescription,
            direction = direction,
            directionNotes = directionNotes,
            notes = notes
        )
        _sightingsMap[alertKey]?.add(sighting)
        _alerts.value = _alertMap.values.toList()
        ioScope.launch {
            runCatching {
                apiService.createSighting(
                    alertKey,
                    CreateSightingRequest(
                        timestamp = isoTimestamp,
                        latitude = latitude,
                        longitude = longitude,
                        photoUrl = photoUrl,
                        locationDescription = locationDescription,
                        direction = direction.name,
                        directionNotes = directionNotes,
                        notes = notes
                    )
                )
            }.onSuccess { remote ->
                val list = _sightingsMap.getOrPut(alertKey) { mutableListOf() }
                list.removeAll { it.externalKey == sighting.externalKey }
                list.add(remote.toUiModel(alertKey))
                _alerts.postValue(_alertMap.values.toList())
                _syncError.postValue(null)
            }.onFailure { err ->
                Log.w("UiRepository", "Offline/fallback createSighting: ${err.message}")
                _syncError.postValue(err.message)
            }
        }
    }

    fun updateProfile(
        displayName: String,
        email: String,
        phoneNumber: String?,
        homeLatitude: Double?,
        homeLongitude: Double?
    ) {
        val lat = homeLatitude ?: _profile.value?.homeLatitude
        val lng = homeLongitude ?: _profile.value?.homeLongitude
        _profile.value = UserProfileUiModel(
            displayName = displayName,
            email = email,
            phoneNumber = phoneNumber,
            homeLatitude = lat,
            homeLongitude = lng
        )
        ioScope.launch {
            runCatching {
                apiService.updateMyProfile(
                    UpdateProfileRequest(
                        displayName = displayName,
                        email = email,
                        phoneNumber = phoneNumber
                    )
                )
            }.onSuccess { remote ->
                _profile.postValue(remote.toUiModel(localHomeLatitude = lat, localHomeLongitude = lng))
                _syncError.postValue(null)
            }.onFailure { err ->
                Log.w("UiRepository", "Offline/fallback updateProfile: ${err.message}")
                _syncError.postValue(err.message)
            }
        }
    }

    fun setAuthToken(token: String?) {
        authInterceptor.setToken(token)
    }

    fun refreshAlerts() {
        _isRefreshing.value = true
        ioScope.launch {
            runCatching { apiService.getAlerts() }
                .onSuccess { remoteAlerts ->
                    _alertMap.clear()
                    remoteAlerts.forEach { dto ->
                        val mapped = dto.toUiModel()
                        _alertMap[mapped.externalKey] = mapped
                        _sightingsMap[mapped.externalKey] =
                            dto.sightings?.map { it.toUiModel(mapped.externalKey) }?.toMutableList()
                                ?: _sightingsMap[mapped.externalKey]
                                ?: mutableListOf()
                    }
                    _alerts.postValue(_alertMap.values.toList())
                    _syncError.postValue(null)
                    _isRefreshing.postValue(false)
                }
                .onFailure { err ->
                    Log.w("UiRepository", "Offline/fallback refreshAlerts: ${err.message}")
                    _syncError.postValue(err.message)
                    _isRefreshing.postValue(false)
                }
        }
    }

    fun refreshProfile() {
        ioScope.launch {
            runCatching { apiService.getMyProfile() }
                .onSuccess { remote ->
                    val current = _profile.value
                    _profile.postValue(
                        remote.toUiModel(
                            localHomeLatitude = current?.homeLatitude,
                            localHomeLongitude = current?.homeLongitude
                        )
                    )
                    _syncError.postValue(null)
                }
                .onFailure { err ->
                    Log.w("UiRepository", "Offline/fallback refreshProfile: ${err.message}")
                    _syncError.postValue(err.message)
                }
        }
    }
}