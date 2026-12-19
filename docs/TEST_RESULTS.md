# نتائج الاختبارات — دفعة 2 نوفمبر 2026

سجل هذه الدفعة منفصل عن نتائج Android السابقة. لا يُفترض نجاح CI جديد حتى انتهاء المسار المطابق للرأس.

| الفحص | النتيجة الفعلية |
|---|---|
| baseline المحلي عند 91a80cd | 56 Python، صفر فشل/أخطاء/تخطٍ |
| بعد الإصلاحات ونقل اختبارات c92f2e3 من PR #9 | 69 Python، صفر فشل/أخطاء/تخطٍ؛ أعيدت كاملة على commit نظيف e9f1f61d3f3a9b2a1989b99ee0ae34292787809a |
| اختبارات حزمة المراجعة | رفض المصدر المعدل والجديد والمحذوف، واختبار مستودع Git فعلي؛ fixtures لا تمثل موافقات حقيقية |
| اختبار تقييم الصوت | WER/CER/الامتناع/السحب/الحقوق/الانتهاء/فصل المتحدثين، أمثلة اصطناعية فقط |
| النص والتقسيم | اختبارات البصمات والعدد 114/6236 والتقسيم والترقيم نجحت ضمن Python |
| verify_local_only.py | نجح على manifests المصدر؛ لا APK جديد محليًا لفحص merged permissions |
| prepare_review_bundle.py --audit | رفض مقصود: بوابات pending وAPK غير موجود وmanifest غير مثبت؛ لا حزمة منشأة |
| صفوف المراحل | 90 صفًا فريدًا مرتبة 61–150 |
| git diff --check | نجح قبل الحفظ |
| Gradle/JVM/Lint/Debug/emulator محلي لهذه الدفعة | لم تُشغل: لا Gradle أو Android SDK أو emulator مثبتة هنا؛ Java17 وحدها لا تكفي |
| جهاز فعلي/TalkBack/بطارية/حرارة/دراسة تعلم/تقييم تلاوة | لم تُنفذ |

## دليل CI السابق، للأساس فقط

استُعلمت GitHub Actions مباشرة: الأربعة completed/success وhead_sha مطابق `91a80cdaf095175d7d2f738fcea357075cb94655`:

- [Android CI 41473982106](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41473982106)
- [Android UI Device Proof 41473981879](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41473981879)
- [Small Phone and Tablet 41473982215](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41473982215)
- [Private Academy Console 41473982370](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41473982370)

وصف PR #11 يسجل 92 JVM و204 instrumented executions و192 PNG، لكنها أرقام من الدفعة السابقة؛ لم تُنزّل تقاريرها أو صورها لإعادة تدقيق العد في هذه الدفعة. حالة المسارات مؤكدة بالـAPI، ولا تُنسب اختبارات المحاكي إلى جهاز فعلي. اختبارات التسجيل/الحذف/التنقل/الخط الكبير وRTL تبقى مرتبطة بمصدرها السابق حتى CI الجديد.

## سجل محلي محفوظ

[evidence/2026-11-02/python-tests.json](evidence/2026-11-02/python-tests.json) يحتفظ بمعرّفات الاختبارات الـ69 ومدتها وبصمات ملفات Python ومصدرها `e9f1f61d3f3a9b2a1989b99ee0ae34292787809a` و`working_tree_dirty=false`. أي Commit توثيق تالٍ لا يغير المصدر الذي اختُبر؛ نتائج Android الجديدة تُراجع من طلب السحب قبل الدمج.

## النتيجة النهائية للكود المنشور في هذه الجلسة

PR #12 عند `adeb81d6bfc6f6424360a823717e688bf207c724` اجتاز جميع وظائف CI السبع في المسارات الأربعة. PR #13 عند `a925198f88a6ede8cc5665011d466fe7ed1516f3` اجتازها أيضًا. هذه النتائج للكود المذكور؛ أي commit لاحق لحفظ هذا التوثيق لا يغير Kotlin أو الأدوات أو الاختبارات ولا يُنسب إليه تشغيل جديد لم يكتمل.

| فحص أحدث كود a925198 | النتيجة المثبتة |
|---|---|
| Python محلي، شجرة نظيفة | 69؛ صفر failures/errors/skips، مصدر a925198؛ JSON محفوظ في evidence/2026-11-02/bookmarks-python-tests.json |
| Python في CI | corpus-tests: success |
| JVM | 19 تقرير XML، 92 اختبارًا، صفر failures/errors/skips |
| Lint | صفر أخطاء، 8 تحذيرات؛ لا ادعاء خلو شامل من المشاكل |
| Debug/native/APK | البناء، النموذج/الرخص، ABIs/16KiB، الصلاحيات المدمجة، التوقيع/alignment وبوابة Release نجحت |
| API26 هاتف + هاتف صغير، API35 هاتف + تابلت | كل ملف: 38 طريقة عادية +17 بخط1.5؛ مجموع220 تنفيذ instrumented، بلا فشل |
| الصور | 25 PNG لكل خط/ملف جهاز، مجموع200؛ نُزلت أرشيفات الملفات الأربعة، وطابقت SHA-256 المعلن وبصمات PNG، وفُحصت الحاويات محليًا |
| مراجعة الصور | فُحصت شاشة العلامات للهاتف الصغير والتابلت بالخطين؛ ليست مراجعة بصرية لكل صور المصحف أو اعتمادًا متخصصًا |
| optional academy console | success ببيانات اصطناعية؛ ليس تحقق هوية/وصاية حقيقية |
| التوزيع | Upload APK skipped؛ لم يُرفع APK عام أو إصدار معتمد |

مسارات أحدث كود: [Android CI](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41516029779)، [الهاتفان](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41516030229)، [الهاتف الصغير والتابلت](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41516030274)، [الأكاديمية الاختيارية](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41516029951).

بناء CI يختبر merge commit `bda4d6d27ee9df9b97bee0d41915bbb3547f3805`؛ شجرته `5e9d0f64f26fd6f02179a7e18ff88051a9f25625` مطابقة تمامًا لفرع a925198، وتظهر في manifest صور الأجهزة. تفاصيل الأرشيفات في evidence/2026-11-02/session-ci.json. لا أجهزة فعلية أو تقييم كلام/تعلم حقيقي أو قبول علمي؛ READINESS.json ما زال pending.

## نتيجة إعادة التشغيل اللاحقة — 3 نوفمبر 2026

تشغيل PR #13 التوثيقي897df45 أظهر انهيار SlotWriter متقطعًا على هاتفAPI35 بخط1.5 رغم نجاح الكود السابق وبقية الملفات. التفاصيل ورابط الفشل وخطة المعالجة في COMPOSE_LIFECYCLE_2026-11-03.md. لا تُلغى الأدلة القديمة ولا يُستنتج منها استقرار شامل؛ تشغيل التحديث الجديد معلق.


## متابعة تنفيذ3نوفمبر2026

- فُحصت PRs11–15، وجميعها كانت مسودات غير مدمجة. سجل الحذف واستكماله وحماية الفساد في #16، وتكرار النطاق/تعديل السرعة في #17. ملفCOMPOSE_LIFECYCLE_2026-11-03.md يحفظ تسلسل المحاولات وأسباب الفشل.
- المصدر955f191:69 Python و105 JVM (ست حالاتLocalDataReset وخمسRecitationRangeCursor ضمنها)، صفر فشل/أخطاء/تخطٍ؛ Lint صفر أخطاء وتسعة تحذيرات. نجحت assembly والتوقيع والمحاذاة16KiB وفحص الأذونات والأصل والنموذج وبوابةRelease في run41577671970. ZIP النتائج13204727440 بصمتهfab6d556c53ce3591812e94754fccb81c6e45663b36f4ff8b5b8ea21d72723da؛ فُك وفُحصت ملفاتXML فعليًا. هذا لا يثبت المصدر الأحدث.
- المصدر نفسه فشل فيSlotWriter أثناءAppearanceUiTest علىAPI26 (job125724984714) والتابلتAPI35 (job125725122093). فشلNDK للهاتف الصغير job125725122585 سبق تشغيل التطبيق. لا تُخفى هذه النتائج ولا يعد نجاحJVM علاجًا لها.
- المصدرcd92082 أكمل45 اختبارًا عاديًا علىAPI35 مع فشل واحد فيمنتقيالتاريخ (job125724675630): isDialog يطابق محررCompose المحجوب أيضًا. تغيّرmatcher إلىdecor يحتويDatePicker الحقيقي مع بقاء فحص الظهور والضغط والحفظ.
- المرشح المجمع الجاري:17d308e6ce21e51343a67d1ff33181db8ff9ba83؛ الشجرةe648c8afc6141be352c207b44deff4972952eddc تطابق المصدر المحلي النظيفb42caec. نجحت69 Python بلا فشل/أخطاء/تخطٍ؛ لاGradle/SDK/emulator محلي. ترقية أدواتCompose مرشح وليست تشخيصًا مثبتًا.
- المسارات المطابقة: Android41579137587، الهاتفان41579137543، الهاتف الصغير/التابلت41579137531، اللوحةالاختيارية41579137584. نتائجها النهائية ومراجعة صورها لا تنتقل من مصدر سابق.
- لا تعديل في المصحف أوAmiri أوManifest أو بواباتالاعتماد. لااختبارات أجهزةARM حقيقية أوTalkBack أو تقييم كلام/تجويد أو فاعلية تعلم جديدة. لا دمج أو نشرAPK عام.


تحقق البناء للمصدر17d308e: run41579137587 اكتملsuccess. نُزلZIP نتائجJVM/Lint13204224596 وفُحصت ملفاتXML:105 اختبارات، صفر فشل/أخطاء/تخطٍ، وLint صفر أخطاء و38 تحذيرًا (29UseKtx أسلوبية،7اقتراحات إصدارات،OldTargetApi واحد،ConfigurationScreenWidthHeight واحد). بصمةZIP:0d30db5cc157a912878022c9ea5d519f57ed7ab6799e6f221bf9be7c289e7b32. فحوصAPK والأذونات والتوقيع/المحاذاة/الأصل والنموذج وبوابةRelease نجحت؛ لا توزيعAPK عام. ما زال اعتمادUI مرتبطًا بنتائج المصفوفة، ولا تنقل إليه نتيجة البناء.


المصدر 17d308e: نجح الهاتف الصغير والتابلت وهاتف API35 في 48 عاديًا و20 مكبرًا لكل ملف. هاتف API26 أكمل48 عاديًا ثم انهار في liveSystemFontChangeRecreatesWithoutLosingTheCurrentAttempt عند الخط1.5: job125729986349/artifact13205965066. لا تُحوّل ثلاث نتائج ناجحة إلى نجاح المصفوفة. نُزلت حزمة صور الهاتف الصغير13205490442؛ بصمتها8a59dd0302069fae7849a3f82c27a168a6bf877be3016936c68ad9052cda93ba، وتضم56PNG. فُحصت صور القارئ الفاتح/الداكن والإعدادات بالخط المكبر والعادي؛ ظهر التفاف تسمية الإعدادات في الشريط السفلي على الشاشة الصغيرة، دون ادعاء اكتمال الإتاحة أو التدقيق القرآني البصري.

المرشح البنيوي الأحدث هو1f97d35df3b5e00c3330f5df11805455900a103d، شجرته7c656a5732e32fdbe156a979afde0db55e63c6c6 تطابق المصدر المحلي النظيفcf3c777 الذي اجتاز69 Python. تحقق الأصل أصبح خارج Compose ومقيدًا بعمرActivity، ثم يثبت الجذر المحقق مرة واحدة؛ اختبارات إعادة الإنشاء السريعة إضافية، دون حذف الاختبارات القديمة. عدد الطرق المتوقع من المصدر49 عاديًا و21 مكبرًا، وليس نتيجة تنفيذ بعد. المسارات المطابقة الحالية: Android41604350301، الهاتفان41604350340، الشاشات41604350327، اللوحة41604350289.


## نتيجة المصدر المختبر النهائي لهذه الدفعة

الكود `1f97d35df3b5e00c3330f5df11805455900a103d` اجتاز المسارات الأربعة وسبع الوظائف. Merge CI هو `ef44feac314e5ee6ee5203765f471c71e1961065` وشجرته مطابقة لشجرة الفرع `7c656a5732e32fdbe156a979afde0db55e63c6c6`، كما تحققنا من GitHub Git API.

| الفحص | النتيجة |
|---|---|
| Python محلي/CI | 69، صفر فشل/أخطاء/تخطٍ |
| JVM وXML المنزّل | 105، صفر فشل/أخطاء/تخطٍ؛ artifact13215868573، SHA256:3364e08c0721687b9ee151600fe1c9b068ac595a323230a3eeb6cd34c953e6ea |
| Lint | صفر أخطاء و39 تحذيرًا:29UseKtx،8GradleDependency،OldTargetApi،ConfigurationScreenWidthHeight؛ لم تُخف أو تُعطّل |
| API26 هاتف + شاشة صغيرة | كل ملف49 عاديًا +21 مكبرًا، بما فيه التغيير الحي للخط وإعادة الإنشاء والحذف والاستعادة |
| API35 هاتف + تابلت | كل ملف49 عاديًا +21 مكبرًا |
| مجموع Android | 280 تنفيذًا ناجحًا؛ لا إعادة تلقائية لاختبار فاشل |
| الصور | 224PNG فعلية؛ نُزلت الأرشيفات الأربعة وتحققت بصماتZIP وكلPNG مقابل manifests للمصدر المطابق |
| الحزمة | Debug، الأصل/النموذج/التراخيص، أذوناتAPK، التوقيع والمحاذاة16KiB وبوابةRelease نجحت؛ رفعAPK العام متخطى بالحارس القائم |

فُحصت بصريًا صور مختارة للقارئ الفاتح/الداكن والإعدادات من الهواتف والتابلت، عند الخطين. لوحظ التفاف تسمية الإعدادات في الشريط السفلي للهاتف الصغير عند1.5x؛ لا تدقيق لكل تشكيل أو اعتماد TalkBack/أجهزةARM أو مراجعة علمية. لم يتكرر SlotWriter في هذه المصفوفة بعد فصل التحقق عن التركيب؛ لا إثبات لسبب upstream أو استقرار شامل من جولة واحدة. كل الفشل السابق محفوظ.

تفاصيل الوظائف والأرشيفات وبصماتها في `docs/evidence/2026-11-03/continuation-ci.json`. أي حفظ توثيقي لاحق لا يغير مصدر التطبيق المختبر أعلاه، ولا تُنسب إليه نتائج CI جديدة قبل اكتمالها.


## إعادة التحقق بعد الحفظ التوثيقي

21e0d29 لم يغير الكود، لكن الجولة المستقلة41607394062 فشلت على هاتفAPI35 في التركيز علىDatePicker (job125820549131)،49 طريقة عادية/فشل واحد، دونSlotWriter في هذا الفشل. نجح هاتفAPI26 والهاتفالصغير في هذه الجولة. لذلك نتيجة1f97d35 السابقة لا تعني استقرار كل مسارات التركيز؛ الفشل محفوظ ويستلزم تصحيح الواجهة، لا إعادة الاختبار كما هو. تصحيح النافذة الواحدة واختبارا الإلغاء/التأكيد والتاريخ/الوقت قيد التحقق؛ المصدر المتوقع50 عاديًا و22 مكبرًا لكل ملف. لا نتائجAndroid جديدة محليًا.


## نتيجة تصحيح النافذة الواحدة — المصدر516e583

المصدر `516e5830710b7c0f9374332e286237a1bf330e1d` اجتاز سبع وظائف في [Android41610401824](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41610401824)، [الهاتفين41610401877](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41610401877)، [الشاشات41610401847](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41610401847)، واللوحة41610401833. تحقق Git API من تطابق شجرة المصدر وmergeCI9d33827a: `ef1dccb4e6abfc485c98936d38d0359155c002fb`.

69Python و105JVM بلا فشل/أخطاء/تخطٍ؛ Lint صفر أخطاء و39 تحذيرًا محفوظًا. نجحت فحوصDebug/الأصل/النموذج/التراخيص/الأذونات/التوقيع/المحاذاة16KiB وحارسRelease. لكل جهاز من هاتفAPI26 وهاتفAPI35 والهاتفالصغيرAPI26 والتابلتAPI35:50 عاديًا و22 مكبرًا، بإجمالي288 تنفيذًا، صفر فشل/أخطاء/تخطٍ. تشمل الجولة الإلغاء والتأكيد الفعليين للتاريخ والوقت وبقاء المسودة حتىالحفظ، واختباراتالحذف/الاستعادة/تغييرالخط/الإعاداتالمتتالية. لا إعادة لاختبار فاشل أو حذف لاختبارات.

تحققCI من28 حاويةPNG لكل حجمخط في كلملف (224صورة). انقطعت بيئةالتنفيذالمحلية بعد نشر المصدر؛ لم تُنزل الأرشيفات الجديدة أو تُفحص صورها بصريًا هنا، ولم يستعد خرجPythonالمحلي الأخير.69Python أعلاه منCI فقط. صور1f97d35 السابقة تاريخية ولا تمثل اعتمادًا بصريًا لمسار النوافذ المعدل. مراجعةصورالمنتقي/التباين/TalkBack وأجهزةARM باقية؛ لا استقرار شامل أو سببupstream مثبت أو فتحبوابات.

توفيق #15 اللاحق يغير حساب الهوامش؛ يحتاجنتائجCI خاصةبه ولا تُنسبإليه أرقام516e583 تلقائيًا. دليلالمصدر والأرشيفات فيcontinuation-ci.json، معبقاءفشل21e0d29 والتركيزوالانهياراتالأقدم محفوظة.


## نتيجة المصدر الموحد — 6829762

المصدر التنفيذي المختبر هو `6829762760de2c87304ef66e2c3df1f53661dfab`، ودمج CI هو `3dea45676db8e835fd9d236ccd0bacb3aea1fe42`. تحقق Git API من تطابق الشجرتين: `35827e6a181170e61e822c8931fd3cdd47a08e72`. استُوعبت تحديثات #14 عند `1695523` و#15 عند `2c5b985` بآباء دمج حقيقية عبر #16 ثم #17 إلى #18. الفرق التنفيذي عن المصدر الناجح `516e583` محصور في حساب الهوامش من عرض النافذة الفعلي.

| الفحص المطابق | النتيجة |
|---|---|
| [Android CI](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41612956983) | 69 Python و105 JVM؛ صفر فشل أو أخطاء أو تخطٍ |
| Lint | صفر أخطاء و38 تحذيرًا؛ أزيل تحذير حساب عرض الشاشة بتصحيح الكود |
| [هاتفَا API 26 و35](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41612957032) | لكل جهاز 50 اختبارًا عاديًا و22 بخط مكبر؛ صفر فشل أو أخطاء أو تخطٍ |
| [الهاتف الصغير والتابلت](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41612956979) | لكل جهاز 50 اختبارًا عاديًا و22 بخط مكبر؛ صفر فشل أو أخطاء أو تخطٍ |
| [اللوحة الاختيارية](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41612957004) | ناجحة؛ ليست ربطًا بتطبيق Android أو تحققًا من هويات حقيقية |
| الحزمة | نجحت Debug، وحزمة النموذج والتراخيص، والأذونات، والتوقيع v2 ومحاذاة 16KiB؛ تحقق ارتباط حارس Release بمسار البناء، دون نشر APK عام |

نجحت سبع وظائف، بإجمالي 288 تنفيذ Android. لم يتكرر SlotWriter أو فشل تركيز المنتقي في هذه المصفوفة. تحقق CI من 28 حاوية PNG لكل حجم خط في كل جهاز، بإجمالي 224 صورة. لم تُنزل أرشيفات هذا المصدر أو تُفحص صوره بصريًا محليًا لانقطاع بيئة التنفيذ. البصمات المسجلة في continuation-ci.json معلنة من GitHub، وليست ادعاء تنزيل وفحص مستقل. تبقى مراجعة صور المنتقي وTalkBack وأجهزة ARM والعرض القرآني البشري معلقة، دون قبول علمي أو ضمان استقرار شامل.

حُفظ أيضًا فشل جولة #16 عند `ae70063`: [run41612720562](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41612720562)، job125838396035. بعد `OK (46 tests)` و`OK (21 tests)` انقطع ADB برسالة `device offline` عند جمع الأدلة، وخرجت الخطوة بالرمز 255؛ لا تعد الجولة ناجحة. حُفظ artifact13221235401. أما #17 عند `1a4f931` فاجتاز مساراته الأربعة. تبقى أدلة فشل `21e0d29` ومحاولات SlotWriter السابقة، دون إعادة اختبار فاشل لإظهاره ناجحًا أو تعطيل اختبارات أو ابتلاع استثناءات Compose.

أي حفظ توثيقي لاحق لا يغير التطبيق أو الاختبارات المختبرة أعلاه؛ CI لرأس ذلك الحفظ منفصل ولا يُدعى اكتماله قبل نتيجته. تبقى الطلبات مسودات وmain وdev/foundation وبوابات الاعتماد دون تغيير.

## متابعة المرحلة 171 — حفظ CSV عبر Android Documents

رأس PR #28 هو `e382ecd5b9f6a98c34dd63bf8fee70d4124aa002`. نجح Android CI لهذا الرأس، وفشلت وظائف المحاكيات الأربع في أول مجموعة (59 اختبارًا، فشل واحد في كل وظيفة). تشير المصفوفتان إلى السطر 109 من اختبار الإلغاء، وهو شرط نجاح حقن حدث الضغط الأول بعد ظهور منتقي المستندات. يحفظ [تشغيل المحاكي](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41962410044) و[تشغيل الهاتف الصغير واللوحي](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/41962410129) السجلات الأصلية.

- يستخدم اختبار الإلغاء أمر زر الرجوع من النظام، ويتحقق من عودة التركيز إلى التطبيق وظهور حالة الإلغاء وبقاء بيانات الحفظ.
- يختار اختبار الحفظ اسمًا فريدًا في منتقي النظام على المحاكي، ويقرأ الملف الناتج من التخزين المشترك ويقارن البايتات كاملة، ثم يحذف ملف الاختبار. تتضمن العينة آيتين سُجلتا بعكس ترتيب المصحف. يحدد الاختبار حقل الاسم وزر الحفظ بمعرّفات Android بدل مطابقة لغة النظام.
- تغطي اختبارات JVM ترميز نص عربي اصطناعي على مستوى الكتابة، ورفض الوصول، وغياب التدفق، ومحاكاة نفاد المساحة أثناء الكتابة، وفشل الإغلاق. صيغة CSV الفعلية تحتوي على رؤوس ASCII وأرقام فقط.
- تحقق التشغيل المطابق لهذا التغيير عبر GitHub Actions واختبار الأجهزة الفعلية مطلوبان. اختبارات JVM تحاكي أعطال المزود دون ملء قرص الجهاز. لا تمنح نتائج هذه الدفعة أي اعتماد للإصدار.

### إعادة تحقق منتقي CSV بعد PR #31

في المصدر `6c52394` نجح Android CI، وفشلت مصفوفتا المحاكي. انتهت مهلة
انتظار النافذة النشطة قبل الحفظ والإلغاء في API 35، وبعد الرجوع في هاتف
API 26 صغير عند الخط 1.5×. تعذر أيضًا العثور على نافذة دفتر المعلم في
وظيفتي API 35 بعد إخفاقات المنتقي. ظل اختبار CSV الفعلي ضمن المصفوفة، وأصبح
يبحث عن نافذة DocumentsUI ضمن النوافذ التفاعلية، ويتعامل صراحةً مع ظهور
لوحة المفاتيح عند الإلغاء ويحاول إغلاق نافذة المنتقي إذا فشل الاختبار.
تحتاج هذه التغييرات إلى نتائج تشغيل مطابقة. فشل الدفتر يحتاج إعادة تحقق مستقلة
إذا تكرر بعد تنظيف النافذة.
[محاكيات الهاتف](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/42004452783) ·
[الهاتف الصغير واللوحي](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/42004452627).

### تحقق موحّد بعد PR #32 وPR #33

نجح Android CI للطلبين. في PR #32 انحصر الفشل المرصود في انتظار
عودة نافذة التطبيق بعد الرجوع على API 26 عند الخط المكبر. في PR #33
انهارت عملية الهاتف الصغير API 26 في اختبار التنقل عند خط 2× أثناء
تفكيك تركيب Compose في `SlotWriter`. نجحت مصفوفة هواتف Android UI
لهذا الرأس. المصفوفة التالية تجمع الرأسين وتتحقق من عودة التركيز بعد
إجراء الرجوع الرسمي، وتعيد اختبار التنقل بعد إزالة التركيب الفرعي
الإضافي من الشريط. سبب عطل Compose الداخلي ونتيجة الإصلاح قيد التحقق.
[سجل CSV](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/42015914716) ·
[سجل التنقل](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/42016058328).

### متابعة PR #34 — الهاتف الصغير عند الخط المكبّر

المصدر `a39b2bc` اجتاز Android CI وهاتفي API 26 و35 واللوحي API 35.
فشل الهاتف الصغير API 26 في اختبار الإلغاء فقط عند الخط المكبّر، في شرط
عودة تركيز نافذة التطبيق. اجتاز 27 اختبارًا مع فشل واحد في هذه الجولة.
تنتظر المتابعة هدوء أحداث إمكانية الوصول قبل الرجوع وبعد كل خطوة، وتسمح
بثلاث خطوات رجوع كحد أقصى لاجتياز لوحة المفاتيح وواجهة منتقي المستندات.
يظل استلام نتيجة الإلغاء وبقاء تقدم الحفظ مطلوبين.
[سجل الفشل](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/42293993172/job/128154378988).

### حفظ CSV عند إعادة إنشاء Activity

أصبح عمل الكتابة وحالته مملوكين لـViewModel، ليتابعا خلال إعادة إنشاء Activity.
كان نطاق Compose السابق يُلغى عند تغيير التهيئة بينما قد تستمر كتابة المزود
على خيط I/O، فتفقد الواجهة النتيجة وتسمح ببدء عملية أخرى. يعطّل المسار الجديد
زر الحفظ خلال اختيار الوجهة والكتابة، ويمسح الحالة عند حذف بيانات المستخدم.
اختبار Android يوقف تدفق كتابة اصطناعيًا، ويعيد إنشاء Activity، ثم يحرره ويتحقق
من البايتات ورسالة النجاح. اختبار ثانٍ يتحقق من تجاهل نتيجة قديمة بعد مسح الحالة.
لا يحوّل هذا الاختبار التدفق الاصطناعي إلى دليل نجاح مزود مستندات حقيقي؛ اختبار
المنتقي الفعلي يبقى منفصلًا. نتائج CI المطابقة مطلوبة.

### تشخيص حجب الاختبارات بنافذة Pixel Launcher

المصدر `6a1c1ad` اجتاز 91 تنفيذ Android في كلٍ من هاتفي API 26 العادي
والصغير (1 تنقل عند 2×، و63 عاديًا، و27 عند 1.5×). نجح Android CI.
على هاتف API 35 فشلت اختبارات فتح منتقي الملفات ثم منتقيي الدفتر. لقطة
الفشل وسجل النوافذ أظهرا حوار النظام «Pixel Launcher isn't responding»
فوق DocumentsUI. يحتوي artifact13561070360 على الدليل، وبصمة أرشيفه
`655bd34ab6787fb8787328801dbb0aa6a5d7e728c382c65a9387030b09a5a822`.
فُحصت اللقطة بصريًا. هذا فشل بيئة يمنع اعتبار الجولة ناجحة.

تستعمل المتابعة صورة AOSP `system-images;android-35;default;x86_64`
الموجودة في فهرس Android الرسمي، مع اختبارات التطبيق نفسها وهاتفي API 26
على Google APIs. يظل سجل الفشل الأصلي محفوظًا، ولا يعطّل إعداد حوارات
عدم الاستجابة. يتطلب التغيير إعادة المصفوفة كاملة.
[الجولة المحجوبة](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/42337933593).

## 0.6.0-dev

[Internal scope, evidence and outstanding checks](LOCAL_060.md). Prior reports retain their original source scope. All release and submission gates remain blocked.

## 0.7.0-dev
At 86fd0c7, before the final reset warning wording, 154 JVM and 79 Python passed. The Python tree included concurrent inventory generation. Lint reported 0 errors and 46 warnings. Both Debug packages built. APK v2, zipalign -P 16, all four native ABIs, local-only permissions, embedded model, Quran files and Amiri byte comparison passed. Release dry run retained the blocker. Use the draft PR checks for exact final-source counts and device artifacts.

API 26 x86_64 TCG offline on a645bcc passed two stalled-worker tests in 1.836 s. Real generated-tone inference failed its success assertion at 60,231 ms with no result. The older unbounded run exceeded 20 minutes. This measures bounded failure, not successful inference speed. Preserve first failures separately from reruns. See LOCAL_070.md.

At f5ad3d8 on a clean tree, 154 JVM and 79 Python passed. Both Debug packages, Lint, signing, alignment, native, permissions and canonical checks passed. The subsequent native confidence gate has a separate synthetic C++ regression invoked by Python. Check the updated PR source for the expanded counts. The technical ASR report includes abstention and isolated request time for generated nonspeech only.

## 0.7 candidate and launcher diagnosis
8cdb682 passed 154 JVM, 80 Python, Lint (0 errors, 46 warnings), Debug, both API 26 profiles and API 35 tablet. [API 35 phone failure](https://github.com/nexvary/NEXVARY-HifzAI/actions/runs/50199998277/artifacts/17184331584) recorded a launcher3 input timeout at 01:20:42 UTC and a focused Quickstep ANR in the picker diagnostic. Both CSV and two notebook cases failed. The next harness removes the early wake key, checks launcher focus and retains startup diagnostics. Three additional Python tests exercise the preflight. First failures remain part of the evidence.

Local Debug SHA-256 b24842ff4c97cd8fa01451ed556d2712d39a79f12465f20e48488d1d075d6839 on 8cdb682. The disposable API 26 offline emulator retained 11 of 11 synthetic preferences after direct in-place update from 0.6 (500f061e52c806c8dad741073d7f01ebbfe2f50f718c50325d6b5814b09a59ea). Matching local signer, no uninstall. Two Binder cancellation and deadline tests passed in 1.699 s. No transport authorized. Follow the draft PR for final harness results.

## 0.8.0-dev
Focused runs passed the new follow-up and plan tests, search and source checks, 30,000 seeded address cases, optional reminder policy, recording gate, classifier-aware dependency inventory, device matrix aggregation and compilation of Android tests. Scope includes synthetic data only. The initial input verification refused a missing lock as intended. The reviewed inventory then matched 222 artifacts. Follow the final draft PR for exact source-bound totals, direct upgrade results, worker measurements, APK fingerprint and screenshot archive links. Previous version results remain historical.

### Device findings before the final workflow
7eb44be on a clean checkout passed 163 JVM and 88 Python checks. Debug and instrumentation assembled, Lint reported zero errors and 49 warnings. On an offline API 26 software emulator, 0.7.0-dev updated in place with all 11 synthetic preference values unchanged. An additional local instrumentation invocation aborted during a system server android.ui accessibility exception after an earlier System UI ANR. All three focused cases passed after system recovery in 6.749 s. These additional cases are excluded from the accelerated matrix.

A separate visual inspection found English final punctuation on the wrong side. 5b903de scoped layout and text direction to each translated panel. The reader stays RTL. The local upgrade was repeated from the same 0.7 APK (b24842ff4c97cd8fa01451ed556d2712d39a79f12465f20e48488d1d075d6839) to Debug 68efd84b5bfb83b012d0a0a36fb81a31ab9447825bf70607c61e3f502dcf123b. All 11 values matched again. Visual inspection confirmed the correction on the 480 × 800 display. The updated workflow captures an English sample and asserts paragraph direction.

## 0.9.0-dev

نجحت اختبارات LongRecallTest وRecallFollowUpTest وLearningPlanTest، واختبارات ReferencePolicyTest للمراجع وتكافؤ البحث، وتجميع اختبارات Android. نجحت اختبارات test_reciter_editor الأربعة على مدخلات مولّدة. طابقت استجابة استعلام OSV السابقة للإحداثيات نفسها. لا نتائج بشرية أو جهاز ARM. يُسجَّل التأهيل الشامل واللقطات ونتيجة الترقية في وصف مسودة work/local-090 ونتائج Actions لمعرّف الشجرة المطابق، لتجنّب إسناد نتائج رأس إلى رأس آخر. راجع [خطة التحقق](LOCAL_090.md).

## 0.10.0-dev

اجتازت مجموعات GoalCoverageTest وLocalRecitationLibraryTest وVerseReferenceTest التشغيل الموجّه ونجح تجميع اختبارات Android. اجتازت اختبارات المقارنة والتفريغ الاصطناعية وتحليل حساسية فقد المتابعات وبنية دليل الأداء والمعاينة المحلية. عادت واجهة محاكي API 26 المحلي بعد تأخر System UI أثناء الإقلاع قبل فتح التطبيق. تُسجّل نتائج الانحدار الشامل والترقية والتوقيت وأرشيفات الصور في مسودة work/local-0100 مع رأسها وشجرة الفحص الفعلية. لا تُنقل بين المعرفات. [إعادة التحقق](LOCAL_0100.md).
