package com.example.voicekeyboard

enum class RecordingState {
    Idle,       // Waiting for the user to press the button
    Recording,  // The button is being held down, and audio is being recorded
    Processing  // The button has been released, and the audio is being sent for transcription
}