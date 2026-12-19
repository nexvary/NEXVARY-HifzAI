package com.nexvary.hifzai

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Before
import android.os.ParcelFileDescriptor
import com.nexvary.hifzai.learning.RuntimeResetStore
import com.nexvary.hifzai.learning.ProgressStore
import com.nexvary.hifzai.learning.RecallObservation
import com.nexvary.hifzai.learning.DifficultyTag
import com.nexvary.hifzai.learning.PracticeKind
import com.nexvary.hifzai.learning.RecallGrade
import com.nexvary.hifzai.learning.TeacherNotebook
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real emulator/device launch proof. Screenshots come from the running app;
 * no static mockups or fabricated UI evidence.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class HifzUiSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Before fun cleanSyntheticTestState() {
        rule.awaitHifzReady()
        rule.onNodeWithText("الإعدادات").performClick()
        rule.waitForIdle()
        click("حذف تقدم الحفظ من الجهاز")
        click("حذف البيانات")
        rule.awaitHifzReady()
    }

    private fun click(text: String) {
        rule.onNodeWithText(text).performScrollTo().performClick()
        rule.waitForIdle()
    }
    private fun screenshot(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.filesDir, name)
        val img = rule.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { stream ->
            check(img.compress(Bitmap.CompressFormat.PNG, 100, stream))
        }
    }

    @Test fun readerReferencesOpenVerifiedPageAndKeepUnavailableNotesClosed() {
        rule.onNodeWithText("المصحف").performClick()
        click("مرجع الآية 1 وموضعها")
        rule.onNodeWithText("تدريب الجزء 1 من بدايته").assertExists()
        rule.onNodeWithText("لا يتوفر تفسير", substring = true).performScrollTo().assertIsDisplayed()
        screenshot("hifz-reference.png")
        click("تدريب الصفحة 1 من بدايته")
        rule.onNodeWithText("جلسة حفظ النطاق").assertExists()
        val session = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext).session()
        check(session?.rangeStart == 1001 && session.rangeEnd == 1007)
    }

    @Test fun supportOnlyRetainsChosenTopicsUntilRemoval() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        rule.onNodeWithText("الإعدادات").performClick()
        click("المساعدة")
        click("تشخيص مشكلة محليًا")
        click("إذن الميكروفون")
        check(store.supportTopics().isEmpty())
        click("احتفظ بنوع المشكلة")
        check(store.supportTopics().single().name == "MIC")
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        click("إذن الميكروفون • مفتوح")
        rule.onNodeWithText("حللت المشكلة • أزلها").performScrollTo().assertIsDisplayed()
        screenshot("hifz-support.png")
        click("English")
        click("Resolved • Remove topic")
        check(store.supportTopics().isEmpty())
    }

    @Test fun overdueGoalCanResumeWithoutChangingItsDates() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        val goal = com.nexvary.hifzai.learning.StudySchedule(com.nexvary.hifzai.learning.GoalUnit.VERSE,
            1001, 1007, java.time.LocalDate.now().toEpochDay() - 10, 7)
        store.schedule = goal
        store.observe(1001, RecallObservation(goal.starts, RecallGrade.GOOD, 0, false, DifficultyTag.NONE, PracticeKind.RECALL))
        click("تفاصيل الخطة اليومية والمراجعات")
        click("ملخص الهدف واستدراك الفائت")
        rule.waitUntil(15000) { rule.onAllNodesWithText("استدرك هذا النطاق").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("نجاح مستقل 1 • متأخر 6").assertExists()
        rule.onNodeWithText("استدرك هذا النطاق").performScrollTo().assertIsDisplayed()
        screenshot("hifz-catch-up.png")
        click("استدرك هذا النطاق")
        rule.onNodeWithText("جلسة حفظ النطاق").assertExists()
        check(store.session()?.rangeStart == 1002 && store.session()?.rangeEnd == 1002)
        check(store.schedule == goal)
    }

    @Test fun browsePastFortyAndReturnToFirstSearchPage() {
        rule.onNodeWithText("المصحف").performClick()
        click("البحث في القرآن والانتقال المباشر")
        rule.onNodeWithText("ابحث بكلمتين أو جزء من آية").performTextInput("من")
        repeat(5) { click("نتائج تالية") }
        rule.onNodeWithText("• صفحة 6 من ", substring = true).performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithText("عرض الآية في المصحف").assertCountEquals(8)
        screenshot("hifz-matches.png")
        repeat(5) { click("نتائج سابقة") }
        rule.onNodeWithText("• صفحة 1 من ", substring = true).assertExists()
    }

    @Test fun manualQuestionRequiresChoiceAndStaysSeparateFromAssessment() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProgressStore(context)
        val corpus = com.nexvary.hifzai.learning.QuranCorpus.load(context)
        rule.onNodeWithText("الحفظ").performClick()
        click("حضّر سؤالًا لمعلّمك")
        click("إلغاء السؤال")
        check(store.questions(corpus).isEmpty())
        repeat(2) {
            click("حضّر سؤالًا لمعلّمك")
            click("احفظ سؤالًا عن النطق")
        }
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        rule.onNodeWithText("الإعدادات").performClick()
        click("أسئلتي للمعلّم • بانتظار المناقشة 1")
        rule.onNodeWithText("حذف السؤال").performScrollTo().assertIsDisplayed()
        screenshot("hifz-questions.png")
        click("ناقشت السؤال مع معلّمي")
        check(store.questions(corpus).single().discussed)
        click("إعادة فتح السؤال")
        check(!store.questions(corpus).single().discussed)
        click("حذف السؤال")
        check(store.questions(corpus).isEmpty() && store.history(1001).isEmpty())
    }

    @Test fun liveSystemFontChangeRecreatesWithoutLosingTheCurrentAttempt() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val initial = context.resources.configuration.fontScale
        val changed = if (initial > 1.2f) 1f else 1.5f
        fun setScale(value: Float) {
            if (kotlin.math.abs(context.resources.configuration.fontScale - value) < 0.01f) {
                rule.awaitHifzReady(); return
            }
            val previous = rule.activity
            val descriptor = instrumentation.uiAutomation.executeShellCommand("settings put system font_scale $value")
            ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
            rule.waitUntil(15000) {
                runCatching { rule.activity !== previous &&
                    kotlin.math.abs(rule.activity.resources.configuration.fontScale - value) < 0.01f
                }.getOrDefault(false)
            }
            rule.awaitHifzReady()
        }
        rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
        repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
        click("تلميح")
        val expected = ProgressStore(context).session()!!
        try {
            setScale(changed)
            org.junit.Assert.assertEquals(expected, ProgressStore(context).session())
            setScale(initial)
            org.junit.Assert.assertEquals(expected, ProgressStore(context).session())
        } finally { setScale(initial) }
    }

    @Test fun repeatedVerifiedLoadsRecreationAndDeletionKeepAttemptStateConsistent() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        repeat(4) {
            rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
            repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
            click("تلميح")
            val expected = store.session()!!
            rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
            org.junit.Assert.assertEquals(expected, store.session())
            rule.onNodeWithText("الإعدادات").performClick(); rule.waitForIdle()
            click("حذف تقدم الحفظ من الجهاز"); click("حذف البيانات")
            rule.awaitHifzReady()
            org.junit.Assert.assertNull(store.session())
            rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
            org.junit.Assert.assertNull(store.session())
        }
    }

    @Test fun rapidRecreationDuringVerificationKeepsOnlyTheLiveActivityAndTheValidAttempt() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
        repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
        click("تلميح")
        val expected = store.session()!!
        // Do not wait for corpus IO between recreations: destroyed Activities
        // must never publish a late composition into a newer Activity.
        repeat(6) { rule.activityRule.scenario.recreate() }
        rule.awaitHifzReady()
        org.junit.Assert.assertEquals(expected, store.session())
        rule.onNodeWithText("الإعدادات").performClick(); rule.waitForIdle()
        click("حذف تقدم الحفظ من الجهاز"); click("حذف البيانات")
        rule.awaitHifzReady()
        org.junit.Assert.assertNull(store.session())
    }

    @Test fun interruptedDeletionRecoversBeforeRestoringTheOldAssistedAttempt() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProgressStore(context)
        val notebook = TeacherNotebook(context)
        notebook.addStudent("بيانات اصطناعية للاستعادة", true)
        rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
        repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
        click("تلميح")
        org.junit.Assert.assertTrue(store.session()!!.hints > 0)
        rule.runOnUiThread {
            check(RuntimeResetStore(context).begin())
            check(store.clear()) // Interruption before the second store is cleared.
        }
        rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
        org.junit.Assert.assertNull(store.session())
        org.junit.Assert.assertTrue(notebook.students().isEmpty())
        org.junit.Assert.assertFalse(RuntimeResetStore(context).pending)
        rule.onNodeWithText("افتح المصحف الكامل • ١١٤ سورة").assertExists()
        rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
        org.junit.Assert.assertEquals(0, store.session()!!.hints)
        org.junit.Assert.assertFalse(store.session()!!.exposed)
        val fresh = store.session()
        rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
        org.junit.Assert.assertEquals(fresh, store.session())
    }

    @Test fun persistentResetRejectsSavedAttemptFromAnOlderDataGeneration() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProgressStore(context)
        rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
        repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
        click("تلميح")
        org.junit.Assert.assertNotNull(store.session())
        rule.runOnUiThread {
            check(store.clear())
            check(RuntimeResetStore(context).advance())
        }
        rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
        org.junit.Assert.assertNull(store.session())
        rule.onNodeWithText("افتح المصحف الكامل • ١١٤ سورة").assertExists()
        rule.onNodeWithText("الحفظ").performClick(); rule.waitForIdle()
        org.junit.Assert.assertEquals(0, store.session()!!.hints)
        org.junit.Assert.assertFalse(store.session()!!.exposed)
    }

    @Test
    fun launchAndOpenFullOfflineMushaf() {
        rule.waitForIdle()
        rule.onNodeWithText("حِفْظ | NEXVARY").assertExists()
        screenshot("hifz-home.png")
        click("النصيحة التالية")
        rule.onNodeWithText("خطوات البداية • 2/3").performScrollTo().assertIsDisplayed()
        screenshot("hifz-introduction.png")
        click("إخفاء الدليل")
        click("افتح المصحف الكامل • ١١٤ سورة")
        rule.waitForIdle()
        rule.onNodeWithText("المصحف الشريف").assertExists()
        rule.onNodeWithText("اختيار السورة • الفاتحة").assertExists()
        screenshot("hifz-reader.png")
    }
    @Test fun multipleBookmarksSurviveRecreationNavigateAcrossChaptersAndDeleteOnlyThePlace() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        store.bookmark(1, 2)
        click("افتح المصحف الكامل • ١١٤ سورة")
        click("أضف علامة للآية 1")
        click("أضف علامة للآية 1")
        click("البحث في القرآن والانتقال المباشر")
        rule.onNodeWithText("سورة:آية مثل ٢:٢٥٥").performTextInput("٢:٢٥٥")
        click("انتقل إلى الآية")
        click("أضف علامة للآية 255")
        click("العلامات المرجعية")
        rule.onNodeWithText("العلامات المرجعية • 2 من 50").assertExists()
        rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
        rule.onNodeWithText("العلامات المرجعية • 2 من 50").assertExists()
        screenshot("hifz-saved-places.png")
        click("رجوع")
        rule.onNodeWithText("اختيار السورة • البقرة").assertExists()
        click("العلامات المرجعية")
        click("حذف علامة الفاتحة • الآية 1")
        rule.onNodeWithText("العلامات المرجعية • 1 من 50").assertExists()
        org.junit.Assert.assertEquals(1 to 2, store.bookmark())
        click("انتقل إلى البقرة • الآية 255")
        rule.onNodeWithText("اختيار السورة • البقرة").assertExists()
        org.junit.Assert.assertEquals(listOf(2255), store.savedPlaces(
            com.nexvary.hifzai.learning.QuranCorpus.load(InstrumentationRegistry.getInstrumentation().targetContext)
        ).map { it.id })
        click("العلامات المرجعية")
        click("حذف علامة البقرة • الآية 255")
        rule.onNodeWithText("لا توجد علامات بعد؛ أضف علامة من بطاقة الآية في المصحف").assertExists()
        val corpus = com.nexvary.hifzai.learning.QuranCorpus.load(
            InstrumentationRegistry.getInstrumentation().targetContext)
        corpus.verses.take(6).forEach { store.addSavedPlace(it.chapter, it.verse, corpus) }
        rule.activityRule.scenario.recreate(); rule.awaitHifzReady()
        click("العلامات التالية")
        rule.onNodeWithText("صفحة 2 من 2").assertExists()
        click("حذف علامة الفاتحة • الآية 6")
        rule.onNodeWithText("العلامات المرجعية • 5 من 50").assertExists()
        rule.onNodeWithText("انتقل إلى الفاتحة • الآية 1").assertExists()
    }

    @Test fun introductionAndPortionSurviveRecreationAndStayLocal() {
        click("English")
        val tip = rule.onNodeWithText("Read the verse.", substring = true)
        val layouts = mutableListOf<TextLayoutResult>()
        tip.performScrollTo().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        check(layouts.isNotEmpty() && layouts.all { it.getParagraphDirection(0) == ResolvedTextDirection.Ltr })
        screenshot("hifz-english-guide.png")
        click("Next tip")
        click("Next tip")
        click("Choose a goal")
        click("هدف حفظ بالآيات أو الصفحات أو الأجزاء")
        click("حفظ الهدف")
        rule.onNodeWithText("الرئيسية").performClick()
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        rule.onNodeWithText("النصيحة التالية").assertDoesNotExist()
        click("افتح حصة الهدف")
        rule.onNodeWithText("جلسة حفظ النطاق").assertExists()
        repeat(3) { click("تابع سُلّم حفظ النطاق") }
        click("تلميح للنطاق")
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        click("سهل")
        rule.onNodeWithText("انتهت جلسة النطاق", substring = true).assertExists()
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        val observation = store.history(1001).single()
        check(observation.hints == 1 && observation.grade == com.nexvary.hifzai.learning.RecallGrade.HARD)
        check(store.session() == null)
        rule.onNodeWithText("الإعدادات").performClick()
        click("إعادة عرض خطوات البداية")
        rule.onNodeWithText("النصيحة التالية").assertExists()
    }

    @Test fun saveAndRemoveLocalReviewWithoutSharingOrChangingTheCorpus() {
        rule.onNodeWithText("المصحف").performClick()
        click("أبلغ عن مشكلة في الآية 1")
        click("حفظ للمراجعة محليًا")
        rule.waitForIdle()
        rule.onNodeWithText("الإعدادات").performClick()
        click("ملاحظات المحتوى المحلية")
        rule.onNodeWithText("راجع الفاتحة • 1").performScrollTo().assertIsDisplayed()
        screenshot("hifz-content-notes.png")
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        click("حذف ملاحظة الفاتحة • 1")
        rule.onNodeWithText("راجع الفاتحة • 1").assertDoesNotExist()
        click("المصادر والتراخيص")
        click("شروط Tanzil الأصلية")
        rule.onNodeWithText("https://tanzil.net/docs/Text_License").assertExists()
        rule.onNodeWithText("البقاء في التطبيق").performClick()
        rule.onNodeWithText("فتح مصدر خارجي").assertDoesNotExist()
    }

    @Test fun englishControlsKeepStudyGoalAndGuestPracticeSeparate() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        click("تفاصيل الخطة اليومية والمراجعات")
        click("هدف حفظ بالآيات أو الصفحات أو الأجزاء")
        click("English")
        click("30 days")
        click("Save goal")
        val saved = checkNotNull(store.schedule)
        check(saved.days == 30)
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        rule.onNodeWithText("Practice this portion").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("الإعدادات").performClick()
        click("تدريب الأطفال بإشراف محلي")
        click("English")
        click("One verse")
        click("Practice as a guest")
        click("I read it • Hide the verse")
        click("I remembered it")
        rule.onNodeWithText("All done. Take a break.").performScrollTo().assertIsDisplayed()
        check(store.history(1001).isEmpty())
        click("End practice")
        check(ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext).schedule == saved)
    }

    @Test fun pageBoundaryPracticeKeepsOriginalEndAndProgress() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        click("الحفظ بالأجزاء والصفحات")
        rule.onNodeWithText("رقم الصفحة").performTextInput("2")
        click("ابدأ حفظ هذا النطاق")
        repeat(4) { click("تجاوز دون تسجيل تقييم") }
        val saved = store.session()
        org.junit.Assert.assertEquals(2005, saved!!.rangeEnd)
        click("تدريب وصل الصفحتين")
        rule.onNodeWithText("أغلق تدريب الوصل").assertDoesNotExist()
        click("أنهيت الوصل • راجع الآية التالية")
        click("أغلق تدريب الوصل")
        org.junit.Assert.assertEquals(saved, store.session())
        org.junit.Assert.assertTrue(store.history(2006).isEmpty())
    }

    @Test fun recoveryLoopPreservesRangePositionAndDoesNotGradeReplays() {
        val store = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        click("الحفظ بالأجزاء والصفحات")
        rule.onNodeWithText("رقم الصفحة").performTextInput("1")
        click("ابدأ حفظ هذا النطاق")
        repeat(3) { click("تابع سُلّم حفظ النطاق") }
        click("نسيت")
        click("تجاوز دون تسجيل تقييم")
        val before = store.session()
        org.junit.Assert.assertEquals(2, before!!.ayah)
        click("استدراك الآيات المتعثرة • 1")
        click("أنهيت المحاولة • اعرض الآية للمراجعة")
        click("أعد تسميع هذا الموضع")
        rule.onNodeWithText("استرجع من سورة الفاتحة الآية 1").assertExists()
        click("العودة إلى جلسة النطاق")
        org.junit.Assert.assertEquals(before, store.session())
        org.junit.Assert.assertEquals(1, store.history(1001).size)
        org.junit.Assert.assertTrue(store.history(1002).isEmpty())
    }

    @Test fun chapterRangeDrillAndAssistedReviewSurviveRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        click("الحفظ بالأجزاء والصفحات")
        rule.onNodeWithText("رقم الصفحة").performTextInput("1")
        click("ابدأ حفظ هذا النطاق")
        click("اختبار عشوائي بلا درجات • حتى خمسة مواضع")
        click("أكمل الآية من أول كلمة")
        click("أنهيت المحاولة • اعرض الآية للمراجعة")
        click("العودة إلى جلسة النطاق")
        val store = ProgressStore(context)
        org.junit.Assert.assertTrue(store.history(1001).isEmpty())
        repeat(3) { click("تابع سُلّم حفظ النطاق") }
        click("تلميح للنطاق")
        rule.activityRule.scenario.recreate()
        rule.awaitHifzReady()
        click("سهل")
        val history = ProgressStore(context).history(1001).single()
        org.junit.Assert.assertEquals(1, history.hints)
        org.junit.Assert.assertEquals(RecallGrade.HARD, history.grade)
        org.junit.Assert.assertEquals(history.epochDay + 1, store.card(1001).dueEpochDay)
        repeat(6) { click("تجاوز دون تسجيل تقييم") }
        rule.onNodeWithText("الخطة اليومية").assertExists()
        org.junit.Assert.assertNull(ProgressStore(context).session())
    }

    @Test
    fun navigateEveryPageAndCaptureRealScreens() {
        rule.waitForIdle()
        screenshot("hifz-home.png")
        click("النصيحة التالية")
        rule.onNodeWithText("خطوات البداية • 2/3").performScrollTo().assertIsDisplayed()
        screenshot("hifz-introduction.png")
        click("إخفاء الدليل")
        click("تفاصيل الخطة اليومية والمراجعات")
        screenshot("hifz-today.png")
        click("هدف حفظ بالآيات أو الصفحات أو الأجزاء")
        click("حفظ الهدف")
        rule.onNodeWithText("تدريب حصة هذا اليوم").performScrollTo().assertIsDisplayed()
        screenshot("hifz-study-goal.png")
        click("إزالة الهدف دون حذف التقدم")
        rule.onNodeWithText("الرئيسية").performClick()
        click("تدريبات الاسترجاع وترتيب الآيات")
        screenshot("hifz-exercises.png")
        rule.onNodeWithText("الرئيسية").performClick()
        click("الحفظ بالأجزاء والصفحات")
        screenshot("hifz-partitions.png")
        rule.onNodeWithText("رقم الصفحة").performTextInput("604")
        click("ابدأ حفظ هذا النطاق")
        screenshot("hifz-range.png")
        click("تدريب بلا مشتتات")
        rule.onNodeWithText("الرئيسية").assertDoesNotExist()
        screenshot("hifz-focus.png")
        click("إظهار أدوات الجلسة")
        rule.onNodeWithText("جلسة حفظ النطاق").assertExists()
        rule.onNodeWithText("بسملة افتتاح السورة • غير مرقمة").assertExists()
        click("تابع سُلّم حفظ النطاق")
        rule.onNodeWithText("المصحف").performClick()
        screenshot("hifz-reader.png")
        click("اختيار السورة • الفاتحة")
        screenshot("hifz-chapters.png")
        rule.onNodeWithText("رجوع").performClick()
        click("البحث في القرآن والانتقال المباشر")
        screenshot("hifz-search.png")
        rule.onNodeWithText("سورة:آية مثل ٢:٢٥٥").performTextInput("٢:٢٥٥")
        click("انتقل إلى الآية")
        rule.onNodeWithText("اختيار السورة • البقرة").assertExists()
        click("أبلغ عن مشكلة في الآية 255")
        rule.onNodeWithText("معاينة بلاغ المحتوى").assertExists()
        rule.onNodeWithText("ترقيم الآية أو مرجعها").performScrollTo().performClick()
        rule.onNodeWithText("مرجع الآية: 2:255", substring = true).assertExists()
        rule.onNodeWithText("نوع الملاحظة: ترقيم الآية أو مرجعها", substring = true).assertExists()
        rule.onNodeWithText("إلغاء البلاغ").performClick()
        rule.onNodeWithText("معاينة بلاغ المحتوى").assertDoesNotExist()
        rule.onNodeWithText("الحفظ").performClick()
        rule.onNodeWithText("اقتراح بداية • لا توجد محاولات مسجلة لهذه الآية")
            .performScrollTo().assertIsDisplayed()
        screenshot("hifz-practice.png")
        repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
        screenshot("hifz-recall.png")
        click("انتقل إلى ربط الآيات")
        click("ربط عكسي من بداية الآية التالية")
        rule.onNodeWithText("استرجع الآية التي تسبق هذه البداية").performScrollTo().assertIsDisplayed()
        screenshot("hifz-reverse.png")
        click("نسيت")
        rule.onNodeWithText("سورة البقرة • الآية 255 من 286").assertExists()
        repeat(3) { click("المرحلة التالية في سُلّم الاسترجاع") }
        click("تدرّب على الآيات المتشابهة لفظيًا")
        screenshot("hifz-similar.png")
        val fixture = ProgressStore(InstrumentationRegistry.getInstrumentation().targetContext)
        val anchor = java.time.LocalDate.now().toEpochDay() - 90
        for (offset in listOf(0, 30, 90)) fixture.observe(1001, RecallObservation(anchor + offset,
            if (offset == 30) RecallGrade.HARD else RecallGrade.GOOD, 0, false, DifficultyTag.NONE, PracticeKind.RECALL))
        rule.onNodeWithText("تقدمي").performClick()
        rule.waitUntil(15000) {
            rule.onAllNodesWithText("آخر ٣٠ يومًا").fetchSemanticsNodes().isNotEmpty()
        }
        screenshot("hifz-insights.png")
        click("متابعة الاسترجاع ونقاط الضعف")
        rule.onNodeWithText("الاسترجاع بعد يوم وأسبوع وأسبوعين").performScrollTo().assertIsDisplayed()
        screenshot("hifz-follow-up.png")
        click("متابعة ٣٠ و٦٠ و٩٠ يومًا")
        rule.onNodeWithText("مجموعة شهر أول نجاح محفوظ").assertExists()
        rule.onNodeWithText("بعد 90 يومًا • 100%").performScrollTo().assertIsDisplayed()
        screenshot("hifz-cohorts.png")
        click("إخفاء الأشهر")
        click("إغلاق متابعة الاسترجاع")
        click("تقويم التدريب وخريطة التقدم")
        rule.onNodeWithText("محاولات بتلميح خلال ٣٠ يومًا").performScrollTo().assertIsDisplayed()
        screenshot("hifz-calendar.png")
        click("عرض الأجزاء")
        rule.onNodeWithText("الجزء 1 •", substring = true).performScrollTo().assertIsDisplayed()
        screenshot("hifz-coverage.png")
        click("إغلاق التقويم والخريطة")
        rule.onNodeWithText("آخر ٣٠ يومًا").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("فترة الثلاثين يومًا السابقة:", substring = true)
            .performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("الإعدادات").performClick()
        screenshot("hifz-settings.png")
        click("تدريب الأطفال بإشراف محلي")
        click("تدريب بلا ملف")
        rule.onNodeWithText("قرأت الآية • أخفها").performScrollTo().assertIsDisplayed()
        screenshot("hifz-short-practice.png")
        click("قرأت الآية • أخفها")
        rule.onNodeWithText("تذكّرتها").assertExists()
        rule.onNodeWithText("الإعدادات").assertDoesNotExist()
        click("أحتاج إلى مراجعة")
        click("إنهاء التدريب")
        rule.onNodeWithText("حفظ التقدم في ملف CSV").performScrollTo().assertIsDisplayed()
        listOf("الخصوصية وحماية الأطفال" to "privacy", "المصادر والتراخيص" to "sources",
            "دفتر المعلم المحلي" to "teachers", "المساعدة" to "help", "حول التطبيق" to "about").forEach { (label, name) ->
            click(label)
            screenshot("hifz-$name.png")
            if (name == "sources") {
                click("ترخيص كود NEXVARY MIT")
                rule.waitUntil(5000) {
                    rule.onAllNodesWithText("Copyright (c) 2026 NEXVARY", substring = true)
                        .fetchSemanticsNodes().isNotEmpty()
                }
                click("إخفاء: ترخيص كود NEXVARY MIT")
                click("شروط Tanzil المحفوظة مع النص الأصلي")
                rule.waitUntil(5000) {
                    rule.onAllNodesWithText("CHANGING IT IS NOT ALLOWED", substring = true)
                        .fetchSemanticsNodes().isNotEmpty()
                }
                click("إخفاء: شروط Tanzil المحفوظة مع النص الأصلي")
            }
            rule.onNodeWithText("الإعدادات").performClick()
        }
        click("تفريغ صوتي محلي تجريبي")
        rule.onNodeWithText("ابدأ تسميعًا محليًا تجريبيًا").assertExists()
        rule.onAllNodesWithText("سُجل تقييم", substring = true).assertCountEquals(0)
        screenshot("hifz-asr.png")
        rule.onNodeWithText("الإعدادات").performClick()
        click("دليل القراء")
        screenshot("hifz-reciters.png")
        click("قرّاء السعودية")
        rule.onNodeWithText("محمد صديق المنشاوي").assertDoesNotExist()
        rule.onNodeWithText("ماهر المعيقلي").assertExists()
        rule.onNodeWithText("نتائج الدليل • 3").performScrollTo().assertIsDisplayed()
        screenshot("hifz-country.png")
        click("قرّاء مصر")
        rule.onNodeWithText("ماهر المعيقلي").assertDoesNotExist()
        rule.onNodeWithText("محمد صديق المنشاوي").assertExists()
        click("مساحة التلاوات المحلية")
        rule.waitUntil(10000) { rule.onAllNodesWithText("عدد الملفات", substring = true).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("عدد الملفات", substring = true).performScrollTo()
        screenshot("hifz-audio-storage.png")
        click("فحص بصمات الملفات والحقوق")
        rule.waitUntil(10000) { rule.onAllNodesWithText("مطابق للسجل", substring = true).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("الفحص يخص النسخ", substring = true).performScrollTo().assertIsDisplayed()
        screenshot("hifz-audit.png")
    }

}
