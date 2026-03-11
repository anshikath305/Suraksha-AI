package com.surakshaai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.surakshaai.data.CrimeReportDao
import com.surakshaai.data.SosEventDao
import com.surakshaai.services.LocationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class MapState(
    val currentLocation: LatLng? = null,
    val safePlaces: List<SafePlace> = emptyList(),
    val heatmapPoints: List<HeatmapPoint> = emptyList(),
    val recentEvents: Int = 0
)

data class SafePlace(
    val id: String,
    val name: String,
    val location: LatLng,
    val category: SafeCategory,
    val address: String
)

enum class SafeCategory { POLICE, HOSPITAL, PUBLIC, RESTAURANT }

data class HeatmapPoint(
    val location: LatLng,
    val weight: Double
)

class MapViewModel(
    private val locationService: LocationService,
    private val crimeReportDao: CrimeReportDao,
    private val sosEventDao: SosEventDao
) : ViewModel() {

    private val _mapState = MutableStateFlow(MapState())
    val mapState: StateFlow<MapState> = _mapState.asStateFlow()

    init {
        refreshLocation()
        observeDatasets()
        startLocationUpdates()
    }

    fun refreshLocation() {
        viewModelScope.launch {
            val location = locationService.getCurrentLocation()
            location?.let {
                val latLng = LatLng(it.latitude, it.longitude)
                _mapState.value = _mapState.value.copy(
                    currentLocation = latLng,
                    safePlaces = buildDefaultSafePlaces(latLng)
                )
            }
        }
    }

    private fun startLocationUpdates() {
        viewModelScope.launch {
            // Update location every 5 seconds when app is active
            while (true) {
                kotlinx.coroutines.delay(5000)
                val location = locationService.getCurrentLocation()
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    _mapState.value = _mapState.value.copy(
                        currentLocation = latLng,
                        safePlaces = buildDefaultSafePlaces(latLng)
                    )
                }
            }
        }
    }

    private fun observeDatasets() {
        viewModelScope.launch {
            combine(
                crimeReportDao.streamReports(),
                sosEventDao.streamEvents()
            ) { reports, events ->
                val heatmap = reports.map { report ->
                    HeatmapPoint(
                        location = LatLng(report.latitude, report.longitude),
                        weight = report.severity.toDouble()
                    )
                } + events.mapNotNull { event ->
                    if (event.latitude != null && event.longitude != null) {
                        HeatmapPoint(LatLng(event.latitude, event.longitude), weight = 2.0)
                    } else null
                }
                _mapState.value = _mapState.value.copy(
                    heatmapPoints = heatmap,
                    recentEvents = events.size
                )
            }.collect {}
        }
    }

    private fun buildDefaultSafePlaces(origin: LatLng): List<SafePlace> {
        return listOf(
            SafePlace(
                id = "police-1",
                name = "City Police HQ",
                location = LatLng(origin.latitude + 0.01, origin.longitude + 0.008),
                category = SafeCategory.POLICE,
                address = "24x7 Emergency Desk"
            ),
            SafePlace(
                id = "hospital-1",
                name = "Metro Hospital",
                location = LatLng(origin.latitude - 0.008, origin.longitude - 0.006),
                category = SafeCategory.HOSPITAL,
                address = "Trauma care"
            ),
            SafePlace(
                id = "public-1",
                name = "Women Help Center",
                location = LatLng(origin.latitude + 0.004, origin.longitude - 0.004),
                category = SafeCategory.PUBLIC,
                address = "Staffed shelter"
            ),
            SafePlace(
                id = "restaurant-1",
                name = "24x7 Cafe",
                location = LatLng(origin.latitude - 0.003, origin.longitude + 0.005),
                category = SafeCategory.RESTAURANT,
                address = "Crowded public place"
            )
        )
    }
}
