package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.nexvary.hifzai.learning.*

@Composable
internal fun FollowUpPanel(summary: RecallFollowUp, corpus: QuranCorpus, train: (VerifiedVerse) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        Text(if (expanded) "إغلاق متابعة الاسترجاع" else "متابعة الاسترجاع ونقاط الضعف")
    }
    if (!expanded) return
    Text("الاسترجاع بعد يوم وأسبوع وأسبوعين", Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium)
    Text("لكل آية نأخذ أول تسميع حر محفوظ في اليوم. نبدأ من أول نجاح ذاتي مستقل، ثم نبحث في اليوم المحدد بالضبط. لا يُحسب الغياب نسيانًا.")
    summary.checkpoints.forEach { point ->
        Card(Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                Text("بعد ${point.days} يوم • " + (point.percent?.let { "$it%" } ?: "لا قياس"))
                Text("استرجاع مستقل ${point.independent} من ${point.observed} • بلا محاولة ${point.missing}")
            }
        }
    }
    Text("هذا وصف لآخر ٣٠ محاولة لكل آية. قد تتغير نقطة البداية مع خروج سجلات قديمة. النتائج ذاتية وغير معتمدة.")
    var periods by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { periods = !periods }, modifier = Modifier.fillMaxWidth()) {
        Text(if (periods) "إخفاء الأشهر" else "متابعة ٣٠ و٦٠ و٩٠ يومًا")
    }
    if (periods) {
        Text("مجموعة شهر أول نجاح محفوظ", Modifier.semantics { heading() })
        Text("كل آية تنتمي إلى شهر واحد ضمن السجل المتاح. تُحسب أول محاولة تسميع حر في يوم القياس فقط.")
        var position by rememberSaveable { mutableIntStateOf(0) }
        val i = position.coerceIn(0, summary.cohorts.lastIndex.coerceAtLeast(0))
        val group = summary.cohorts.getOrNull(i)
        if (group == null) Text("لا يوجد نجاح مستقل محفوظ بعد")
        else {
            Text("شهر ${group.month} • ${group.size} آية")
            group.points.forEach { p ->
                Text("بعد ${p.days} يومًا • " + (p.percent?.let { "$it%" } ?: "لا قياس"))
                Text("مستقل ${p.independent} من ${p.observed} • غائب ${p.missing} • لم يحن الموعد ${group.size - p.eligible}")
            }
            if (i > 0) OutlinedButton(onClick = { position = i - 1 }) { Text("شهر أحدث") }
            if (i < summary.cohorts.lastIndex) OutlinedButton(onClick = { position = i + 1 }) { Text("شهر أقدم") }
        }
    }
    fun find(id: Int) = corpus.find(id / 1000, id % 1000)
    @Composable fun drill(verse: VerifiedVerse) {
        OutlinedButton(onClick = { train(verse) }, modifier = Modifier.fillMaxWidth()) {
            Text("تسميع حر • " + corpus.info(verse.chapter).arabicName + " • " + verse.verse)
        }
    }
    val due = summary.dueToday.mapNotNull(::find)
    if (due.isNotEmpty()) {
        Text("موعد قياس اليوم • ${due.size}")
        var offset by rememberSaveable { mutableIntStateOf(0) }
        val first = offset.coerceIn(0, (due.lastIndex / 5) * 5)
        due.drop(first).take(5).forEach { drill(it) }
        if (first > 0) TextButton(onClick = { offset = first - 5 }) { Text("قياسات سابقة") }
        if (first + 5 < due.size) TextButton(onClick = { offset = first + 5 }) { Text("قياسات تالية") }
    }
    Text("تعثر متكرر", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    Text("يومان أو أكثر من آخر خمسة أيام تسميع للآية، مع تعثر مرة على الأقل في آخر يومين. يشمل التلميح والكشف.")
    if (summary.targets.isEmpty()) Text("لا توجد مواضع متكررة في السجل المتاح")
    var page by rememberSaveable { mutableIntStateOf(0) }
    val start = minOf(page * 5, ((summary.targets.size - 1) / 5) * 5)
    summary.targets.drop(start).take(5).forEach { target ->
        find(target.id)?.let { verse ->
            val advice = when (target.difficulty) {
                DifficultyTag.TRANSITION -> "تدرّب على الربط"
                DifficultyTag.WORDS -> "راجع الكلمات التي توقفت عندها"
                DifficultyTag.SIMILAR_VERSE -> "قارن بالمتشابهات اللفظية"
                else -> "أعد المحاولة بعد استراحة"
            }
            Text("تعثر ${target.difficultDays} من ${target.observedDays} أيام • $advice")
            drill(verse)
        }
    }
    if (start > 0) TextButton(onClick = { page = start / 5 - 1 }) { Text("مواضع سابقة") }
    if (start + 5 < summary.targets.size) TextButton(onClick = { page = start / 5 + 1 }) { Text("مواضع تالية") }
}
