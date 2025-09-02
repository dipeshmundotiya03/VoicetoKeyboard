package com.example.voicekeyboard


import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

/**
 * A helper class for making API calls to the Groq Whisper API.
 */
class GroqApiClient {

    private val client = OkHttpClient()
    private val apiKey = "API_KEY" // IMPORTANT: Replace with your actual key

    /**
     * Uploads an audio file and gets the transcription.
     * @param audioFile The audio file to transcribe.
     * @param callback The function to call with the transcribed text result.
     */
    fun transcribeAudio(audioFile: File, callback: (String?) -> Unit) {
        val url = "https://api.groq.com/openai/v1/audio/transcriptions"

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            // CHANGE 3: Tell the server we are sending an MP4 file
            .addFormDataPart("file", audioFile.name, audioFile.asRequestBody("audio/mp4".toMediaTypeOrNull()))
            .addFormDataPart("model", "whisper-large-v3")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $apiKey")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("GroqApiClient", "API call failed", e)
                callback(null)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        Log.e("GroqApiClient", "Unexpected code ${it.code} with message: ${it.body?.string()}")
                        callback(null)
                        return
                    }

                    val responseBody = it.body?.string()
                    if (responseBody != null) {
                        try {
                            val jsonObject = JSONObject(responseBody)
                            val transcribedText = jsonObject.getString("text")
                            callback(transcribedText)
                        } catch (e: JSONException) {
                            Log.e("GroqApiClient", "Failed to parse JSON", e)
                            callback(null)
                        }
                    } else {
                        callback(null)
                    }
                }
            }
        })
    }
}