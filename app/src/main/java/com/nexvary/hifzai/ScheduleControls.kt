package com.nexvary.hifzai

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.nexvary.hifzai.learning.*
import java.time.LocalDate

@Composable
internal fun ScheduleControls(corpus: QuranCorpus, partitions: QuranPartitions, store: ProgressStore,
    current: VerifiedVerse, today: Long, begin: (List<VerifiedVerse>) -> Unit) {
    var plan by remember(store) { mutableStateOf(store.schedule) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var unit by rememberSaveable { mutableStateOf(GoalUnit.VERSE) }
    var days by rememberSaveable { mutableIntStateOf(7) }
    var start by rememberSaveable { mutableStateOf("1") }
    var count by rememberSaveable { mutableStateOf("7") }
    var invalid by rememberSaveable { mutableStateOf(false) }
    fun address(id: Int) = corpus.info(id / 1000).arabicName + " • " + (id % 1000)
    OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        Text(if (expanded) "إغلاق إعداد الهدف" else "هدف حفظ بالآيات أو الصفحات أو الأجزاء")
    }
    if (expanded) {
        Text("اختَر وحدة الهدف", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        GoalUnit.entries.forEach { choice ->
            OutlinedButton(onClick = { unit = choice; invalid = false }, modifier = Modifier.fillMaxWidth()) {
                Text(choice.label + if (choice == unit) " • محدد" else "")
            }
        }
        if (unit == GoalUnit.VERSE) Text("البداية من الآية الحالية • " + address(current.id))
        else OutlinedTextField(start, { start = it.take(3); invalid = false },
            label = { Text(if (unit == GoalUnit.PAGE) "صفحة البداية" else "جزء البداية") }, singleLine = true)
        OutlinedTextField(count, { count = it.take(4); invalid = false },
            label = { Text("العدد الإجمالي • ${unit.label}") }, singleLine = true)
        listOf(1 to "يوم", 7 to "أسبوع", 30 to "٣٠ يومًا").forEach { (length, label) ->
            OutlinedButton(onClick = { days = length }, modifier = Modifier.fillMaxWidth()) {
                Text(label + if (days == length) " • المدة المحددة" else "")
            }
        }
        Text("يوزّع الهدف على الأيام بحسب عدد الآيات. يبقى جدول المراجعة مستقلًا.")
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
        }) { Text(if (plan == null) "حفظ الهدف" else "استبدال الهدف الحالي") }
        if (invalid) Text("تحقق من البداية والعدد وحدود المصحف")
    }
    plan?.let { saved ->
        var day by rememberSaveable(saved.starts, saved.firstId, saved.lastId, saved.days, today) {
            mutableIntStateOf((today - saved.starts + 1).coerceIn(1, saved.days.toLong()).toInt())
        }
        val portion = remember(saved, day, corpus) { runCatching { saved.portion(corpus, day) }.getOrNull() }
        Text("هدف ${saved.unit.label} • اليوم $day من ${saved.days} • ${LocalDate.ofEpochDay(saved.starts + day - 1)}")
        if (day > 1) OutlinedButton(onClick = { day-- }) { Text("حصة سابقة") }
        if (day < saved.days) OutlinedButton(onClick = { day++ }) { Text("حصة تالية") }
        when {
            portion == null -> Text("تعذرت قراءة الهدف المحفوظ")
            portion.isEmpty() -> Text("يوم مفتوح للمراجعة")
            else -> {
                Text("من ${address(portion.first().id)} إلى ${address(portion.last().id)}")
                Button(onClick = { begin(portion) }, modifier = Modifier.fillMaxWidth()) { Text("تدريب حصة هذا اليوم") }
            }
        }
        TextButton(onClick = { store.schedule = null; plan = null }) { Text("إزالة الهدف دون حذف التقدم") }
    }
}
