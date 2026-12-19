package com.nexvary.hifzai.learning

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.MessageDigest

internal data class Explanation(val verseId: Int, val author: String, val title: String,
    val edition: String, val locator: String, val license: String, val body: String) {
    /** All attribution fields and the verse address are bound to the same review. */
    fun digest(): String {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { stream ->
            stream.writeInt(verseId)
            listOf(author, title, edition, locator, license, body).forEach {
                require(it.isNotBlank() && it.length <= 4000 && it.none { c ->
                    c.isISOControl() || c.category == CharCategory.FORMAT || c.isSurrogate()
                })
                val data = it.toByteArray(Charsets.UTF_8)
                stream.writeInt(data.size)
                stream.write(data)
            }
        }
        return MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 255) }
    }
}

internal data class ExplanationReview(val digest: String, val rightsEvidence: String,
    val editorialEvidence: String, val through: Long, val withdrawn: Boolean)

internal class ExplanationIndex(items: List<Explanation>, reviews: List<ExplanationReview>) {
    private val entries = items.groupBy { it.verseId }
    private val evidence = reviews.groupBy { it.digest }
    fun find(verse: VerifiedVerse, corpus: QuranCorpus, today: Long): Explanation? {
        if (corpus.find(verse.chapter, verse.verse) != verse) return null
        val entry = entries[verse.id]?.singleOrNull() ?: return null
        val hash = runCatching { entry.digest() }.getOrNull() ?: return null
        val review = evidence[hash]?.singleOrNull() ?: return null
        val pins = setOf(review.rightsEvidence, review.editorialEvidence, hash)
        if (review.withdrawn || today !in 0..review.through || pins.size != 3 ||
            !pins.all { it.matches(Regex("[a-f0-9]{64}")) && it.toSet().size > 1 }) return null
        return entry
    }

    companion object {
        // Requires separately reviewed, redistributable source material. No runtime import.
        val bundled = ExplanationIndex(emptyList(), emptyList())
    }
}
