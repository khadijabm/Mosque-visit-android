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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val planner by lazy {
        MosqueVisitItineraryPlanner()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            planner.checkAndDownloadModel()
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MosqueVisitScreen(planner = planner)
                }
            }
        }
    }
}

private val DURATION_OPTIONS = listOf(
    "1 hour",
    "2 hours",
    "half a day"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MosqueVisitScreen(planner: MosqueVisitItineraryPlanner) {

    val context = LocalContext.current
    val storage = remember { ItineraryStorage(context) }
    val firestoreRepository = remember { FirestoreItineraryRepository() }

    var destination by remember { mutableStateOf(storage.getLastDestination()) }
    var duration by remember { mutableStateOf("2 hours") }
    var interests by remember { mutableStateOf("") }

    var saveToCloudEnabled by remember { mutableStateOf(true) }
    var cloudStatusMessage by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf(storage.getLastItinerary()) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Square top background without heavy dimming or visible circular border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.50f)
                .align(Alignment.TopCenter)
                .clipToBounds()
                .background(color = MaterialTheme.colorScheme.surface, shape = RectangleShape)
        ) {
            Image(
                painter = painterResource(id = R.mipmap.ic_mosquee_foreground),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.45f)
                    .alpha(0.24f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
        }

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Mosque Visit",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Create your personalized visit itinerary.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Mosque or destination") },
                placeholder = {
                    Text("Hassan II Mosque, Casablanca, Morocco")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Duration of the visit",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DURATION_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = duration == option,
                            onClick = { duration = option },
                            label = { Text(option) }
                        )
                    }
                }

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Custom duration") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = interests,
                onValueChange = { interests = it },
                label = { Text("Areas of interest") },
                placeholder = {
                    Text("Architecture, history, culture...")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Save to Cloud Firestore",
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = saveToCloudEnabled,
                    onCheckedChange = { enabled ->
                        saveToCloudEnabled = enabled
                        cloudStatusMessage = null
                    }
                )
            }

            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()

                    scope.launch {
                        isLoading = true
                        cloudStatusMessage = null
                        result = ""

                        val cleanDestination = destination.trim()
                        val cleanDuration = duration.trim().ifBlank { "2 hours" }
                        val cleanInterests = interests.trim()

                        val generated = planner.generateItinerary(
                            destination = cleanDestination,
                            duration = cleanDuration,
                            interests = cleanInterests
                        )

                        result = generated

                        val isValidItinerary =
                            !generated.startsWith("Error") &&
                                    !generated.startsWith("No internet") &&
                                    !generated.startsWith("Generation is taking too long") &&
                                    !generated.startsWith("The service is temporarily") &&
                                    !generated.startsWith("No itinerary") &&
                                    !generated.startsWith("Erreur") &&
                                    !generated.startsWith("Aucune connexion") &&
                                    !generated.startsWith("La génération prend trop de temps") &&
                                    !generated.startsWith("Le service est temporairement") &&
                                    !generated.startsWith("Aucun itinéraire")

                        if (isValidItinerary) {
                            storage.saveLastItinerary(cleanDestination, generated)

                            if (saveToCloudEnabled) {
                                firestoreRepository.saveItinerary(
                                    destination = cleanDestination,
                                    duration = cleanDuration,
                                    interests = cleanInterests,
                                    itineraryText = generated
                                ).onSuccess {
                                    cloudStatusMessage = "Saved to Cloud Firestore"
                                }.onFailure {
                                    cloudStatusMessage = "Cloud save failed"
                                }
                            }
                        }

                        isLoading = false
                    }
                },
                enabled = destination.isNotBlank() && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isLoading) "Generating..." else "Generate my itinerary"
                )
            }

            if (cloudStatusMessage != null && !isLoading) {
                Text(
                    text = cloudStatusMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (isLoading) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "Generating your itinerary...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (result.isNotBlank() && !isLoading) {
                ItineraryContentCard(
                    destination = destination.trim(),
                    duration = duration.trim().ifBlank { "2 hours" },
                    formattedText = formatItineraryText(result)
                )
            }
        }
    }
}

@Composable
private fun ItineraryContentCard(
    destination: String,
    duration: String,
    formattedText: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Your itinerary",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (destination.isNotBlank()) {
                    Text(
                        text = "$destination • $duration",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Text(
                text = formattedText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3f,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatItineraryText(raw: String): String {
    return raw
        .replace(Regex("^#{1,6}\\s*", RegexOption.MULTILINE), "")
        .replace(Regex("^-{3,}$", RegexOption.MULTILINE), "────────────────────")
        .replace("**", "")
        .replace("*", "•")
        .trim()
}
