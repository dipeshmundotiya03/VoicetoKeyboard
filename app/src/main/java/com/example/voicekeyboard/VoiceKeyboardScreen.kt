package com.example.voicekeyboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/**
 * The main UI for the voice keyboard.
 * This version includes buttons for space, backspace, and hiding the keyboard.
 */
@Composable
fun VoiceKeyboardScreen(
    recordingState: RecordingState,
    onMicButtonPress: () -> Unit,
    onMicButtonRelease: () -> Unit,
    onHideKeyboardPress: () -> Unit,
    onSpacePress: () -> Unit,      // New callback for space
    onBackspacePress: () -> Unit  // New callback for backspace
) {
    val isRecording = recordingState == RecordingState.Recording

    val scale = remember { Animatable(1f) }
    LaunchedEffect(isRecording) {
        if (isRecording) {
            scale.animateTo(
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200)
            )
        }
    }


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(Color(0xFF212121)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .scale(scale.value)
                .background(
                    if (isRecording) Color(0xFFE91E63) else Color(0xFF424242),
                    CircleShape
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onMicButtonPress()
                            try {
                                awaitRelease()
                            } finally {
                                onMicButtonRelease()
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            when (recordingState) {
                RecordingState.Idle, RecordingState.Recording -> {
                    Icon(
                        painter = painterResource(id = R.drawable.mic),
                        contentDescription = "Microphone",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
                RecordingState.Processing -> {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        // --- Hide Keyboard Button ---
        IconButton(
            onClick = onHideKeyboardPress,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.keyboard_down),
                contentDescription = "Hide Keyboard",
                tint = Color.Gray
            )
        }

        // --- NEW: Space Button ---
        IconButton(
            onClick = onSpacePress,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.space_bar),
                contentDescription = "Space",
                tint = Color.Gray,
                modifier = Modifier.size(48.dp)
            )
        }

        // --- NEW: Backspace Button ---
        IconButton(
            onClick = onBackspacePress,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_backspace),
                contentDescription = "Backspace",
                tint = Color.Gray
            )
        }
    }
}