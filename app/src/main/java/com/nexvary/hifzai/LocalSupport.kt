package com.nexvary.hifzai

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.nexvary.hifzai.learning.ProgressStore
import com.nexvary.hifzai.learning.SupportTopic

@Composable
internal fun LocalSupport(store: ProgressStore) {
    var opened by rememberSaveable { mutableStateOf(false) }
    var english by rememberSaveable { mutableStateOf(false) }
    var selected by remember { mutableStateOf<SupportTopic?>(null) }
    var pending by remember(store) { mutableStateOf(store.supportTopics()) }
    var failed by remember { mutableStateOf(false) }
    fun label(ar: String, en: String) = if (english) en else ar
    StudyLanguage(english) {
        OutlinedButton(onClick = { opened = !opened }, modifier = Modifier.fillMaxWidth()) {
            Text(if (opened) label("إغلاق التشخيص", "Close troubleshooting")
                else label("تشخيص مشكلة محليًا", "Troubleshoot offline"))
        }
        if (!opened) return@StudyLanguage
        TextButton(onClick = { english = !english }) { Text(if (english) "العربية" else "English") }
        Text(label("للمتابعة على الجهاز • ", "On-device follow-up • ") + pending.size, Modifier.semantics { heading() })
        Text(label("لا يُرسل طلب دعم. عند الحفظ يبقى نوع المشكلة فقط إلى أن تزيله أو تمحو التقدم.",
            "No support request is sent. Only the topic is kept until you remove it or clear progress."))
        SupportTopic.entries.forEach { topic ->
            val active = topic in pending
            OutlinedButton(onClick = { selected = topic; failed = false }, modifier = Modifier.fillMaxWidth()) {
                Text(label(topic.ar, topic.en) + if (active) label(" • مفتوح", " • Open") else "")
            }
            if (topic == selected) {
                Text(label(topic.advice, topic.guidance))
                Button(onClick = {
                    failed = !store.setSupportTopic(topic, !active)
                    if (!failed) pending = store.supportTopics()
                }) {
                    Text(if (active) label("حللت المشكلة • أزلها", "Resolved • Remove topic")
                        else label("احتفظ بنوع المشكلة", "Save topic locally"))
                }
                if (failed) Text(label("تعذّر تغيير الحالة", "Unable to update status"))
            }
        }
    }
}
