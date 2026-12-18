package com.nexvary.hifzai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.nexvary.hifzai.learning.TeacherNotebook
import java.time.LocalDateTime
import com.nexvary.hifzai.learning.NotebookRules
import com.nexvary.hifzai.learning.QuranCorpus
import com.nexvary.hifzai.learning.QuranSearchIndex
import com.nexvary.hifzai.learning.NotebookLesson
import com.nexvary.hifzai.learning.LessonRegion
import com.nexvary.hifzai.learning.NotebookAssignment
import java.time.LocalDate

internal enum class NotebookPicker { NEW_LESSON, EDIT_LESSON, ASSIGNMENT }

// Private draft survives rotation in RAM only. Never persist names or notes in a Bundle.
internal class NotebookDraftHolder : androidx.lifecycle.ViewModel() {
    var current = NotebookDraft()
}
internal class NotebookDraft {
    val alias = mutableStateOf("")
    val consent = mutableStateOf(false)
    val studentId = mutableStateOf<String?>(null)
    val regionFilter = mutableStateOf<LessonRegion?>(null)
    val teacher = mutableStateOf("")
    val time = mutableStateOf("")
    val note = mutableStateOf("")
    val complaint = mutableStateOf("")
    val complaintLesson = mutableStateOf<String?>(null)
    val message = mutableStateOf("")
    val renameId = mutableStateOf<String?>(null)
    val newAlias = mutableStateOf("")
    val editing = mutableStateOf<NotebookLesson?>(null)
    val editedTime = mutableStateOf("")
    val editedNote = mutableStateOf("")
    val assignmentStudent = mutableStateOf<String?>(null)
    val editingAssignment = mutableStateOf<String?>(null)
    val assignmentStart = mutableStateOf("")
    val assignmentEnd = mutableStateOf("")
    val assignmentDue = mutableStateOf(LocalDate.now().toString())
    val picker = mutableStateOf<NotebookPicker?>(null)
    val deleteStudent = mutableStateOf<String?>(null)
    val deleteAssignment = mutableStateOf<NotebookAssignment?>(null)
    val deleteLesson = mutableStateOf<NotebookLesson?>(null)
}

@Composable
internal fun TeacherNotebookScreen(corpus: QuranCorpus, today: LocalDate) {
    val context = LocalContext.current
    val notebook = remember(context) { TeacherNotebook(context) }
    var revision by remember { mutableIntStateOf(0) }
    val students = remember(revision) { notebook.students() }
    val lessons = remember(revision) { notebook.lessons() }
    val assignments = remember(revision) { notebook.assignments() }
    var page by rememberSaveable { mutableIntStateOf(0) }
    val owner = context as androidx.activity.ComponentActivity
    val holder = androidx.lifecycle.ViewModelProvider(owner)[NotebookDraftHolder::class.java]
    val draft = remember(holder) { holder.current }
    DisposableEffect(holder, context) {
        onDispose {
            if ((context as? android.app.Activity)?.isChangingConfigurations != true)
                holder.current = NotebookDraft()
        }
    }
    var alias by draft.alias
    var consent by draft.consent
    var studentId by draft.studentId
    var teacher by draft.teacher
    var time by draft.time
    var note by draft.note
    var complaint by draft.complaint
    var complaintLesson by draft.complaintLesson
    var message by draft.message
    var renameId by draft.renameId
    var newAlias by draft.newAlias
    var deleteStudent by draft.deleteStudent
    var editing by draft.editing
    var editedTime by draft.editedTime
    var editedNote by draft.editedNote
    var assignmentStudent by draft.assignmentStudent
    var editingAssignment by draft.editingAssignment
    var deleteAssignment by draft.deleteAssignment
    var deleteLesson by draft.deleteLesson
    var assignmentStart by draft.assignmentStart
    var assignmentEnd by draft.assignmentEnd
    var assignmentDue by draft.assignmentDue
    var picker by draft.picker
    fun act(operation: () -> Unit) {
        message = try { operation(); revision++; "تم حفظ التغيير محليًا" }
        catch (e: Exception) { e.message?.take(160) ?: "تعذر حفظ البيانات" }
    }
    fun assignmentChapterName(task: NotebookAssignment) = if (task.firstAyah <= task.lastAyah &&
        corpus.find(task.chapter, task.firstAyah) != null && corpus.find(task.chapter, task.lastAyah) != null)
        corpus.info(task.chapter).arabicName else "مرجع آيات غير صالح"
    fun beginLessonEdit(lesson: NotebookLesson) {
        editing = lesson; editedTime = lesson.dateTime; editedNote = lesson.note; message = ""
    }
    fun beginAssignmentEdit(task: NotebookAssignment) {
        assignmentStudent = task.studentId; editingAssignment = task.id
        assignmentStart = "${task.chapter}:${task.firstAyah}"
        assignmentEnd = "${task.chapter}:${task.lastAyah}"
        assignmentDue = task.dueDate; message = ""
    }
    Text("دفتر المعلم المحلي", style = MaterialTheme.typography.headlineSmall)
    Text("تنظيم الطلاب والجلسات على جهازك فقط، دون حساب أو خادم. الملاحظات لا تُرسل لأحد، والمواعيد ليست حجزًا لدى معلم خارجي. لا تحقق من المؤهلات أو إجازات آلية.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { page = 0 }, modifier = Modifier.weight(1f)) { Text("الطلاب") }
        OutlinedButton(onClick = { page = 1 }, modifier = Modifier.weight(1f)) { Text("الجلسات") }
    }
    OutlinedButton(onClick = { page = 2; message = "" }, enabled = page != 2,
        modifier = Modifier.fillMaxWidth()) { Text("جدول المواعيد والمهام") }
    if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.primary)
    if (page == 0) {
        OutlinedTextField(value = alias, onValueChange = { alias = it.take(40) },
            label = { Text("اسم مستعار للطالب") }, modifier = Modifier.fillMaxWidth())
        Row {
            Checkbox(checked = consent, onCheckedChange = { consent = it })
            Text("أقر بإشراف ولي الأمر للطفل أو أن الطالب بالغ؛ لا أسجل بيانات شخصية حساسة")
        }
        Button(onClick = { act { notebook.addStudent(alias, consent); alias = ""; consent = false } },
            enabled = alias.isNotBlank() && consent, modifier = Modifier.fillMaxWidth()) { Text("أضف طالبًا") }
        if (students.isEmpty()) Text("لم تُضف طلابًا بعد")
        students.forEach { student ->
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(student.alias)
                    val tasks = assignments.filter { it.studentId == student.id }
                    val overdue = tasks.count { !it.completed && runCatching { LocalDate.parse(it.dueDate) < today }.getOrDefault(false) }
                    Text("مهام مكتملة ${tasks.count { it.completed }} من ${tasks.size} • متأخرة $overdue")
                    if (renameId == student.id) {
                        OutlinedTextField(newAlias, { newAlias = it.take(40) }, singleLine = true,
                            label = { Text("الاسم المستعار الجديد") }, modifier = Modifier.fillMaxWidth())
                        OutlinedButton(onClick = { act {
                            notebook.renameStudent(student.id, newAlias)
                            renameId = null
                            newAlias = ""
                        } }, enabled = newAlias.isNotBlank()) { Text("حفظ الاسم المستعار") }
                        TextButton(onClick = { renameId = null; newAlias = "" }) { Text("إلغاء التعديل") }
                    } else OutlinedButton(onClick = { renameId = student.id; newAlias = student.alias }) {
                        Text("تعديل الاسم المستعار")
                    }
                    Text("جلسات: " + lessons.count { it.studentId == student.id } +
                        " • مكتملة: " + lessons.count { it.studentId == student.id && it.completed })
                    OutlinedButton(onClick = { studentId = student.id; page = 1 }) { Text("جدولة جلسة لهذا الطالب") }
                    OutlinedButton(onClick = {
                        assignmentStudent = student.id; editingAssignment = null
                        assignmentStart = ""; assignmentEnd = ""; assignmentDue = LocalDate.now().toString(); message = ""
                    }) { Text("تعيين نطاق مراجعة محلي") }
                    tasks.forEach { task ->
                        Text("مراجعة " + assignmentChapterName(task) + " • " + task.firstAyah + "–" + task.lastAyah +
                            " • " + task.dueDate)
                        OutlinedButton(onClick = { act { notebook.completeAssignment(task.id, !task.completed) } }) {
                            Text(if (task.completed) "مكتملة • أعد فتح المهمة" else "سجّل اكتمال المراجعة")
                        }
                        if (task.completed && student.guardianConsent) {
                            CompletionCard(task, corpus)
                        }
                        OutlinedButton(onClick = { beginAssignmentEdit(task) }) { Text("تعديل نطاق المراجعة وموعده") }
                        OutlinedButton(onClick = { deleteAssignment = task }) { Text("حذف مهمة المراجعة") }
                    }
                    OutlinedButton(onClick = { deleteStudent = student.id }) { Text("حذف الطالب وجلساته") }
                }
            }
        }
    } else if (page == 1) {
        Text("اختر الطالب")
        students.forEach { student ->
            OutlinedButton(onClick = { studentId = student.id }, modifier = Modifier.fillMaxWidth()) {
                Text(student.alias + if (studentId == student.id) " • محدد" else "")
            }
        }
        OutlinedTextField(value = teacher, onValueChange = { teacher = it.take(60) },
            label = { Text("اسم المعلم المعروف لك • غير موثق من التطبيق") }, modifier = Modifier.fillMaxWidth())
        NotebookPickerButton(onOpen = { picker = NotebookPicker.NEW_LESSON }, modifier = Modifier.fillMaxWidth()) {
            Text(if (time.isBlank()) "اختر يوم ووقت الجلسة" else NotebookRules.displayDateTime(time))
        }
        OutlinedTextField(value = note, onValueChange = { note = it.take(500) },
            label = { Text("هدف الجلسة وملاحظات الحفظ") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { act {
            notebook.addLesson(studentId!!, teacher, time, note); note = ""; draft.regionFilter.value = null
        } }, enabled = studentId != null && teacher.isNotBlank() && time.isNotBlank(),
            modifier = Modifier.fillMaxWidth()) { Text("احفظ الموعد المحلي") }
        Text("المواعيد تنظيمية داخل الجهاز؛ لا ترسل دعوة للمعلم ولا تتأكد من تفرغه")
        var filter by draft.regionFilter
        var filtering by remember { mutableStateOf(false) }
        var tagging by remember { mutableStateOf<String?>(null) }
        val visible = lessons.filter { filter == null || it.region == filter }
        OutlinedButton(onClick = { filtering = !filtering }, modifier = Modifier.fillMaxWidth()) {
            Text("بلد الجلسة • " + (filter?.label ?: "كل البلدان") + " • " + visible.size)
        }
        if (filtering) {
            Text("تصنيف اختياري للمواعيد المحفوظة هنا. لا يطلب موقعك ولا يتحقق من بلد المعلم.")
            (listOf(null) + LessonRegion.entries).forEach { region ->
                TextButton(onClick = { filter = region; filtering = false; tagging = null }) {
                    Text("عرض • " + (region?.label ?: "كل البلدان"))
                }
            }
        }
        if (filter != null && visible.isEmpty()) Text("لا توجد جلسات بهذا التصنيف")
        visible.forEach { lesson ->
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(students.firstOrNull { it.id == lesson.studentId }?.alias ?: "طالب محذوف")
                    Text(lesson.teacherLabel + " • " + NotebookRules.displayDateTime(lesson.dateTime))
                    Text(lesson.note)
                    OutlinedButton(onClick = { tagging = if (tagging == lesson.id) null else lesson.id }) {
                        Text("تصنيف البلد • " + lesson.region.label)
                    }
                    if (tagging == lesson.id) LessonRegion.entries.forEach { region ->
                        TextButton(onClick = { act {
                            notebook.setLessonRegion(lesson.id, region)
                            tagging = null
                        } }) { Text("تعيين • " + region.label) }
                    }
                    OutlinedButton(onClick = { beginLessonEdit(lesson) }) { Text("تعديل الموعد والملاحظات") }
                    OutlinedButton(onClick = { act { notebook.updateLesson(lesson.id, lesson.note, !lesson.completed) } }) {
                        Text(if (lesson.completed) "مكتملة • أعد فتحها" else "سجّل اكتمال الجلسة")
                    }
                    OutlinedButton(onClick = { complaintLesson = lesson.id }) { Text("دوّن مشكلة محليًا") }
                    OutlinedButton(onClick = { deleteLesson = lesson }) { Text("حذف هذه الجلسة") }
                }
            }
        }
        notebook.complaints().filter { issue -> visible.any { it.id == issue.lessonId } }.forEach { Text("ملاحظة مشكلة محفوظة: " + it.note) }
    } else {
        NotebookAgendaScreen(students, lessons, assignments, corpus, today,
            editLesson = ::beginLessonEdit,
            completeLesson = { lesson -> act { notebook.updateLesson(lesson.id, lesson.note, !lesson.completed) } },
            problem = { complaintLesson = it.id }, deleteLesson = { deleteLesson = it },
            editAssignment = ::beginAssignmentEdit,
            completeAssignment = { task -> act { notebook.completeAssignment(task.id, !task.completed) } },
            deleteAssignment = { deleteAssignment = it })
    }
    deleteAssignment?.let { task ->
        NotebookDeleteDialog("حذف مهمة المراجعة؟",
            "تُحذف مهمة " + assignmentChapterName(task) + " • " + task.firstAyah + "–" + task.lastAyah +
                " بتاريخ " + task.dueDate + " من الدفتر فقط. تبقى بقية المهام وتقدم الحفظ كما هي.",
            onDelete = { act { notebook.removeAssignment(task.id) }; deleteAssignment = null },
            onDismiss = { deleteAssignment = null })
    }
    deleteLesson?.let { lesson ->
        NotebookDeleteDialog("حذف الجلسة المحلية؟",
            lesson.teacherLabel + " • " + NotebookRules.displayDateTime(lesson.dateTime) +
                "\nتُحذف هذه الجلسة وملاحظات المشكلة المرتبطة بها نهائيًا. تبقى بقية الجلسات وملف الطالب.",
            onDelete = { act { notebook.removeLesson(lesson.id) }; deleteLesson = null },
            onDismiss = { deleteLesson = null })
    }
    deleteStudent?.let { id ->
        AlertDialog(onDismissRequest = { deleteStudent = null }, title = { Text("حذف الطالب؟") },
            text = { Text("تُحذف بياناته وجلساته والملاحظات المحلية المرتبطة، ولا يمكن الاستعادة.") },
            confirmButton = { TextButton(onClick = {
                act {
                    notebook.removeStudent(id)
                    if (renameId == id) { renameId = null; newAlias = "" }
                    if (studentId == id) studentId = null
                }
                deleteStudent = null
            }) { Text("احذف") } }, dismissButton = { TextButton(onClick = { deleteStudent = null }) { Text("إلغاء") } })
    }
    editing?.takeIf { picker == null }?.let { lesson ->
        AlertDialog(onDismissRequest = { editing = null }, title = { Text("تعديل الجلسة المحلية") },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                NotebookPickerButton(onOpen = { picker = NotebookPicker.EDIT_LESSON }) {
                    Text(NotebookRules.displayDateTime(editedTime))
                }
                OutlinedTextField(value = editedNote, onValueChange = { editedNote = it.take(500) },
                    label = { Text("ملاحظات الجلسة") })
                if (message.isNotEmpty()) Text(message)
            } }, confirmButton = { TextButton(onClick = { act {
                notebook.rescheduleLesson(lesson.id, editedTime, editedNote); editing = null
            } }) { Text("احفظ التعديل") } },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("إلغاء") } })
    }
    assignmentStudent?.takeIf { picker == null }?.let { id ->
        AlertDialog(onDismissRequest = { assignmentStudent = null; editingAssignment = null },
            title = { Text(if (editingAssignment == null) "نطاق مراجعة محلي" else "تعديل مهمة المراجعة") },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("تنظيم شخصي؛ لا تُرسل المهمة للطالب أو لمعلم خارجي.")
                if (editingAssignment != null) Text("تغيير الآيات يعيد فتح المهمة؛ تغيير التاريخ وحده يحفظ حالة اكتمالها.")
                OutlinedTextField(value = assignmentStart, onValueChange = { assignmentStart = it.take(15) },
                    label = { Text("البداية • سورة:آية") })
                OutlinedTextField(value = assignmentEnd, onValueChange = { assignmentEnd = it.take(15) },
                    label = { Text("النهاية في السورة نفسها • سورة:آية") })
                NotebookPickerButton(onOpen = { picker = NotebookPicker.ASSIGNMENT }) {
                    Text("تاريخ المراجعة: " + assignmentDue)
                }
                if (message.isNotEmpty()) Text(message)
            } }, confirmButton = { TextButton(onClick = { act {
                val first = QuranSearchIndex.address(assignmentStart)
                val last = QuranSearchIndex.address(assignmentEnd)
                require(first != null && last != null && first.first == last.first) { "اختر نطاقًا صحيحًا في سورة واحدة" }
                val taskId = editingAssignment
                if (taskId == null) notebook.assignRange(id, first.first, first.second, last.second, assignmentDue, corpus)
                else notebook.updateAssignment(taskId, first.first, first.second, last.second, assignmentDue, corpus)
                assignmentStudent = null; editingAssignment = null; assignmentStart = ""; assignmentEnd = ""
            } }, enabled = assignmentStart.isNotBlank() && assignmentEnd.isNotBlank()) { Text("احفظ النطاق") } },
            dismissButton = { TextButton(onClick = { assignmentStudent = null; editingAssignment = null }) { Text("إلغاء") } })
    }
    // Hide the editor while a picker is active. Its draft fields remain above
    // the dialog branch; choosing/cancelling a date never writes the notebook.
    when (picker) {
        NotebookPicker.ASSIGNMENT -> NotebookDatePicker(
            runCatching { LocalDate.parse(assignmentDue) }.getOrDefault(LocalDate.now()),
            selected = { assignmentDue = it.toString(); picker = null }, dismissed = { picker = null })
        NotebookPicker.NEW_LESSON, NotebookPicker.EDIT_LESSON -> {
            val editingTime = picker == NotebookPicker.EDIT_LESSON
            val initial = runCatching { LocalDateTime.parse(if (editingTime) editedTime else time) }
                .getOrDefault(LocalDateTime.now())
            NotebookDateTimePicker(initial, selected = {
                if (editingTime) editedTime = it.toString() else time = it.toString()
                picker = null
            }, dismissed = { picker = null })
        }
        null -> Unit
    }
    complaintLesson?.let { id ->
        AlertDialog(onDismissRequest = { complaintLesson = null }, title = { Text("تدوين مشكلة محليًا") },
            text = { Column {
                Text("هذه الملاحظة لا تُرسل لأي جهة. تواصل بنفسك مع ولي الأمر أو الجهة المناسبة عند الحاجة.")
                OutlinedTextField(value = complaint, onValueChange = { complaint = it.take(500) }, label = { Text("الملاحظة") })
            } }, confirmButton = { TextButton(onClick = {
                act { notebook.recordComplaint(id, complaint) }; complaint = ""; complaintLesson = null
            }, enabled = complaint.isNotBlank()) { Text("احفظ على الجهاز") } },
            dismissButton = { TextButton(onClick = { complaintLesson = null }) { Text("إلغاء") } })
    }
}

@Composable
private fun NotebookDeleteDialog(title: String, detail: String, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) },
        text = { Text(detail, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton(onClick = onDelete) { Text("احذف من الدفتر") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } })
}


@Composable
private fun NotebookPickerButton(onOpen: () -> Unit, modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    OutlinedButton(onClick = {
        // Release input through the current editor's window before it detaches.
        keyboard?.hide()
        focus.clearFocus(force = true)
        onOpen()
    }, modifier = modifier, content = content)
}


@Composable
private fun CompletionCard(task: NotebookAssignment, corpus: QuranCorpus) {
    if (task.firstAyah > task.lastAyah || corpus.find(task.chapter, task.firstAyah) == null ||
        corpus.find(task.chapter, task.lastAyah) == null) return
    var shown by remember(task) { mutableStateOf(false) }
    OutlinedButton(onClick = { shown = !shown }) {
        Text(if (shown) "إغلاق بطاقة الإنجاز" else "عرض بطاقة إنجاز المهمة")
    }
    if (shown) Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("إتمام مهمة مراجعة", style = MaterialTheme.typography.titleLarge)
            Text(corpus.info(task.chapter).arabicName + " • " + task.firstAyah + "–" + task.lastAyah)
            Text("سُجّل إتمام المهمة في هذا الدفتر. لا تثبت البطاقة إتقان التلاوة ولا تمنح إجازة أو اعتمادًا.")
        }
    }
}
