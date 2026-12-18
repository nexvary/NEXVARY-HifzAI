package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.nexvary.hifzai.learning.*

@Composable
internal fun ReviewFlags(store: ProgressStore, corpus: QuranCorpus, jump: (Int, Int) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var entries by remember { mutableStateOf(store.flags(corpus)) }
    var failed by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { open = !open }, modifier = Modifier.fillMaxWidth()) {
        Text(if (open) "إغلاق ملاحظات المحتوى" else "ملاحظات المحتوى المحلية")
    }
    if (!open) return
    Text("مراجع تحتاج مراجعتك • ${entries.size} من 50", Modifier.semantics { heading() })
    Text("من المصحف اختر الإبلاغ أسفل الآية. تبقى الملاحظة على جهازك. تستطيع عرض الموضع على معلّم تثق به. لا يغيّر حذف الملاحظة النص أو التقدم.")
    if (failed) Text("تعذر حفظ التغيير على الجهاز")
    entries.forEach { flag ->
        val verse = corpus.find(flag.id / 1000, flag.id % 1000) ?: return@forEach
        val name = corpus.info(verse.chapter).arabicName + " • " + verse.verse
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(flag.issue.label)
                OutlinedButton(onClick = { jump(verse.chapter, verse.verse) }) { Text("راجع $name") }
                TextButton(onClick = {
                    failed = !store.setFlag(verse, null, corpus)
                    entries = store.flags(corpus)
                }) { Text("حذف ملاحظة $name") }
            }
        }
    }
}

@Composable
internal fun SourceConfirmation(url: String, cancel: () -> Unit, open: () -> Unit) {
    AlertDialog(onDismissRequest = cancel, title = { Text("فتح مصدر خارجي") }, text = {
        Column {
            Text("سيفتح الرابط في تطبيق آخر وقد يستخدم الإنترنت. لا يُضاف أي تقدم أو تسجيل إلى الرابط.")
            Text(url, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
        }
    }, confirmButton = { TextButton(onClick = open) { Text("فتح الرابط") } },
        dismissButton = { TextButton(onClick = cancel) { Text("البقاء في التطبيق") } })
}

@Composable
internal fun ReciterDirectory(content: @Composable (ReciterCountry, List<ReciterProfile>) -> Unit) {
    var region by rememberSaveable { mutableStateOf<ReciterCountry?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    Text("تصفية دليل القرّاء", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(value = name, onValueChange = { name = it.take(60) }, singleLine = true,
        label = { Text("بحث باسم القارئ") }, modifier = Modifier.fillMaxWidth())
    listOf(null, ReciterCountry.EGYPT, ReciterCountry.SAUDI_ARABIA).forEach { choice ->
        OutlinedButton(onClick = { region = choice },
            modifier = Modifier.fillMaxWidth().semantics { selected = choice == region }) {
            Text(when (choice) {
                null -> "جميع البلدان"
                ReciterCountry.EGYPT -> "قرّاء مصر"
                ReciterCountry.SAUDI_ARABIA -> "قرّاء السعودية"
            } + if (choice == region) " • محدد" else "")
        }
    }
    val matches = remember(region, name) { ReciterCatalog.filtered(region, name) }
    Text("نتائج الدليل • ${matches.size}", Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    if (matches.isEmpty()) TextButton(onClick = { region = null; name = "" }) { Text("مسح مرشحات الدليل") }
    matches.groupBy { it.country }.forEach { (country, people) -> content(country, people) }
}
