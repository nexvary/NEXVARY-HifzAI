package com.nexvary.hifzai

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.nexvary.hifzai.learning.CatalogRecording
import com.nexvary.hifzai.learning.LocalRecitationLibrary
import kotlinx.coroutines.*

@Composable
internal fun ReviewedImport(library: LocalRecitationLibrary, record: CatalogRecording, playback: RecitationLibraryViewModel) {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val scope = rememberCoroutineScope()
    val id = record.rights.recordingId
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember(id) { mutableStateOf("") }
    var stored by remember(id) { mutableStateOf(false) }
    var confirm by remember(id) { mutableStateOf(false) }
    val refresh by library.revision.collectAsState()
    val state by playback.state.collectAsState()
    LaunchedEffect(id, refresh, state.preparing, state.playback?.phase) {
        stored = withContext(Dispatchers.IO) { library.stored(id) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data
        val selected = pending
        pending = null
        if (result.resultCode != android.app.Activity.RESULT_OK || uri?.scheme != "content" || selected != id) {
            message = "أُلغي الاستيراد"
        } else scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) {
                    library.importReviewed(id) { requireNotNull(resolver.openInputStream(uri)) }
                }
                message = "طابق الملف سجل الآية وحُفظ على الجهاز"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "تعذر الاستيراد. تحقق من الملف والحقوق والمساحة المتاحة."
            } finally { busy = false }
        }
    }
    OutlinedButton(enabled = !busy && pending == null, onClick = {
        playback.clear()
        pending = id
        try {
            picker.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("audio/*").putExtra(Intent.EXTRA_LOCAL_ONLY, true))
        } catch (_: android.content.ActivityNotFoundException) {
            pending = null
            message = "لا يتوفر منتقي ملفات"
        }
    }) { Text(if (busy) "جارٍ التحقق من الملف" else if (stored) "استبدال التسجيل بملف مطابق" else "استيراد تسجيل الآية المطابق للسجل") }
    if (stored && !busy) {
        if (!confirm) OutlinedButton(onClick = { confirm = true }) { Text("حذف نسخة هذه الآية") }
        else {
            Text("ستُحذف النسخة المحلية المطابقة للبصمة فقط")
            OutlinedButton(onClick = {
                playback.clear()
                confirm = false
                busy = true
                scope.launch {
                    val removed = withContext(Dispatchers.IO) {
                        runCatching { library.removeRecording(id) }.getOrDefault(false)
                    }
                    message = if (removed) "حُذفت النسخة المحلية" else "تعذر حذف النسخة"
                    busy = false
                }
            }) { Text("تأكيد حذف التسجيل") }
            OutlinedButton(onClick = { confirm = false }) { Text("تراجع عن الحذف") }
        }
    }
    if (message.isNotEmpty()) Text(message)
}
