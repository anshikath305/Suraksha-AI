package com.surakshaai.ui.screens

import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import com.surakshaai.ui.theme.SurfaceGlass

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FakeCallScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val tts = remember { TextToSpeech(context) {} }
    LaunchedEffect(tts) {
        tts.language = Locale("en", "IN")
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    var isRinging by remember { mutableStateOf(false) }
    var callerName by remember { mutableStateOf("Mom") }
    var callerNumber by remember { mutableStateOf("+91 98765 43210") }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Fake Call", fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(if (isRinging) Color.Black else MaterialTheme.colorScheme.background)
        ) {
            if (isRinging) {
                IncomingCallUI(
                    callerName = callerName,
                    callerNumber = callerNumber,
                    onAnswer = {
                        speakEmergencyMessage(tts)
                        scope.launch {
                            delay(6000)
                            isRinging = false
                        }
                    },
                    onDecline = { isRinging = false }
                )
            } else {
                FakeCallSetup(
                    callerName = callerName,
                    callerNumber = callerNumber,
                    onCallerNameChange = { callerName = it },
                    onCallerNumberChange = { callerNumber = it },
                    onTriggerCall = { isRinging = true }
                )
            }
        }
    }
}

private fun speakEmergencyMessage(tts: TextToSpeech) {
    val message = "Hello beta, where are you? Are you fine? I'm waiting downstairs."
    tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "FAKE_CALL")
}

@Composable
private fun IncomingCallUI(
    callerName: String,
    callerNumber: String,
    onAnswer: () -> Unit,
    onDecline: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(scale),
            contentAlignment = Alignment.Center
        ) {
            Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.DarkGray)) {
                Box(
                    modifier = Modifier
                        .size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Caller",
                        modifier = Modifier.size(120.dp),
                        tint = Color.White
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = callerName, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = callerNumber, fontSize = 20.sp, color = Color.White.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Incoming call", color = Color.White.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FloatingActionButton(
                onClick = onDecline,
                modifier = Modifier.size(64.dp),
                containerColor = Color(0xFFDC143C)
            ) {
                Icon(Icons.Default.CallEnd, contentDescription = "Decline", tint = Color.White)
            }
            FloatingActionButton(
                onClick = onAnswer,
                modifier = Modifier.size(64.dp),
                containerColor = Color(0xFF4CAF50)
            ) {
                Icon(Icons.Default.Call, contentDescription = "Answer", tint = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun FakeCallSetup(
    callerName: String,
    callerNumber: String,
    onCallerNameChange: (String) -> Unit,
    onCallerNumberChange: (String) -> Unit,
    onTriggerCall: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Configure Fake Call",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val presetWidth = (maxWidth - 16.dp) / 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetButton(
                    label = "Mom",
                    modifier = Modifier.width(presetWidth)
                ) {
                    onCallerNameChange("Mom")
                    onCallerNumberChange("+91 98765 43210")
                }
                PresetButton(
                    label = "Police",
                    modifier = Modifier.width(presetWidth)
                ) {
                    onCallerNameChange("Police Control")
                    onCallerNumberChange("100")
                }
                PresetButton(
                    label = "Friend",
                    modifier = Modifier.width(presetWidth)
                ) {
                    onCallerNameChange("Best Friend")
                    onCallerNumberChange("+91 90000 10000")
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = callerName,
            onValueChange = onCallerNameChange,
            label = { Text("Caller Name") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Person, null) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = callerNumber,
            onValueChange = onCallerNumberChange,
            label = { Text("Caller Number") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onTriggerCall,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Call, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start Fake Call", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceGlass
        )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tips", fontWeight = FontWeight.Bold)
                Text("• Trigger from Home quick button")
                Text("• Keep volume high for realism")
                Text("• Use presets for instant cover")
            }
        }
    }
}

@Composable
private fun PresetButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(label)
    }
}
