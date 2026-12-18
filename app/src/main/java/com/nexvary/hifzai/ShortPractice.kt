package com.nexvary.hifzai

import android.app.Activity
import android.app.KeyguardManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nexvary.hifzai.learning.*

@Composable
private fun LargeAction(label: String, action: () -> Unit) {
    Button(onClick = action, modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

/** Credential proves device access only. Never save supervisor authorization in a Bundle. */
@Composable
internal fun ShortPractice(corpus: QuranCorpus, start: VerifiedVerse, exit: () -> Unit) {
    val activity = LocalContext.current as ComponentActivity
    val keyguard = remember(activity) { activity.getSystemService(KeyguardManager::class.java) }
    val profiles = remember(activity) { ChildProfiles(activity) }
    var supervisor by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableIntStateOf(0) }
    var supervised by remember { mutableStateOf(false) }
    var slot by rememberSaveable { mutableIntStateOf(-1) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var hidden by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val verses = remember(start) { corpus.chapter(start.chapter).drop(start.verse - 1).take(3) }
    val unlock = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        supervisor = it.resultCode == Activity.RESULT_OK && keyguard.isDeviceSecure
        if (supervisor) { slot = -1; confirm = 0; supervised = false }
    }
    fun authenticate() {
        @Suppress("DEPRECATION")
        val intent = keyguard.createConfirmDeviceCredentialIntent("المشرف المحلي", "افتح سجلات التدريب القصير")
        if (intent != null) runCatching { unlock.launch(intent) }.onFailure { error = true }
        else error = true
    }
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                supervisor = false
                confirm = 0
                supervised = false
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }
    if (supervisor || slot > 0) DisposableEffect(activity) {
        val flag = WindowManager.LayoutParams.FLAG_SECURE
        val hadFlag = activity.window.attributes.flags and flag != 0
        activity.window.addFlags(flag)
        onDispose { if (!hadFlag) activity.window.clearFlags(flag) }
    }
    fun begin(id: Int) {
        index = 0
        hidden = false
        slot = id
        supervisor = false
        confirm = 0
        error = false
    }
    fun grade(recalled: Boolean) {
        if (!hidden || index !in verses.indices) return
        if (slot > 0 && runCatching { profiles.record(slot, recalled) }.isFailure) {
            error = true
            return
        }
        revision++
        index++
        hidden = false
    }
    BackHandler { if (slot > 0 && keyguard.isDeviceSecure) authenticate() else exit() }
    val scroll = rememberScrollState()
    LaunchedEffect(index, hidden, slot, supervisor) { scroll.scrollTo(0) }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("تدريب قصير بإشراف محلي", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            Text("نسخة تجريبية • لا تسجيل ولا مشاركة")
            if (error) Text("تعذر إتمام العملية على الجهاز.")
            if (slot >= 0) {
                if (index < verses.size) {
                    val verse = verses[index]
                    Text("${corpus.info(verse.chapter).arabicName} • ${index + 1} من ${verses.size}")
                    if (!hidden) {
                        CanonicalQuranText(corpus, verse, 32)
                        LargeAction("قرأت الآية • أخفها") { hidden = true }
                    } else {
                        Text("سمّع من ذاكرتك ثم اختر بنفسك")
                        LargeAction("تذكّرتها") { grade(true) }
                        LargeAction("أحتاج إلى مراجعة") { grade(false) }
                    }
                } else Text("انتهى التدريب. يمكنك أخذ استراحة.")
                if (slot > 0 && keyguard.isDeviceSecure) LargeAction("العودة إلى المشرف") { authenticate() }
                else LargeAction("إنهاء التدريب") { exit() }
            } else {
                Text("حتى ثلاث آيات من الموضع الحالي. يبقى تقدم القارئ منفصلًا.")
                LargeAction("تدريب بلا ملف") { begin(0) }
                if (!keyguard.isDeviceSecure) Text("إدارة الملفات تتطلب قفل شاشة آمنًا على الجهاز.")
                else if (!supervisor) {
                    Text("يفتح قفل الجهاز السجلات لمن يملكه. لا نتحقق من صفة ولي الأمر.")
                    LargeAction("إدارة ملفات التدريب") { authenticate() }
                } else {
                    val list = remember(revision) { profiles.all() }
                    Text("التقييمات ذاتية. لا تُحفظ أسماء حقيقية أو تسجيلات.")
                    if (list.size < 8) {
                        OutlinedButton(onClick = { supervised = !supervised }) {
                            Text(if (supervised) "الإشراف مُقرّ • تراجع" else "أقرّ بأنني أشرف على التدريب")
                        }
                        if (supervised) LargeAction("إضافة ملف باسم مستعار") {
                            error = runCatching { profiles.create(true); revision++; supervised = false }.isFailure
                        }
                    }
                    list.forEach { profile ->
                        Text("${profile.alias} • تذكّر ذاتي ${profile.recalled} من ${profile.attempts}")
                        LargeAction("ابدأ مع ${profile.alias}") { begin(profile.slot) }
                        if (confirm == profile.slot) {
                            Text("سيُحذف هذا الملف وحده نهائيًا")
                            LargeAction("تأكيد حذف ${profile.alias}") {
                                error = runCatching { profiles.delete(profile.slot); revision++; confirm = 0 }.isFailure
                            }
                            TextButton(onClick = { confirm = 0 }) { Text("تراجع") }
                        } else OutlinedButton(onClick = { confirm = profile.slot }) { Text("حذف ملف ${profile.alias}") }
                    }
                }
                OutlinedButton(onClick = exit, modifier = Modifier.fillMaxWidth()) { Text("العودة للإعدادات") }
            }
        }
    }
}
