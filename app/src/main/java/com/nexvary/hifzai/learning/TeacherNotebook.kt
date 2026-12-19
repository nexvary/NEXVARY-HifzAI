package com.nexvary.hifzai.learning

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

/** Personal offline organisation, not a verified academy or remote identity service. */
data class NotebookStudent(val id: String, val alias: String, val guardianConsent: Boolean)
enum class LessonRegion(val label: String) {
    UNSPECIFIED("غير محدد"), EGYPT("مصر"), SAUDI_ARABIA("السعودية")
}

data class NotebookLesson(
    val id: String, val studentId: String, val teacherLabel: String,
    val dateTime: String, val note: String, val completed: Boolean = false,
    val region: LessonRegion = LessonRegion.UNSPECIFIED
)
data class NotebookComplaint(val lessonId: String, val note: String)
data class NotebookAssignment(val id: String, val studentId: String, val chapter: Int,
    val firstAyah: Int, val lastAyah: Int, val dueDate: String, val completed: Boolean)

object NotebookRules {
    fun displayDateTime(value: String): String = runCatching {
        LocalDateTime.parse(value).format(DateTimeFormatter.ofPattern("yyyy/MM/dd • HH:mm"))
    }.getOrDefault("تعذر قراءة الموعد")
    fun validateStudent(alias: String, guardianConsent: Boolean) {
        require(alias.trim().length in 1..40) { "استخدم اسمًا مستعارًا من 1 إلى 40 حرفًا" }
        require(guardianConsent) { "يلزم إقرار إشراف ولي الأمر أو كون الطالب بالغًا" }
    }
    fun validateLesson(student: NotebookStudent, teacher: String, dateTime: String, note: String) {
        require(student.guardianConsent)
        require(teacher.trim().length in 1..60) { "اكتب اسم المعلم الذي تعرفه؛ لا تحقق آليًا من مؤهلاته" }
        LocalDateTime.parse(dateTime)
        require(note.length <= 500)
    }
}

class TeacherNotebook(context: Context) {
    private val prefs = context.getSharedPreferences("teacher_notebook_v1", Context.MODE_PRIVATE)
    fun students(): List<NotebookStudent> = runCatching {
        val data = JSONArray(prefs.getString("students", "[]"))
        (0 until data.length()).map { i -> data.getJSONObject(i).let {
            NotebookStudent(it.getString("id"), it.getString("alias"), it.getBoolean("consent"))
        } }
    }.getOrDefault(emptyList())
    fun lessons(): List<NotebookLesson> = runCatching {
        val data = JSONArray(prefs.getString("lessons", "[]"))
        (0 until data.length()).map { i -> data.getJSONObject(i).let {
            NotebookLesson(it.getString("id"), it.getString("student"), it.getString("teacher"),
                it.getString("time"), it.getString("note"), it.optBoolean("completed"),
                LessonRegion.entries.find { region -> region.name == it.optString("region") } ?: LessonRegion.UNSPECIFIED)
        } }.sortedBy { it.dateTime }
    }.getOrDefault(emptyList())
    fun addStudent(alias: String, consent: Boolean) {
        NotebookRules.validateStudent(alias, consent)
        val students = students()
        require(students.size < 50) { "الحد المحلي 50 طالبًا" }
        val data = JSONArray()
        (students + NotebookStudent(UUID.randomUUID().toString(), alias.trim(), consent)).forEach {
            data.put(JSONObject().put("id", it.id).put("alias", it.alias).put("consent", it.guardianConsent))
        }
        check(prefs.edit().putString("students", data.toString()).commit())
    }
    fun renameStudent(id: String, alias: String) {
        val current = students()
        val target = requireNotNull(current.singleOrNull { it.id == id }) { "ملف الطالب غير موجود" }
        NotebookRules.validateStudent(alias, target.guardianConsent)
        require(current.none { it.id != id && it.alias == alias.trim() }) { "اختر اسمًا مستعارًا مختلفًا" }
        val data = JSONArray(prefs.getString("students", "[]"))
        data.getJSONObject(current.indexOf(target)).put("alias", alias.trim())
        check(prefs.edit().putString("students", data.toString()).commit())
    }

    fun addLesson(studentId: String, teacher: String, dateTime: String, note: String) {
        val student = students().first { it.id == studentId }
        NotebookRules.validateLesson(student, teacher, dateTime, note)
        val existing = lessons()
        require(existing.size < 500) { "الحد المحلي 500 جلسة" }
        saveLessons(existing + NotebookLesson(UUID.randomUUID().toString(), studentId, teacher.trim(), dateTime, note))
    }
    fun setLessonRegion(id: String, region: LessonRegion) {
        val current = lessons()
        require(current.any { it.id == id })
        saveLessons(current.map { if (it.id == id) it.copy(region = region) else it })
    }
    fun updateLesson(id: String, note: String, completed: Boolean) {
        require(note.length <= 500)
        val current = lessons()
        require(current.any { it.id == id }) { "الجلسة غير موجودة" }
        saveLessons(current.map { if (it.id == id) it.copy(note = note, completed = completed) else it })
    }
    fun rescheduleLesson(id: String, dateTime: String, note: String) {
        val lesson = lessons().first { it.id == id }
        val student = students().first { it.id == lesson.studentId }
        NotebookRules.validateLesson(student, lesson.teacherLabel, dateTime, note)
        val normalized = LocalDateTime.parse(dateTime).toString()
        saveLessons(lessons().map { if (it.id == id) it.copy(dateTime = normalized, note = note) else it })
    }

    fun assignments(): List<NotebookAssignment> = runCatching {
        val data = JSONArray(prefs.getString("assignments", "[]"))
        (0 until data.length()).map { i -> data.getJSONObject(i).let {
            NotebookAssignment(it.getString("id"), it.getString("student"), it.getInt("chapter"),
                it.getInt("first"), it.getInt("last"), it.getString("due"), it.getBoolean("completed"))
        } }.sortedBy { it.dueDate }
    }.getOrDefault(emptyList())

    private fun assignmentJson(items: List<NotebookAssignment>): JSONArray = JSONArray().also { data ->
        items.forEach {
            data.put(JSONObject().put("id", it.id).put("student", it.studentId).put("chapter", it.chapter)
                .put("first", it.firstAyah).put("last", it.lastAyah).put("due", it.dueDate).put("completed", it.completed))
        }
    }
    fun assignRange(studentId: String, chapter: Int, first: Int, last: Int, dueDate: String, corpus: QuranCorpus) {
        val due = validateAssignment(studentId, chapter, first, last, dueDate, corpus)
        val current = assignments()
        require(current.size < 500) { "الحد المحلي 500 مهمة" }
        val item = NotebookAssignment(UUID.randomUUID().toString(), studentId, chapter, first, last, due, false)
        check(prefs.edit().putString("assignments", assignmentJson(current + item).toString()).commit())
    }
    private fun validateAssignment(studentId: String, chapter: Int, first: Int, last: Int,
        dueDate: String, corpus: QuranCorpus): String {
        require(students().any { it.id == studentId && it.guardianConsent }) { "ملف الطالب غير موجود" }
        require(first <= last && corpus.find(chapter, first) != null && corpus.find(chapter, last) != null) {
            "نطاق الآيات غير موجود في المصدر"
        }
        return LocalDate.parse(dueDate).toString()
    }
    fun updateAssignment(id: String, chapter: Int, first: Int, last: Int, dueDate: String, corpus: QuranCorpus) {
        val current = assignments()
        val task = requireNotNull(current.firstOrNull { it.id == id }) { "مهمة المراجعة غير موجودة" }
        val due = validateAssignment(task.studentId, chapter, first, last, dueDate, corpus)
        val sameRange = task.chapter == chapter && task.firstAyah == first && task.lastAyah == last
        val updated = task.copy(chapter = chapter, firstAyah = first, lastAyah = last, dueDate = due,
            completed = task.completed && sameRange)
        check(prefs.edit().putString("assignments", assignmentJson(current.map {
            if (it.id == id) updated else it
        }).toString()).commit())
    }
    fun removeAssignment(id: String) {
        val current = assignments()
        require(current.any { it.id == id }) { "مهمة المراجعة غير موجودة" }
        check(prefs.edit().putString("assignments", assignmentJson(current.filter { it.id != id }).toString()).commit())
    }
    fun completeAssignment(id: String, completed: Boolean) {
        val current = assignments()
        require(current.any { it.id == id })
        check(prefs.edit().putString("assignments", assignmentJson(current.map {
            if (it.id == id) it.copy(completed = completed) else it
        }).toString()).commit())
    }
    private fun lessonJson(lessons: List<NotebookLesson>): JSONArray = JSONArray().also { data ->
        lessons.forEach {
            data.put(JSONObject().put("id", it.id).put("student", it.studentId).put("teacher", it.teacherLabel)
                .put("time", it.dateTime).put("note", it.note).put("completed", it.completed)
                .put("region", it.region.name))
        }
    }
    private fun saveLessons(lessons: List<NotebookLesson>) {
        check(prefs.edit().putString("lessons", lessonJson(lessons).toString()).commit())
    }
    fun removeLesson(id: String) {
        val current = lessons()
        require(current.any { it.id == id }) { "الجلسة غير موجودة" }
        val notes = JSONArray()
        complaints().filter { it.lessonId != id }.forEach {
            notes.put(JSONObject().put("lesson", it.lessonId).put("note", it.note))
        }
        check(prefs.edit().putString("lessons", lessonJson(current.filter { it.id != id }).toString())
            .putString("complaints", notes.toString()).commit())
    }
    fun removeStudent(id: String) {
        val existingStudents = students()
        require(existingStudents.any { it.id == id }) { "ملف الطالب غير موجود" }
        val existingLessons = lessons()
        val removedLessonIds = existingLessons.filter { it.studentId == id }.map { it.id }.toSet()
        val studentData = JSONArray()
        existingStudents.filter { it.id != id }.forEach {
            studentData.put(JSONObject().put("id", it.id).put("alias", it.alias).put("consent", it.guardianConsent))
        }
        val lessonData = lessonJson(existingLessons.filter { it.studentId != id })
        val complaintData = JSONArray()
        complaints().filter { it.lessonId !in removedLessonIds }.forEach {
            complaintData.put(JSONObject().put("lesson", it.lessonId).put("note", it.note))
        }
        // One editor commits all related changes atomically; unrelated students retain their records.
        check(prefs.edit().putString("students", studentData.toString())
            .putString("lessons", lessonData.toString()).putString("complaints", complaintData.toString())
            .putString("assignments", assignmentJson(assignments().filter { it.studentId != id }).toString()).commit())
    }
    fun complaints(): List<NotebookComplaint> = runCatching {
        val data = JSONArray(prefs.getString("complaints", "[]"))
        (0 until data.length()).map { i -> data.getJSONObject(i).let {
            NotebookComplaint(it.getString("lesson"), it.getString("note"))
        } }
    }.getOrDefault(emptyList())
    fun recordComplaint(lessonId: String, note: String) {
        require(lessons().any { it.id == lessonId })
        require(note.trim().length in 1..500)
        val data = JSONArray()
        (complaints().takeLast(99) + NotebookComplaint(lessonId, note.trim())).forEach {
            data.put(JSONObject().put("lesson", it.lessonId).put("note", it.note))
        }
        check(prefs.edit().putString("complaints", data.toString()).commit())
    }
    fun clear() = prefs.edit().clear().commit()
}
