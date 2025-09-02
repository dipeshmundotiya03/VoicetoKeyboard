package com.example.voicekeyboard

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.io.IOException

/**
 * A helper class for recording audio from the microphone.
 * This version records in a high-quality, compatible MP4 format.
 */
class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording() {
        // Create the output file in the app's cache directory
        outputFile = File.createTempFile("recording", ".mp4", context.cacheDir)

        // Configure the MediaRecorder
        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        recorder?.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            // CHANGE 1: Use the MPEG_4 container for .mp4 files
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            // CHANGE 2: Use the AAC encoder, which is standard for MP4
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(outputFile?.absolutePath)

            try {
                prepare()
                start()
            } catch (e: IOException) {
                Log.e("AudioRecorder", "prepare() failed", e)
            }
        }
    }

    fun stopRecording(): File? {
        try {
            recorder?.stop()
        } catch (e: RuntimeException) {
            // This can happen if the button is released too quickly.
            Log.w("AudioRecorder", "MediaRecorder.stop() failed.", e)
            // Delete the malformed file
            outputFile?.delete()
            return null
        } finally {
            // Always release the recorder to free up the microphone
            recorder?.release()
            recorder = null
        }
        return outputFile
    }
}

