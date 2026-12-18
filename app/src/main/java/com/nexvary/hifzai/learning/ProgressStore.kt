package com.nexvary.hifzai.learning

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Private local learning data; audio is never stored in these preferences. */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("hifz_progress_v1", Context.MODE_PRIVATE)

    var introduced: Boolean
        get() = runCatching { prefs.getBoolean("guide_seen_v1", false) }.getOrDefault(false)
        set(value) { prefs.edit().putBoolean("guide_seen_v1", value).apply() }

    fun flags(corpus: QuranCorpus) = runCatching {
        prefs.getStringSet("review_flags_v1", emptySet()).orEmpty()
            .mapNotNull { ReviewFlag.decode(it, corpus) }.distinctBy { it.id }.sortedBy { it.id }.take(50)
    }.getOrDefault(emptyList())

    fun setFlag(verse: VerifiedVerse, category: ContentIssue?, corpus: QuranCorpus): Boolean {
        require(corpus.find(verse.chapter, verse.verse) == verse)
        val entries = flags(corpus).filterNot { it.id == verse.id }.toMutableList()
        if (category != null) entries += ReviewFlag(verse.id, category)
        if (entries.size > 50) return false
        return prefs.edit().putStringSet("review_flags_v1", entries.map { it.encoded() }.toSet()).commit()
    }

    fun questions(corpus: QuranCorpus) = runCatching {
        prefs.getStringSet("teacher_questions_v1", emptySet()).orEmpty()
            .mapNotNull { TeacherQuestion.decode(it, corpus) }
            .sortedWith(compareBy({ it.discussed }, { it.id }, { it.topic.name }))
            .distinctBy { it.id to it.topic }.take(30)
    }.getOrDefault(emptyList())

    fun saveQuestion(corpus: QuranCorpus, question: TeacherQuestion, remove: Boolean = false): Boolean {
        require(TeacherQuestion.decode(question.encoded(), corpus) == question)
        val entries = questions(corpus).filterNot { it.id == question.id && it.topic == question.topic }.toMutableList()
        if (!remove) entries += question
        if (entries.size > 30) return false
        return prefs.edit().putStringSet("teacher_questions_v1", entries.map { it.encoded() }.toSet()).commit()
    }

    var schedule: StudySchedule?
        get() = runCatching {
            val data = JSONObject(prefs.getString("study_schedule_v1", null) ?: return null)
            StudySchedule(GoalUnit.valueOf(data.getString("unit")), data.getInt("first"),
                data.getInt("last"), data.getLong("start"), data.getInt("days"))
        }.getOrNull()
        set(value) {
            val json = value?.let { JSONObject().put("unit", it.unit.name).put("first", it.firstId)
                .put("last", it.lastId).put("start", it.starts).put("days", it.days).toString() }
            prefs.edit().putString("study_schedule_v1", json).apply()
        }

    fun card(id: Int): ReviewCard = ReviewCard(
        verseId = id,
        repetitions = intValue("repetitions_" + id, 0),
        intervalDays = intValue("interval_" + id, 0),
        dueEpochDay = longValue("due_" + id, 0L),
        lapses = intValue("lapses_" + id, 0),
        ease = java.lang.Double.longBitsToDouble(
            longValue("ease_" + id, java.lang.Double.doubleToRawLongBits(2.5))
        ).let { if (it.isFinite()) it.coerceIn(1.3, 3.0) else 2.5 }
    )

    fun memory(id: Int): MemoryFingerprint = MemoryFingerprint(
        verseId = id,
        attempts = intValue("attempts_" + id, 0),
        recalled = intValue("recalled_" + id, 0),
        hinted = intValue("hinted_" + id, 0),
        transitionsMissed = intValue("transitions_" + id, 0),
        wordMisses = intValue("wordMisses_" + id, 0),
        similarityMisses = intValue("similarityMisses_" + id, 0)
    )

    fun save(card: ReviewCard, memory: MemoryFingerprint) {
        val editor = prefs.edit()
        writeCard(editor, card, memory)
        editor.apply()
    }

    private fun writeCard(editor: SharedPreferences.Editor, card: ReviewCard, memory: MemoryFingerprint) {
        require(card.verseId == memory.verseId)
        val id = card.verseId
        editor
            .putInt("repetitions_" + id, card.repetitions)
            .putInt("interval_" + id, card.intervalDays)
            .putLong("due_" + id, card.dueEpochDay)
            .putInt("lapses_" + id, card.lapses)
            .putLong("ease_" + id, java.lang.Double.doubleToRawLongBits(card.ease))
            .putInt("attempts_" + id, memory.attempts)
            .putInt("recalled_" + id, memory.recalled)
            .putInt("hinted_" + id, memory.hinted)
            .putInt("transitions_" + id, memory.transitionsMissed)
            .putInt("wordMisses_" + id, memory.wordMisses)
            .putInt("similarityMisses_" + id, memory.similarityMisses)
    }

    private fun intValue(key: String, default: Int): Int =
        runCatching { prefs.getInt(key, default).coerceAtLeast(0) }.getOrDefault(default)
    private fun longValue(key: String, default: Long): Long =
        runCatching { prefs.getLong(key, default) }.getOrDefault(default)

    var appearance: AppAppearance
        get() = AppAppearance.fromStored(runCatching { prefs.getString("appearance", null) }.getOrNull())
        set(value) { prefs.edit().putString("appearance", value.name).apply() }

    var fontSize: Int
        get() = intValue("font_size", 30).coerceIn(24, 44)
        set(value) { prefs.edit().putInt("font_size", value.coerceIn(24, 44)).apply() }
    var advanced: Boolean
        get() = runCatching { prefs.getBoolean("advanced", false) }.getOrDefault(false)
        set(value) { prefs.edit().putBoolean("advanced", value).apply() }

    var learningGoal: LearningGoal
        get() = runCatching {
            LearningGoal(intValue("goal_new", 2).coerceIn(0, 20), intValue("goal_reviews", 15).coerceIn(1, 100),
                StudyMode.valueOf(prefs.getString("goal_mode", StudyMode.BALANCED.name)!!))
        }.getOrDefault(LearningGoal())
        set(value) { prefs.edit().putInt("goal_new", value.newVerses).putInt("goal_reviews", value.reviews)
            .putString("goal_mode", value.mode.name).apply() }

    var dailyStudyMinutes: Int?
        get() = intValue("daily_study_minutes", 0).takeIf { it in StudyTimeBudget.choices }
        set(value) {
            require(value == null || value in StudyTimeBudget.choices)
            prefs.edit().apply {
                if (value == null) remove("daily_study_minutes") else putInt("daily_study_minutes", value)
            }.apply()
        }

    var favoriteReciter: String?
        get() = runCatching { prefs.getString("favorite_reciter", null) }.getOrNull()
            ?.takeIf { slug -> ReciterCatalog.all.any { it.slug == slug } }
        set(value) {
            require(value == null || ReciterCatalog.all.any { it.slug == value })
            prefs.edit().putString("favorite_reciter", value).apply()
        }

    var returnInterval: Int
        get() = if (!gentleReturnEnabled) 7 else intValue("return_interval_v1", 7)
            .takeIf { it in GentleReturnPolicy.choices } ?: 7
        set(days) {
            require(gentleReturnEnabled && days in GentleReturnPolicy.choices)
            prefs.edit().putInt("return_interval_v1", days).apply()
        }

    val gentleReturnEnabled: Boolean
        get() = runCatching { prefs.getBoolean("gentle_return_enabled", false) }.getOrDefault(false)
    val gentleReturnAnchorDay: Long?
        get() = if (!gentleReturnEnabled) null else runCatching {
            prefs.getLong("gentle_return_anchor", -1).takeIf { it >= 0 }
        }.getOrNull()

    fun setGentleReturn(enabled: Boolean, today: Long = LocalDate.now().toEpochDay()) {
        require(today >= 0)
        val editor = prefs.edit().putBoolean("gentle_return_enabled", enabled)
        if (enabled) editor.putLong("gentle_return_anchor", today)
        else editor.remove("gentle_return_anchor").remove("return_interval_v1")
        editor.apply()
    }
    fun postponeGentleReturn(today: Long = LocalDate.now().toEpochDay()) {
        require(today >= 0)
        if (gentleReturnEnabled) prefs.edit().putLong("gentle_return_anchor", today).apply()
    }

    fun bookmark(chapter: Int, ayah: Int) {
        require(chapter in 1..114 && ayah in 1..286)
        prefs.edit().putInt("bookmark_chapter", chapter).putInt("bookmark_ayah", ayah).apply()
    }
    fun bookmark(): Pair<Int, Int>? {
        val c = intValue("bookmark_chapter", 0)
        val a = intValue("bookmark_ayah", 0)
        return if (c in 1..114 && a in 1..286) c to a else null
    }

    /** Stored addresses are resolved against the immutable corpus; no Quran text is persisted. */
    fun savedPlaces(corpus: QuranCorpus): List<VerifiedVerse> = runCatching {
        val raw = prefs.getString("saved_places_v1", "[]") ?: "[]"
        require(raw.length <= 8192)
        val list = JSONArray(raw)
        require(list.length() <= 50)
        (0 until list.length()).mapNotNull { index -> runCatching {
            val place = list.getJSONObject(index)
            val chapter = place.get("chapter")
            val ayah = place.get("ayah")
            if (chapter is Int && ayah is Int) corpus.find(chapter, ayah) else null
        }.getOrNull() }.distinctBy { it.id }
    }.getOrDefault(emptyList())

    /** Duplicate saves succeed without consuming quota. The existing reading stop is untouched. */
    fun addSavedPlace(chapter: Int, ayah: Int, corpus: QuranCorpus): Boolean {
        val place = requireNotNull(corpus.find(chapter, ayah)) { "مرجع الآية غير موجود" }
        val existing = savedPlaces(corpus)
        if (existing.any { it.id == place.id }) return true
        if (existing.size >= 50) return false
        writeSavedPlaces(existing + place)
        return true
    }

    fun removeSavedPlace(chapter: Int, ayah: Int, corpus: QuranCorpus) {
        requireNotNull(corpus.find(chapter, ayah)) { "مرجع الآية غير موجود" }
        writeSavedPlaces(savedPlaces(corpus).filterNot { it.chapter == chapter && it.verse == ayah })
    }

    private fun writeSavedPlaces(places: List<VerifiedVerse>) {
        val array = JSONArray()
        places.forEach { array.put(JSONObject().put("chapter", it.chapter).put("ayah", it.verse)) }
        prefs.edit().putString("saved_places_v1", array.toString()).apply()
    }

    fun saveSession(session: PracticeSession) {
        val json = JSONObject().put("chapter", session.chapter).put("ayah", session.ayah)
            .put("stage", session.stage.name).put("hints", session.hints)
            .put("exposed", session.exposed).put("difficulty", session.difficulty.name)
            .put("rangeStart", session.rangeStart).put("rangeEnd", session.rangeEnd)
            .put("followsDailyPlan", session.followsDailyPlan)
            .put("planChapter", session.planChapter)
        prefs.edit().putString("session", json.toString()).apply()
    }
    fun session(): PracticeSession? = runCatching {
        val j = JSONObject(prefs.getString("session", null) ?: return null)
        val followsPlan = j.optBoolean("followsDailyPlan", false)
        val planChapter = if (j.has("planChapter")) j.getInt("planChapter")
            else if (followsPlan) j.getInt("chapter") else 0
        PracticeSession(j.getInt("chapter"), j.getInt("ayah"),
            PracticeKind.valueOf(j.getString("stage")), j.getInt("hints"),
            j.getBoolean("exposed"), DifficultyTag.valueOf(j.getString("difficulty")),
            j.optInt("rangeStart", 0), j.optInt("rangeEnd", 0), followsPlan,
            planChapter)
    }.getOrNull()
    fun clearSession() = prefs.edit().remove("session").apply()

    /** Only the current stored day is retained. Legacy histories do not invent first-study dates. */
    fun workload(today: Long): DailyWork = runCatching {
        val raw = prefs.getString("daily_work", null) ?: return DailyWork(today)
        require(raw.length <= 128_000)
        val data = JSONObject(raw)
        if (data.getLong("day") != today) return DailyWork(today)
        fun ids(key: String): Set<Int> {
            val array = data.getJSONArray(key)
            require(array.length() <= 6236)
            return (0 until array.length()).map { array.getInt(it) }.toSet()
        }
        DailyWork(today, ids("new"), ids("reviews"))
    }.getOrElse { DailyWork(today) }

    private fun workloadJson(work: DailyWork): String = JSONObject().put("day", work.epochDay)
        .put("new", JSONArray(work.newVerseIds.sorted())).put("reviews", JSONArray(work.reviewVerseIds.sorted())).toString()

    fun history(id: Int): List<RecallObservation> =
        decodeHistory(runCatching { prefs.getString("history_$id", null) }.getOrNull())

    /** Read one consistent snapshot. Skip absent, malformed and out-of-corpus keys. */
    fun retainedHistories(corpus: QuranCorpus, goal: StudySchedule? = null): Map<Int, List<RecallObservation>> {
        val snapshot = prefs.all
        val result = sortedMapOf<Int, List<RecallObservation>>()
        // Large stores already contain many counters. Use canonical keys directly and
        // avoid decoding unrelated ranges when the learner inspects a small goal.
        if (snapshot.size >= corpus.verses.size / 2) {
            val ordered = linkedMapOf<Int, List<RecallObservation>>()
            for (verse in corpus.verses) {
                if (goal != null && verse.id !in goal.firstId..goal.lastId) continue
                val raw = snapshot["history_${verse.id}"] as? String ?: continue
                val rows = decodeHistory(raw)
                if (rows.isNotEmpty()) ordered[verse.id] = rows
            }
            return ordered
        }
        snapshot.forEach { (key, value) ->
            if (value !is String || !key.startsWith("history_")) return@forEach
            val id = key.substringAfter('_').toIntOrNull() ?: return@forEach
            if (goal != null && id !in goal.firstId..goal.lastId) return@forEach
            if (key != "history_$id" || corpus.find(id / 1000, id % 1000) == null) return@forEach
            val rows = decodeHistory(value)
            if (rows.isNotEmpty()) result[id] = rows
        }
        return result
    }

    private fun decodeHistory(raw: String?): List<RecallObservation> = runCatching {
        val a = JSONArray(raw ?: return emptyList())
        (maxOf(0, a.length() - 30) until a.length()).map { i ->
            val j = a.getJSONObject(i)
            RecallObservation(j.getLong("day"), RecallGrade.valueOf(j.getString("grade")),
                j.getInt("hints"), j.getBoolean("exposed"),
                DifficultyTag.valueOf(j.getString("difficulty")),
                j.optString("kind").takeIf { it.isNotEmpty() }?.let { PracticeKind.valueOf(it) })
        }
    }.getOrDefault(emptyList())
    fun observe(id: Int, observation: RecallObservation, firstAttempt: Boolean? = null) {
        val editor = prefs.edit()
        writeObservation(editor, id, observation, firstAttempt)
        editor.apply()
    }

    /** One preferences transaction for progress, retained history, day counts and consented anchor. */
    fun recordAssessment(card: ReviewCard, memory: MemoryFingerprint, observation: RecallObservation,
        firstAttempt: Boolean) {
        val editor = prefs.edit()
        writeCard(editor, card, memory)
        writeObservation(editor, card.verseId, observation, firstAttempt)
        editor.apply()
    }

    private fun writeObservation(editor: SharedPreferences.Editor, id: Int,
        observation: RecallObservation, firstAttempt: Boolean?) {
        val a = JSONArray()
        (history(id).takeLast(29) + observation).forEach { o ->
            a.put(JSONObject().put("day", o.epochDay).put("grade", o.grade.name)
                .put("hints", o.hints).put("exposed", o.exposed)
                .put("difficulty", o.difficulty.name).put("kind", o.kind?.name ?: ""))
        }
        editor.putString("history_$id", a.toString())
        if (firstAttempt != null) {
            val work = workload(observation.epochDay).record(id, firstAttempt)
            editor.putString("daily_work", workloadJson(work))
        }
        if (gentleReturnEnabled && observation.epochDay >= 0) {
            editor.putLong("gentle_return_anchor", maxOf(gentleReturnAnchorDay ?: 0, observation.epochDay))
        }
    }

    fun supportTopics(): Set<SupportTopic> = runCatching {
        val saved = prefs.getStringSet("support_topics_v1", emptySet()).orEmpty()
        SupportTopic.entries.filter { it.name in saved }.toSet()
    }.getOrDefault(emptySet())

    fun setSupportTopic(topic: SupportTopic, pending: Boolean): Boolean {
        val next = if (pending) supportTopics() + topic else supportTopics() - topic
        val editor = prefs.edit()
        if (next.isEmpty()) editor.remove("support_topics_v1")
        else editor.putStringSet("support_topics_v1", next.map { it.name }.toSet())
        return editor.commit()
    }

    fun clear() = prefs.edit().clear().commit()
}
