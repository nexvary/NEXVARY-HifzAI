# مصفوفة المراحل 002–220 — أدلة وحالة فعلية

> نطاق القارئ محلي وفق LOCAL_ONLY_SCOPE.md. متطلبات الأكاديمية المتصلة في السجل التاريخي اختيارية وخارج الإصدار المحلي؛ ليست منجزة ولا تمنع الإصدار المحلي بمفردها. الخصوصية المحلية والحقوق والتقييم والعرض ما زالت مطلوبة.

كل المراحل الـ219 موجودة. أساس السجل التاريخي: `3492ee58aa7a4c44afcc930dc32874a620353994`.

متابعة الصفوف049/054/056/057/069/070/170/191 مرتبطة بالمصدر `1f97d35df3b5e00c3330f5df11805455900a103d`، كما في continuation_audit داخل JSON. بقية الصفوف تحتفظ بأدلتها التاريخية؛ لا قبول نهائي جديد.

الحالة «جزئي» تصف وجود تنفيذ أو جزء من بنيته؛ لا تعني تحقيق كل وظيفة في عنوان المرحلة. لا مربعات إنجاز تُملأ آليًا. البنية القابلة للربط ليست ميزة نهائية. `PHASE_EVIDENCE.json` يحتوي ملفات التنفيذ وCommit لكل ملف والاختبارات والمانع لكل مرحلة.

| المرحلة | الوظيفة المطلوبة | الحالة | التنفيذ والقيود |
|---|---|---|---|
| 002 | Audit GitHub HEAD and existing code | جزئي / غير مقبول نهائيًا | AUDIT_2026-10-14.md؛ التدقيق الأولي مثبت؛ الإصلاحات اللاحقة لها أدلة مستقلة |
| 003 | Repair the Android SDK CI bootstrap | جزئي / غير مقبول نهائيًا | android.yml؛ راجع نتيجة CI لنفس commit؛ لا يغطي فحص القرآن البصري |
| 004 | Produce verifiable debug APK and checksum | جزئي / غير مقبول نهائيًا | android.yml • إيصال مصدر وبصمة Debug فقط، دون نقل الحزمة أو تأهيل Release |
| 005 | Establish README and architecture decisions | جزئي / غير مقبول نهائيًا | README.md, LOCAL_090.md • قرارات معمارية وحدود نموذج التطوير، لا قبول إنتاجي |
| 006 | Freeze canonical Quran text interfaces | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 007 | Add full-corpus structural validation | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 008 | Verify independently pinned source hashes | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 009 | Document text and recitation licensing | جزئي / غير مقبول نهائيًا | NOTICE.md, THIRD_PARTY_CONTENT_REGISTER.md, RecitationRights.kt؛ النص والخط موثقان؛ لا تراخيص تسجيلات خارجية معتمدة |
| 010 | Add provenance fields and versioning | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 011 | Prevent mutation of canonical text | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 012 | Add representative Quran text tests | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 013 | Provide right-to-left Arabic baseline | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 014 | Add accessibility labels for all controls | جزئي / غير مقبول نهائيًا | MainActivity.kt, AdaptiveBottomNavigation.kt • تحجيم العنوان وصفوف الاختيار ودلالات التحديد، لا جهاز قابل للطي أو اختبار TalkBack ميداني |
| 015 | Persist review progress locally | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 016 | Add reset confirmation for user data | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 017 | Separate UI, domain and persistence | جزئي / غير مقبول نهائيًا | TeacherQuestions.kt, TeacherQuestion.kt, ProgressStore.kt • فصل مسار الأسئلة، ما زال النشاط ينفذ بعض التنسيق والتخزين |
| 018 | Document demo-vs-production status | جزئي / غير مقبول نهائيًا | README.md, LOCAL_090.md • قرارات معمارية وحدود نموذج التطوير، لا قبول إنتاجي |
| 019 | Implement protected secrets policy | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 020 | Define first end-to-end release gate | جزئي / غير مقبول نهائيًا | prepare_review_bundle.py, READINESS.json, SCHOLARLY_REVIEW_DOSSIER.md؛ بوابة مانعة موجودة؛ الحزمة والطلب النهائي والإصدار المعتمد غير مكتملة |
| 021 | Provide first-run learning introduction | جزئي / غير مقبول نهائيًا | StartHere.kt, MainActivity.kt, ProgressStore.kt • دليل ثنائي اللغة وحصة اليوم والتقدم الذاتي، بانتظار تجربة متعلمين |
| 022 | Let learners choose memorization goal | جزئي / غير مقبول نهائيًا | StudySchedule.kt, ScheduleControls.kt, GoalCoverage.kt, ProgressStore.kt • استدراك أول فجوة متأخرة في الهدف وفق آخر 30 محاولة، بلا ادعاء إتقان |
| 023 | Create surah and ayah selector | جزئي / غير مقبول نهائيًا | MainActivity.kt, QuranSearchIndex.kt؛ اختيار سورة وآية موجود؛ تقسيم عرض 8 آيات ليس صفحات المدينة |
| 024 | Add read-first practice stage | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt؛ تقييم ذاتي؛ التكيف والقيمة التعليمية يحتاجان تقييمًا مستقلًا |
| 025 | Implement progressive word concealment | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt؛ تقييم ذاتي؛ التكيف والقيمة التعليمية يحتاجان تقييمًا مستقلًا |
| 026 | Add full-verse active recall | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt؛ تقييم ذاتي؛ التكيف والقيمة التعليمية يحتاجان تقييمًا مستقلًا |
| 027 | Add optional first-word hints | جزئي / غير مقبول نهائيًا | HifzEngine.kt, MainActivity.kt, RangePracticeScreen.kt • تلميح طرفي منفصل عن الأصل، يحتاج مراجعة عرض وتعليم |
| 028 | Track hint usage in review events | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 029 | Implement verse transition practice | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt؛ تقييم ذاتي؛ التكيف والقيمة التعليمية يحتاجان تقييمًا مستقلًا |
| 030 | Add reverse transition prompts | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, MainActivity.kt • ربط عكسي داخل السورة فقط، بانتظار دليل الجهاز |
| 031 | Add end-of-page continuation practice | جزئي / غير مقبول نهائيًا | QuranPartitions.kt, PartitionPickerScreen.kt, RangePracticeScreen.kt؛ نطاق أجزاء وصفحات مثبت؛ تدريب إكمال نهاية الصفحة إلى التالية وأهداف مقاطع مخصصة غير مكتملين |
| 032 | Allow learner-supplied segment goals | جزئي / غير مقبول نهائيًا | QuranPartitions.kt, PartitionPickerScreen.kt, RangePracticeScreen.kt, ScheduleControls.kt, GoalCoverage.kt, ProgressStore.kt • استدراك أول فجوة متأخرة في الهدف وفق آخر 30 محاولة، بلا ادعاء إتقان |
| 033 | Provide repetition without losing place | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt؛ تقييم ذاتي؛ التكيف والقيمة التعليمية يحتاجان تقييمًا مستقلًا |
| 034 | Support slow learners with shorter tasks | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt, ShortPractice.kt • اختيار آية إلى ثلاث في السورة، بانتظار تقييم مستخدمين |
| 035 | Allow manual replay of failed items | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt؛ تقييم ذاتي؛ التكيف والقيمة التعليمية يحتاجان تقييمًا مستقلًا |
| 036 | Add review due-date display | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 037 | Separate memorization from revision modes | جزئي / غير مقبول نهائيًا | LearningPlan.kt, LearningGoalControls.kt • ميزانيات مستقلة وخيارات حفظ فقط أو مراجعة فقط، دون دراسة أثر |
| 038 | Add recovery drill for forgotten ayat | جزئي / غير مقبول نهائيًا | RecallLadder.kt, HifzEngine.kt, MainActivity.kt, ScheduleControls.kt, GoalCoverage.kt, ProgressStore.kt • استدراك أول فجوة متأخرة في الهدف وفق آخر 30 محاولة، بلا ادعاء إتقان |
| 039 | Enable saved stop points | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 040 | Test entire memorization flow on device | جزئي / غير مقبول نهائيًا | RangePracticeScreen.kt, ScheduleControls.kt • حصة يومية مع تلميح وإعادة إنشاء وحدّ الدرجة، لا تجربة بشرية |
| 041 | Implement single-screen focus practice | جزئي / غير مقبول نهائيًا | RangePracticeScreen.kt, MainActivity.kt • إخفاء التنقل والأدوات في النطاق، يلزم اختبار استخدام ميداني |
| 042 | Design clear home dashboard | جزئي / غير مقبول نهائيًا | StartHere.kt, MainActivity.kt, ProgressStore.kt • دليل ثنائي اللغة وحصة اليوم والتقدم الذاتي، بانتظار تجربة متعلمين |
| 043 | Provide full in-app back navigation | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 044 | Make large readable touch targets | جزئي / غير مقبول نهائيًا | ShortPractice.kt, ChildProfiles.kt • أزرار كبيرة وتبديل العربية والإنجليزية في التدريب القصير وإعداد الهدف، يلزم تدقيق شامل |
| 045 | Support tablets and foldables | جزئي / غير مقبول نهائيًا | MainActivity.kt, AdaptiveBottomNavigation.kt • تحجيم العنوان وصفوف الاختيار ودلالات التحديد، لا جهاز قابل للطي أو اختبار TalkBack ميداني |
| 046 | Design authentic Quran reading typography | جزئي / غير مقبول نهائيًا | amiri_quran.ttf, MainActivity.kt, NOTICE.md؛ تغطية المحارف لا تثبت سلامة تركيب كل علامة على كل جهاز |
| 047 | Add controlled text-size settings | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 048 | Support contrast-friendly dark mode | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 049 | Provide optional bright reading mode | جزئي / غير مقبول نهائيًا | AppAppearance.kt, HifzTheme.kt, MainActivity.kt؛ الوضع الفاتح/الداكن/النظام وحفظ الاختيار منفذ؛ CI ولقطات المصدر الحالي والقبول البصري/الأجهزة الفعلية مطلوبة. |
| 050 | Use real vector icons and labels | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 051 | Keep all Arabic screens fully RTL | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 052 | Preserve LTR for URLs and numbers | جزئي / غير مقبول نهائيًا | LocalReviewControls.kt, MainActivity.kt • اتجاه صريح للرابط والبصمة والقيم، لا يشمل تدقيق كل النصوص المختلطة |
| 053 | Improve TalkBack navigation order | جزئي / غير مقبول نهائيًا | AdaptiveBottomNavigation.kt, StartHere.kt • ترتيب دلالي للتبويبات وعناوين الدليل، لا يثبت عمل TalkBack ميدانيًا |
| 054 | Add screen-reader friendly verse indices | جزئي / غير مقبول نهائيًا | MainActivity.kt, CanonicalQuranText.kt؛ وصف رقم الآية ودلالات العناوين موجودان؛ ليست مراجعة TalkBack شاملة. |
| 055 | Offer minimal distraction mode | جزئي / غير مقبول نهائيًا | RangePracticeScreen.kt, MainActivity.kt • إخفاء التنقل والأدوات في النطاق، يلزم اختبار استخدام ميداني |
| 056 | Support font scaling without clipping | جزئي / غير مقبول نهائيًا | MainActivity.kt, APPEARANCE_2026-11-03.md؛ مصفوفة أربع أجهزة عند الخطين1/1.5؛ نتائج المصدر الحالي وفحص اللقطات مطلوبة؛ لا قبول كل التشكيل أو الأجهزة الفعلية. |
| 057 | Handle rotation without losing session | جزئي / غير مقبول نهائيًا | MainActivity.kt, RuntimeResetStore.kt, LocalDataReset.kt؛ حفظ المحاولة الصحيحة مع رفض الجيل المحذوف واستكمال الحذف المعلق قبل الاستعادة؛ مشكلة SlotWriter لا تعتبر مثبتة الحل دون CI مطابق. |
| 058 | Show empty and error states | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 059 | Clarify microphone permissions in UI | جزئي / غير مقبول نهائيًا | MainActivity.kt؛ تنفيذ الواجهة موجود؛ فحص الهاتف والتابلت وTalkBack والخط الكبير ليس مثبتًا بعد |
| 060 | Run usability sessions with learners | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 061 | Define licensed recitation contracts | جزئي / غير مقبول نهائيًا | ReciterCatalog.kt, RecitationRights.kt؛ دليل أسماء وحقول حقوق فقط؛ لا مصادر تسجيلات معتمدة أو معلمين موثقين |
| 062 | Design reciter profile schema | جزئي / غير مقبول نهائيًا | ReciterCatalog.kt, RecitationRights.kt؛ دليل أسماء وحقول حقوق فقط؛ لا مصادر تسجيلات معتمدة أو معلمين موثقين |
| 063 | Record Egyptian reciters metadata | جزئي / غير مقبول نهائيًا | ReciterCatalog.kt, RecitationRights.kt؛ دليل أسماء وحقول حقوق فقط؛ لا مصادر تسجيلات معتمدة أو معلمين موثقين |
| 064 | Record Saudi reciters metadata | جزئي / غير مقبول نهائيًا | ReciterCatalog.kt, RecitationRights.kt؛ دليل أسماء وحقول حقوق فقط؛ لا مصادر تسجيلات معتمدة أو معلمين موثقين |
| 065 | Link each recording to chapter and ayah | جزئي / غير مقبول نهائيًا | LocalRecitationLibrary.kt, RecitationCatalog.kt, OfflineAudioStore.kt, ReviewedImport.kt, RecordingStorage.kt • فحص اختياري للبصمات والأهلية دون تغيير الملفات، لا مادة صوتية مأذونة |
| 066 | Verify recording provenance and rights | جزئي / غير مقبول نهائيًا | THIRD_PARTY_CONTENT_REGISTER.md, RecitationRights.kt؛ حقول المنع موجودة؛ لا وثائق أذون تسجيلات فعلية |
| 067 | Build streaming audio adapter | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 068 | Add background audio service | جزئي / غير مقبول نهائيًا | RecitationPlaybackService.kt • جلسة وسائط وأوامر اصطناعية، يلزم جهاز وسماعة وحقوق |
| 069 | Enable verse repeat and sequence | جزئي / غير مقبول نهائيًا | LocalRecitationQueue.kt, RecitationRangeCursor.kt, LicensedRecitationPlayer.kt؛ تكرار الآية والنطاق كله محدود ومستقل وإعادة فحص كل ملف عند العودة؛ نغمات اصطناعية، لا مكتبة قارئ أو أصول مرخصة أو خدمة خلفية. |
| 070 | Provide adjustable playback speed | جزئي / غير مقبول نهائيًا | LocalRecitationQueue.kt, LocalAudioPlayer.kt؛ تعديل السرعة0.5–1.5 دون بدء أو استئناف تلقائي؛ اختبارات النغمات المطابقة للمصدر مطلوبة، وواجهة المكتبة باقية. |
| 071 | Design gapless ayah transitions | جزئي / غير مقبول نهائيًا | LocalAudioPlayer.kt, LocalRecitationQueue.kt • إشعار اكتمال بدل انتظار دورة الاستطلاع، لا يوجد قياس يثبت انعدام الفجوة |
| 072 | Add pause and resume state | جزئي / غير مقبول نهائيًا | LicensedRecitationPlayer.kt, LocalAudioPlayer.kt, PrivateAudioControls.kt؛ مشغل محلي فعلي: استئناف وتكرار وسرعة وانتقال وفقدان تركيز الصوت؛ اختبارات بنغمات وميكروفون، لا تلاوات خارجية مرخصة ولا تشغيل خلفية أو مزامنة آيات |
| 073 | Support headset media controls | جزئي / غير مقبول نهائيًا | RecitationPlaybackService.kt • جلسة وسائط وأوامر اصطناعية، يلزم جهاز وسماعة وحقوق |
| 074 | Enable approved offline downloads | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 075 | Manage offline audio storage quotas | جزئي / غير مقبول نهائيًا | LocalRecitationLibrary.kt, RecitationCatalog.kt, OfflineAudioStore.kt, ReviewedImport.kt, RecordingStorage.kt • فحص اختياري للبصمات والأهلية دون تغيير الملفات، لا مادة صوتية مأذونة |
| 076 | Apply recording expiration conditions | جزئي / غير مقبول نهائيًا | LocalRecitationLibrary.kt, RecitationCatalog.kt, OfflineAudioStore.kt, ReviewedImport.kt, RecordingStorage.kt • فحص اختياري للبصمات والأهلية دون تغيير الملفات، لا مادة صوتية مأذونة |
| 077 | Design favorite reciter setting | جزئي / غير مقبول نهائيًا | ProgressStore.kt, MainActivity.kt • تفضيل محلي، لا يمنح إذن استماع أو توزيع |
| 078 | Support multiple authorized narrations | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 079 | Provide playable sample validation | جزئي / غير مقبول نهائيًا | RecitationPlaybackService.kt, probe_disconnected.sh • نغمة مولدة واختبار دون شبكة، لا تسجيل مأذون أو شبكة متذبذبة فعلية |
| 080 | Test low-connectivity playback | جزئي / غير مقبول نهائيًا | RecitationPlaybackService.kt, probe_disconnected.sh • نغمة مولدة واختبار دون شبكة، لا تسجيل مأذون أو شبكة متذبذبة فعلية |
| 081 | Define ASR evaluation corpus | جزئي / غير مقبول نهائيًا | evaluate_recitation.py • بنية مجموعة تقييم ومعدلات حسب الآية على عينات اصطناعية، لا بيانات بشرية معتمدة |
| 082 | Collect consented recitation examples | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 083 | Measure Egyptian Arabic recitation variations | جزئي / غير مقبول نهائيًا | evaluate_recitation.py, compare_recitation.py • أداة تحليل كلمات موزونة بالتساوي للمتحدثين بحسب المنطقة، أمثلة اصطناعية فقط دون قياس لهجات أو دقة فعلية |
| 084 | Measure Saudi recitation variations | جزئي / غير مقبول نهائيًا | evaluate_recitation.py, compare_recitation.py • أداة تحليل كلمات موزونة بالتساوي للمتحدثين بحسب المنطقة، أمثلة اصطناعية فقط دون قياس لهجات أو دقة فعلية |
| 085 | Baseline word alignment accuracy | جزئي / غير مقبول نهائيًا | evaluate_recitation.py, compare_recitation.py • أداة تحليل كلمات موزونة بالتساوي للمتحدثين بحسب المنطقة، أمثلة اصطناعية فقط دون قياس لهجات أو دقة فعلية |
| 086 | Build offline-capable ASR prototype | جزئي / غير مقبول نهائيًا | LocalTranscription.kt, NativeWhisper.kt, LocalWhisperModel.kt, hifz_whisper.cpp, CMakeLists.txt, LOCAL_ASR_MODEL.md, WhisperWorkerService.kt • قياس زمن ومهلة وعزل العملية، ينقص قياس الذاكرة والحرارة على ARM |
| 087 | Measure false positives by verse | جزئي / غير مقبول نهائيًا | evaluate_recitation.py • بنية مجموعة تقييم ومعدلات حسب الآية على عينات اصطناعية، لا بيانات بشرية معتمدة |
| 088 | Measure false negatives by verse | جزئي / غير مقبول نهائيًا | evaluate_recitation.py • بنية مجموعة تقييم ومعدلات حسب الآية على عينات اصطناعية، لا بيانات بشرية معتمدة |
| 089 | Separate omitted-word vs substitution signals | جزئي / غير مقبول نهائيًا | LexicalAlignment.kt, LocalTranscriptionScreen.kt • مواضع احتمالية، دقة العينات البشرية مجهولة |
| 090 | Provide uncertainty thresholds | جزئي / غير مقبول نهائيًا | RecitationAssessment.kt؛ واجهة قارئ صوت ومقارنة محدودة مع حالة عدم اليقين؛ لا نموذج تعرف صوتي مستقل التقييم |
| 091 | Suppress low-confidence automated judgments | جزئي / غير مقبول نهائيًا | RecitationAssessment.kt؛ واجهة قارئ صوت ومقارنة محدودة مع حالة عدم اليقين؛ لا نموذج تعرف صوتي مستقل التقييم |
| 092 | Do not grade makharij by text match alone | جزئي / غير مقبول نهائيًا | RecitationAssessment.kt؛ واجهة قارئ صوت ومقارنة محدودة مع حالة عدم اليقين؛ لا نموذج تعرف صوتي مستقل التقييم |
| 093 | Allow recitation replay for users | جزئي / غير مقبول نهائيًا | PrivateRecitationPractice.kt, MainActivity.kt؛ تسجيل اختياري مؤقت للاستماع الذاتي؛ لا تصحيح آلي |
| 094 | Provide expert escalation workflow | جزئي / غير مقبول نهائيًا | TeacherQuestions.kt, TeacherQuestion.kt, LocalTranscriptionScreen.kt • سؤال محلي ومقارنة اختيارية للمسودة، دون إحالة إلكترونية أو حكم متخصص |
| 095 | Implement correction consent control | جزئي / غير مقبول نهائيًا | TeacherQuestions.kt, TeacherQuestion.kt, LocalTranscriptionScreen.kt • سؤال محلي ومقارنة اختيارية للمسودة، دون إحالة إلكترونية أو حكم متخصص |
| 096 | Avoid recording storage by default | جزئي / غير مقبول نهائيًا | PrivateRecitationPractice.kt, MainActivity.kt؛ تسجيل اختياري مؤقت للاستماع الذاتي؛ لا تصحيح آلي |
| 097 | Provide opt-in encrypted recordings | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 098 | Evaluate tajweed with qualified teachers | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 099 | Measure latency and resource needs | جزئي / غير مقبول نهائيًا | WhisperWorkerService.kt, LocalTranscription.kt • قياس زمن ومهلة وعزل العملية، ينقص قياس الذاكرة والحرارة على ARM |
| 100 | Gate voice grading behind validation | جزئي / غير مقبول نهائيًا | RecitationAssessment.kt؛ واجهة قارئ صوت ومقارنة محدودة مع حالة عدم اليقين؛ لا نموذج تعرف صوتي مستقل التقييم |
| 101 | Define per-ayah memory fingerprint | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 102 | Track unaided recall events | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 103 | Track hint-dependent recall events | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 104 | Track transition misses | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 105 | Track repetitions and lapses | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 106 | Implement due-review priority | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt, LearningPlan.kt • تدوير أدوار المراجعة، دون معايرة تعليمية |
| 107 | Add adaptive masking difficulty | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 108 | Model similarity confusion indicators | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 109 | Add differentiated recency scores | جزئي / غير مقبول نهائيًا | LearningPlan.kt • ترجيح الحداثة لاقتراح التمرين فقط |
| 110 | Create daily workload budget | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 111 | Tune review intervals empirically | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 112 | Allow learner to override training plan | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 113 | Explain recommended drills transparently | جزئي / غير مقبول نهائيًا | AdaptivePractice.kt, RecallLadder.kt, ProgressStore.kt, MainActivity.kt؛ بصمة محلية وتوصيات وميزانية؛ فعالية التكيف والمراجعة تحتاج تجربة مستقلة |
| 114 | Add confidence estimate to model choices | جزئي / غير مقبول نهائيًا | LearningPlan.kt, MainActivity.kt • حساسية حذف محاولة واحدة، لا ثقة احتمالية معايرة |
| 115 | Track long-term retention cohorts | جزئي / غير مقبول نهائيًا | RecallFollowUp.kt, FollowUpPanel.kt, ProgressStore.kt • أشهر أول نجاح محفوظ بحسب آخر 30 محاولة، لا دراسة ميدانية |
| 116 | Add weekly learning trends | جزئي / غير مقبول نهائيًا | PracticeCalendar.kt, PracticeInsights.kt, LearningPlan.kt • سجل محدود بثلاثين محاولة لكل آية، لا يثبت الإتقان |
| 117 | Measure improvement by practice mode | جزئي / غير مقبول نهائيًا | LearningPlan.kt, MainActivity.kt • فرق أسبوعي بالنقاط المئوية للمحاولات المحتفظ بها فقط، تقييم ذاتي |
| 118 | Detect disengagement with consent | جزئي / غير مقبول نهائيًا | GentleReturnPolicy.kt, ProgressStore.kt, MainActivity.kt • اقتراح محلي بموافقة قابلة للسحب دون سلسلة إلزامية أو إشعار، لا تنبؤ سلوكي |
| 119 | Avoid addictive or misleading streaks | جزئي / غير مقبول نهائيًا | GentleReturnPolicy.kt, ProgressStore.kt, MainActivity.kt • اقتراح محلي بموافقة قابلة للسحب دون سلسلة إلزامية أو إشعار، لا تنبؤ سلوكي |
| 120 | Calibrate algorithm by human study outcomes | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 121 | Specify teacher registration and consent | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 122 | Design Quran teacher verification | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 123 | Verify certificates without public identity leakage | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 124 | Offer Egypt region filtering | جزئي / غير مقبول نهائيًا | TeacherNotebook.kt, TeacherNotebookScreen.kt • تصنيف مواعيد محلية وتوافق مع تفضيلات قديمة، دون دليل أشخاص أو ترحيل قاعدة خادم |
| 125 | Offer Saudi Arabia region filtering | جزئي / غير مقبول نهائيًا | TeacherNotebook.kt, TeacherNotebookScreen.kt • تصنيف مواعيد محلية وتوافق مع تفضيلات قديمة، دون دليل أشخاص أو ترحيل قاعدة خادم |
| 126 | Add teacher availability calendar | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 127 | Design class booking workflow | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 128 | Support students and guardians roles | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 129 | Provide private live teaching sessions | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 130 | Create teacher correction notes | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 131 | Enable human quality review queue | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 132 | Add student progress with permissions | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 133 | Provide teacher-assigned revision plan | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 134 | Design parental consent for minors | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 135 | Add safety and abuse-report workflow | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 136 | Build controlled messaging policies | جزئي / غير مقبول نهائيًا | REVIEW_PROTOCOL_0100.md, TeacherQuestions.kt • سياسة منع التواصل المباشر وأسئلة خاصة، لا مراسلات فعلية |
| 137 | Manage teacher schedule changes | جزئي / غير مقبول نهائيًا | service.py, server.py, console.html, console.js, ACADEMY_SERVICE.md, TeacherNotebook.kt؛ خادم داخلي وقاعدة وصلاحيات ومراجعة بشرية وحجز وخطط وبلاغات ولوحة ويب؛ غير مربوط بـAndroid أو منشور، ولا تحقق فعلي من الهوية أو الوصاية أو المؤهلات؛ القبول النهائي معلق |
| 138 | Issue completion attestations not ijazat | جزئي / غير مقبول نهائيًا | TeacherNotebookScreen.kt, TeacherNotebook.kt • بطاقة محلية تزول بإعادة فتح المهمة، لا إجازة أو توثيق رسمي |
| 139 | Define documented ijazah verification | جزئي / غير مقبول نهائيًا | REVIEW_PROTOCOL_0100.md • إجراء مكتوب فقط، الاختبارات لقيود مساندة ولا لجنة مشكلة أو مؤهل تم التحقق منه |
| 140 | Pilot with approved Quran teachers | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 141 | Establish scholarly review board guidelines | جزئي / غير مقبول نهائيًا | REVIEW_PROTOCOL_0100.md • إجراء مكتوب فقط، الاختبارات لقيود مساندة ولا لجنة مشكلة أو مؤهل تم التحقق منه |
| 142 | Specify Quran text provenance checks | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 143 | Register teaching methodology sources | جزئي / غير مقبول نهائيًا | OPEN_SOURCE_RESEARCH.md, RecitationAssessment.kt, RELEASE_GATES.md؛ وثائق وحدود معلنة؛ لا تقييم علمي مستقل أو موافقات قانونية موثقة |
| 144 | Define metadata for classical reciters | جزئي / غير مقبول نهائيًا | reciter_editor.py, LOCAL_REVIEW_090.md • تاريخ تحرير مستقل وبصمات لمراجع السيرة، لا تحقق بشري أو سير منشورة |
| 145 | Define metadata for contemporary reciters | جزئي / غير مقبول نهائيًا | reciter_editor.py, LOCAL_REVIEW_090.md • تاريخ تحرير مستقل وبصمات لمراجع السيرة، لا تحقق بشري أو سير منشورة |
| 146 | Add verified biography editor | جزئي / غير مقبول نهائيًا | reciter_editor.py, LOCAL_REVIEW_090.md • تاريخ تحرير مستقل وبصمات لمراجع السيرة، لا تحقق بشري أو سير منشورة |
| 147 | Track editorial changes and approvals | جزئي / غير مقبول نهائيًا | reciter_editor.py, LOCAL_REVIEW_090.md • تاريخ تحرير مستقل وبصمات لمراجع السيرة، لا تحقق بشري أو سير منشورة |
| 148 | Build tafsir content attribution layer | جزئي / غير مقبول نهائيًا | VerseReference.kt, VerseReferencePanel.kt • طبقة نسبة وعرض مشروط مستقل، لا نص تفسير مأذون في الحزمة |
| 149 | Create carefully scoped verse explanation view | جزئي / غير مقبول نهائيًا | VerseReference.kt, VerseReferencePanel.kt • طبقة نسبة وعرض مشروط مستقل، لا نص تفسير مأذون في الحزمة |
| 150 | Validate narration-specific differences | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 151 | Document qiraat handling boundaries | جزئي / غير مقبول نهائيًا | OPEN_SOURCE_RESEARCH.md, RecitationAssessment.kt, RELEASE_GATES.md؛ وثائق وحدود معلنة؛ لا تقييم علمي مستقل أو موافقات قانونية موثقة |
| 152 | Avoid blending incompatible riwayat | جزئي / غير مقبول نهائيًا | OPEN_SOURCE_RESEARCH.md, RecitationAssessment.kt, RELEASE_GATES.md؛ وثائق وحدود معلنة؛ لا تقييم علمي مستقل أو موافقات قانونية موثقة |
| 153 | Add vetted tajweed learning modules | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 154 | Identify ambiguous recitation cases | جزئي / غير مقبول نهائيًا | OPEN_SOURCE_RESEARCH.md, RecitationAssessment.kt, RELEASE_GATES.md؛ وثائق وحدود معلنة؛ لا تقييم علمي مستقل أو موافقات قانونية موثقة |
| 155 | Build report-content-error workflow | جزئي / غير مقبول نهائيًا | ContentReportDialog.kt, LocalReviewControls.kt, ReferencePolicy.kt • حفظ مرجع وفئة محليًا ومراجعة وحذف، لا نظام تذاكر أو تصحيح تلقائي |
| 156 | Require two-person editorial review | جزئي / غير مقبول نهائيًا | verify_recording_register.py, PackagedRegister.kt • فصل أدلة مراجعة الحق والمرجع الصوتي، لا تحقق من الهوية ولا موافقة فعلية |
| 157 | Track licensing for rare recordings | جزئي / غير مقبول نهائيًا | NOTICE.md, THIRD_PARTY_CONTENT_REGISTER.md, RecitationRights.kt؛ النص والخط موثقان؛ لا تراخيص تسجيلات خارجية معتمدة |
| 158 | Implement external link validation | جزئي / غير مقبول نهائيًا | ReferencePolicy.kt, LocalReviewControls.kt, MainActivity.kt • قائمة روابط حرفية ومعاينة وإلغاء، لا فحص لتغييرات الوجهة الخارجية |
| 159 | Preserve historical recording attribution | جزئي / غير مقبول نهائيًا | NOTICE.md, THIRD_PARTY_CONTENT_REGISTER.md, RecitationRights.kt؛ النص والخط موثقان؛ لا تراخيص تسجيلات خارجية معتمدة |
| 160 | Publish content correction policy | جزئي / غير مقبول نهائيًا | LOCAL_REVIEW_090.md, LocalReviewControls.kt • سياسة تصحيح ومسار إبلاغ محلي، بانتظار مراجعة مستقلة |
| 161 | Specify minimal data collection | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 162 | Document clear privacy notice | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 163 | Complete data inventory | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 164 | Audit Android permissions | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 165 | Keep API secrets off the client | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 166 | Design authorized server proxy | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 167 | Add HTTPS security review | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 168 | Establish encryption-at-rest threat model | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 169 | Implement secure authentication when needed | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 170 | Provide local data deletion | جزئي / غير مقبول نهائيًا | MainActivity.kt, RuntimeResetStore.kt, LocalDataReset.kt؛ سجل حذف مؤكد مسبق واستكمال بعد الانقطاع؛ فساد السجل يحظر الاستعادة دون حذف غير مطلوب. قبول Android/الأجهزة الحقيقية معلق. |
| 171 | Add export of user progress | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 172 | Support anonymous local mode | جزئي / غير مقبول نهائيًا | ProgressCsv.kt وMainActivity.kt؛ تصدير عدادات الآيات بترتيب المصحف عبر منتقي Android، مع الملخص النصي؛ تحقق المحاكي لهذا التغيير والأجهزة الفعلية مطلوب |
| 173 | Define cloud opt-in consent | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 174 | Protect children's data by default | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 175 | Prevent raw microphone log collection | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 176 | Review third-party SDK telemetry | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 177 | Add retention schedules and deletion jobs | جزئي / غير مقبول نهائيًا | SECURITY.md, AndroidManifest.xml, PrivateRecitationPractice.kt, TeacherNotebook.kt؛ تحكم محلي وغياب إذن الإنترنت؛ يحتاج تدقيقًا مستقلًا وقياسًا على أجهزة فعلية |
| 178 | Implement account deletion on server | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 179 | Threat-model teacher-student interactions | جزئي / غير مقبول نهائيًا | LOCAL_REVIEW_090.md, TeacherNotebookScreen.kt • مخاطر الوصول المشترك وعزل الملاحظات، لا مراجعة خصوصية مستقلة |
| 180 | Perform independent privacy review | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 181 | Enforce JVM unit test gate | جزئي / غير مقبول نهائيًا | android.yml؛ راجع نتيجة CI لنفس commit؛ لا يغطي فحص القرآن البصري |
| 182 | Add Android instrumentation tests | جزئي / غير مقبول نهائيًا | android-ui-proof.yml, verify_screenshot_proof.py؛ صور فعلية فقط بعد نجاح PNG validation؛ ليست مقارنة baseline أو اعتمادًا بصريًا |
| 183 | Run screenshot test baselines | جزئي / غير مقبول نهائيًا | android-ui-proof.yml, verify_screenshot_proof.py؛ صور فعلية فقط بعد نجاح PNG validation؛ ليست مقارنة baseline أو اعتمادًا بصريًا |
| 184 | Verify responsive tablet layout | جزئي / غير مقبول نهائيًا | verify_device_matrix.py, android-layout-proof.yml • فحص أدلة المحاكي والكثافة والعرض، لا قبول لجهاز لوحي حقيقي |
| 185 | Test TalkBack paths | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 186 | Run Arabic typography review | جزئي / غير مقبول نهائيًا | amiri_quran.ttf, MainActivity.kt, NOTICE.md؛ تغطية المحارف لا تثبت سلامة تركيب كل علامة على كل جهاز |
| 187 | Validate Quran checksum in release CI | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, OFFICIAL_CORPUS_COMPARISON.json؛ مطابقة الأصل الرسمي مثبتة؛ تدقيق العرض العلمي الداخلي لم يكتمل |
| 188 | Add battery and memory benchmarks | جزئي / غير مقبول نهائيًا | WhisperWorkerService.kt, ProgressStore.kt, verify_device_matrix.py • قياس 20 و6236 سجلًا وهدف محدود، البطارية والحرارة بحاجة إلى عتاد فعلي |
| 189 | Test offline reading with no internet | جزئي / غير مقبول نهائيًا | android-ui-proof.yml, verify_screenshot_proof.py؛ صور فعلية فقط بعد نجاح PNG validation؛ ليست مقارنة baseline أو اعتمادًا بصريًا |
| 190 | Test long background audio sessions | جزئي / غير مقبول نهائيًا | RecitationPlaybackService.kt • فحص دقيقة في الخلفية، لا يمتد لساعات أو عتاد حقيقي |
| 191 | Test corrupted local preferences | جزئي / غير مقبول نهائيًا | RuntimeResetStore.kt, LocalDataReset.kt, ProgressStore.kt؛ حماية من فساد سجل الحذف مع بقاء البيانات واختبارات فساد التقدم/المظهر الموجودة؛ CI مطابق مطلوب. |
| 192 | Test database schema migrations | جزئي / غير مقبول نهائيًا | TeacherNotebook.kt, TeacherNotebookScreen.kt • تصنيف مواعيد محلية وتوافق مع تفضيلات قديمة، دون دليل أشخاص أو ترحيل قاعدة خادم |
| 193 | Add fuzz tests for verse index bounds | جزئي / غير مقبول نهائيًا | QuranCorpus.kt, QuranSearchIndex.kt • ثلاثون ألف حالة عشوائية ببذرة ثابتة، لا تشمل كل المدخلات الممكنة |
| 194 | Test errors at API access revocation | جزئي / غير مقبول نهائيًا | PrivateRecitationPractice.kt, LocalTranscription.kt, probe_disconnected.sh • رفض الميكروفون قبل الالتقاط، تبقى حالات السحب أثناء العمل على أجهزة فعلية |
| 195 | Audit dependency vulnerabilities | جزئي / غير مقبول نهائيًا | DEPENDENCY_AUDIT_2026-10-14.json؛ لا سجلات ثغرات أعيدت وقت الفحص؛ نطاق الفحص لا يشمل plugins أو نظام Android أو تدقيق أمان مستقل |
| 196 | Check APK signing pipeline | جزئي / غير مقبول نهائيًا | android.yml • تحقق توقيع Debug فقط دون توقيع إصدار عام |
| 197 | Pilot learner interviews | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 198 | Design randomized retention comparison | جزئي / غير مقبول نهائيًا | RESEARCH_0100.md, retention_design.py • بروتوكول وحساب حساسية مجمع، لم تبدأ دراسة بشرية |
| 199 | Measure recall at 1 7 and 14 days | جزئي / غير مقبول نهائيًا | RecallFollowUp.kt, FollowUpPanel.kt • مجموعة آيات ذات نجاح محفوظ، قياس الأيام ١ و٧ و١٤ ضمن آخر ٣٠ محاولة لكل آية فقط |
| 200 | Publish accurate measured limitations | جزئي / غير مقبول نهائيًا | OPEN_SOURCE_RESEARCH.md, RecitationAssessment.kt, RELEASE_GATES.md؛ وثائق وحدود معلنة؛ لا تقييم علمي مستقل أو موافقات قانونية موثقة |
| 201 | Establish alpha release naming | جزئي / غير مقبول نهائيًا | build.gradle.kts, android.yml؛ نسخة تطوير غير نهائية؛ APK لا ينشر في المستودع العام |
| 202 | Version features with change logs | جزئي / غير مقبول نهائيًا | build.gradle.kts, android.yml؛ نسخة تطوير غير نهائية؛ APK لا ينشر في المستودع العام |
| 203 | Add reproducible signed release builds | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 204 | Create dependency lock policy | جزئي / غير مقبول نهائيًا | dependency_inventory.gradle, verify_android_inputs.py, ANDROID_INPUTS_080.lock • تثبيت مدخلات Debug ومسار بناء Gradle محلولة، لا يحمي قبل تحميل الإضافات |
| 205 | Publish APK checksum and artifact link | جزئي / غير مقبول نهائيًا | build.gradle.kts, android.yml؛ نسخة تطوير غير نهائية؛ APK لا ينشر في المستودع العام |
| 206 | Configure Play internal test track | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 207 | Write localized store description | جزئي / غير مقبول نهائيًا | LOCALIZATION_0100.md • مسودات ثنائية وخطط اتجاه وجمع واختبار للغات الست، لا توطين شامل أو نشر |
| 208 | Add Arabic and English localization | جزئي / غير مقبول نهائيًا | ShortPractice.kt, ChildProfiles.kt • أزرار كبيرة وتبديل العربية والإنجليزية في التدريب القصير وإعداد الهدف، يلزم تدقيق شامل |
| 209 | Plan Turkish and Urdu localization | جزئي / غير مقبول نهائيًا | LOCALIZATION_0100.md • مسودات ثنائية وخطط اتجاه وجمع واختبار للغات الست، لا توطين شامل أو نشر |
| 210 | Plan French and German localization | جزئي / غير مقبول نهائيًا | LOCALIZATION_0100.md • مسودات ثنائية وخطط اتجاه وجمع واختبار للغات الست، لا توطين شامل أو نشر |
| 211 | Plan Persian and Spanish localization | جزئي / غير مقبول نهائيًا | LOCALIZATION_0100.md • مسودات ثنائية وخطط اتجاه وجمع واختبار للغات الست، لا توطين شامل أو نشر |
| 212 | Create website landing page | جزئي / غير مقبول نهائيًا | index.html • صفحة تعريف محلية ثابتة دون نشر أو تنزيل |
| 213 | Prepare terms and educational disclaimers | جزئي / غير مقبول نهائيًا | OPEN_SOURCE_RESEARCH.md, RecitationAssessment.kt, RELEASE_GATES.md؛ وثائق وحدود معلنة؛ لا تقييم علمي مستقل أو موافقات قانونية موثقة |
| 214 | Set up support ticket process | جزئي / غير مقبول نهائيًا | LocalSupport.kt, SupportTopic.kt, ProgressStore.kt • تشخيص وحفظ نوع المشكلة ومتابعتها محليًا، لا إرسال أو مكتب دعم متصل |
| 215 | Create monitoring for backend health | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 216 | Build anonymous opt-in crash reports | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 217 | Add in-app update check | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 218 | Document server deployment and rollback | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 219 | Open scholarly feedback channel | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |
| 220 | Release first expert-approved stable version | غير منفذ أو بلا دليل | لا دليل تنفيذ؛ لم يتم إثبات تنفيذ هذا المتطلب؛ يلزم التنفيذ واختبار القبول |


## متابعة صوتيات 3 نوفمبر 2026

المرحلتان069 و070 تقدمتا جزئيًا: LocalRecitationQueue يعيد النطاق كله بعدد محدود مع فحص الملف والحقوق في كل عودة، ويقبل تعديل السرعة دون فقد الوقف. RecitationRangeCursorTest وLocalAudioPlaybackTest يختبران الحدود والترتيب والتشغيل بنغمات مولدة. هذه متابعة أحدث من صفوف الأساس التاريخية أعلاه؛ PHASES_061_150_STATUS.md يسجل التفاصيل. لا قبول نهائي قبل CI المطابق ولا واجهة مكتبة أو أصول تلاوة معتمدة أو خدمة خلفية أو اعتماد تجويد.


نتيجة متابعة1f97d35: جميع سبع وظائفCI نجحت (69Python/105JVM/280Android)، وتحُققت224PNG وفُحصت صور مختارة. الصفوف المحدّثة تبقى partial_unaccepted: ليست واجهة مكتبة صوتية مكتملة أو تدقيقTalkBack/أجهزةARM أو قبولًا قرآنيًا/نهائيًا. JSON وTEST_RESULTS.md يحفظان نتائج المصدر الدقيقة بدل الادعاءات العامة.


## متابعة المصدر الموحد 6829762

اجتاز المصدر `6829762` مصفوفة CI: 69 Python و105 JVM و288 تنفيذ Android، مع صفر أخطاء Lint و38 تحذيرًا. الأدلة مرتبطة بالمصدر في TEST_RESULTS.md وcontinuation-ci.json. تشمل اختبارات الدفتر إلغاء التاريخ والوقت، وبقاء المسودات، وعدم تعديل التخزين قبل الحفظ. تبقى المرحلتان 069 و070 جزئيتين: المحرك الداخلي مختبر، وواجهة مكتبة التلاوات والأصول المعتمدة والخلفية والسماعة باقية.

تصنيف التنفيذ في جدول 061–150 هو: 27 partial_new و34 partial_existing و12 not_implemented و11 external_evidence_required و6 outside_local_scope. أضيفت مطابقة لكل صف في PHASE_EVIDENCE.json تحت continuation_tracking، مع إبقاء حالات القبول التاريخية مستقلة وواضحة. هذه المطابقة لا تعني مراجعة قبول جديدة لكل متطلب، ولا ترفع أي مرحلة إلى مكتملة. يضم السجل 219 مرحلة من 002 إلى 220، وعدد الاعتمادات النهائية صفر. مراجعة الصور الجديدة محجوبة بانقطاع البيئة المحلية.
