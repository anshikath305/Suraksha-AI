package com.surakshaai.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.TileOverlay
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.google.maps.android.heatmaps.WeightedLatLng
import com.surakshaai.viewmodel.MapState
import com.surakshaai.viewmodel.MapViewModel
import com.surakshaai.viewmodel.SafeCategory
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import com.surakshaai.ui.theme.AlertYellow
import com.surakshaai.ui.theme.DeepBlack
import com.surakshaai.ui.theme.SurfaceGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel
) {
    val state by viewModel.mapState.collectAsState()
    val context = LocalContext.current
    val defaultLocation = LatLng(28.6139, 77.2090)

    LaunchedEffect(Unit) {
        viewModel.refreshLocation()
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(state.currentLocation ?: defaultLocation, 13.5f)
    }

    val heatmapProvider = remember(state.heatmapPoints) {
        if (state.heatmapPoints.isEmpty()) null else {
            val weighted = state.heatmapPoints.map { WeightedLatLng(it.location, it.weight) }
            HeatmapTileProvider.Builder()
                .weightedData(weighted)
                .gradient(
                    Gradient(
                        intArrayOf(
                            Color(0xFF4CAF50).toArgb(), // Green - Safe
                            Color(0xFFFFEB3B).toArgb(), // Yellow - Moderate
                            Color(0xFFFF5722).toArgb(), // Orange - Caution
                            Color(0xFFF44336).toArgb()  // Red - Danger
                        ),
                        floatArrayOf(0.0f, 0.3f, 0.6f, 1.0f)
                    )
                )
                .radius(50)
                .opacity(0.7)
                .build()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Safe Map",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Heatmap of nearby risk & safe zones",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FloatingActionButton(
                    onClick = { viewModel.refreshLocation() },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Map, contentDescription = "Refresh location")
                }
                FloatingActionButton(
                    onClick = { state.currentLocation?.let { openNavigation(context, it) } },
                    containerColor = MaterialTheme.colorScheme.secondary
                ) {
                    Icon(Icons.Default.Place, contentDescription = "Navigate")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .padding(padding)
        ) {
            val hasFineLocation = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val hasCoarseLocation = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = hasFineLocation || hasCoarseLocation,
                    mapType = com.google.maps.android.compose.MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = true,
                    zoomControlsEnabled = true
                )
            ) {
                state.currentLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "You",
                        snippet = "Live position"
                    )
                }

                state.safePlaces.forEach { place ->
                    Marker(
                        state = MarkerState(position = place.location),
                        title = place.name,
                        snippet = place.address,
                        icon = BitmapDescriptorFactory.defaultMarker(place.category.markerHue)
                    )
                }

                heatmapProvider?.let { provider ->
                    TileOverlay(tileProvider = provider)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeatmapLegend()
                SafePlacesCard(
                    modifier = Modifier.fillMaxWidth(),
                    state = state,
                    onNavigate = { openNavigation(context, it) }
                )
            }
        }
    }
}

@Composable
private fun SafePlacesCard(
    modifier: Modifier,
    state: MapState,
    onNavigate: (LatLng) -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceGlass)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Nearest Safe Spots",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            state.safePlaces.forEach { place ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = place.category.icon,
                        contentDescription = null,
                        tint = place.category.tint
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(place.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            place.address,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = { onNavigate(place.location) }) {
                        Text("GO", color = Color(0xFFFFC107))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Recent SOS events logged: ${state.recentEvents}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun HeatmapLegend() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E).copy(alpha = 0.9f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "Safety Zones",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem("Safe", Color(0xFF4CAF50))
                LegendItem("Moderate", Color(0xFFFFEB3B))
                LegendItem("Caution", Color(0xFFFF5722))
                LegendItem("Danger", Color(0xFFF44336))
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, shape = RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}

private fun openNavigation(context: android.content.Context, latLng: LatLng) {
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("google.navigation:q=${latLng.latitude},${latLng.longitude}&mode=w")
    ).apply { setPackage("com.google.android.apps.maps") }
    context.startActivity(intent)
}

private val SafeCategory.markerHue: Float
    get() = when (this) {
        SafeCategory.POLICE -> BitmapDescriptorFactory.HUE_BLUE
        SafeCategory.HOSPITAL -> BitmapDescriptorFactory.HUE_RED
        SafeCategory.PUBLIC -> BitmapDescriptorFactory.HUE_ORANGE
        SafeCategory.RESTAURANT -> BitmapDescriptorFactory.HUE_YELLOW
    }

private val SafeCategory.icon
    get() = when (this) {
        SafeCategory.POLICE -> Icons.Default.LocalPolice
        SafeCategory.HOSPITAL -> Icons.Default.LocalHospital
        SafeCategory.PUBLIC -> Icons.Default.Place
        SafeCategory.RESTAURANT -> Icons.Default.Restaurant
    }

private val SafeCategory.tint: Color
    get() = when (this) {
        SafeCategory.POLICE -> Color(0xFF64B5F6)
        SafeCategory.HOSPITAL -> Color(0xFFFF8A80)
        SafeCategory.PUBLIC -> Color(0xFFFFF176)
        SafeCategory.RESTAURANT -> Color(0xFFFFB74D)
    }
