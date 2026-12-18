# Integration contract

Keep one Git repository and one Android application ID. Each teammate should use a separate branch and package/library. Do not overwrite `:zainab` unless coordinating changes. The existing app is the demo host, not the final dashboard.

## Eesha — UI/accessibility
Own app navigation, app-wide MaterialTheme, TalkBack and large-font testing. Import `com.noorebaseerat.zainab.ZainabScreen` and call it from the chosen navigation destination. Screen uses Material 3 and explicit text labels. Replace demo MainActivity only when a shared host is agreed.

## Camera teammate
Supply a readable content URI (grant read access where necessary). `ZainabScreen(initialImage = capturedUri)` accepts it. For custom UI call `DocumentEngine(context.applicationContext).extractText(uri, "en")` in a coroutine. Pass GeminiConfig for Urdu. CameraX/OpenCV alignment/daltonization is not implemented by this module; system camera capture and gallery import are included for independent demonstration.

## Manal — voice/haptics
Supply callbacks:
```kotlin
ZainabScreen(
    initialImage = capturedUri,
    voiceQuestion = recognizedSpeech,
    hooks = ZainabHooks(
        onSpeak = { text -> voiceController.speak(text) },
        onDocument = { text -> sharedDocument = text },
        onFeedback = { success -> hapticController.notify(success) }
    )
)
```
The example refers to teammate-owned variables/controllers, not files provided here. `voiceQuestion` prefills the chat for confirmation; it does not auto-send. Read-aloud controls appear when the host supplies onSpeak. Manal owns TTS/STT permissions, lifecycle and Urdu voice availability. No duplicate voice module is included.

## Service API for custom screens
- `DocumentEngine(context).extractText(uri, language, config)`
- `DocumentEngine(context).translateText(text, source, target)`
- `DocumentEngine(context).askJarvis(question, documentText, config, history)` returns Answer(text, source)
- `OfflineAssistant.answer(question, documentText)` pure Kotlin
- `DocumentStore(context)` persists up to 30 documents and the most recently saved document-specific chat (60 messages). It is not a multi-user database.

Use language tags en/ur. Services are suspend functions; call from a lifecycle-aware coroutine. Catch exceptions and show useful error messages. Do not persist API credentials in the repository. Cloud access must be opt-in.

## Merge decisions to agree before integration
Confirm final application ID, nav host, theme, min SDK, camera URI contract, shared document state and voice callbacks. If teammates already have a different Gradle setup, merge dependency versions deliberately. Do not copy a second launcher activity into the final app. Run the test checklist after each merge.

## V3 Gemini settings
`GeminiCredentialStore` encrypts the saved configuration using Android Keystore. The feature screen restores it automatically. To use the saved configuration from another teammate screen, call `GeminiCredentialStore(context).restore().config` and pass it to `DocumentEngine`. Never log the configuration or commit a key. Keep app backups disabled or exclude credential preferences.
