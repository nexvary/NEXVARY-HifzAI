package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexvary.hifzai.learning.*

@Composable
internal fun RangePracticeScreen(
    corpus: QuranCorpus, verses: List<VerifiedVerse>, store: ProgressStore,
    cards: Map<Int, ReviewCard>, partitions: QuranPartitions?, focused: Boolean = false,
    record: (VerifiedVerse, RecallGrade, Int, Boolean, Boolean) -> Unit, finish: () -> Unit
) {
    if (verses.isEmpty()) { Text("تعذر تحميل نطاق الحفظ"); return }
    val saved = remember(verses) { store.session()?.takeIf {
        it.rangeStart == verses.first().id && it.rangeEnd == verses.last().id
    } }
    var index by rememberSaveable(verses.first().id, verses.last().id) {
        mutableIntStateOf(saved?.let { s -> verses.indexOfFirst { it.chapter == s.chapter && it.verse == s.ayah } }?.coerceAtLeast(0) ?: 0)
    }
    var stage by rememberSaveable(verses.first().id, verses.last().id) { mutableStateOf(saved?.stage ?: PracticeKind.READ) }
    var hints by rememberSaveable { mutableIntStateOf(saved?.hints ?: 0) }
    var exposed by rememberSaveable { mutableStateOf(saved?.exposed ?: false) }
    var reveal by remember { mutableStateOf(false) }
    var typed by remember { mutableStateOf("") }
    val context = LocalContext.current
    DisposableEffect(context) {
        val activity = context as? ComponentActivity
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) typed = "" }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }
    val verse = verses[index]
    fun next() {
        if (index == verses.lastIndex) { store.clearSession(); finish() }
        else { index++; stage = PracticeKind.READ; hints = 0; exposed = false; reveal = false; typed = "" }
    }
    LaunchedEffect(index, stage, hints, exposed) {
        store.saveSession(PracticeSession(verse.chapter, verse.verse, stage, hints, exposed,
            DifficultyTag.NONE, verses.first().id, verses.last().id))
    }
    Text("جلسة حفظ النطاق", style = MaterialTheme.typography.headlineSmall)
    Text("سورة " + corpus.info(verse.chapter).arabicName + " • الآية " + verse.verse +
        " • " + (index+1) + " من " + verses.size + " في النطاق")
    if (!focused) Text("تعبر الجلسة السور عند الحاجة وتتوقف عند نهاية الجزء أو الصفحة؛ النص الأصلي لا يتغير.")
    var sample by remember(verses) { mutableStateOf(emptyList<Int>()) }
    var recovery by remember(verses) { mutableStateOf(false) }
    if (sample.isNotEmpty()) {
        var at by remember { mutableIntStateOf(0) }
        var cue by remember(at) { mutableStateOf(false) }
        var shown by remember(at) { mutableStateOf(false) }
        val prompt = verses[sample[at]]
        Text(if (recovery) "استدراك بلا درجات • ${at + 1} من ${sample.size}"
            else "اختبار بلا درجات • ${at + 1} من ${sample.size}")
        Text("استرجع من سورة ${corpus.info(prompt.chapter).arabicName} الآية ${prompt.verse}")
        if (shown) CanonicalQuranText(corpus, prompt)
        else {
            val opening = completionCue(corpus.ayahText(prompt))
            if (cue && opening != null) Text(opening, fontFamily = quranTypeface, fontSize = 24.sp)
            else if (opening != null) OutlinedButton(onClick = {
                if (prompt.id == verse.id) exposed = true
                cue = true
            }) { Text("أكمل الآية من أول كلمة") }
            OutlinedButton(onClick = {
                if (prompt.id == verse.id) exposed = true
                shown = true
            }) { Text("أنهيت المحاولة • اعرض الآية للمراجعة") }
        }
        if (shown) OutlinedButton(onClick = { shown = false; cue = false }) {
            Text("أعد تسميع هذا الموضع")
        }
        if (at < sample.lastIndex) Button(onClick = { at++ }) { Text("الموضع التالي") }
        OutlinedButton(onClick = { sample = emptyList() }) { Text("العودة إلى جلسة النطاق") }
        return
    }
    if (stage == PracticeKind.BRIDGE) {
        val nextCue = BridgeTrainer.headOfNext(verses, index, textForExercise = corpus::ayahText)
        var reverse by rememberSaveable(verse.id) { mutableStateOf(false) }
        if (nextCue != null) OutlinedButton(onClick = { reverse = !reverse }) {
            Text(if (reverse) "الربط بالسابق" else "الربط بالتالي")
        }
        if (reverse && nextCue != null) {
            Text("استرجع ما يسبق هذه البداية")
            Text(nextCue, fontFamily = quranTypeface, fontSize = 23.sp, lineHeight = 44.sp)
        } else BridgeTrainer.tailOfPrevious(verses, index, textForExercise = corpus::ayahText)?.let { tail ->
            Text("تلميح الربط من السابق:")
            Text(tail, fontFamily = quranTypeface, fontSize = 23.sp, lineHeight = 44.sp)
        } ?: Text("لا نربط آيتين من سورتين مختلفتين؛ استرجع الآية الحالية وحدها")
    }
    val fraction = RecallLadder.concealment(stage, hints, reveal)
    Card {
        if (stage == PracticeKind.READ) Box(Modifier.padding(20.dp)) { CanonicalQuranText(corpus, verse) }
        else Text(if (fraction == 1f) "الآية مخفية • استرجعها من ذاكرتك" else if (hints > 0 && !reveal) VerseMask.edgeHint(corpus.ayahText(verse), hints, stage, verse.id)
            else VerseMask.display(corpus.ayahText(verse), fraction, verse.id),
            fontFamily = if (fraction == 1f) null else quranTypeface,
            fontSize = if (fraction == 1f) 20.sp else 29.sp, lineHeight = 52.sp,
            modifier = Modifier.fillMaxWidth().padding(20.dp))
    }
    if (stage != PracticeKind.READ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { hints++ }, enabled = hints < 2, modifier = Modifier.weight(1f)) { Text("تلميح للنطاق") }
            OutlinedButton(onClick = { if (!reveal) exposed = true; reveal = !reveal }, modifier = Modifier.weight(1f)) {
                Text(if (reveal) "أخفِ الإجابة" else "اكشف آية النطاق")
            }
        }
    }
    if (stage == PracticeKind.RECALL || stage == PracticeKind.BRIDGE) {
        if (!focused) OutlinedTextField(value = typed, onValueChange = { typed = it.take(1800) },
            label = { Text("إجابة كتابية اختيارية لا تُحفظ") }, modifier = Modifier.fillMaxWidth())
        Text("تقييم ذاتي؛ لا تصحيح تجويد أو مخارج")
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(RecallGrade.AGAIN to "نسيت", RecallGrade.HARD to "صعب", RecallGrade.GOOD to "جيد", RecallGrade.EASY to "سهل").forEach { (grade,label) ->
                OutlinedButton(onClick = { record(verse, grade, hints, exposed, stage == PracticeKind.BRIDGE)
                    if (grade == RecallGrade.AGAIN) { stage = PracticeKind.READ; hints = 0; exposed = false; reveal = false; typed = "" }
                    else next() }, modifier = Modifier.weight(1f)) { Text(label) }
            }
        }
        if (stage == PracticeKind.RECALL) OutlinedButton(onClick = { stage = PracticeKind.BRIDGE }) { Text("اربط داخل النطاق") }
    } else Button(onClick = { stage = RecallLadder.next(stage); reveal = false }, modifier = Modifier.fillMaxWidth()) {
        Text("تابع سُلّم حفظ النطاق")
    }
    OutlinedButton(onClick = { next() }, modifier = Modifier.fillMaxWidth()) { Text("تجاوز دون تسجيل تقييم") }
    if (verses.size > 1) OutlinedButton(onClick = {
        recovery = false
        sample = drillPositions(verses.size)
    }, modifier = Modifier.fillMaxWidth()) { Text("اختبار عشوائي بلا درجات • حتى خمسة مواضع") }
    if (!focused) {
        val missed = recoveryPositions(verses, cards)
        if (missed.isNotEmpty()) OutlinedButton(onClick = {
            recovery = true
            sample = missed
        }, modifier = Modifier.fillMaxWidth()) { Text("استدراك الآيات المتعثرة • ${missed.size}") }
        val across = pageContinuation(verse,
            partitions?.ofKind(PartitionKind.PAGE)?.any { it.lastId == verse.id } == true,
            corpus.find(verse.chapter, verse.verse + 1))
        if (across != null) {
            var challenge by remember(verse.id) { mutableIntStateOf(0) }
            if (challenge > 0) Text("استرجع أول آية من الصفحة التالية دون تسجيل تقييم")
            if (challenge == 2) CanonicalQuranText(corpus, across)
            OutlinedButton(onClick = { challenge = (challenge + 1) % 3 }) {
                Text(when (challenge) {
                    0 -> "تدريب وصل الصفحتين"
                    1 -> "أنهيت الوصل • راجع الآية التالية"
                    else -> "أغلق تدريب الوصل"
                })
            }
        }
    }
    if (!focused) Text("التلميح والكشف يظلان مساعدة للمحاولة. التسجيل الصوتي الذاتي متاح في جلسة الآية؛ جلسة النطاق لا تطلب الميكروفون.")
}
