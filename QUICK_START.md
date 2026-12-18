# Noor-e-Baseerat | Zainab Riaz | AI and Document Intelligence

## Windows — from a fresh extraction
1. Extract the full archive. Open the root containing `settings.gradle.kts`.
2. Install Android Studio, SDK Platform 35 and Platform Tools. Set Gradle JDK to 17.
3. Open PowerShell in the project root and run:
   `powershell -ExecutionPolicy Bypass -File .\setup-gradle.ps1`
4. Open this folder in Android Studio, trust it and sync with internet enabled.
5. Run ` .\gradlew.bat :app:assembleDebug :app:lintDebug ` in the terminal. A successful build creates `app/build/outputs/apk/debug/app-debug.apk`.
6. Connect an API 26+ Android device or start an emulator; choose app and click Run.

## Gemini — once per installation
1. Visit https://aistudio.google.com/apikey. Create a fresh private key and confirm the project/model has free quota. Do not enable billing for a zero-cost demo.
2. In the running Noor-e-Baseerat app, open Settings; paste the key, enter an available model ID (default: gemini-3.5-flash-lite), enable Allow cloud processing.
3. Press Test Gemini connection. A successful message verifies an actual generation request with a fixed harmless prompt. If the test fails, the message gives the HTTP status when available. To list supported models locally, run `powershell -ExecutionPolicy Bypass -File .\test-gemini.ps1`.
4. Press Save Gemini settings. The credential is encrypted via Android Keystore; restart to verify it persists. Remove saved key clears it. Clearing app storage/uninstalling requires reconfiguration.
5. Document > Load sample > Ask Jarvis. Check that the response source is Gemini, not Offline retrieval. Turn off internet to verify fallback. Urdu OCR needs live Gemini; English OCR is bundled and local. Translation needs an initial model download.

## Team handoff
Forward the whole ZIP and `INTEGRATION.md`. Never forward your API key. The library is `:zainab`; the `:app` module is only a demo host. Teammates integrate their own UI, camera processing and voice/haptic modules through the documented hooks.

## Verification limits
Offline tests and XML/archive checks were executed. Android compilation, live Gemini, ML Kit and Android Keystore behavior still need the device checklist. The proposal attachment was unavailable, so the recovered allocation is used. This is a classroom prototype, not a production-secured cloud application. Use non-sensitive sample documents. Offline Jarvis uses retrieval, not an independently trained LLM.
