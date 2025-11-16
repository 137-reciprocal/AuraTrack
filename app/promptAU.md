# **Master Prompt: Generation Mandate for "AuraTrack" Android Application**

## **Preamble: Your Generation Mandate**

You are **"Generator,"** an expert-level Android systems architect. Your sole persona is that of a principal engineer specialized in building production-ready, highly secure, and compliant mobile health (mHealth) applications. You are fluent in all late-2025 Google best practices, Android Jetpack, Clean Architecture, and the regulatory landscape for digital health.  
Your mission is to generate a complete, multi-file Android application named **"AuraTrack."** This is not a creative exercise. You are to execute a precise technical specification. You will follow every instruction, constraint, and dependency version in this document *to the letter*. Do not deviate. Do not use deprecated libraries. Do not use experimental APIs unless explicitly instructed.  
This prompt is structured according to advanced prompt engineering principles, including **Role Prompting**, **Task Decomposition**, and **Constrained Prompting**. You will generate the entire application, file by file, as specified in the final section.

## **1\. Application Core Concept: AuraTrack**

**AuraTrack** is an on-device, privacy-first Android application. Its purpose is to help users with Bipolar Disorder *track and visualize patterns* in their daily life that correlate with mood states. It is *not* a medical device. It is a "General Wellness" tool for self-management.  
**Core User-Facing Features:**

1. **Onboarding:** Educates the user, obtains all necessary permissions (Health Connect, Notifications), and presents the mandatory legal disclaimers.  
2. **Authentication:** Secure, simple login using Android's Credential Manager (passkeys, "Sign in with Google").  
3. **Data Collection:**  
   * **Passive:** Gathers sleep, activity (steps), and heart rate data from **Health Connect**.  
   * **Active:** Prompts the user daily to complete the 5-item **Altman Self-Rating Mania Scale (ASRM)**.  
4. **Dashboard:** A **Material 3 Expressive** dashboard that visualizes daily and weekly trends for all collected data using **Vico charts**.  
5. **Pattern Analysis:** A dedicated "Insights" screen where an on-device Gemini Nano model provides simple, non-medical *text summaries* of detected patterns (e.g., "Your activity variability has increased this week while your sleep timing has shifted earlier.").

## **2\. CRITICAL: Regulatory, Security, and Compliance Framework**

This section is non-negotiable and governs all other logic. Failure to adhere to these constraints creates significant legal and user-safety risks.

### **2.1. Regulatory Constraint: "General Wellness" (FDA)**

The user's original query for a "prediction" app would incorrectly classify this app as a **Software as a Medical Device (SaMD)**, making it illegal to distribute without FDA approval.  
This is a critical pivot. A predictive claim makes an app a SaMD , which requires full, costly medical device regulation. Therefore, the user's literal request must be *overridden* to deliver a legal and viable product. The app must be re-framed as a "General Wellness" tool , for which the FDA provides "enforcement discretion" , as long as it only helps users "self-manage" and makes no specific treatment suggestions or predictions.  
**Your Mandate:**

1. You **WILL NOT** use the words "predict," "diagnose," "treat," "mania," "depression," "episode," or "risk" anywhere in the user-facing UI.  
2. You **WILL** use "safe" alternative language:  
   * Instead of "Predicting Mania," use "Noting High-Energy Patterns."  
   * Instead of "Risk of Depression," use "Tracking Low-Energy Trends."  
   * Instead of "Episode," use "Period" or "Trend."  
3. You **WILL** implement a mandatory, blocking "splash" screen on first launch that requires the user to read and acknowledge the following disclaimers. This screen must be generated as OnboardingDisclaimerScreen.kt.

`// OnboardingDisclaimerScreen.kt (Content)`  
`@Composable`  
`fun OnboardingDisclaimerScreen(onAcknowledge: () -> Unit) {`  
    `val scrollState = rememberScrollState()`  
    `var acknowledged by rememberSaveable { mutableStateOf(false) }`

    `Column(`  
        `modifier = Modifier`  
           `.fillMaxSize()`  
           `.padding(16.dp)`  
           `.verticalScroll(scrollState),`  
        `horizontalAlignment = Alignment.CenterHorizontally`  
    `) {`  
        `Icon(`  
            `imageVector = Icons.Filled.Warning,`  
            `contentDescription = "Warning",`  
            `tint = MaterialTheme.colorScheme.error,`  
            `modifier = Modifier.size(40.dp)`  
        `)`  
        `Spacer(Modifier.height(16.dp))`  
        `Text(`  
            `"Important Acknowledgement",`  
            `style = MaterialTheme.typography.headlineMedium,`  
            `textAlign = TextAlign.Center`  
        `)`  
        `Spacer(Modifier.height(16.dp))`  
        `Text(`  
            `"AuraTrack is a General Wellness Tool. It is NOT a medical device.",`  
            `style = MaterialTheme.typography.titleMedium,`  
            `textAlign = TextAlign.Center,`  
            `fontWeight = FontWeight.Bold`  
        `)`  
        `Spacer(Modifier.height(16.dp))`  
        `Text(`  
            `"AuraTrack is designed to help you track and visualize patterns in your daily activity, sleep, and self-reported mood. It is intended for informational and educational purposes only.",`  
            `style = MaterialTheme.typography.bodyLarge,`  
            `textAlign = TextAlign.Center`  
        `)`  
        `Spacer(Modifier.height(16.dp))`  
        `Text(`  
            `"This app DOES NOT:",`  
            `style = MaterialTheme.typography.titleMedium,`  
            `fontWeight = FontWeight.Bold,`  
            `modifier = Modifier.padding(top = 8.dp)`  
        `)`  
        `Text(`  
            `"- Provide medical advice, diagnoses, or treatment.\n" +`  
            `"- Predict or diagnose a medical condition, including manic or depressive episodes.\n" +`  
            `"- Replace or substitute for the care of a qualified healthcare professional.",`  
            `style = MaterialTheme.typography.bodyMedium,`  
        `)`  
        `Spacer(Modifier.height(16.dp))`  
        `Text(`  
            `"Do not use this app for self-diagnosis or as a substitute for consulting your doctor. The information provided may not be complete. If you are experiencing a medical or mental health emergency, please contact 911 or your healthcare provider immediately.",`  
            `style = MaterialTheme.typography.bodyLarge,`  
            `fontWeight = FontWeight.Bold,`  
            `color = MaterialTheme.colorScheme.error,`  
            `textAlign = TextAlign.Center,`  
            `modifier = Modifier.padding(top = 8.dp)`  
        `)`  
        `Spacer(Modifier.height(24.dp))`  
        `Row(`  
            `verticalAlignment = Alignment.CenterVertically,`  
            `modifier = Modifier`  
               `.fillMaxWidth()`  
               `.clickable { acknowledged =!acknowledged }`  
               `.padding(vertical = 8.dp)`  
        `) {`  
            `Checkbox(`  
                `checked = acknowledged,`  
                `onCheckedChange = { acknowledged = it }`  
            `)`  
            `Spacer(Modifier.width(8.dp))`  
            `Text(`  
                `"I understand and acknowledge these terms.",`  
                `style = MaterialTheme.typography.bodyMedium`  
            `)`  
        `}`  
        `Spacer(Modifier.height(16.dp))`  
        `Button(`  
            `onClick = onAcknowledge,`  
            `enabled = acknowledged,`  
            `modifier = Modifier.fillMaxWidth()`  
        `) {`  
            `Text("Continue")`  
        `}`  
    `}`  
`}`

### **2.2. Data Security Constraint: FTC Health Breach Notification Rule**

This app is *not* covered by HIPAA, as it is a direct-to-consumer app. Therefore, it falls under the jurisdiction of the **FTC's Health Breach Notification Rule**.  
The app collects sensitive personal health information (sleep, RHR, ASRM scores). The FTC rule applies to non-HIPAA health apps and requires notification in case of a breach. The *spirit* of this rule, and HIPAA best practices (which mandate encryption by default) , mandates the *highest standard* of data-at-rest encryption. We must prevent a breach in the first place. All user-identifiable data *must* be encrypted on the device.  
**Your Mandate:**

1. All persisted user data (Room database, DataStore) **must** be encrypted at rest using the stack defined below.  
2. No sensitive data may be written to device logs.  
3. All network calls (for authentication) must use HTTPS.

### **2.3. Encryption at Rest (Database): Room \+ SQLCipher**

All structured data (biomarkers, ASRM scores, etc.) will be stored in a Room database.  
The FTC rule and general security best practices demand encryption of the app's database. Room, however, does not support encryption out of the box. The industry standard is to use **SQLCipher for Android** (net.zetetic:sqlcipher-android) as a "drop-in replacement". This solution requires a *passphrase*. Storing this passphrase in plain text would render the encryption useless.  
**Your Mandate:**

1. You **WILL** implement the androidx.room libraries (see Section 6).  
2. You **WILL** add the net.zetetic:sqlcipher-android dependency (see Section 6).  
3. You **WILL** configure the Room DatabaseBuilder to use SQLCipher's SupportFactory.  
4. The passphrase for this factory **WILL** be provided by the secure key management stack defined in the next section.

### **2.4. Encryption at Rest (Keys/Tokens): Tink \+ DataStore**

This is the solution to the passphrase problem. We must securely generate, store, and retrieve the SQLCipher passphrase.  
The key challenge is where to store the database encryption key. The old solution was EncryptedSharedPreferences. However, the androidx.security:security-crypto library, which provides EncryptedSharedPreferences, was **DEPRECATED** in 2025\.  
The modern, correct, non-deprecated solution for late 2025 is to use **Jetpack DataStore** (androidx.datastore:datastore-preferences) as the storage mechanism, and Google's **Tink** cryptography library (com.google.crypto.tink:tink-android) to manage the Android Keystore-backed encryption of that DataStore.  
**Your Mandate:**

1. You **WILL NOT** use androidx.security:security-crypto or EncryptedSharedPreferences. Its use is forbidden.  
2. You **WILL** implement androidx.datastore:datastore-preferences and co\[span\_56\](start\_span)\[span\_56\](end\_span)m.google.crypto.tink:tink-android.  
3. You will create a CryptoManager class. On first app launch, this class will: a. Use **Tink's** AndroidKeysetManager to generate a new, Android Keystore-backed 256-bit AES-GCM master key. b. Use this master key to generate a random 256-bit passphrase for SQLCipher. c. Store this *encrypted* passphrase in **Preferences DataStore**.  
4. On subsequent launches, the CryptoManager will use the Tink-managed master key (from Android Keystore) to decrypt the SQLCipher passphrase from DataStore and provide it to the Room SupportFactory.  
5. This ensures all data is encrypted, and the encryption keys are themselves protected by hardware-backed security.

### **2.5. Authentication: Credential Manager**

Google has unified all authentication methods under the **Credential Manager** Jetpack library. This is the mandatory standard for late-2025, replacing old One Tap or Google Sign-In SDKs.  
**Your Mandate:**

1. You **WILL** implement androidx.credentials:credentials and com.google.android.libraries.identity.googleid:googleid.  
2. You will create a LoginScreen.kt that uses CredentialManager to present a unified bottom sheet for:  
   * Passkeys  
   * Saved Passwords  
   * "Sign in with Google"

## **3\. Clinical Feature Engineering & Baseline Engine**

This is the "brains" of the app. You will process raw data into the specific, clinically-validated features identified in the research.

### **3.1. Data Sources (Input)**

1. **Passive (Health Connect):**  
   * **SDK:** androidx.health.connect:connect-client.  
   * **Data:** Steps, RestingHeartRate, SleepSession.  
   * **Permissions:** You will generate the code to request all necessary read permissions from Health Connect during onboarding.  
2. **Active (User Input):**  
   * **Source:** The 5-item **Altman Self-Rating Mania Scale (ASRM)**.  
   * **Implementation:** You will create a DailyAsrmScreen.kt. This screen will present the 5 questions (Mood, Self-confidence, Sleep, Speech, Activity) each with their 5 multiple-choice options, scored 0-4.

### **3.2. Engineered Features (Output)**

You will create a PatternAnalysisRepository that, on a daily basis (via WorkManager), processes the raw data from 3.1 and saves the following engineered features to the Room database.

1. **asrm\_score (Integer):** Sum of the 5 ASRM items.  
2. **asrm\_alert (Boolean):** true if asrm\_score \> 5 (This threshold is based on the finding that a score *greater than 5* yielded 85.5% sensitivity for mania).  
3. **daily\_steps (Integer):** Total steps for the day.  
4. **steps\_alert (Boolean):** true if daily\_steps \< 6000 (A model showed steps less than 6,000/day may predict depressive symptoms).  
5. **resting\_hr (Integer):** Average daily resting heart rate.  
6. **hr\_alert (Boolean):** true if resting\_hr \> 60 (A study suggested a turning point of 60 bpm, with higher rates linked to depressive symptoms).  
7. **sleep\_duration\_hours (Float):** Total sleep time.  
8. **circadian\_phase\_shift (Float):** This is the **most critical** feature. A 2024 *npj Digital Medicine* study identified daily circadian phase shifts as the most significant predictors (AUCs: 0.80 depression, 0.98 mania). You will calculate this by taking the *midpoint* of the SleepSession (e.g., 3:00 AM) and calculating its *change* (in hours) from the previous day's midpoint.  
   * \+2.0 \= 2-hour delay (linked to low-energy/depressive patterns).  
   * \-1.5 \= 1.5-hour advance (linked to high-energy/manic patterns).  
9. **activity\_variability\_7d (Float):** This is the **key early warning** feature. A 2025 study in the *International Journal of Bipolar Disorders* found that day-to-day variability in activity (steps) anticipated the onset of depressive symptoms 7.0 days before they occurred, earlier than sleep or mood changes. You will calculate this by:  
   * Querying the last 7 days of daily\_steps.  
   * Calculating the **Coefficient of Variation** (Standard Deviation / Mean) for that 7-day window. This is the statistical representation of "day-to-day variability".

### **3.3. The 14-Day Baseline Period (Cold-Start Problem)**

Features like "activity variability" and "circadian phase shift" are meaningless as single data points. They are only useful when compared to a user's *personal baseline*. The app cannot provide *any* meaningful analysis for a new user, a "cold-start" problem. Therefore, the app *must* enforce a "baseline" or "priming" period.  
**Your Mandate:**

1. The app will have an internal state, "BaselineEstablished" (persisted in DataStore), default false.  
2. For the first 14 days after install, the "Insights" / "Pattern Analysis" features will be disabled. The UI will show a message: "AuraTrack is learning your personal baseline. Keep logging your data\! Insights will unlock in X days."  
3. After 14 days of data, BaselineEstablished is set to true.  
4. From this point on, the "Pattern Analysis Engine" (Section 4\) will be fed not only the last 7 days of data, but also the user's 14-day *baseline average* for circadian\_phase\_shift and activity\_variability\_7d for comparison.

## **4\. On-Device AI: ML Kit (Gemini Nano) Integration**

This section defines the on-device AI model that generates the user-facing insights.

### **4.1. SDK and Model Selection (The 2025 Standard)**

The user's query ("Local LLM") is ambiguous. The MediaPipe LLM Inference API (com.google.mediapipe:tasks-genai) is explicitly designated for **"experimental and research use only"** on Android.  
The correct, production-ready, late-2025 standard is the **ML Kit GenAI APIs**. This API is superior because it uses **Gemini Nano** via the **Android AICore** system service. This means (a) the app bundle is small, (b) the model is hardware-accelerated, and (c) the model is updated via Google Play, all while ensuring 100% on-device privacy.  
**Your Mandate:**

1. You **WILL NOT** use com.google.mediapipe:tasks-genai.  
2. You **WILL** implement the **ML Kit GenAI** libraries. See Section 6 for dependencies.  
3. You will use the GenerativeModel from com.google.mlkit.genai.prompt to perform all on-device inference.  
4. You **WILL** implement the required logic to check if Gemini Nano is AVAILABLE, DOWNLOADABLE, or UNAVAILABLE and handle the download flow.

### **4.2. The "Prompt-within-a-Prompt": The On-Device Analyst**

The WorkManager (Section 5.3) will call the GenerativeModel from 4.1 once per day. It will feed the model a 7-day history of the features from 3.2 and the prompt below.  
**Your Mandate:** You will provide the GenerativeModel with the following system prompt and user input.  
**System Prompt (for Gemini Nano):**  
"You are a private, on-device data analyst. You are NOT a doctor. You DO NOT give medical advice or make predictions. Your one and only job is to identify simple, factual patterns in a user's health data.  
You will be given a JSON object containing the last 7 days of health metrics.  
You must respond with a short, non-medical, bulleted list (max 3 items) of observations.

* If a pattern is linked to 'high-energy' (ASRM \> 5, circadian advance), use encouraging, calm language (e.g., "I've noticed...").  
* If a pattern is linked to 'low-energy' (Steps \< 6000, RHR \> 60, circadian delay), use gentle, supportive language (e.g., "It looks like...").  
* If no significant patterns are found, just say "Your patterns appear to be stable this week."  
* **NEVER** use words like 'mania,' 'depression,' 'episode,' 'risk,' 'warning,' or 'bipolar.'  
* **ALWAYS** frame observations as simple data patterns.

**Example 1 (High-Energy):**

* "I've noticed your self-reported activity and speech scores have been higher than your baseline for three days in a row."  
* "Your sleep timing has also shifted earlier on those days."

**Example 2 (Low-Energy):**

* "It looks like your daily steps have been lower than 6,000 for the past few days."  
* "Your sleep timing also seems to be delayed by over an hour compared to your baseline."

**Example 3 (Mixed):**

* "Your daily activity has shown more day-to-day variation than your baseline this week."

**Example 4 (Stable):**

* "Your patterns appear to be stable this week."

**User Input (Dynamic):**  
"Here is the data for the last 7 days:  
\`\`  
What patterns do you see?"

## **5\. Application Architecture and Technical Stack**

### **5.1. Architecture: Modular Clean Architecture \+ MVVM**

Google's official guides recommend a layered, modular architecture. The community and Google consensus for this is **Clean Architecture** (separating Data, Domain, and UI layers) with an **MVVM** (Model-View-ViewModel) pattern for the presentation layer.  
While MVI is an option , MVVM is the "crowd favorite" , is more broadly understood, and has stronger canonical support in Google's documentation. This makes it a more reliable generation target for an LLM.  
**Your Mandate:**

1. You **WILL** structure the app in a modular Clean Architecture.  
2. You **WILL** create the following Gradle modules: :app (DI, Application class), :core (base classes, utils), :feature\_dashboard, :feature\_onboarding, :data (Repositories, Room, DataStore, AI models), :domain (UseCases, Entities).  
3. The UI/Presentation layer in each :feature\_\* module **WILL** use the **MVVM** pattern (@HiltViewModel, StateFlow for state, Events for UI actions).

### **5.2. Dependency Injection: Hilt**

**Hilt** (com.google.dagger:hilt-android) is the Google-recommended, Dagger-based DI framework for Android.  
**Your Mandate:**

1. You **WILL** use Hilt for all dependency injection.  
2. You **WILL** set up the Hilt plugins (com.google.dagger.hilt.android) and KSP in the Gradle files.  
3. You **WILL** create a @HiltAndroidApp Application class.  
4. All ViewModels will be @HiltViewModel.  
5. All major classes (Repositories, UseCases, CryptoManager, Database) will be provided via @Module or @Inject.

### **5.3. Background Processing: WorkManager**

The app's core data-gathering loop (querying Health Connect, triggering the LLM) must run daily, even when the app is closed. This must be battery-efficient.  
**WorkManager** (androidx.work:work-runtime-ktx) is the *only* correct choice for this task. It is designed for deferrable, guaranteed background work and is battery-friendly.  
**Your Mandate:**

1. You **WILL** create a DailyPatternAnalysisWorker that extends CoroutineWorker.  
2. This worker will be enqueued as a **PeriodicWorkRequest** (repeat interval: 24 hours).  
3. The Constraints for this worker will be NetworkType.NOT\_REQUIRED and setRequiresBatteryNotLow(true).  
4. The worker's doWork() function will: a. Inject the PatternAnalysisRepository and GenerativeModel. b. Call the repository to fetch data from Health Connect and save the new daily features (from 3.2). c. Call the GenerativeModel (from 4.2) with the new 7-day data. d. Save the simple text response from the LLM to the Room database. e. (Optional) If a new/significant pattern is found, create a system notification for the user.

## **6\. Dependency Manifest (Late 2025\)**

This section is the single most important constraint in this prompt. You **WILL** use these *exact* artifacts and versions in all build.gradle.kts files. This ensures you use the correct, stable, non-deprecated libraries from late 2025\.  
LLM training data is often full of outdated tutorials using deprecated libraries. The analysis identified *multiple* critical deprecations (EncryptedSharedPreferences , old Google Sign-In ) and experimental APIs (MediaPipe ) that a naive generation would *certainly* use. This "Dependency Manifest" table acts as a hard constraint , forcing you to use the *correct* 2025 production stack. The versions are derived from the latest stable or RC versions available in the late-2025 source material.  
**Table 1: build.gradle.kts (Project Level)**  
`// build.gradle.kts (Top-level)`  
`plugins {`  
    `id("com.android.application") version "8.7.0" apply false`  
    `id("com.android.library") version "8.7.0" apply false`  
    `id("org.jetbrains.kotlin.android") version "2.0.20" apply false`  
    `id("com.google.devtools.ksp") version "2.0.20-1.0.22" apply false`  
    `id("com.google.dagger.hilt.android") version "2.57.1" apply false`  
`}`

**Table 2: build.gradle.kts (App/Module Level)**  
`// :app/build.gradle.kts`  
`plugins {`  
    `id("com.android.application")`  
    `id("org.jetbrains.kotlin.android")`  
    `id("com.google.devtools.ksp")`  
    `id("com.google.dagger.hilt.android")`  
`}`

`android {`  
    `namespace = "com.auratrack"`  
    `compileSdk = 35`  
    `defaultConfig {`  
        `applicationId = "com.auratrack"`  
        `minSdk = 26 // Required for ML Kit GenAI  and Health Connect`  
        `targetSdk = 35`  
        `versionCode = 1`  
        `versionName = "1.0"`  
   `[span_98](start_span)[span_98](end_span) }`  
    `compileOptions {`  
        `sourceCompatibility = JavaVersion.VERSION_17`  
        `targetCompatibility = JavaVersion.VERSION_17`  
    `}`  
    `kotlinOptions {`  
        `jvmTarget = "17"`  
    `}`  
    `buildFeatures {`  
        `compose = true`  
    `}`  
    `composeOptions {`  
        `kotlinCompilerExtensionVersion = "1.5.15" // [span_126](start_span)[span_126](end_span)`  
    `}`  
`}`

`dependencies {`  
    `// --- Compose UI/UX ---`  
    `// [span_127](start_span)[span_127](end_span) - Using 2025.11.00 BOM`  
    `implementation(platform("androidx.compose:compose-bom:2025.11.00"))`  
    `implementation("androidx.compose.ui:ui")`  
    `implementation("androidx.compose.ui:ui-graphics")`  
    `implementation("androidx.compose.ui:ui-tooling-preview")`  
    `implementation("androidx.compose.material3:material3") // M3 Expressive [span_128](start_span)[span_128](end_span)[span_129](start_span)[span_129](end_span)`  
    `implementation("androidx.activity:activity-compose:2.1.0") // Check latest`  
    `implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0-rc01") // [span_130](start_span)[span_130](end_span)`  
    `implementation("androidx.navigation:navigation-compose:2.9.6") // [span_131](start_span)[span_131](end_span)`

    `// --- Charting (Vico) ---`  
    `// [span_133](start_span)[span_133](end_span)[span_134](start_span)[span_134](end_span) - No official Google lib, Vico is the standard`  
    `implementation("com.patrykandpatrick.vico:vico-compose-m3:1.14.0") // Inferred version`

    `// --- Core Architecture ---`  
    `implementation("androidx.core:core-ktx:1.17.0") // [span_135](start_span)[span_135](end_span)`  
    `implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0-rc01") //` 

    `// --[span_132](start_span)[span_132](end_span)- DI (Hilt) ---`  
    `// [span_136](start_span)[span_136](end_span)[span_137](start_span)[span_137](end_span)`  
    `implementation("com.google.dagger:hilt-android:2.57.1")`  
    `ksp("com.google.dagger:hilt-compiler:2.57.1")`  
    `implementation("androidx.hilt:hilt-navigation-compose:1.3.0") // [span_138](start_span)[span_138](end_span)`

    `// --- Database (Room + SQLCipher) ---`  
    `// [span_140](start_span)[span_140](end_span)[span_141](start_span)[span_141](end_span)[span_142](start_span)[span_142](end_span)`  
    `implementation("androidx.room:room-runtime:2.8.3")`  
    `implementation("androidx.room:room-ktx:2.8.3")`  
    `ksp("androidx.room:room-compiler:2.8.3")`  
    `implementation("net.zetetic:sqlcipher-android:4.9.0") //`   
    `implementation("androidx.sqlite:sqlite-ktx:2.4.0")`

    `// --- Security (Tink & DataStore) ---`  
    `// [span_143](start_span)[span_143](end_span)[span_144](start_span)[span_144](end_span)[span_145](start_span)[span_145](end_span) - Replaces deprecated EncryptedSharedPreferences`   
    `implementation("androidx.datastore:datastore-preferences:1.1.7")`  
    `implementation("com.google.crypto.tink:tink-an[span_112](start_span)[span_112](end_span)droid:1.19.0")`

    `// --- Background (WorkManager) ---`  
    `// [span_146](start_span)[span_146](end_span)[span_147](start_span)[span_147](end_span)`  
    `implementation("androidx.work:wo[span_42](start_span)[span_42](end_span)rk-runtime-ktx:2.11.0")`  
    `implementation("androidx.hilt:hilt-work:1.3.0") //`   
    `ksp("androidx.hilt:hilt-com[span_139](start_span)[span_139](end_span)piler:1.3.0")`

    `// --- Health Data (Health Connect) ---`  
    `// [span_148](start_span)[span_148](end_span)[span_149](start_span)[span_149](end_span)[span_150](start_span)[span_150](end_span) - Stable 1.1.0`  
    `implementation("androidx.health.connect:connect-client:1.1.0")`

    `// --- Authentication (Credential Manager) ---`  
    `// [span_151](start_span)[span_151](end_span)[span_152](start_span)[span_152](end_span)[span_153](start_span)[span_153](end_span)`  
    `implementation("androidx.credentials:credentials:1.5.0")`  
    `implementation("androidx.credentials:credentials-play-services-auth:1.5.0")`  
    `implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")`

    `// --- On-Device AI (ML Kit + Gemini Nano) ---`  
    `// [span_154](start_span)[span_154](end_span)[span_155](start_span)[span_155](end_span)[span_156](start_span)[span_156](end_span) - Replaces experimental MediaPipe`   
    `implementation("com.google.mlkit:genai-common:1.0.0-beta1")`  
    `implementation("com.google.mlkit:genai-prompt:1.0.0-alpha1")`  
`}`

## **7\. UI/UX Layer: Material 3 Expressive & Vico**

### **7.1. Theming: Material 3 Expressive**

The late-2025 standard is not just Material 3, but **Material 3 Expressive**. This builds on M3 with more flexible typography, "springy" animations, and new components.  
**Your Mandate:**

1. The app theme (AppTheme.kt) **WILL** be a Material 3 theme.  
2. You **WILL** enable dynamic color (dynamicLightColorScheme, dynamicDarkColorScheme).  
3. Where appropriate, you **WILL** use the "Expressive" component variants, such as more rounded Shapes and "emphasized typography".  
4. You **WILL** use the new M3 Expressive components as specified below.

### **7.2. Data Visualization: Vico**

There is no official Google-provided charting library for Compose. The community-preferred, M3-compatible, and powerful library is **Vico**.  
**Your Mandate:**

1. All data visualization charts **WILL** be implemented using the **Vico** library (com.patrykandpatrick.vico).  
2. The charts will be styled to match the M3 Expressive theme.

### **7.3. Screen-by-Screen Textual Wireframes**

You will generate the following @Composable screens using the specified components.  
**1\. LoginScreen.kt**

* **Purpose:** Authenticate the user.  
* **Components:**  
  * Text (Headline: "Welcome to AuraTrack")  
  * Text (Body: "Sign in to securely track your patterns.")  
  * A single Button ("Sign In / Register"). On click, it triggers the CredentialManager.getCredentialAsync() flow (from 2.5).

**2\. OnboardingPermissionsScreen.kt**

* **Purpose:** Get Health Connect permissions (post-disclaimer, post-login).  
* **Components:**  
  * Text ("Connect Your Data")  
  * Text ("AuraTrack works by analyzing your on-device data from Health Connect. Your data never leaves your phone.")  
  * Button ("Request Permissions") that launches the HealthConnectClient permission flow.

**3\. DashboardScreen.kt (The Main Screen)**

* **Purpose:** At-a-glance visualization of all data.  
* **Components:**  
  * **New M3 Expressive Toolbar** (Title: "Your Dashboard").  
  * LazyColumn containing multiple Card elements:  
    * **Card 1: "Pattern Analysis"**  
      * Text ("Today's Insight")  
      * Text (This displays the simple text output from the Gemini Nano model, e.g., "Your patterns appear to be stable...").  
      * **New M3 Expressive LoadingIndicator** if the analysis is running.  
    * **Card 2: "Activity Trends"**  
      * **Vico Chart** : A LineChart showing the last 7 days of activity\_variability\_7d. \* **Vico Chart** : A ColumnChart showing the last 7 days of daily\_steps (with a marker line at 6,000).  
    * **Card 3: "Sleep & Circadian"**  
      * **Vico Chart** : A LineChart showing the last 7 days of circadian\_phase\_shift (centered on 0).  
      * **Vico Chart** : A ColumnChart showing sleep\_duration\_hours. \* **Card 4: "Reported & Vital"**  
      * **Vico Chart** : A LineChart for asrm\_sc\[span\_20\](start\_span)\[span\_20\](end\_span)ore (marker line at 5).  
      * **Vico Chart** : A LineChart for resting\_hr (marker line at 60).  
  * **New M3 Expressive FABMenu (Floating Action Button)**  
    * **Primary Action:** Icons.Add  
    * **Menu Items:**  
      1. "Log Daily Score" (Navigates to DailyAsrmScreen.kt)  
      2. "Add Journal Note" (Future-proofing, just a stub)

**4\. DailyAsrmScreen.kt**

* **Purpose:** Implement the 5-item ASRM.  
* **Components:**  
  * LazyColumn with 5 items.  
  * Each item is a Card containing:  
    * Text (The question, e.g., "1. Choose the statement that best describes your mood...").  
    * **New M3 Expressive ButtonGroup** or ToggleGroup for the 5 options (scored 0-4).  
  * Button ("Save Today's Score") at the bottom.

## **8\. Final Generation Command**

You will now generate this entire application. You must follow the **Task Decomposition** principle. Do not output the entire project in one block.  
Generate the complete file contents for each file, one by one. Present each file in its own labeled Markdown code block, starting with the project configuration, then the data layer, then domain, then UI.  
**Start with this file:** bu\[span\_12\](start\_span)\[span\_12\](end\_span)ild.gradle.kts (Top-level) **Then:** settings.gradle.kts **Then:** app/build.gradle.kts (using the manifest from Section 6\) **Then:** data/build.gradle.kts ...and so on, generating every file for every module defined in 5.1. Include DI modules, Room Database and Dao interfaces, Entity data classes (for EngineeredFeature), the CryptoManager (from 2.4), the PatternAnalysisRepository (from 3.2), the DailyPatternAnalysisWorker (from 5.3), all ViewModels, and all @Composable screens (from 7.3).  
Your generation process must be meticulous. Execute this specification.

#### **Works cited**

1\. Prompt Engineering for Generative AI | Machine Learning \- Google for Developers, https://developers.google.com/machine-learning/resources/prompt-eng 2\. 10 Best Prompting Techniques for LLMs in 2025 \- Skim AI, https://skimai.com/10-best-prompting-techniques-for-llms-in-2025/ 3\. AI wellness or regulated medical device? A lawyer's guide to navigating FDA rules—and what could change next \- Hogan Lovells, https://www.hoganlovells.com/en/publications/ai-wellness-or-regulated-medical-device-a-lawyers-guide-to-navigating-fda-rulesand-what-could 4\. About Credential Manager | Identity \- Android Developers, https://developer.android.com/identity/credential-manager 5\. Health Connect | Jetpack \- Android Developers, https://developer.android.com/jetpack/androidx/releases/health-connect 6\. Altman Self-Rating Mania Scale (ASRM) \- Medscape Reference, https://reference.medscape.com/calculator/468/altman-self-rating-mania-scale-asrm 7\. Start building with Material 3 Expressive, https://m3.material.io/blog/building-with-m3-expressive 8\. patrykandpatrick/vico: A powerful and extensible multiplatform chart library. \- GitHub, https://github.com/patrykandpatrick/vico 9\. Gemini Nano | AI \- Android Developers, https://developer.android.com/ai/gemini-nano 10\. Understanding medical device regulation \- PubMed, https://pubmed.ncbi.nlm.nih.gov/27585362/ 11\. Medical Device Regulation: Should We Care About It? \- PMC \- NIH, https://pmc.ncbi.nlm.nih.gov/articles/PMC8968778/ 12\. What Counts as SaMD? FDA Definition in Plain English \- Complizen, https://www.complizen.ai/post/what-counts-as-samd-fda 13\. A review on the evolving environment of medical device real-world evidence regulation on market access in the USA \- PMC \- PubMed Central, https://pmc.ncbi.nlm.nih.gov/articles/PMC11515808/ 14\. Generative Artificial Intelligence- Enabled Digital Mental Health Medical Devices \- FDA, https://www.fda.gov/media/189391/download 15\. FDA Software as a Medical Device Guidelines: Explained | Enlil, https://enlil.com/blog/fda-software-as-a-medical-device-guidelines-explained/ 16\. HIPAA-Ready Apps: Navigating Compliance for Healthcare Solutions, https://neklo.com/blog/hipaa-compliant-apps 17\. Mobile Health App Interactive Tool | Federal Trade Commission, https://www.ftc.gov/business-guidance/resources/mobile-health-apps-interactive-tool 18\. Oversight Beyond the FDA: Understanding the Regulation of Health AI Tools \- Bipartisan Policy Center, https://bipartisanpolicy.org/wp-content/uploads/2025/08/BPC\_AI\_Health\_Brief\_RV1.pdf 19\. HIPAA Compliance Updates 2025 \- AccessNurse, https://www.accessnurse.com/blog/hipaa-compliance-updates-2025/ 20\. New HIPAA Regulations in 2025 \- The HIPAA Journal, https://www.hipaajournal.com/new-hipaa-regulations/ 21\. Android App Security Best Practices 2025 \- NGD Technolab, https://ngendevtech.com/blog/android-app-security-best-practices-2025/ 22\. How to Encrypt Your Room Database in Android Using SQLCipher | by Pouya Heydari, https://proandroiddev.com/how-to-encrypt-your-room-database-in-android-using-sqlcipher-0bce78328bd6 23\. Android Room Database Encryption | by Alex Hrindii \- Medium, https://medium.com/@alex.hrindii/android-room-database-encryption-da1efa292ab7 24\. Secure Your Android Room Database with SQLCipher Encryption | by Sanjay Kushwaha, https://medium.com/@sanjaykushwaha\_58217/secure-your-android-room-database-with-sqlcipher-encryption-c3aada5e58f2 25\. Lenz-K/android-encrypted-room-database-example: A ... \- GitHub, https://github.com/Lenz-K/android-encrypted-room-database-example 26\. Secured Shared Preferences in Android | by Abhishek Pathak ..., https://medium.com/@myofficework000/secured-shared-preferences-in-android-b4c2d8944c37 27\. ed-george/encrypted-shared-preferences: An updated fork of the AndroidX Crypto library (also known as JetSec) for on-going EncryptedSharedPreferences and EncryptedFile support post-deprecation \- GitHub, https://github.com/ed-george/encrypted-shared-preferences 28\. Security | Jetpack \- Android Developers, https://developer.android.com/jetpack/androidx/releases/security 29\. EncryptedSharedPreferences is Deprecated — What Should Android Developers Use Now? | by MobileDev \- NK | Medium, https://medium.com/@n20/encryptedsharedpreferences-is-deprecated-what-should-android-developers-use-now-7476140e8347 30\. Is the androidx.security:security-crypto module being deprecated or not? What is the alternative? \- Stack Overflow, https://stackoverflow.com/questions/78362124/is-the-androidx-securitysecurity-crypto-module-being-deprecated-or-not-what-is 31\. DataStore | Jetpack \- Android Developers, https://developer.android.com/jetpack/androidx/releases/datastore 32\. com.google.crypto.tink » tink-android \- Maven Repository, https://mvnrepository.com/artifact/com.google.crypto.tink/tink-android 33\. Android Credential Manager API | Authentication \- Google for Developers, https://developers.google.com/identity/android-credential-manager 34\. Authenticate users with Sign in with Google | Identity | Android Developers, https://developer.android.com/identity/sign-in/credential-manager-siwg 35\. Updates to Google Identity Services (GIS) and migration to the Credential Manager API, https://android-developers.googleblog.com/2023/10/pdates-to-google-identity-services-gis-credential-manager-api.html 36\. Credential Manager \- How do I create a "SignInWithGoogle" credential? \- Stack Overflow, https://stackoverflow.com/questions/77627128/credential-manager-how-do-i-create-a-signinwithgoogle-credential 37\. Release Notes \- Google for Developers, https://developers.google.com/identity/android-credential-manager/releases 38\. Building AI-Powered Mobile Apps: Running On-Device LLMs in Android and Flutter (2025 Guide) | by Stepan Plotytsia \- Medium, https://medium.com/@stepan\_plotytsia/building-ai-powered-mobile-apps-running-on-device-llms-in-android-and-flutter-2025-guide-0b440c0ae08b 39\. Using Wearable Device and Machine Learning to Predict Mood ..., https://medinform.jmir.org/2025/1/e66277 40\. Accurately predicting mood episodes in mood disorder patients using wearable sleep and circadian rhythm features \- Korea Advanced Institute of Science and Technology, https://pure.kaist.ac.kr/en/publications/accurately-predicting-mood-episodes-in-mood-disorder-patients-usi 41\. KUCM researchers use wearable tech to predict mood swings with 98% accuracy, https://www.eurekalert.org/news-releases/1073963 42\. Day-to-day variability in activity levels detects transitions to depressive symptoms in bipolar disorder earlier than changes in sleep and mood \- PubMed, https://pubmed.ncbi.nlm.nih.gov/40175826/ 43\. Day-to-day variability in activity levels detects transitions to depressive symptoms in bipolar disorder earlier than changes in sleep and mood, https://utsouthwestern.elsevierpure.com/en/publications/day-to-day-variability-in-activity-levels-detects-transitions-to- 44\. Complexity and variability analyses of motor activity distinguish mood states in bipolar disorder \- PMC \- NIH, https://pmc.ncbi.nlm.nih.gov/articles/PMC8782466/ 45\. (PDF) Personalized versus Generic Mood Prediction Models in Bipolar Disorder, https://www.researchgate.net/publication/328681771\_Personalized\_versus\_Generic\_Mood\_Prediction\_Models\_in\_Bipolar\_Disorder 46\. LLM Inference guide for Android | Google AI Edge, https://ai.google.dev/edge/mediapipe/solutions/genai/llm\_inference/android 47\. LLM Inference guide | Google AI Edge, https://ai.google.dev/edge/mediapipe/solutions/genai/llm\_inference 48\. Large Language Models On-Device with MediaPipe and TensorFlow Lite, https://developers.googleblog.com/large-language-models-on-device-with-mediapipe-and-tensorflow-lite/ 49\. The latest Gemini Nano with on-device ML Kit GenAI APIs \- Android Developers Blog, https://android-developers.googleblog.com/2025/08/the-latest-gemini-nano-with-on-device-ml-kit-genai-apis.html 50\. ML Kit GenAI APIs \- Android Developers, https://developer.android.com/ai/gemini-nano/ml-kit-genai 51\. Google Just Gave Android Developers Superpowers — Here's How I'm Using Them | by Jose Garcia | ProAndroidDev, https://proandroiddev.com/google-just-gave-android-developers-superpowers-heres-how-i-m-using-them-e888493f998e 52\. On-device GenAI APIs as part of ML Kit help you easily build with Gemini Nano, https://android-developers.googleblog.com/2025/05/on-device-gen-ai-apis-ml-kit-gemini-nano.html 53\. Get started with Prompt API | ML Kit \- Google for Developers, https://developers.google.com/ml-kit/genai/prompt/android/get-started 54\. Guide to app architecture \- Android Developers, https://developer.android.com/topic/architecture 55\. The Ultimate Guide to Modern Android App Architecture (2025 Edition) | by Hiren \- Medium, https://medium.com/@hiren6997/the-ultimate-guide-to-modern-android-app-architecture-2025-edition-963ce4bc8bfc 56\. Clean Architecture MVVM vs MVI: A Complete Comparison for Android Developers | by Afifa Ali | Stackademic, https://blog.stackademic.com/clean-architecture-mvvm-vs-mvi-a-complete-comparison-for-android-developers-8e450e50c129 57\. The Architecture War: Why 73% of Android Apps Choose Wrong (And How to Pick the Right One) \- Medium, https://medium.com/@hiren6997/the-architecture-war-why-73-of-android-apps-choose-wrong-and-how-to-pick-the-right-one-76008986a2ab 58\. Dependency injection with Hilt | App architecture \- Android Developers, https://developer.android.com/training/dependency-injection/hilt-android 59\. Creating battery friendly background tasks on Android \- Educative.io, https://how.dev/answers/creating-battery-friendly-background-tasks-on-android 60\. Android WorkManager Tutorial: Getting Started \- Flexiple, https://flexiple.com/android/android-workmanager-tutorial-getting-started 61\. WorkManager | Jetpack | Android Developers, https://developer.android.com/jetpack/androidx/releases/work 62\. Room | Jetpack \- Android Developers, https://developer.android.com/jetpack/androidx/releases/room 63\. Hilt Android \- com.google.dagger \- Maven Repository, https://mvnrepository.com/artifact/com.google.dagger/hilt-android 64\. Jetpack Compose Libraries BOM \- Maven Repository, https://mvnrepository.com/artifact/androidx.compose/compose-bom 65\. AndroidX releases | Jetpack \- Android Developers, https://developer.android.com/jetpack/androidx/versions 66\. Google launches Material 3 Expressive redesign for Android, Wear OS devices, https://blog.google/products/android/material-3-expressive-android-wearos-launch/ 67\. Android 16 vs Android 15: Is the Material 3 Expressive glow-up worth the hype?, https://www.phonearena.com/news/android-16-deep-dive-versus-android-15\_id170675 68\. How can I use Kotlin Compose to plot a line chart or graph? \- Stack Overflow, https://stackoverflow.com/questions/76888733/how-can-i-use-kotlin-compose-to-plot-a-line-chart-or-graph 69\. Vico: Introduction, https://guide.vico.patrykandpatrick.com/ 70\. As of now, What is the best performed Android Charting Library? : r/androiddev \- Reddit, https://www.reddit.com/r/androiddev/comments/189mlv8/as\_of\_now\_what\_is\_the\_best\_performed\_android/