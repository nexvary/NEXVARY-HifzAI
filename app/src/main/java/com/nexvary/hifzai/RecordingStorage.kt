package com.nexvary.hifzai

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nexvary.hifzai.learning.LocalRecitationLibrary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Explicit local cache operations. No file names, paths or private recordings are exposed. */
@Composable
internal fun RecordingStorage(library: LocalRecitationLibrary, playback: RecitationLibraryViewModel) {
    var open by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var clearing by remember { mutableStateOf(false) }
    var usage by remember { mutableStateOf<LocalRecitationLibrary.Usage?>(null) }
    var failed by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { open = !open; confirm = false }, enabled = !clearing,
        modifier = Modifier.fillMaxWidth()) { Text(if (open) "إغلاق إدارة المساحة" else "مساحة التلاوات المحلية") }
    if (!open) return
    val revision by library.revision.collectAsState()
    LaunchedEffect(library, clearing, if (clearing) -1L else revision) {
        if (clearing) {
            failed = withContext(Dispatchers.IO) { !runCatching { library.clearFiles() }.getOrDefault(false) }
            clearing = false
        } else usage = withContext(Dispatchers.IO) { library.usage() }
    }
    if (failed) Text("تعذر حذف بعض الملفات")
    var scanning by remember { mutableStateOf(false) }
    var result by remember(revision) { mutableStateOf<LocalRecitationLibrary.Audit?>(null) }
    var scanFailed by remember(revision) { mutableStateOf(false) }
    LaunchedEffect(scanning, revision) {
        if (scanning) {
            val audit = withContext(Dispatchers.IO) {
                runCatching { library.inspect(java.time.LocalDate.now().toEpochDay()) }
            }
            result = audit.getOrNull()
            scanFailed = audit.isFailure
            scanning = false
        }
    }
    usage?.let { info ->
        Text("عدد الملفات ${info.files} • ${info.bytes} من ${info.quota} بايت")
        OutlinedButton(onClick = { scanning = true; result = null; scanFailed = false },
            enabled = !clearing && !scanning) {
            Text(if (scanning) "جارٍ التحقق…" else "فحص بصمات الملفات والحقوق")
        }
        if (scanFailed) Text("تعذرت قراءة الملفات. لم تُحذف أي نسخة أثناء الفحص.")
        result?.let {
            Text("مطابق للسجل • ${it.verified} • غير مأذون حاليًا • ${it.unavailable}")
            Text("بصمة أو حجم مختلف • ${it.corrupt} • غير معروف • ${it.unknown}")
            Text("الفحص يخص النسخ المحلية وقت الطلب. يعاد التحقق قبل التشغيل.")
        }
        if (info.files > 0) {
            if (!confirm) TextButton(onClick = { confirm = true }, enabled = !clearing) { Text("حذف النسخ المحلية") }
            else {
                Text("يتوقف التشغيل وتُحذف ملفات المكتبة المحلية فقط. تبقى ملفات المصدر والتقدم.")
                Button(onClick = { playback.clear(); confirm = false; clearing = true }) { Text("تأكيد حذف نسخ التلاوات") }
                TextButton(onClick = { confirm = false }) { Text("تراجع") }
            }
        }
    }
}
