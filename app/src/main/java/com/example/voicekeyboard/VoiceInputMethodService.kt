package com.example.voicekeyboard

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ServiceLifecycleDispatcher
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

class VoiceInputMethodService : InputMethodService(), ViewModelStoreOwner, SavedStateRegistryOwner {

    private val dispatcher = ServiceLifecycleDispatcher(this)
    private val recordingState = mutableStateOf(RecordingState.Idle)
    private lateinit var audioRecorder: AudioRecorder
    private val apiClient = GroqApiClient()

    override fun onCreate() {
        dispatcher.onServicePreSuperOnCreate()
        super.onCreate()
        audioRecorder = AudioRecorder(this)
        savedStateRegistryController.performRestore(null)
    }

    override fun onCreateInputView(): View {
        val composeView = ComposeView(this)
        val window = window?.window
        window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        composeView.setContent {
            VoiceKeyboardScreen(
                recordingState = recordingState.value,
                onMicButtonPress = {
                    // --- Toast for Recording Start ---
                    Toast.makeText(this@VoiceInputMethodService, "Recording Started...", Toast.LENGTH_SHORT).show()
                    recordingState.value = RecordingState.Recording
                    audioRecorder.startRecording()
                },
                onMicButtonRelease = {
                    val audioFile = audioRecorder.stopRecording()
                    // --- Toast for Recording Stop ---
                    Toast.makeText(this@VoiceInputMethodService, "Recording Stopped", Toast.LENGTH_SHORT).show()

                    if (audioFile != null) {
                        recordingState.value = RecordingState.Processing
                        // --- Toast for Processing ---
                        Toast.makeText(this@VoiceInputMethodService, "Processing...", Toast.LENGTH_SHORT).show()

                        apiClient.transcribeAudio(audioFile) { transcribedText ->
                            if (!transcribedText.isNullOrEmpty()) {
                                currentInputConnection?.commitText(transcribedText, 1)
                            }
                            Handler(Looper.getMainLooper()).post {
                                recordingState.value = RecordingState.Idle
                            }
                        }
                    } else {
                        recordingState.value = RecordingState.Idle
                    }
                },
                onHideKeyboardPress = {
                    requestHideSelf(0)
                },
                onSpacePress = {
                    currentInputConnection?.sendKeyEvent(
                        KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE)
                    )
                },
                onBackspacePress = {
                    currentInputConnection?.deleteSurroundingText(1, 0)
                }
            )
        }
        return composeView
    }

    override fun onDestroy() {
        dispatcher.onServicePreSuperOnDestroy()
        super.onDestroy()
    }

    // --- Lifecycle management ---
    override val lifecycle: Lifecycle get() = dispatcher.lifecycle
    override val viewModelStore: ViewModelStore by lazy { ViewModelStore() }
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
}