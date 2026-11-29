/*
 * Copyright 2026 Khadija
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.khadija.visitemosquee

import android.util.Log

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.ondevice.DownloadStatus
import com.google.firebase.ai.ondevice.FirebaseAIOnDevice
import com.google.firebase.ai.ondevice.OnDeviceModelStatus
import com.google.firebase.ai.type.ThinkingConfig

import kotlinx.coroutines.CancellationException

class MosqueVisitItineraryPlanner {

    companion object {
        private const val TAG = "MosqueAI"
    }

    @OptIn(PublicPreviewAPI::class)
    private val model by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel(
            modelName = "gemini-3.6-flash",
            generationConfig = GenerationConfig.Builder()
                .setMaxOutputTokens(2048)
                .setThinkingConfig(
                    ThinkingConfig.Builder()
                        .setThinkingBudget(0)
                        .build()
                )
                .build(),
            onDeviceConfig = OnDeviceConfig(
                mode = InferenceMode.PREFER_ON_DEVICE
            )
        )
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun checkAndDownloadModel() {
        try {
            when (FirebaseAIOnDevice.checkStatus()) {
                OnDeviceModelStatus.UNAVAILABLE -> {
                    Log.w(TAG, "Local model unavailable")
                }

                OnDeviceModelStatus.DOWNLOADABLE -> {
                    Log.d(TAG, "Starting local model download")
                    FirebaseAIOnDevice.download().collect { status ->
                        when (status) {
                            is DownloadStatus.DownloadStarted ->
                                Log.d(TAG, "Download started")

                            is DownloadStatus.DownloadInProgress ->
                                Log.d(TAG, "Downloaded: ${status.totalBytesDownloaded} bytes")

                            is DownloadStatus.DownloadCompleted ->
                                Log.d(TAG, "Download completed")

                            is DownloadStatus.DownloadFailed ->
                                Log.e(TAG, "Download failed: $status")
                        }
                    }
                }

                OnDeviceModelStatus.DOWNLOADING -> {
                    Log.d(TAG, "Model already downloading")
                }

                OnDeviceModelStatus.AVAILABLE -> {
                    Log.d(TAG, "Local model available")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Download error", e)
        }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun generateItinerary(
        destination: String,
        duration: String,
        interests: String
    ): String {
        val prompt = """
            You are a tour guide specializing in
            mosques and Islamic heritage.

            Generate a visit itinerary in English.

            Destination: $destination
            Duration: $duration
            Interests: $interests

            Include:
            1. Places to visit.
            2. Recommended visiting order.
            3. Duration of each stop.
            4. Practical and cultural tips.

            Rules:
            - Maximum 5 stops.
            - Respect the total duration.
            - Do not invent schedules or opening hours.
            - Clear and concise response.
            - Do not use Markdown (no ** asterisks or # headings).
        """.trimIndent()

        return try {
            val startTime = System.currentTimeMillis()
            Log.d(TAG, "Starting generation")

            val response = model.generateContent(prompt)

            val elapsedMs = System.currentTimeMillis() - startTime
            Log.d(TAG, "Generation finished in ${elapsedMs} ms")

            Log.d(TAG, "Inference source: ${response.inferenceSource}")

            val result = response.text
            if (result.isNullOrBlank()) {
                "No itinerary generated. Please try again."
            } else {
                Log.d(TAG, "Generation successful")
                result
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Generation error", e)
            val msg = e.localizedMessage.orEmpty()
            when {
                msg.contains("high demand", ignoreCase = true) || msg.contains("503") ->
                    "The service is temporarily experiencing high demand. Please try again in a few moments."
                msg.contains("Unable to resolve host", ignoreCase = true) ||
                        msg.contains("network", ignoreCase = true) ||
                        msg.contains("internet", ignoreCase = true) ->
                    "No internet connection and no local model available on this device."
                else ->
                    "Unexpected error. Please try again later."
            }
        }
    }
}
