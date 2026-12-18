package com.nexvary.hifzai

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.nexvary.hifzai.learning.*
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ScheduleControls(corpus: QuranCorpus, partitions: QuranPartitions, store: ProgressStore,
    current: VerifiedVerse, today: Long, begin: (List<VerifiedVerse>) -> Unit) {
    var english by rememberSaveable { mutableStateOf(false) }
    fun label(ar: String, en: String) = if (english) en else ar
    fun title(choice: GoalUnit) = if (english) when (choice) {
        GoalUnit.VERSE -> "Verses"
        GoalUnit.PAGE -> "Pages"
        GoalUnit.JUZ -> "Juz"
    } else choice.label
    var plan by remember(store) { mutableStateOf(store.schedule) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var unit by rememberSaveable { mutableStateOf(GoalUnit.VERSE) }
    var days by rememberSaveable { mutableIntStateOf(7) }
    var start by rememberSaveable { mutableStateOf("1") }
    var count by rememberSaveable { mutableStateOf("7") }
    var invalid by rememberSaveable { mutableStateOf(false) }
    fun address(id: Int) = corpus.info(id / 1000).arabicName + " • " + (id % 1000)
    StudyLanguage(english) {
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
            Text(if (expanded) label("إغلاق إعداد الهدف", "Close goal editor") else label("هدف حفظ بالآيات أو الصفحات أو الأجزاء", "Set a goal by verses, pages or juz"))
        }
        if (expanded || plan != null) TextButton(onClick = { english = !english }) {
            Text(if (english) "العربية" else "English")
        }
        if (expanded) {
            Text(label("اختَر وحدة الهدف", "Choose a unit"), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            GoalUnit.entries.forEach { choice ->
                OutlinedButton(onClick = { unit = choice; invalid = false }, modifier = Modifier.fillMaxWidth().semantics { selected = choice == unit }) {
                    Text(title(choice) + if (choice == unit) label(" • محدد", " • Selected") else "")
                }
            }
            if (unit == GoalUnit.VERSE) Text(label("البداية من الآية الحالية • ", "Start at the current verse • ") + address(current.id))
            else OutlinedTextField(start, { start = it.take(3); invalid = false },
                label = { Text(if (unit == GoalUnit.PAGE) label("صفحة البداية", "First page") else label("جزء البداية", "First juz")) }, singleLine = true)
            OutlinedTextField(count, { count = it.take(4); invalid = false },
                label = { Text(label("العدد الإجمالي • ${unit.label}", "Total • ${title(unit)}")) }, singleLine = true)
            listOf(1 to label("يوم", "One day"), 7 to label("أسبوع", "One week"), 30 to label("٣٠ يومًا", "30 days")).forEach { (length, duration) ->
                OutlinedButton(onClick = { days = length }, modifier = Modifier.fillMaxWidth().semantics { selected = days == length }) {
                    Text(duration + if (days == length) label(" • المدة المحددة", " • Selected duration") else "")
                }
            }
            Text(label("يوزّع الهدف على الأيام بحسب عدد الآيات. يبقى جدول المراجعة مستقلًا.", "Verses are split across days. Reviews keep their own schedule."))
            Button(onClick = {
                val candidate = runCatching {
                    StudySchedule.create(corpus, partitions, unit,
                        if (unit == GoalUnit.VERSE) current.id else start.trim().toInt(), count.trim().toInt(), today, days)
                }.getOrNull()
                invalid = candidate == null
                if (candidate != null) {
                    plan = candidate
                    store.schedule = candidate
                    expanded = false
                }
            }) { Text(if (plan == null) label("حفظ الهدف", "Save goal") else label("استبدال الهدف الحالي", "Replace current goal")) }
            if (invalid) Text(label("تحقق من البداية والعدد وحدود المصحف", "Check your start, total and Quran boundaries"))
        }
        plan?.let { saved ->
            var day by rememberSaveable(saved.starts, saved.firstId, saved.lastId, saved.days, today) {
                mutableIntStateOf((today - saved.starts + 1).coerceIn(1, saved.days.toLong()).toInt())
            }
            val portion = remember(saved, day, corpus) { runCatching { saved.portion(corpus, day) }.getOrNull() }
            Text(label("هدف ${saved.unit.label} • اليوم $day من ${saved.days} • ${LocalDate.ofEpochDay(saved.starts + day - 1)}", "${title(saved.unit)} • Day $day of ${saved.days} • ${LocalDate.ofEpochDay(saved.starts + day - 1)}"))
            if (day > 1) OutlinedButton(onClick = { day-- }) { Text(label("حصة سابقة", "Previous portion")) }
            if (day < saved.days) OutlinedButton(onClick = { day++ }) { Text(label("حصة تالية", "Next portion")) }
            when {
                portion == null -> Text(label("تعذرت قراءة الهدف المحفوظ", "Unable to read the saved goal"))
                portion.isEmpty() -> Text(label("يوم مفتوح للمراجعة", "Free day for review"))
                else -> {
                    Text(label("من ${address(portion.first().id)} إلى ${address(portion.last().id)}", "From ${address(portion.first().id)} to ${address(portion.last().id)}"))
                    Button(onClick = { begin(portion) }, modifier = Modifier.fillMaxWidth()) { Text(label("تدريب حصة هذا اليوم", "Practice this portion")) }
                }
            }
            var showCoverage by rememberSaveable(saved.firstId, saved.lastId, saved.starts, saved.days) {
                mutableStateOf(false)
            }
            OutlinedButton(onClick = { showCoverage = !showCoverage }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showCoverage) label("إغلاق ملخص الهدف", "Hide goal summary")
                    else label("ملخص الهدف واستدراك الفائت", "Goal summary and catch-up"))
            }
            if (showCoverage && portion != null) {
                val coverage by produceState<GoalCoverage?>(null, saved, today, corpus) {
                    value = withContext(Dispatchers.IO) {
                        GoalCoverage.measure(saved, corpus, today, store.retainedHistories(corpus, saved))
                    }
                }
                val summary = coverage
                if (summary == null) Text(label("جارٍ حساب التقدم…", "Calculating progress…"))
                else {
                    Text(label("آيات قُيّمت ${summary.attempted} من ${summary.size}", "Assessed verses ${summary.attempted} of ${summary.size}"),
                        Modifier.semantics { heading() })
                    Text(label("نجاح مستقل ${summary.independent} • متأخر ${summary.overdue}",
                        "Independent success ${summary.independent} • Overdue ${summary.overdue}"))
                    Text(label("نحسب التسميع والربط من يوم البداية حتى اليوم، بما فيه الاستدراك. الاستقلال نجاح ذاتي في تسميع حر دون مساعدة. قد تخرج المحاولات القديمة من آخر ٣٠ محاولة لكل آية.",
                        "Counts recall and linking since the start date, including late work. Independent success means unaided self-rated recall. Only the last 30 attempts per verse are available."))
                    val gap = summary.catchUp
                    if (gap.isNotEmpty()) {
                        Text(label("أول نطاق فائت", "First overdue range") + " • " +
                            address(gap.first().id) + " – " + address(gap.last().id))
                        Button(onClick = { begin(gap) }) { Text(label("استدرك هذا النطاق", "Practise this range")) }
                    }
                }
            }
            TextButton(onClick = { store.schedule = null; plan = null }) { Text(label("إزالة الهدف دون حذف التقدم", "Remove goal and keep progress")) }
        }
    }
}
