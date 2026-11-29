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

import android.content.Context

class ItineraryStorage(context: Context) {

    private val prefs = context.getSharedPreferences("mosque_itinerary_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_ITINERARY = "last_itinerary"
        private const val KEY_LAST_DESTINATION = "last_destination"
    }

    fun saveLastItinerary(destination: String, itinerary: String) {
        prefs.edit()
            .putString(KEY_LAST_DESTINATION, destination)
            .putString(KEY_LAST_ITINERARY, itinerary)
            .apply()
    }

    fun getLastItinerary(): String {
        return prefs.getString(KEY_LAST_ITINERARY, "") ?: ""
    }

    fun getLastDestination(): String {
        return prefs.getString(KEY_LAST_DESTINATION, "") ?: ""
    }
}
