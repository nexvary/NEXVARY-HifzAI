## 0.8.0-dev

ترتبط حصة اليوم بالهدف المحفوظ. المتابعة في أيام محددة والتعثر المتكرر مبنيان على تقييم ذاتي محدود. راجع [تفاصيل التنفيذ](LOCAL_080.md).

# حالة التنفيذ الحالية — 2 نوفمبر 2026

مرجع المصدر: `91a80cdaf095175d7d2f738fcea357075cb94655` + فرع دفعة التدقيق. هذا المستند الحالي يحيل إلى التقرير التاريخي IMPLEMENTATION_STATUS_2026-10-14.md دون اعتماد أرقامه للنسخة الجديدة.

«منفذ ومختبر تقنيًا» لا يعني مقبولًا علميًا أو جاهزًا للنشر. اختبارات Android السابقة موثقة منفصلة عن Python المعاد محليًا.

| الوظيفة | التصنيف | دليل الكود/الاختبار | المتبقي |
|---|---|---|---|
| المصحف الكامل والبحث وRTL والخط والتنقل للسورة/الآية/الجزء/الصفحة | منفذ ومختبر تقنيًا؛ غير معتمد | QuranCorpus، QuranPartitions، QuranSearchIndex، اختبارات النص Python وJVM وHifzUiSmokeTest | فحص العرض والحدود متخصصًا وأجهزة فعلية |
| الإخفاء والتلميحات والربط والتقييم الذاتي واستعادة الجلسة | منفذ ومختبر تقنيًا؛ غير معتمد | RecallLadder، PracticeSession، AdaptivePractice، ProgressStore، اختبارات learning وUI | دراسة تعلم واعتماد منهج |
| خطة يومية عبر السور وحفظ جديد بسورة مختارة | منفذ ومختبر تقنيًا؛ غير معتمد | LearningPlan، DailyWork، GlobalDailyPlanTest، LearningDevelopmentUiTest | ميزانية وقت بالدقائق وتقييم استخدام فعلي |
| موضع القراءة وحجم الخط | منفذ | موضع قراءة قديم وfontSize؛ قائمة50 علامة بمراجع أصلية في الدفعة التالية | نجحت اختبارات العلامات على أربعة ملفات محاكية بالخطين؛ إعدادات إتاحة أوسع باقية |
| المتشابهات | جزئي | SimilarityIndex وVerseExercisesScreen | مراجعة تصنيف، خريطة موسعة وإحصاءات التباس مخصصة |
| الاتجاهات الأسبوعية | جزئي | LearningTrends من آخر30 حدث لكل آية | سجل شهري/تغطية الأجزاء/إنجازات ذات معنى دون ادعاء فاعلية |
| استماع ذاتي وتسجيل وحذف | منفذ ومختبر سابقًا على المحاكي | PrivateRecitationPractice، LocalAudioPlayer، LocalDataAndAudioTest | التحقق الفعلي من الأجهزة والاحتفاظ |
| تفريغ Whisper Tiny | تجريبي فعلي؛ غير مقيم | LocalTranscription، JNI، NativeAsrSmokeTest | مجموعة قانونية مستقلة وWER/CER وزمن/موارد حقيقية |
| مقارنة صوت/تجويد معتمد | غير منفذ | RecitationComparator مغلق افتراضيًا؛ Draft لا يقيم الحفظ | تقييم متخصص، لا يجوز وصفه بمصحح تجويد |
| تشغيل تلاوات مرخصة | بنية جزئية داخلية | Catalog، Rights، OfflineAudioStore، Queue؛ نغمات اصطناعية للاختبار | أصول مرخصة وواجهة مكتبة وخلفية/سماعة/انتقالات بلا فجوات |
| دفتر المعلم | منفذ محليًا؛ جزئي إزاء الأكاديمية | الطلاب والمواعيد والمهام والملاحظات والتعديل والحذف والجدول، اختبارات Notebook/UI | تقارير تقدم أغنى؛ لا معلم خارجي أو تحقق هوية |
| ملف شخصي/وضع أطفال | غير مكتمل كوظائف مستقلة | إعدادات وتقدم محلي؛ لا حسابات | تصميم مبسط وخصوصية جهاز مشترك |
| التصميم الداكن/الأيقونات | منفذ جزئيًا | Material icons، لوحة كحلي/ذهبي/زمردي، Amiri وRTL | الوضع الفاتح وTalkBack وفحص كل شاشة وحجم |
| أداة تقييم ASR | بنية بحثية واختبارات اصطناعية | WER + CER في هذه الدفعة، رفض السحب والانتهاء، فصل المتحدثين | صفر عينات تلاوة حقيقية؛ لا نتيجة دقة |
| إصدار/تقديم لجنة | محجوب | 14 بوابة pending، Gradle release guard | استكمال الحقوق والجودة والمراجعة ثم القرار الوحيد لصاحب المشروع |

التفصيل لكل مرحلة 61–150: PHASE_COMPLETION_REPORT.md. الأولويات: DEVELOPMENT_BACKLOG.md. النتائج الفعلية: TEST_RESULTS.md.

إضافة لاحقة: MULTIPLE_BOOKMARKS.md توثق قائمة العلامات وشاشة صفحاتها؛ تنفيذها اجتاز تحقق Android للكود a925198، دون قبول نهائي.

دفعة 3 نوفمبر: تحديث استقرار Compose موثق في COMPOSE_LIFECYCLE_2026-11-03.md؛ المظهر الفاتح/الداكن/حسب النظام، الرأس الأصغر ودلالات الوصول موثقة في APPEARANCE_2026-11-03.md. التنفيذ الجديد بانتظار نتائج CI؛ لا يُستبدل تعليق القبول النهائي بنجاح وحدات التباين.

## 0.6.0-dev

[Internal scope, evidence and outstanding checks](LOCAL_060.md). Prior reports retain their original source scope. All release and submission gates remain blocked.

## 0.7.0-dev
See LOCAL_070.md for current scope, partial evidence, device checks and unresolved fields. Prioritize build advisory triage, shared-device review, ARM profiling and accessible rendering. All release gates remain closed.
