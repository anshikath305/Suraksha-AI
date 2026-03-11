package com.surakshaai.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.LatLng
import com.surakshaai.data.Guardian
import com.surakshaai.ui.components.CameraPreview
import com.surakshaai.viewmodel.MapViewModel
import androidx.camera.core.CameraSelector
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SosActiveScreen(
    isCameraActive: Boolean,
    isAudioRecording: Boolean,
    audioDuration: Long,
    guardians: List<Guardian>,
    mapViewModel: MapViewModel,
    onStopSos: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToGuardians: () -> Unit,
    onNavigateToMap: () -> Unit
) {
    val mapState by mapViewModel.mapState.collectAsState()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val audioPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
        if (!audioPermissionState.status.isGranted) {
            audioPermissionState.launchPermissionRequest()
        }
    }

    val canShowCameraPreview = isCameraActive && cameraPermissionState.status.isGranted
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("SOS ACTIVE", fontWeight = FontWeight.Black, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        RecordingIndicator(isRecording = true)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFF1744)
                ),
                actions = {
                    IconButton(onClick = onStopSos) {
                        Icon(
                            Icons.Default.Stop,
                            contentDescription = "Stop SOS",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Camera Feed
            item {
                CameraFeedCard(showPreview = canShowCameraPreview)
            }
            
            // Audio Recording Status
            item {
                AudioRecordingStatusCard(
                    isRecording = isAudioRecording,
                    duration = audioDuration
                )
            }
            
            // Home Safe Map Preview
            item {
                SafeMapPreviewCard(
                    currentLocation = mapState.currentLocation,
                    safePlaces = mapState.safePlaces.take(3),
                    onNavigateToMap = onNavigateToMap
                )
            }
            
            // Guardians List
            item {
                GuardiansListCard(
                    guardians = guardians,
                    onNavigateToGuardians = onNavigateToGuardians
                )
            }
            
            // Settings Option
            item {
                SettingsCard(onNavigateToSettings = onNavigateToSettings)
            }
        }
    }
}

@Composable
private fun CameraFeedCard(showPreview: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (showPreview) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Allow camera access to view live feed",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Camera indicator overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                RecordingIndicator(isRecording = showPreview)
            }
        }
    }
}

@Composable
private fun AudioRecordingStatusCard(
    isRecording: Boolean,
    duration: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRecording) Color(0xFF1B5E20) else Color(0xFF424242)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RecordingIndicator(isRecording = isRecording)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Audio Recording",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    if (isRecording) {
                        "Recording: ${formatDuration(duration)}"
                    } else {
                        "Not Recording"
                    },
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun SafeMapPreviewCard(
    currentLocation: LatLng?,
    safePlaces: List<com.surakshaai.viewmodel.SafePlace>,
    onNavigateToMap: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Home Safe Map",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
                TextButton(onClick = onNavigateToMap) {
                    Text("View Full Map", color = Color(0xFFFFC107))
                }
            }
            
            if (currentLocation != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Your Location: ${String.format("%.4f", currentLocation.latitude)}, ${String.format("%.4f", currentLocation.longitude)}",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Nearby Safe Places:",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            safePlaces.forEach { place ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = place.category.icon,
                        contentDescription = null,
                        tint = place.category.tint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        place.name,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GuardiansListCard(
    guardians: List<Guardian>,
    onNavigateToGuardians: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Emergency Contacts",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
                TextButton(onClick = onNavigateToGuardians) {
                    Text("Manage", color = Color(0xFFFFC107))
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            if (guardians.isEmpty()) {
                Text(
                    "No guardians added",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
            } else {
                guardians.take(3).forEach { guardian ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = if (guardian.isPrimary) Color(0xFFFFC107) else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                guardian.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (guardian.isPrimary) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                guardian.phone,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                        if (guardian.isPrimary) {
                            Text(
                                "PRIMARY",
                                color = Color(0xFFFFC107),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(onNavigateToSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E)),
        onClick = onNavigateToSettings
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                tint = Color(0xFFFFC107),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "Settings",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun RecordingIndicator(isRecording: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "recording-pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 0.3f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recording-alpha"
    )
    
    Box(
        modifier = Modifier
            .size(12.dp)
            .background(
                color = if (isRecording) Color(0xFFFF1744) else Color.Gray,
                shape = CircleShape
            )
            .alpha(alpha)
    )
}

private fun formatDuration(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}

// Extension properties for SafeCategory
private val com.surakshaai.viewmodel.SafeCategory.icon
    get() = when (this) {
        com.surakshaai.viewmodel.SafeCategory.POLICE -> Icons.Default.LocalPolice
        com.surakshaai.viewmodel.SafeCategory.HOSPITAL -> Icons.Default.LocalHospital
        com.surakshaai.viewmodel.SafeCategory.PUBLIC -> Icons.Default.Place
        com.surakshaai.viewmodel.SafeCategory.RESTAURANT -> Icons.Default.Restaurant
    }

private val com.surakshaai.viewmodel.SafeCategory.tint: Color
    get() = when (this) {
        com.surakshaai.viewmodel.SafeCategory.POLICE -> Color(0xFF64B5F6)
        com.surakshaai.viewmodel.SafeCategory.HOSPITAL -> Color(0xFFFF8A80)
        com.surakshaai.viewmodel.SafeCategory.PUBLIC -> Color(0xFFFFF176)
        com.surakshaai.viewmodel.SafeCategory.RESTAURANT -> Color(0xFFFFB74D)
    }

