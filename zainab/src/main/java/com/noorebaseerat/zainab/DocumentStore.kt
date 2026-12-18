package com.noorebaseerat.zainab

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedDocument(val id: Long, val text: String)
class DocumentStore(context: Context) {
    private val prefs = context.getSharedPreferences("noor_zainab", Context.MODE_PRIVATE)
    fun documents(): List<SavedDocument> = runCatching {
        val a = JSONArray(prefs.getString("documents", "[]")); (0 until a.length()).map { a.getJSONObject(it).let { d -> SavedDocument(d.getLong("id"), d.getString("text")) } }
    }.getOrDefault(emptyList())
    fun save(text: String) {
        if (text.isBlank()) return
        val docs = (listOf(SavedDocument(System.currentTimeMillis(), text)) + documents().filter { it.text != text }).take(30)
        prefs.edit().putString("documents", JSONArray().apply { docs.forEach { put(JSONObject().put("id", it.id).put("text", it.text)) } }.toString()).apply()
    }
    fun chat(document: String): List<ChatMessage> = runCatching {
        if (prefs.getString("chatDocument", "") != document) return emptyList()
        val a = JSONArray(prefs.getString("chat", "[]")); (0 until a.length()).map { a.getJSONObject(it).let { m -> ChatMessage(m.getString("text"), m.getBoolean("user"), m.optString("source")) } }
    }.getOrDefault(emptyList())
    fun saveChat(document: String, messages: List<ChatMessage>) {
        prefs.edit().putString("chatDocument", document).putString("chat", JSONArray().apply { messages.takeLast(60).forEach { put(JSONObject().put("text", it.text).put("user", it.user).put("source", it.source)) } }.toString()).apply()
    }
    fun clear() { prefs.edit().clear().apply() }
}
