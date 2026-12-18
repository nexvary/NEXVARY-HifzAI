package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.nexvary.hifzai.learning.*

@Composable
internal fun StartHere(store: ProgressStore, plan: () -> Unit, practice: () -> Unit) {
    var visible by remember { mutableStateOf(!store.introduced) }
    if (!visible) return
    var english by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    fun done() { store.introduced = true; visible = false }
    val tips = if (english) listOf(
        "Read the verse. Hide it in stages, then recite from memory.",
        "Hints and reveals count as assistance. Your self-rating schedules reviews. It cannot certify mastery.",
        "Set a portion for 1, 7 or 30 days. Practice works offline without a microphone."
    ) else listOf(
        "اقرأ الآية، ثم أخفِ كلماتها بالتدريج حتى تسمّع من ذاكرتك.",
        "التلميح والكشف مساعدة. تقييمك الذاتي يحدد موعد المراجعة ولا يثبت الإتقان.",
        "حدّد حصة ليوم أو ٧ أو ٣٠ يومًا. يمكنك التدريب دون إنترنت أو ميكروفون."
    )
    StudyLanguage(english) {
        Card(Modifier.fillMaxWidth().semantics { isTraversalGroup = true }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text((if (english) "Getting started" else "خطوات البداية") + " • ${step + 1}/3",
                    Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                Text(tips[step], Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                if (step < 2) Button(onClick = { step++ }) { Text(if (english) "Next tip" else "النصيحة التالية") }
                else {
                    Button(onClick = { done(); plan() }) { Text(if (english) "Choose a goal" else "اختيار هدف الحفظ") }
                    OutlinedButton(onClick = { done(); practice() }) { Text(if (english) "Practice now" else "ابدأ التدريب الآن") }
                }
                Row {
                    TextButton(onClick = { english = !english }) { Text(if (english) "العربية" else "English") }
                    TextButton(onClick = ::done) { Text(if (english) "Dismiss guide" else "إخفاء الدليل") }
                }
            }
        }
    }
}

@Composable
internal fun TodayPortion(schedule: StudySchedule, corpus: QuranCorpus, today: Long, work: DailyWork,
                          start: (List<VerifiedVerse>) -> Unit, manage: () -> Unit) {
    val offset = today - schedule.starts
    val portion = remember(schedule, today, corpus) {
        if (offset in 0L until schedule.days.toLong())
            runCatching { schedule.portion(corpus, offset.toInt() + 1) }.getOrNull() else null
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("حصة الهدف المحفوظ", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            when {
                offset < 0 -> Text("لم يبدأ الهدف بعد")
                offset >= schedule.days -> Text("انتهت مدة الخطة. يمكنك العودة إلى الحصص أو اختيار هدف جديد.")
                portion == null -> Text("تعذر تحديد الحصة")
                portion.isEmpty() -> Text("هذا اليوم متاح للمراجعة")
                else -> {
                    val graded = work.allVerseIds
                    val count = portion.count { it.id in graded }
                    Text("اليوم ${offset + 1} من ${schedule.days} • قيّمت اليوم $count من ${portion.size} آية")
                    LinearProgressIndicator(progress = { count.toFloat() / portion.size }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { start(portion) }) { Text("افتح حصة الهدف") }
                }
            }
            OutlinedButton(onClick = manage) { Text("إدارة الحصص") }
        }
    }
}

/** Scope direction to translated controls without altering any verse string. */
@Composable
internal fun StudyLanguage(english: Boolean, content: @Composable () -> Unit) {
    val layout = if (english) LayoutDirection.Ltr else LayoutDirection.Rtl
    val direction = if (english) TextDirection.Ltr else TextDirection.Rtl
    CompositionLocalProvider(LocalLayoutDirection provides layout) {
        ProvideTextStyle(LocalTextStyle.current.copy(textDirection = direction), content)
    }
}
