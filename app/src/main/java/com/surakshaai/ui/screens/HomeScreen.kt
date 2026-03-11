package com.surakshaai.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.surakshaai.ui.theme.AlertYellow
import com.surakshaai.ui.theme.DeepBlack
import com.surakshaai.ui.theme.EmergencyRed
import com.surakshaai.ui.theme.EmergencyRedDark
import com.surakshaai.ui.theme.IndigoDark
import com.surakshaai.ui.theme.SurfaceGlass
import com.surakshaai.ui.theme.TextSecondary
import com.surakshaai.viewmodel.HomeUiState
import com.surakshaai.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onFakeCall: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToGuardians: () -> Unit,
    onNavigateToSettings: () -> Unit,
    mapViewModel: com.surakshaai.viewmodel.MapViewModel? = null,
    guardianViewModel: com.surakshaai.viewmodel.GuardianViewModel? = null
) {
    val state by viewModel.uiState.collectAsState()
    val guardians = if (guardianViewModel != null) {
        guardianViewModel.guardians.collectAsState().value
    } else {
        emptyList<com.surakshaai.data.Guardian>()
    }

    // Show SOS Active Screen when SOS is active
    if (state.isSosActive && mapViewModel != null && guardianViewModel != null) {
        SosActiveScreen(
            isCameraActive = state.isCameraActive,
            isAudioRecording = state.isAudioRecording,
            audioDuration = state.audioRecordingDuration,
            guardians = guardians,
            mapViewModel = mapViewModel,
            onStopSos = { viewModel.cancelSos() },
            onNavigateToSettings = onNavigateToSettings,
            onNavigateToGuardians = onNavigateToGuardians,
            onNavigateToMap = onNavigateToMap
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "SurakshaAI",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = if (state.isSosActive) "Emergency mode live" else "You’re protected",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                actions = {
                    TextButton(onClick = onFakeCall) {
                        Text(
                            "FAKE CALL",
                            color = AlertYellow,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            DeepBlack,
                            IndigoDark,
                            DeepBlack
                        )
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                StatusCard(state = state, onNavigateToMap = onNavigateToMap)
                SosButton(
                    state = state,
                    onTrigger = { viewModel.triggerSos() },
                    onCancel = { viewModel.cancelSos() }
                )
                QuickActions(
                    onFakeCall = onFakeCall,
                    onNavigateToMap = onNavigateToMap,
                    stealthEnabled = state.stealthModeEnabled
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SosButton(
    state: HomeUiState,
    onTrigger: () -> Unit,
    onCancel: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "sos-pulse")
    val outerRingScale = pulse.animateFloat(
        initialValue = 1.1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos-outer-scale"
    )
    val outerRingAlpha = pulse.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos-outer-alpha"
    )
    val coreScale = pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (state.isSosActive) 1.06f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos-core-scale"
    )

    Box(
        modifier = Modifier
            .size(260.dp)
            .alpha(if (state.isDimmed) 0.85f else 1f),
        contentAlignment = Alignment.Center
    ) {
        // Glow ring
        Box(
            modifier = Modifier
                .size(260.dp)
                .scale(outerRingScale.value)
                .blur(40.dp)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            EmergencyRed.copy(alpha = outerRingAlpha.value),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Button(
            onClick = if (state.isSosActive) onCancel else onTrigger,
            shape = CircleShape,
            modifier = Modifier
                .size(260.dp)
                .scale(coreScale.value)
                .shadow(24.dp, CircleShape, clip = false)
                .clip(CircleShape),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isSosActive) EmergencyRedDark else EmergencyRed
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (state.isSosActive) "STOP" else "SOS",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                if (state.countdown > 0) {
                    Text(
                        text = state.countdown.toString(),
                        fontSize = 32.sp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = state.statusMessage,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(state: HomeUiState, onNavigateToMap: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceGlass,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
        ) {
            Text(
                text = if (state.isSosActive) "SOS LIVE" else "READY",
                color = if (state.isSosActive) EmergencyRed else SuccessGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.statusMessage,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onNavigateToMap) {
                Text("OPEN SAFE MAP", color = AlertYellow, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun QuickActions(
    onFakeCall: () -> Unit,
    onNavigateToMap: () -> Unit,
    stealthEnabled: Boolean
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        val buttonWidth = (maxWidth - 12.dp) / 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickButton(
                label = "FAKE CALL",
                color = Color(0xFF263238),
                onClick = onFakeCall,
                modifier = Modifier.width(buttonWidth)
            )
            QuickButton(
                label = if (stealthEnabled) "STEALTH READY" else "STEALTH OFF",
                color = if (stealthEnabled) Color(0xFF1B5E20) else Color(0xFF424242),
                onClick = onNavigateToMap,
                modifier = Modifier.width(buttonWidth)
            )
        }
    }
}

@Composable
private fun QuickButton(label: String, color: Color, onClick: () -> Unit, modifier: Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(vertical = 12.dp),
            textAlign = TextAlign.Center,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
