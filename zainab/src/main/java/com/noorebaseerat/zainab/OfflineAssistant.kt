package com.noorebaseerat.zainab

/** Extractive retrieval, not a generative or trained neural model. */
object OfflineAssistant {
    private val stop = setOf("what", "when", "where", "which", "who", "how", "the", "this", "that", "is", "are", "a", "an", "of", "in", "on", "to", "for", "please", "tell", "me", "my", "document", "does", "it", "and", "can", "you", "ہے", "کیا", "کا", "کی", "کے", "میں", "اور", "سے")
    private val groups = listOf(
        setOf("deadline", "due", "last date", "submission date", "submit by", "submission deadline", "submission closes", "آخری تاریخ", "جمع"),
        setOf("fee", "fees", "payment", "cost", "price", "amount", "pkr", "rs", "روپے", "فیس"),
        setOf("marks", "grade", "score", "نمبر"),
        setOf("viva", "oral exam", "interview"),
        setOf("venue", "location", "room", "address", "مقام"),
        setOf("contact", "phone", "email", "رابطہ"),
        setOf("requirements", "required", "must submit", "submit", "documents", "files", "bring")
    )
    private fun has(text: String, term: String) = Regex("(?<![\\p{L}\\p{N}])" + Regex.escape(term) + "(?![\\p{L}\\p{N}])").containsMatchIn(text)
    private fun tokens(s: String) = Regex("[\\p{L}\\p{N}]+").findAll(s.lowercase()).map { it.value }.filter { it !in stop }.toSet()
    private fun passages(s: String) = s.split(Regex("[\\r\\n]+|(?<=[.!?۔])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
    fun answer(question: String, document: String): String {
        if (document.isBlank()) return "Import a document or enter its text first."
        val parts = passages(document)
        val q = question.lowercase().trim()
        if (q.isBlank()) return "Enter a question about the document."
        if (listOf("summar", "overview", "main points", "خلاصہ").any { q.contains(it) }) {
            val chosen = parts.take(5).joinToString("\n") { "• $it" }
            return "Extractive summary (opening passages):\n$chosen"
        }
        val words = tokens(q)
        val group = groups.firstOrNull { g -> g.any { has(q, it) } }
        val candidates = if (group == null) parts else parts.filter { p -> group.any { has(p.lowercase(), it) } }
        val scored = candidates.mapIndexed { i, p ->
            val low = p.lowercase(); val overlap = tokens(p).intersect(words).size
            val related = group?.count { has(low, it) } ?: 0
            Triple(i, p, overlap + related * 4)
        }.filter { it.third > 0 }.sortedByDescending { it.third }
        if (scored.isEmpty() || (group != null && scored.none { s -> group.any { has(s.second.lowercase(), it) } })) return "I could not find a reliable answer in this document. Please check the original text."
        val result = scored.take(2).sortedBy { it.first }.joinToString("\n") { it.second }
        return "Relevant document text:\n$result"
    }
}
