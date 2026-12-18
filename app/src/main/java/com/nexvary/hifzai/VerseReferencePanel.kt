package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nexvary.hifzai.learning.*

@Composable
internal fun VerseReferencePanel(corpus: QuranCorpus, verse: VerifiedVerse, partitions: QuranPartitions?,
    today: Long, train: (List<VerifiedVerse>) -> Unit) {
    var open by remember(verse.id) { mutableStateOf(false) }
    OutlinedButton(onClick = { open = !open }) {
        Text(if (open) "إغلاق مرجع الآية ${verse.verse}" else "مرجع الآية ${verse.verse} وموضعها")
    }
    if (!open) return
    Text(corpus.info(verse.chapter).arabicName + " • الآية " + verse.verse, Modifier.semantics { heading() })
    if (partitions != null) {
        val locations = remember(verse.id, partitions) {
            partitions.partitions.filter { verse.id in it.firstId..it.lastId }
        }
        Text("Tanzil Metadata 1.0 • حدود رقمية بحسب بدايات الآيات")
        locations.forEach { group ->
            OutlinedButton(onClick = { train(partitions.verses(group, corpus)) }) {
                Text("تدريب " + group.kind.label + " " + group.number + " من بدايته")
            }
        }
    } else Text("معلومات الصفحة والجزء غير متاحة")
    val note = ExplanationIndex.bundled.find(verse, corpus, today)
    if (note == null) Text("لا يتوفر تفسير مأذون ومراجَع لهذه الآية في النسخة المحلية.")
    else Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("تفسير منفصل عن نص الآية", Modifier.semantics { heading() })
            Text(note.author + " • " + note.title)
            Text(note.edition + " • " + note.locator)
            Text(note.body)
            Text(note.license)
        }
    }
}
