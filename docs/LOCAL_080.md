# تسليم التطوير الداخلي 0.8.0-dev

الفرع work/local-080 مبني على رأس #44 عند fb237f16e8f45777f66cbec5f41e1e92e85185d5. رقم الإصدار 8، واسم الحزمة ومفاتيح التفضيلات السابقة وهوية التوقيع مستمرة. ملفات المصحف والخط خارج التعديل. لا إذن إنترنت أو تتبع أو نشر أو إرسال للجنة.

## ما يمكن تجربته
* تعرض الرئيسية دليلًا بالعربية والإنجليزية إلى أن يخفيه القارئ أو يختار مسارًا. يظهر أيضًا بعد الترقية إن لم يكن قد أخفي بعد. يمكن إعادته من الإعدادات. اختر هدفًا ثم راجع حصة اليوم وتعداد الآيات التي قيّمتها فيها. يفتح الزر نطاق التدريب نفسه، ويستعيد الجلسة إذا تطابقت الحدود.
* تعرض «تقدمي» متابعة التسميع الحر بعد يوم وسبعة وأربعة عشر يومًا. لكل آية نأخذ أول محاولة تسميع حر محفوظة في كل يوم محلي. نقطة البدء أول نجاح ذاتي جيد أو سهل بلا تلميح أو كشف ضمن هذه المحاولات. المقام عدد الآيات ذات المحاولة في اليوم المحدد بالضبط. يظهر الغياب منفصلًا. تستبعد المحاولات المستقبلية والمراحل الأخرى. هذه مقارنة وصفية محدودة بآخر ثلاثين محاولة لكل آية. قد تتحرك البداية عند تقادم البيانات.
* تقترح قائمة التعثر الآيات الصعبة أو المنسية أو المعانة في يومين من آخر خمسة أيام تسميع على الأقل، بشرط وجود تعثر في آخر يومين. افتح تمرينًا مباشرًا أو راجع السبب الأخير. تذكير العودة اختياري بعد 3 أو 7 أو 14 أو 30 يومًا مع إرجاء وتعطيل يمحو التاريخ والمدة، بلا إشعارات أو عقوبة. تبقى المدة القديمة أسبوعًا.
* يتيح دليل القراء الجمع بين البحث بالاسم والبلد دون تغيير المفضل. من المصحف احفظ فئة الملاحظة ومرجع الآية فقط. حدها 50 آية مع استبدال الفئة لكل مرجع، ومراجعة وحذف من الإعدادات. المشاركة اليدوية منفصلة. تعرض الروابط الأربعة المسموحة الوجهة قبل مغادرة التطبيق. لا يشمل التحقق إعادة التوجيه في المتصفح.
* تقيس نغمة الاختبار وقت تحقق النموذج وزمن التحميل والاستدلال وذروة الذاكرة المقيمة لعملية العامل إن أتاحها النظام. الذروة تشمل كامل عمر العملية. لا تثبت النتائج دقة بشرية أو أداء ARM أو استهلاك البطارية.

## الأدلة والحدود
تغطي المصفوفة 002–220. توجد أدلة جزئية في 150 من 219 صفًا و69 صفًا بلا دليل تنفيذ في هذه المصفوفة وصفر قبول نهائي. لا نحتسب دراسة أتراب طويلة الأمد أو البحث عن معلمين ضمن إنجازات مرشح القرّاء. تتنوع الصفوف بين تطوير محلي ودليل ميداني وحقوق ومراجعة مستقلة ومهام متصلة خارج النطاق. راجع TEST_RESULTS.md ونتائج رأس المسودة مع معرّف دمج CI المطابق للشجرة.

## Build and evidence
Use JDK 17, Gradle 8.11.1 and the pinned SDK/NDK versions in AGENTS.md. Run Python tests and the Gradle tasks in .github/workflows/android.yml plus :app:assembleDebugAndroidTest. The SHA-256 comparison covers 222 resolved artifacts from 221 Maven coordinates including two classifier files for one coordinate. DEBUG_080.cdx.json adds six host tools, pinned whisper.cpp with ggml and the local model. This is a post-resolution drift check. It cannot authenticate plugin bootstrap or the full host. Compare new coordinates, licenses and upstream digests independently before changing ANDROID_INPUTS_080.lock. The repeated OSV query matched OSV_070.json for the same coordinate set. Thirteen build coordinates require triage. Runtime matches remain zero in this query alone.

Run python3 tools/verify_device_matrix.py WORKFLOW_SHA PHONE26.zip SMALL26.zip PHONE35.zip TABLET35.zip with the four UI proof archives. Verify the merge tree against the PR head. Preserve each first failure. Inspect actual images, including the scroll boundaries. Run the upgrade on synthetic data with the same signer and no uninstall. Physical accessibility, full translation, privacy review, real recitation licensing, human evaluation, ARM heat and power are pending. The 14 gates remain closed. Transport still requires a designated custodian and private channel before certificate renewal.
