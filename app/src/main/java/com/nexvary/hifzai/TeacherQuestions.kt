package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexvary.hifzai.learning.*

@Composable
internal fun AskTeacher(store: ProgressStore, corpus: QuranCorpus, verse: VerifiedVerse) {
    var open by remember(verse) { mutableStateOf(false) }
    var saved by remember(verse) { mutableStateOf("") }
    OutlinedButton(onClick = { open = !open; saved = "" }, modifier = Modifier.fillMaxWidth()) {
        Text(if (open) "إلغاء السؤال" else "حضّر سؤالًا لمعلّمك")
    }
    if (saved.isNotEmpty()) Text(saved)
    if (!open) return
    Text("استشر معلّمًا مؤهلًا تعرفه، وبإشراف ولي الأمر للصغار. اختر موضوعًا لحفظه مع مرجع الآية على هذا الجهاز فقط. لا يُرفق صوت أو نص ولا يُرسل شيء.")
    Text(corpus.info(verse.chapter).arabicName + " • " + verse.verse)
    QuestionTopic.entries.forEach { topic ->
        OutlinedButton(onClick = {
            saved = if (store.saveQuestion(corpus, TeacherQuestion(verse.id, topic)))
                "السؤال في الإعدادات ضمن أسئلتي للمعلّم" else "تعذر الحفظ • الحد ٣٠ سؤالًا"
            open = false
        }) { Text("احفظ سؤالًا عن " + topic.label) }
    }
}

@Composable
internal fun TeacherQuestions(store: ProgressStore, corpus: QuranCorpus, jump: (Int, Int) -> Unit) {
    var rows by remember(store) { mutableStateOf(store.questions(corpus)) }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        Text("أسئلتي للمعلّم • بانتظار المناقشة " + rows.count { !it.discussed })
    }
    if (!expanded) return
    Text("حضّر سؤالًا من شاشة الحفظ. تسجّل المناقشة بنفسك بعد لقاء المعلّم. لا يثبت ذلك صحة التلاوة.")
    if (error) Text("تعذر تحديث الأسئلة")
    rows.forEach { item ->
        val chapter = item.id / 1000
        val number = item.id % 1000
        fun change(remove: Boolean) {
            error = !store.saveQuestion(corpus, item.copy(discussed = !item.discussed), remove)
            rows = store.questions(corpus)
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(corpus.info(chapter).arabicName + " • " + number + " • " + item.topic.label)
                TextButton(onClick = { jump(chapter, number) }) { Text("راجع الآية في المصحف") }
                OutlinedButton(onClick = { change(false) }) {
                    Text(if (item.discussed) "إعادة فتح السؤال" else "ناقشت السؤال مع معلّمي")
                }
                TextButton(onClick = { change(true) }) { Text("حذف السؤال") }
            }
        }
    }
}
