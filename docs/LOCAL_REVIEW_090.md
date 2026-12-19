# مراجعة المحتوى والحماية في النسخة المحلية

## مسار التصحيح

1. يسجّل المتعلّم فئة ملاحظة العرض أو الترقيم ومرجع الآية من المصحف. يحتفظ التطبيق محليًا بحد أقصى 50 مرجعًا. لا يُرسل البلاغ. يستطيع صاحبه حذفه من الإعدادات. سؤال النطق مسار آخر مستقل.
2. عند إعادة إنتاج خلل داخلي، يسجّل المختبر رقم الإصدار والجهاز والخط والموضع وخطوات التكرار. يُستخدم ملف اصطناعي. تُحجب الأسماء والأصوات والمسودات. عند اختلاف بصمة النص أو ترتيب الآيات أو الحدود يوقف المسؤول تأهيل النسخة ويحفظ أثر الفشل ويقارن الأصل المعتمد. لا يُعالج الخلل بتطبيع النص أو تبديل البصمة.
3. تُعزل أخطاء الخط واتجاه العرض والفهرسة عن المصدر. يتضمن الإصلاح اختبار رجوع وعنصر عرض مطابقًا للمرجع ومقارنة قبل وبعد على الخطوط الثلاثة. يُسجّل المراجع المستقل النتيجة والقيود ومعرّف التغيير. يبقى الخلاف العلمي معلقًا للمختص ولا يصدر التطبيق حكمًا فيه.
4. عند الاعتراض على نسبة تسجيل أو سيرة أو حقوقهما يعلّق إدراجهما، ويُراجع سجل الأدلة والحقوق والنسخ المتأثرة. لا يمكن سحب ملف من هاتف غير متصل عن بُعد. يتطلب إصلاح النسخ السابقة تحديثًا محليًا مأذونًا. يظل النشر والمراجعة النهائية مغلقين.

## نموذج التهديد

| الخطر | الإجراء | ما تبقى |
|---|---|---|
| انتحال معلّم أو تواصل منفرد مع قاصر | لا رسائل أو بحث عن أشخاص أو دعوات. يختار المشرف معلّمًا يعرفه. البلد وسم جلسة يحدده المستخدم | لا تحقق من هوية أو بلد أو أهلية بشرية |
| كشف ملاحظات طالب عند التصفية | ربط الشكوى بمعرّف الجلسة وتصفية الملاحظات مع المواعيد وحذفها معها | الفلتر ليس قفلًا. من يفتح الملف العادي قد يقرأ الدفتر. استخدم ملف نظام منفصلًا على جهاز مشترك |
| تسريب تسجيل أو استنتاج حكم | اختيار العرض لكل مسودة. الأسئلة تحفظ رقم الآية والموضوع وحالة المناقشة فقط، بحد 30 زوجًا. لا تدخل CSV أو ملخص المشاركة | لا تُدخل أسرارًا في الملاحظات. قد يرى الحاضر الشاشة أو تلتقط لوحة المفاتيح إدخالًا |
| زوال إذن الميكروفون | فحص عند الاستخدام، ومحو المؤقت عند المغادرة أو بدء جلسة بعد توقف مفاجئ | جرّب سحب الإذن أثناء تسجيل حقيقي على أجهزة مختلفة بموافقة منفصلة |
| فقد مواد محلية | حذف السؤال أو الطالب أو كل البيانات محليًا. لا نسخ احتياطي أو مزامنة | الحذف لا يزيل ملفات سبق أن صدّرها المستخدم |

## Offline editorial procedure

Keep the input, source documents, review evidence, identity mapping and output outside the repository and Android assets. Start with a private JSON array containing no entries. Use a new file for every operation.

    python3 tools/reciter_editor.py history.json --append change.json --output next.json
    python3 tools/reciter_editor.py next.json

Use action edit, a pseudonymous actor code, the existing reader slug and a profile object. Its reader, name and country must match ReciterCatalog. Record era as classical or contemporary only after independent source verification. Provide biography, attribution and sourceDigest (SHA-256 of the supporting material). The tool computes a revision. An approve or withdraw entry takes actor, reader, revision and a fresh evidenceDigest instead of profile. Verify the documents separately. A later edit starts pending. Compare the reported head with a trusted earlier receipt kept separately to detect rewrites or truncation. Hashes cannot establish the author's identity, separate people behind two codes, truth, licensure or publication authority. No profile is automatically imported. The recording register remains a separate gate.
