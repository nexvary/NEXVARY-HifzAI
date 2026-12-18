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
internal fun ReviewedImport(library: LocalRecitationLibrary, record: CatalogRecording) {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val scope = rememberCoroutineScope()
    val id = record.rights.recordingId
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember(id) { mutableStateOf("") }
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
        pending = id
        try {
            picker.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("audio/*").putExtra(Intent.EXTRA_LOCAL_ONLY, true))
        } catch (_: android.content.ActivityNotFoundException) {
            pending = null
            message = "لا يتوفر منتقي ملفات"
        }
    }) { Text(if (busy) "جارٍ التحقق من الملف" else "استيراد تسجيل الآية المطابق للسجل") }
    if (message.isNotEmpty()) Text(message)
}
