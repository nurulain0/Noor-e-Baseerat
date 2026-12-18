# Noor-e-Baseerat — team starter / Zainab implementation

## Final handoff — revision 4
This archive contains the Zainab Android library and a standalone demonstration host. A private API key is never included. Enter your own key once in Settings, enable cloud processing, select **Test Gemini connection**, and press **Save Gemini settings**. See `QUICK_START.md` and `tests/DEVICE_CHECKLIST.md`.

## Windows setup
1. Extract the ZIP to a short path, e.g. `C:\Projects\Noor-e-Baseerat`.
2. Install Android Studio. In SDK Manager install Android SDK Platform 35, Build Tools and Platform Tools. Use JDK 17 (Android Studio's bundled JDK if compatible).
3. Open PowerShell in the extracted root, run `powershell -ExecutionPolicy Bypass -File .\setup-gradle.ps1`. This downloads official Gradle 8.9, verifies its checksum and generates the wrapper. No wrapper binary is included because the build container has no network. Alternatively configure a local Gradle 8.9 installation in Android Studio.
4. Android Studio > Open > select the root containing settings.gradle.kts. Let Gradle sync online. If asked, set the SDK path and Gradle JDK 17.
5. Select `app` in the run configuration. Start an API 26+ emulator or connect a phone with USB debugging. Press Run.
6. In Document, choose Load sample, then Ask Jarvis. Ask deadline, marks, viva, and fee (not present). No account/key is needed. Import a printed English image and select Extract text. Camera capture requires an installed camera app (physical phone recommended).
7. In Translate select direction and translate. First use downloads ML Kit models; repeat in airplane mode after download.
8. Optional Gemini: create a key in https://aistudio.google.com/ and verify free-tier availability in your project. In Settings enter the key and a supported text+image model ID, enable cloud processing and press Save Gemini settings. The key, model and cloud preference are restored after restart. Use Remove saved key to return to offline mode. Default model is configurable, not guaranteed available. Do not enable billing if no cost is required. Ask Jarvis; test Urdu OCR using a clear image. Disable cloud or use a wrong key and confirm Jarvis falls back. Urdu image OCR has no local engine; manual entry remains available.

## Build commands after wrapper generation
` .\gradlew.bat :app:assembleDebug `
APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Team handoff
The application module is a demo host; the Android library `:zainab` owns OCR, translation, Jarvis, history, and a Compose feature screen. See INTEGRATION.md. No teammate feature is falsely marked implemented. No credentials included. Do not send real private documents to the cloud; this is a classroom prototype. Gemini settings are encrypted using device-local Android Keystore AES-GCM. No API key is included. Direct client access is not a secure production architecture. Use a protected backend for deployment. Local document history is not encrypted. Translation is machine-generated, and OCR/AI results need verification.

## Verification
Pure Kotlin offline engine test is in tests/OfflineTest.kt. Android SDK, Gradle and emulator were unavailable in the authoring container; Android compilation and actual device tests remain required. The original proposal attachment was not available; scope follows the recovered discussion. Sample notice is fictional.

## Revision 2 — verification and handoff fixes
The offline engine passed 14 assertions using Kotlin/JVM 1.9.0 and Java 21 in the verification environment. Four Android XML files parsed successfully. A dedicated FileProvider subclass avoids collisions with ordinary teammate FileProviders. The Gradle setup script now bootstraps the wrapper in an isolated project before Android SDK configuration. These changes were source-reviewed; the Windows PowerShell script and Android runtime have not been executed here.

After setting the Android SDK in Android Studio, run from PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

Do not consider Android verification complete until these commands pass and the device checklist is completed. Network access and an eligible Gemini key are required for live cloud tests.
