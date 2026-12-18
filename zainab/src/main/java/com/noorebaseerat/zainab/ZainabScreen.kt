package com.noorebaseerat.zainab

import android.net.Uri
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File

private const val SAMPLE = "University Notice\nAll students must submit their mobile application project by 20 December 2026 at 11:59 PM.\nThe project carries 30 marks.\nSubmit Android Studio source code and a final report.\nThe viva is on 22 December 2026."

/** Optional callbacks for teammates. Host owns navigation, TTS, STT and haptics. */
data class ZainabHooks(val onSpeak: ((String) -> Unit)? = null, val onDocument: ((String) -> Unit)? = null, val onFeedback: ((Boolean) -> Unit)? = null)

@Composable
fun ZainabScreen(initialImage: Uri? = null, initialText: String = "", voiceQuestion: String? = null, hooks: ZainabHooks = ZainabHooks()) {
    val context = LocalContext.current
    val engine = remember(context) { DocumentEngine(context.applicationContext) }
    val store = remember(context) { DocumentStore(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableStateOf("Document") }
    var doc by rememberSaveable { mutableStateOf(initialText) }
    var translated by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("en") }
    var direction by rememberSaveable { mutableStateOf("en") }
    var uri by rememberSaveable { mutableStateOf(initialImage?.toString()) }
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    val credentials = remember(context) { GeminiCredentialStore(context.applicationContext) }
    val restored = remember(credentials) { credentials.restore() }
    var key by remember { mutableStateOf(restored.config.key) }
    var model by remember { mutableStateOf(restored.config.model) }
    var online by remember { mutableStateOf(restored.config.enabled) }
    var busy by remember { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf(restored.warning.orEmpty()) }
    var question by rememberSaveable { mutableStateOf("") }
    var messages by remember { mutableStateOf(store.chat(doc)) }
    var history by remember { mutableStateOf(store.documents()) }
    val config = GeminiConfig(key.trim(), model.trim(), online)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected ->
        if (selected != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(selected, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            uri = selected.toString(); status = "Image selected. Choose its language and extract text."
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) { uri = pending; status = "Image captured. Choose its language and extract text." }
        else status = "Camera capture cancelled."
        pending = null
    }
    fun replaceDocument(text: String) {
        doc = text; translated = ""; messages = store.chat(text); hooks.onDocument?.invoke(text)
    }
    fun work(label: String, task: suspend () -> Unit) {
        if (busy) return
        busy = true; status = label
        scope.launch {
            try { task(); hooks.onFeedback?.invoke(true) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { status = e.message ?: "Operation failed. Try again."; hooks.onFeedback?.invoke(false) }
            finally { busy = false }
        }
    }
    fun ask(text: String) {
        if (text.isBlank() || busy) return
        val currentDoc = doc; val old = messages; question = ""; messages = old + ChatMessage(text, true)
        work("Finding an answer…") {
            val answer = engine.askJarvis(text, currentDoc, config, old)
            messages = messages + ChatMessage(answer.text, false, answer.source)
            store.saveChat(currentDoc, messages); status = answer.source
        }
    }
    fun copy(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Noor-e-Baseerat", text)); status = "Copied to clipboard."
    }
    LaunchedEffect(initialImage) { if (initialImage != null) uri = initialImage.toString() }
    LaunchedEffect(initialText) { if (initialText.isNotBlank() && initialText != doc && !busy) replaceDocument(initialText) }
    LaunchedEffect(voiceQuestion) { if (!voiceQuestion.isNullOrBlank()) { page = "Jarvis"; question = voiceQuestion } }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Noor-e-Baseerat", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("Document intelligence  •  Zainab Riaz", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            ScrollableTabRow(selectedTabIndex = listOf("Document", "Translate", "Jarvis", "History", "Settings").indexOf(page).coerceAtLeast(0), edgePadding = 0.dp) {
                listOf("Document", "Translate", "Jarvis", "History", "Settings").forEach { name -> Tab(selected = page == name, onClick = { if (!busy) page = name }, text = { Text(name) }) }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (status.isNotBlank()) Text(status, modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (page) {
                    "Document" -> {
                        Text("Capture or import a document", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = !busy, onClick = { picker.launch(arrayOf("image/*")) }) { Text("Import image") }
                            OutlinedButton(enabled = !busy, onClick = {
                                try {
                                    val directory = File(context.cacheDir, "captures").apply { mkdirs() }
                                    val file = File.createTempFile("document_", ".jpg", directory)
                                    val target = FileProvider.getUriForFile(context, "${context.packageName}.zainab.files", file)
                                    pending = target.toString(); camera.launch(target)
                                } catch (e: Exception) { status = "Camera unavailable. Import an image instead." }
                            }) { Text("Camera") }
                        }
                        if (uri != null) Text("Image ready", color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = language == "en", onClick = { language = "en" }, label = { Text("English OCR") }, enabled = !busy)
                            FilterChip(selected = language == "ur", onClick = { language = "ur" }, label = { Text("Urdu OCR") }, enabled = !busy)
                        }
                        Button(modifier = Modifier.fillMaxWidth(), enabled = !busy && uri != null, onClick = {
                            val selected = Uri.parse(uri!!)
                            work("Recognizing text…") { val result = engine.extractText(selected, language, config); replaceDocument(result); store.save(result); history = store.documents(); status = "Text extracted. Review it before use." }
                        }) { Text("Extract text") }
                        OutlinedTextField(value = doc, onValueChange = { replaceDocument(it) }, modifier = Modifier.fillMaxWidth(), minLines = 7, label = { Text("Document text (editable)") }, enabled = !busy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = !busy, onClick = { replaceDocument(SAMPLE); status = "Demo notice loaded (fictional)." }) { Text("Load sample") }
                            OutlinedButton(enabled = !busy && doc.isNotBlank(), onClick = { store.save(doc); history = store.documents(); status = "Document saved." }) { Text("Save") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = doc.isNotBlank(), onClick = { copy(doc) }) { Text("Copy") }
                            hooks.onSpeak?.let { speak -> OutlinedButton(enabled = doc.isNotBlank(), onClick = { speak(doc) }) { Text("Read aloud") } }
                        }
                        Button(enabled = doc.isNotBlank() && !busy, onClick = { page = "Jarvis" }) { Text("Ask Jarvis") }
                    }
                    "Translate" -> {
                        Text("Translate document", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = direction == "en", onClick = { direction = "en" }, label = { Text("English → Urdu") }, enabled = !busy)
                            FilterChip(selected = direction == "ur", onClick = { direction = "ur" }, label = { Text("Urdu → English") }, enabled = !busy)
                        }
                        Text("The first use downloads language models. Later translation can work offline.")
                        OutlinedTextField(value = doc, onValueChange = { replaceDocument(it) }, modifier = Modifier.fillMaxWidth(), minLines = 4, label = { Text("Source text") }, enabled = !busy)
                        Button(enabled = !busy && doc.isNotBlank(), onClick = { work("Downloading model if required / translating…") { translated = engine.translateText(doc, direction, if (direction == "en") "ur" else "en"); status = "Translation complete · Google ML Kit" } }) { Text("Translate") }
                        if (translated.isNotBlank()) {
                            SelectionContainer { Text(translated, style = MaterialTheme.typography.bodyLarge) }
                            Text("Machine translation: verify important information.", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { copy(translated) }) { Text("Copy translation") }
                            hooks.onSpeak?.let { speak -> TextButton(onClick = { speak(translated) }) { Text("Read translation aloud") } }
                        }
                    }
                    "Jarvis" -> {
                        Text("Jarvis assistant", style = MaterialTheme.typography.titleLarge)
                        Text(if (doc.isBlank()) "No document loaded" else "Document connected · ${doc.length} characters")
                        Text(if (online && key.isNotBlank()) "Gemini enabled · local fallback ready" else "Offline retrieval mode")
                        Button(enabled = !busy && doc.isNotBlank(), onClick = { ask("Summarize the document") }) { Text("Summarize document") }
                        if (messages.isEmpty()) Text("Ask a question about your imported or typed document.")
                        messages.forEach { msg ->
                            Card(colors = CardDefaults.cardColors(containerColor = if (msg.user) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(if (msg.user) "You" else "Jarvis · ${msg.source}", style = MaterialTheme.typography.labelMedium)
                                    SelectionContainer { Text(msg.text) }
                                    if (!msg.user) hooks.onSpeak?.let { speak -> TextButton(onClick = { speak(msg.text) }) { Text("Read answer") } }
                                }
                            }
                        }
                        OutlinedTextField(value = question, onValueChange = { question = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Ask about the document") }, enabled = !busy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = !busy && question.isNotBlank() && doc.isNotBlank(), onClick = { ask(question) }) { Text("Send") }
                            OutlinedButton(enabled = !busy, onClick = { messages = emptyList(); store.saveChat(doc, messages); status = "Chat cleared." }) { Text("Clear chat") }
                        }
                    }
                    "History" -> {
                        Text("Saved documents", style = MaterialTheme.typography.titleLarge)
                        if (history.isEmpty()) Text("No saved documents yet.")
                        history.forEach { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(item.text.take(160), maxLines = 4)
                                    TextButton(onClick = { replaceDocument(item.text); page = "Document" }) { Text("Open document") }
                                }
                            }
                        }
                        OutlinedButton(onClick = { store.clear(); history = emptyList(); messages = emptyList(); doc = ""; translated = ""; status = "Local data cleared." }) { Text("Clear all saved data") }
                    }
                    "Settings" -> {
                        Text("Optional Gemini access", style = MaterialTheme.typography.titleLarge)
                        Text("Cloud OCR and chat send document content to Google. Use only non-sensitive demo documents. Keep cloud access off for private documents.")
                        OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("Gemini API key") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model ID from AI Studio") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Switch(checked = online, onCheckedChange = { enabled ->
                                online = enabled
                                // Disabling cloud must survive restarts even without pressing Save.
                                if (!enabled) {
                                    val previous = credentials.restore().config
                                    if (previous.key.isNotBlank()) {
                                        runCatching { credentials.save(previous.copy(enabled = false)) }
                                            .onFailure {
                                                runCatching { credentials.clear() }
                                                status = "Could not save cloud preference. Check settings before restarting."
                                            }
                                    }
                                }
                            }); Text("Allow cloud processing")
                        }
                        Button(enabled = !busy && key.isNotBlank(), onClick = {
                            runCatching { credentials.save(GeminiConfig(key.trim(), model.trim(), online)) }
                                .onSuccess { status = "Gemini settings saved on this device. No need to enter the key again." }
                                .onFailure { status = "Could not save Gemini settings. Check the model ID and try again." }
                        }) { Text("Save Gemini settings") }
                        OutlinedButton(enabled = !busy && online && key.isNotBlank(), onClick = {
                            work("Testing Gemini connection…") {
                                engine.testGemini(config)
                                status = "Gemini connection successful. Save settings to keep this configuration."
                            }
                        }) { Text("Test Gemini connection") }
                        OutlinedButton(enabled = !busy, onClick = {
                            online = false; key = ""; model = GeminiConfig().model
                            runCatching { credentials.clear() }
                                .onSuccess { status = "Saved Gemini key removed. Offline mode is active." }
                                .onFailure { status = "Could not fully remove saved credentials. Clear app storage in Android settings." }
                        }) { Text("Remove saved key") }
                        Text("Saved settings are encrypted with Android Keystore. Free quota depends on your Google project. Do not enable billing if you require zero API charges.")
                        Text("Local records are saved in private app storage but are not encrypted. Clear them after demonstrations.")
                    }
                }
            }
        }
    }
}
