package com.nexvary.hifzai.learning

/** Exact immutable destinations. No user text, referrers, query strings or redirections in-app. */
object ReferencePolicy {
    private val links = setOf(QuranCorpus.SOURCE_LINK, "https://tanzil.net/docs/Text_License",
        "https://tanzil.net/docs/Quran_Metadata", "https://github.com/nexvary/NEXVARY-HifzAI")
    fun permits(url: String) = url in links
}

enum class ContentIssue(val label: String) {
    DISPLAY("عرض النص أو التشكيل"), ADDRESS("ترقيم الآية أو مرجعها"),
    OTHER("ملاحظة أخرى على المحتوى")
}

data class ReviewFlag(val id: Int, val issue: ContentIssue) {
    fun encoded() = "$id/${issue.name}"
    companion object {
        fun decode(raw: String, corpus: QuranCorpus): ReviewFlag? {
            val id = raw.substringBefore('/').toIntOrNull() ?: return null
            val verse = corpus.find(id / 1000, id % 1000) ?: return null
            val category = ContentIssue.entries.singleOrNull { it.name == raw.substringAfter('/') } ?: return null
            return ReviewFlag(verse.id, category).takeIf { it.encoded() == raw }
        }
    }
}
