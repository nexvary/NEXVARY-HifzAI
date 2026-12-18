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
import androidx.compose.ui.semantics.selected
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
    var english by rememberSaveable { mutableStateOf(false) }
    fun label(ar: String, en: String) = if (english) en else ar
    var supervisor by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableIntStateOf(0) }
    var supervised by remember { mutableStateOf(false) }
    var slot by rememberSaveable { mutableIntStateOf(-1) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var hidden by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val available = remember(start) { corpus.chapter(start.chapter).drop(start.verse - 1).take(3) }
    var length by rememberSaveable(start.id) { mutableIntStateOf(available.size) }
    val verses = available.take(length.coerceIn(1, available.size))
    val unlock = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        supervisor = it.resultCode == Activity.RESULT_OK && keyguard.isDeviceSecure
        if (supervisor) { slot = -1; confirm = 0; supervised = false }
    }
    fun authenticate() {
        @Suppress("DEPRECATION")
        val intent = keyguard.createConfirmDeviceCredentialIntent(label("المشرف المحلي", "Local supervisor"), label("افتح سجلات التدريب القصير", "Unlock practice records"))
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
    StudyLanguage(english) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(scroll).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(label("تدريب قصير بإشراف محلي", "Short supervised practice"), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                Text(label("نسخة تجريبية • لا تسجيل ولا مشاركة", "Preview • No recording or sharing"))
                TextButton(onClick = { english = !english }) { Text(if (english) "العربية" else "English") }
                if (error) Text(label("تعذر إتمام العملية على الجهاز.", "Unable to complete this action on the device."))
                if (slot >= 0) {
                    if (index < verses.size) {
                        val verse = verses[index]
                        Text(label("${corpus.info(verse.chapter).arabicName} • ${index + 1} من ${verses.size}", "${corpus.info(verse.chapter).arabicName} • ${index + 1} of ${verses.size}"))
                        if (!hidden) {
                            StudyLanguage(false) { CanonicalQuranText(corpus, verse, 32) }
                            LargeAction(label("قرأت الآية • أخفها", "I read it • Hide the verse")) { hidden = true }
                        } else {
                            Text(label("سمّع من ذاكرتك ثم اختر بنفسك", "Recite from memory, then rate yourself"))
                            LargeAction(label("تذكّرتها", "I remembered it")) { grade(true) }
                            LargeAction(label("أحتاج إلى مراجعة", "I need more practice")) { grade(false) }
                        }
                    } else Text(label("انتهى التدريب. يمكنك أخذ استراحة.", "All done. Take a break."))
                    if (slot > 0 && keyguard.isDeviceSecure) LargeAction(label("العودة إلى المشرف", "Return to supervisor")) { authenticate() }
                    else LargeAction(label("إنهاء التدريب", "End practice")) { exit() }
                } else {
                    Text(label("حتى ثلاث آيات من الموضع الحالي. يبقى تقدم القارئ منفصلًا.", "Up to three verses from here. Reader progress stays separate."))
                    Text(label("اختر طول التدريب", "Choose a practice length"), Modifier.semantics { heading() })
                    for (n in 1..available.size) {
                        OutlinedButton(onClick = { length = n }, modifier = Modifier.fillMaxWidth().semantics {
                            selected = n == length
                        }) {
                            Text(when (n) {
                                1 -> label("آية واحدة", "One verse")
                                2 -> label("آيتان", "Two verses")
                                else -> label("ثلاث آيات", "Three verses")
                            })
                        }
                    }
                    LargeAction(label("تدريب بلا ملف", "Practice as a guest")) { begin(0) }
                    if (!keyguard.isDeviceSecure) Text(label("إدارة الملفات تتطلب قفل شاشة آمنًا على الجهاز.", "Set a secure screen lock to manage profiles."))
                    else if (!supervisor) {
                        Text(label("يفتح قفل الجهاز السجلات لمن يملكه. لا نتحقق من صفة ولي الأمر.", "Anyone with the device credential can access records. Parental identity is unverified."))
                        LargeAction(label("إدارة ملفات التدريب", "Manage profiles")) { authenticate() }
                    } else {
                        val list = remember(revision) { profiles.all() }
                        Text(label("التقييمات ذاتية. لا تُحفظ أسماء حقيقية أو تسجيلات.", "Self-ratings only. No real names or recordings are stored."))
                        if (list.size < 8) {
                            OutlinedButton(onClick = { supervised = !supervised }) {
                                Text(if (supervised) label("الإشراف مُقرّ • تراجع", "Supervision acknowledged • Undo") else label("أقرّ بأنني أشرف على التدريب", "I supervise this practice"))
                            }
                            if (supervised) LargeAction(label("إضافة ملف باسم مستعار", "Add a profile with a nickname")) {
                                error = runCatching { profiles.create(true); revision++; supervised = false }.isFailure
                            }
                        }
                        list.forEach { profile ->
                            Text(label("${profile.alias} • تذكّر ذاتي ${profile.recalled} من ${profile.attempts}", "${profile.alias} • Self-recalled ${profile.recalled} of ${profile.attempts}"))
                            LargeAction(label("ابدأ مع ${profile.alias}", "Start with ${profile.alias}")) { begin(profile.slot) }
                            if (confirm == profile.slot) {
                                Text(label("سيُحذف هذا الملف وحده نهائيًا", "Only this profile will be permanently deleted"))
                                LargeAction(label("تأكيد حذف ${profile.alias}", "Confirm deletion of ${profile.alias}")) {
                                    error = runCatching { profiles.delete(profile.slot); revision++; confirm = 0 }.isFailure
                                }
                                TextButton(onClick = { confirm = 0 }) { Text(label("تراجع", "Cancel")) }
                            } else OutlinedButton(onClick = { confirm = profile.slot }) { Text(label("حذف ملف ${profile.alias}", "Delete profile ${profile.alias}")) }
                        }
                    }
                    OutlinedButton(onClick = exit, modifier = Modifier.fillMaxWidth()) { Text(label("العودة للإعدادات", "Back to settings")) }
                }
            }
        }
    }
}
