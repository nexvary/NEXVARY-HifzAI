package com.nexvary.hifzai

import android.Manifest
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.nexvary.hifzai.learning.draftRange
import com.nexvary.hifzai.learning.ChapterLocator
import com.nexvary.hifzai.learning.QuranSearchIndex
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nexvary.hifzai.learning.LocalTranscription
import com.nexvary.hifzai.learning.LexicalAligner
import com.nexvary.hifzai.learning.QuranCorpus
import com.nexvary.hifzai.learning.VerifiedVerse
import com.nexvary.hifzai.learning.WordEditKind

@Composable
internal fun LocalTranscriptionScreen(corpus: QuranCorpus, reference: VerifiedVerse?) {
    val context = LocalContext.current
    var state by remember { mutableStateOf<LocalTranscription.State>(LocalTranscription.State.Idle) }
    val engine = remember(context) { LocalTranscription(context) { state = it } }
    var longCapture by remember { mutableStateOf(false) }
    var continuous by remember { mutableStateOf(false) }
    var start by rememberSaveable { mutableStateOf("") }
    var end by rememberSaveable { mutableStateOf("") }
    val chapter = reference?.chapter ?: QuranSearchIndex.address(start)?.let { (c, v) ->
        corpus.find(c, v)?.chapter
    }
    var pending by remember { mutableStateOf(false) }
    fun begin() {
        if (continuous) {
            val c = chapter ?: return
            engine.start(follow = { ChapterLocator(corpus.chapter(c), corpus::ayahText) })
        } else engine.start(longCapture)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (pending) {
            pending = false
            if (granted) begin() else state = LocalTranscription.State.Unable("لم يُمنح إذن الميكروفون")
        }
    }
    DisposableEffect(engine,context) {
        val activity = context as? ComponentActivity
        val observer = LifecycleEventObserver { _, event -> if (event==Lifecycle.Event.ON_STOP) {
            pending = false; engine.cancel(); state = LocalTranscription.State.Idle
        } }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer); engine.close() }
    }
    Text("تفريغ صوتي محلي تجريبي", style=MaterialTheme.typography.headlineSmall)
    val editable = !pending && (state == LocalTranscription.State.Idle || state is LocalTranscription.State.Unable)
    if (editable) OutlinedButton(onClick = { continuous = !continuous }, modifier = Modifier.fillMaxWidth()) {
        Text(if (continuous) "العودة إلى التفريغ القصير" else "متابعة مستمرة داخل السورة")
    }
    val targets = remember(reference, start, end, corpus) {
        if (reference != null) listOf(reference)
        else if (start.isBlank() && end.isBlank()) emptyList()
        else draftRange(start, end, corpus::find)
    }
    if (reference == null && editable) {
        if (continuous) Text("أدخل مرجع آية لاختيار سورتها، ثم ابدأ من أي موضع فيها.")
        else Text("للمقارنة اختر حتى ثلاث آيات متتابعة من سورة واحدة. اترك الحقلين فارغين للتفريغ الحر.")
        OutlinedTextField(start, { start = it.take(16) }, singleLine = true,
            label = { Text("البداية، مثال ٢:١") })
        if (!continuous) OutlinedTextField(end, { end = it.take(16) }, singleLine = true,
            label = { Text("النهاية، اختياري مثل ٢:٣") })
        if (continuous && start.isNotBlank() && chapter == null) Text("تحقق من رقم السورة والآية.")
        if (!continuous && targets == null) Text("تحقق من السورة وترتيب الآيات وحدّ الثلاث آيات.")
    }
    if (!continuous && reference == null && !targets.isNullOrEmpty()) {
        Text("نطاق المقارنة • ${corpus.info(targets.first().chapter).arabicName} من ${targets.first().verse} إلى ${targets.last().verse}")
    }
    if (reference != null) Text("الآية المتوقعة: ${corpus.info(reference.chapter).arabicName} • ${reference.verse}")
    if (continuous) {
        chapter?.let { Text("سورة ${corpus.info(it).arabicName} • متابعة محلية بلا حد زمني ثابت") }
        Text("يظهر موضع تقريبي بعد معالجة مقاطع من ٨ إلى ١٦ ثانية. تظل الكلمات مخفية، ولا تُسجّل درجة.")
    } else Text("المعالجة على هاتفك بنموذج Whisper Tiny، دون خادم. أوقف التسجيل بنفسك قبل حد ${if (longCapture) 55 else 30} ثانية. بلوغ الحد يلغي المقارنة.")
    Text("غير قادر على التأكد من صحة التسميع: لم تُقَس دقة هذا النموذج للقرآن بشكل مستقل. لا درجات آلية أو حكم تجويد أو تعديل للمصحف.", color=MaterialTheme.colorScheme.primary)
    when (val value = state) {
        LocalTranscription.State.Preparing -> {
            Text("جارٍ تجهيز الميكروفون المحلي…")
            LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
        }
        is LocalTranscription.State.Following -> {
            val result = value.update
            val position = result.position
            Text(if (result.finished) "انتهت المتابعة" else "الميكروفون يعمل • متابعة مستمرة")
            if (!result.finished) Button(onClick = {
                state = LocalTranscription.State.Processing()
                engine.finishCapture()
            }, modifier = Modifier.fillMaxWidth()) { Text("أوقف المتابعة") }
            Text(if (position == null) result.notice else
                "آخر موضع محتمل • الآية ${position.verse}، الكلمة ${position.word} بعد التطبيع • ${result.notice}",
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Text("نهاية المقطع عند ${result.seconds} ثانية • معالجة ${result.elapsedMs} مللي ثانية")
            if (result.gaps != 0L) Text("تعذّرت متابعة ${result.gaps} مقاطع بسبب بطء المعالجة.")
            if (result.finished) OutlinedButton(onClick = { state = LocalTranscription.State.Idle }) {
                Text("محاولة أخرى")
            }
        }
        LocalTranscription.State.Recording -> {
            Text("الميكروفون يعمل الآن • الصوت في الذاكرة المؤقتة فقط", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Button(onClick={ engine.finishCapture(); state=LocalTranscription.State.Processing() },modifier=Modifier.fillMaxWidth()) { Text("أوقف التسجيل وافرغ محليًا") }
        }
        is LocalTranscription.State.Processing -> {
            Text("جارٍ تجهيز النموذج والتفريغ على الجهاز…")
            Text("المقطع ${value.part} من ${value.total} • مهلة كل مقطع دقيقة واحدة. يمكنك الإلغاء في أي وقت.")
            LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
        }
        is LocalTranscription.State.Draft -> {
            Text("مسودة آلية قد تخطئ أو تضيف كلامًا لم يُنطق • ليست نصًا قرآنيًا معتمدًا")
            Text(value.text, fontFamily=FontFamily.SansSerif)
            value.signal?.let { signal ->
                Text("نشاط صوتي تقريبي من ${signal.startMs} إلى ${signal.endMs} مللي ثانية. فترات هدوء داخلية لثانيتين فأكثر: ${signal.quietGaps}. قد يشمل ضوضاء ولا يقيّم القراءة.")
            }
            Text("زمن تجهيز النموذج والتفريغ على هذا الجهاز: ${value.processingMillis} مللي ثانية")
            if (!targets.isNullOrEmpty()) key(value) {
                DraftWordReview(targets.joinToString(" ", transform = corpus::ayahText), value.text, targets.size > 1)
                if (targets.size > 1) targets.forEach { target ->
                    OutlinedButton(onClick = {
                        engine.cancel()
                        state = LocalTranscription.State.Idle
                        start = "${target.chapter}:${target.verse}"
                        end = ""
                    }) { Text("امحُ المسودة وتدرّب على الآية ${target.verse} وحدها") }
                }
            }
            if (reference != null) key(value) {
                AskTeacher(remember(context) { com.nexvary.hifzai.learning.ProgressStore(context) }, corpus, reference)
            }
        }
        is LocalTranscription.State.Unable -> Text(value.reason)
        else -> Text("لا تسجيل ولا تفريغ محفوظ في هذه الصفحة.")
    }
    val busy = pending || state is LocalTranscription.State.Following || state == LocalTranscription.State.Preparing || state == LocalTranscription.State.Recording || state is LocalTranscription.State.Processing
    if (!busy && !continuous) {
        OutlinedButton(onClick = { longCapture = !longCapture }) {
            Text(if (longCapture) "العودة إلى ٣٠ ثانية" else "تسجيل أطول • حتى ٥٥ ثانية")
        }
        if (longCapture) Text("للتسجيل فوق ٣٠ ثانية، اترك وقفة هادئة نصف ثانية قرب الثانية ٢٧ لفصل المقطعين.")
    }
    if (!busy) Button(enabled = if (continuous) chapter != null else targets != null, onClick={
        state=LocalTranscription.State.Idle
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) begin()
        else { pending = true; permission.launch(Manifest.permission.RECORD_AUDIO) }
    },modifier=Modifier.fillMaxWidth()) { Text(if (continuous) "ابدأ المتابعة المستمرة" else "ابدأ تسميعًا محليًا تجريبيًا") }
    OutlinedButton(onClick={ pending = false; engine.cancel(); state=LocalTranscription.State.Idle },modifier=Modifier.fillMaxWidth()) { Text("إلغاء ومحو المسودة") }
    Text("المغادرة أو الخلفية توقف الجلسة وتمحو مسودتها. لا يُحفظ الصوت على القرص ولا تُحفظ النتيجة في تقدمك. لا تستخدم مسودة المحرك لتصحيح المصحف؛ ارجع للنص الأصلي.")
}

@Composable
internal fun DraftWordReview(reference: String, draft: String, multiple: Boolean = false) {
    var show by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { show = !show }, modifier = Modifier.fillMaxWidth()) {
        Text(if (show) "إخفاء مواضع المراجعة" else "عرض مواضع المراجعة المحتملة")
    }
    if (!show) {
        Text("العرض اختياري لهذه المسودة وحدها. يمكنك إخفاؤه أو محو المسودة، ولا تُحفظ المقارنة.")
        return
    }

    val comparison = remember(reference, draft) { LexicalAligner.inspectDraft(reference, draft) }
    Text("مواضع غير مؤكدة: قد تعكس أخطاء التفريغ. الأرقام تبدأ من أول كلمة في النطاق أو المسودة بعد التطبيع.")
    if (comparison == null) {
        Text("قد تكون المسودة ناقصة أو غير واضحة. لن نعرض فروقًا. أعد المحاولة في مكان هادئ.")
        return
    }
    if (comparison.distance == 0) Text("لم تظهر فروق لفظية في المسودة.")
    val omissions = comparison.edits.filter { it.kind == WordEditKind.OMITTED }
    val substitutions = comparison.edits.filter { it.kind == WordEditKind.SUBSTITUTED }
    val additions = comparison.edits.filter { it.kind == WordEditKind.INSERTED }
        .mapNotNull { it.heardIndex }.filterNot { it in comparison.possibleRepetitions }
    val source = if (multiple) "النطاق" else "الآية"
    ReviewPositions("حذف محتمل · كلمات $source", omissions.mapNotNull { it.referenceIndex })
    ReviewPositions("استبدال محتمل · كلمات $source", substitutions.mapNotNull { it.referenceIndex })
    ReviewPositions("تكرار محتمل · كلمات المسودة", comparison.possibleRepetitions)
    ReviewPositions("إضافة محتملة · كلمات المسودة", additions)
}

@Composable
private fun ReviewPositions(label: String, indices: List<Int>) {
    if (indices.isNotEmpty()) Text("$label: ${indices.joinToString("، ") { (it + 1).toString() }}")
}
