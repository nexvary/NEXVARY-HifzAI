package com.nexvary.hifzai

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.nexvary.hifzai.learning.*
import java.time.LocalDate

@Composable
internal fun PracticeInsights(corpus: QuranCorpus, partitions: QuranPartitions?,
    cards: Map<Int, ReviewCard>, memories: Map<Int, MemoryFingerprint>,
    history: List<RecallObservation>, today: Long, goal: LearningGoal, train: (VerifiedVerse) -> Unit) {
    var show by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { show = !show }, modifier = Modifier.fillMaxWidth()) {
        Text(if (show) "إغلاق التقويم والخريطة" else "تقويم التدريب وخريطة التقدم")
    }
    if (!show) return
    val days = remember(history, today, cards) { PracticeCalendar.days(history, cards.values, today) }
    val past = days.filter { it.day <= today }
    val count = past.sumOf { it.attempts }
    val hints = past.sumOf { it.hints }
    Text("محاولات بتلميح خلال ٣٠ يومًا", style = MaterialTheme.typography.titleMedium)
    Text(if (count == 0) "لا توجد محاولات محفوظة" else "$hints من $count • ${100L * hints / count}%")
    Text("قد يجتمع التلميح والكشف في المحاولة نفسها. تشمل مستحقات اليوم المراجعات المتأخرة.")
    var offset by rememberSaveable { mutableIntStateOf(0) }
    val day = days[29 + offset]
    Text("تاريخ التدريب • ${LocalDate.ofEpochDay(day.day)}", style = MaterialTheme.typography.titleMedium)
    if (offset <= 0) Text("محاولات ${day.attempts} • مستقل ${day.independent} • بتلميح ${day.hints} • كشف ${day.reveals}")
    if (offset >= 0) Text("مراجعات مستحقة حسب الجدول الحالي • ${day.due}")
    OutlinedButton(onClick = { offset-- }, enabled = offset > -29, modifier = Modifier.fillMaxWidth()) { Text("اليوم السابق") }
    OutlinedButton(onClick = { offset++ }, enabled = offset < 29, modifier = Modifier.fillMaxWidth()) { Text("اليوم التالي") }
    if (offset != 0) TextButton(onClick = { offset = 0 }) { Text("العودة إلى اليوم") }

    Text("حدود الخطة من اليوم", style = MaterialTheme.typography.titleMedium)
    for (length in listOf(7, 30)) {
        val (fresh, reviews) = PracticeCalendar.capacity(goal, length)
        val scheduled = days.filter { it.day in today until today + length }.sumOf { it.due }
        Text("خلال $length يومًا • حتى $fresh آية جديدة و$reviews مراجعة • المستحق حاليًا $scheduled")
    }
    Text("تقدير مبني على هدفك اليومي. قد تتغير المواعيد بعد كل تقييم.")

    var byJuz by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    val juz = byJuz && partitions != null
    val groups = if (juz) partitions!!.ofKind(PartitionKind.JUZ) else emptyList()
    val total = if (juz) groups.size else corpus.surahs.size
    Text("آيات تدربت عليها من مجموع الآيات", style = MaterialTheme.typography.titleMedium)
    if (partitions != null) OutlinedButton(onClick = { byJuz = !byJuz; page = 0 },
        modifier = Modifier.fillMaxWidth()) { Text(if (juz) "عرض السور" else "عرض الأجزاء") }
    for (i in page * 6 until minOf(total, page * 6 + 6)) {
        val verses = if (juz) partitions!!.verses(groups[i], corpus) else corpus.chapter(i + 1)
        val name = if (juz) "الجزء ${i + 1}" else corpus.info(i + 1).arabicName
        val studied = verses.count { (memories[it.id]?.attempts ?: 0) > 0 }
        Text("$name • $studied من ${verses.size}")
    }
    if (page > 0) OutlinedButton(onClick = { page-- }) { Text("المجموعة السابقة") }
    if ((page + 1) * 6 < total) OutlinedButton(onClick = { page++ }) { Text("المجموعة التالية") }

    val weak = remember(history, corpus) {
        corpus.verses.filter { (memories[it.id]?.similarityMisses ?: 0) > 0 }
            .sortedByDescending { memories[it.id]?.similarityMisses }.take(3)
    }
    if (weak.isNotEmpty()) Text("أكثر المواضع التي سجّلت فيها تعثرًا بسبب التشابه")
    for (verse in weak) {
        OutlinedButton(onClick = { train(verse) }, modifier = Modifier.fillMaxWidth()) {
            Text("تدريب ${corpus.info(verse.chapter).arabicName} • الآية ${verse.verse} • ${memories[verse.id]?.similarityMisses} تعثر")
        }
    }
}
