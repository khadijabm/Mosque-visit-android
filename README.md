
# Mosque Visit

An Android application built with **Kotlin** and **Jetpack Compose** that generates personalized mosque and Islamic heritage visit itineraries using **Firebase AI Logic**, with local device storage, optional **Cloud Firestore** persistence, and **Firebase App Check** dependencies.

## Value Proposition
Planning a mosque or Islamic heritage visit often requires balancing historical context, architectural highlights, cultural etiquette, and practical time constraints. **Mosque Visit** provides a clear, structured, and personalized itinerary based on the user's destination, visit duration, and interests, while supporting local recovery of the latest itinerary and optional cloud saving.

## How Firebase AI Logic Is Used at Runtime
Firebase AI Logic is imported and called directly in runtime Kotlin code:
- **Runtime Model & On-Device Preference:** In [`MosqueVisitItineraryPlanner.kt`](app/src/main/java/com/khadija/visitemosquee/MosqueVisitItineraryPlanner.kt), `com.google.firebase.ai.ai`, `InferenceMode`, and `OnDeviceConfig` configure `gemini-3.6-flash` with `InferenceMode.PREFER_ON_DEVICE`.
- **On-Device Model Check & Download:** `MosqueVisitItineraryPlanner.checkAndDownloadModel()` uses `FirebaseAIOnDevice.checkStatus()` and `FirebaseAIOnDevice.download()` to verify and download local model availability when supported by the device/environment.
- **Itinerary Generation & Error Handling:** `MosqueVisitItineraryPlanner.generateItinerary(destination, duration, interests)` calls `model.generateContent(prompt)` asynchronously to build a tailored itinerary (up to 5 stops, respecting total duration, without inventing opening schedules or Markdown syntax) and handles network, service demand, or empty-response errors cleanly.
- **Lifecycle Integration:** In [`MainActivity.kt`](app/src/main/java/com/khadija/visitemosquee/MainActivity.kt), `planner.checkAndDownloadModel()` runs inside `lifecycleScope.launch` during `onCreate`, and `planner.generateItinerary(...)` is triggered when the user taps **Generate my itinerary**.

## Cloud Firestore, App Check & Local Storage
- **Cloud Firestore (`visite-mosquee` / `itineraries`):** [`FirestoreItineraryRepository.kt`](app/src/main/java/com/khadija/visitemosquee/FirestoreItineraryRepository.kt) saves valid generated itineraries to the `itineraries` collection when the **Save to Cloud Firestore** toggle is enabled in [`MainActivity.kt`](app/src/main/java/com/khadija/visitemosquee/MainActivity.kt).
- **Local Storage:** [`ItineraryStorage.kt`](app/src/main/java/com/khadija/visitemosquee/ItineraryStorage.kt) saves and restores the last destination and generated itinerary locally on the device.
- **Firebase App Check & Application Class:** `app/build.gradle.kts` includes `firebase-appcheck`, `firebase-appcheck-playintegrity`, and `debugImplementation("com.google.firebase:firebase-appcheck-debug")`, while [`VisiteMosqueeApplication.kt`](app/src/main/java/com/khadija/visitemosquee/VisiteMosqueeApplication.kt) is registered on `<application android:name=".VisiteMosqueeApplication" ...>` in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml). *(Firebase Analytics is not added in `app/build.gradle.kts`.)*

## What We Built & Refined
- **Jetpack Compose UI & AI Planner:** Built `MosqueVisitScreen` in [`MainActivity.kt`](app/src/main/java/com/khadija/visitemosquee/MainActivity.kt) and the Firebase AI itinerary generator in [`MosqueVisitItineraryPlanner.kt`](app/src/main/java/com/khadija/visitemosquee/MosqueVisitItineraryPlanner.kt) using `gemini-3.6-flash` and `InferenceMode.PREFER_ON_DEVICE`.
- **Persistence Layer:** Added [`ItineraryStorage.kt`](app/src/main/java/com/khadija/visitemosquee/ItineraryStorage.kt) for local persistence and [`FirestoreItineraryRepository.kt`](app/src/main/java/com/khadija/visitemosquee/FirestoreItineraryRepository.kt) for Cloud Firestore saving (`itineraries`).
- **English UI & Prompt Alignment:** Standardized UI labels, duration chips (`1 hour`, `2 hours`, `half a day`), status messages, error checks, and the prompt/output instructions in English.
- **Launcher Icon & Manifest Setup:** Configured `android:icon` and `android:roundIcon` (`@mipmap/ic_mosquee`) in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) and generated adaptive launcher assets (`ic_mosquee`) via Android Studio Image Asset.
- **Open-Source Documentation & License:** Created this English [`README.md`](README.md) and added the **Apache License, Version 2.0** in [`LICENSE`](LICENSE).

## Project Structure
Based on the project hierarchy (`itenaire-mosquee-web [VisiteMosquee]`):
- [`.gitignore`](.gitignore) — Git ignore rules for build outputs and local IDE/Gradle directories.
- [`build.gradle.kts`](build.gradle.kts) & [`settings.gradle.kts`](settings.gradle.kts) — Root Gradle build configuration.
- [`LICENSE`](LICENSE) — Open-source license file (**Apache License, Version 2.0**; ensure named `LICENSE` without `.txt` so GitHub/GitLab displays it in the repository *About* section).
- [`README.md`](README.md) — Project overview, architecture, setup instructions, and development summary.
- [`app/`](app/) — Android application module:
    - [`app/build.gradle.kts`](app/build.gradle.kts) — Module configuration and dependencies (Jetpack Compose, Firebase AI + On-Device, Cloud Firestore, Firebase App Check, Coroutines).
    - [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) — `INTERNET` permission, application class, launcher activity, and launcher icon attributes.
    - [`app/src/main/java/com/khadija/visitemosquee/MainActivity.kt`](app/src/main/java/com/khadija/visitemosquee/MainActivity.kt) — Compose UI, user controls, local/Firestore persistence flow, and itinerary display.
    - [`app/src/main/java/com/khadija/visitemosquee/MosqueVisitItineraryPlanner.kt`](app/src/main/java/com/khadija/visitemosquee/MosqueVisitItineraryPlanner.kt) — Firebase AI initialization, on-device model check/download, and itinerary generation.
    - [`app/src/main/java/com/khadija/visitemosquee/FirestoreItineraryRepository.kt`](app/src/main/java/com/khadija/visitemosquee/FirestoreItineraryRepository.kt) — Cloud Firestore repository for saving itineraries to `itineraries`.
    - [`app/src/main/java/com/khadija/visitemosquee/ItineraryStorage.kt`](app/src/main/java/com/khadija/visitemosquee/ItineraryStorage.kt) — Local device storage for last destination and itinerary.
    - [`app/src/main/java/com/khadija/visitemosquee/VisiteMosqueeApplication.kt`](app/src/main/java/com/khadija/visitemosquee/VisiteMosqueeApplication.kt) — Application class.
    - [`app/src/main/res/`](app/src/main/res/) — Adaptive launcher icons (`mipmap`) and resources.

## Setup & Running the Project
1. Open the project in **Android Studio**.
2. Place your Firebase `google-services.json` file inside `app/` (keep private credentials or sensitive files out of public commits if needed).
3. Sync Gradle (`build.gradle.kts` / `app/build.gradle.kts`).
4. Ensure Cloud Firestore (`visite-mosquee`) is set up in your Firebase project, and keep App Check enforcement non-enforced during testing or standalone APK distribution if external builds would otherwise be blocked.
5. Run on a connected Android device or emulator (uninstall prior builds if refreshing the launcher icon), or build an APK via **Build > Generate Signed App Bundle / APK...**.

## License
This project is licensed under the **Apache License, Version 2.0** — see the [`LICENSE`](LICENSE) file for details.
