package com.nexvary.hifzai.learning

enum class QuestionTopic(val label: String) {
    WORDS("ترتيب الكلمات"), BRIDGE("الربط بين الآيات"), SOUND("النطق")
}

/** A learner's reminder. No teacher identity, diagnosis, draft or recording. */
data class TeacherQuestion(val id: Int, val topic: QuestionTopic, val discussed: Boolean = false) {
    fun encoded() = "$id/${topic.name}/" + if (discussed) "1" else "0"
    companion object {
        fun decode(raw: String, corpus: QuranCorpus): TeacherQuestion? {
            val parts = raw.split('/', limit = 4)
            if (parts.size != 3) return null
            val id = parts[0].toIntOrNull() ?: return null
            if (corpus.find(id / 1000, id % 1000) == null) return null
            val topic = QuestionTopic.entries.find { it.name == parts[1] } ?: return null
            return TeacherQuestion(id, topic, parts[2] == "1").takeIf { it.encoded() == raw }
        }
    }
}
