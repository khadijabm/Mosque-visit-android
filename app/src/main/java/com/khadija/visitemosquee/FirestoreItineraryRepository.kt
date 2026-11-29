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

import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class FirestoreItineraryRepository {

    // Si vous avez créé une base avec un nom personnalisé (ex. "visite-mosquee"),
    // remplacez par : Firebase.firestore("visite-mosquee")
    private val db by lazy { Firebase.firestore("visite-mosquee")}

    suspend fun saveItinerary(
        destination: String,
        duration: String,
        interests: String,
        itineraryText: String
    ): Result<String> {
        return try {
            val docData = hashMapOf(
                "destination" to destination,
                "duration" to duration,
                "interests" to interests,
                "itinerary" to itineraryText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val documentRef = db.collection("itineraries")
                .add(docData)
                .await()

            Result.success(documentRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
