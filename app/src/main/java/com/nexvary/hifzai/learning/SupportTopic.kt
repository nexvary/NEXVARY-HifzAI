package com.nexvary.hifzai.learning

/** A fixed local checklist. Never accept free-form reports or attach device data. */
enum class SupportTopic(val ar: String, val en: String, val advice: String, val guidance: String) {
    DISPLAY("عرض المصحف", "Reader display",
        "جرّب تغيير حجم الخط في المصحف والمظهر في الإعدادات. إذا بقي خلل في النص، سجّل مرجع الآية من بطاقة الآية وتوقف عن الاعتماد على العرض المتأثر.",
        "Try another reader font size and theme. If text still looks wrong, flag the verse from its card and stop using the affected view."),
    MIC("إذن الميكروفون", "Microphone permission",
        "أغلق أي تطبيق يستخدم الميكروفون. راجع إذن الميكروفون في إعدادات النظام إذا اخترت التسجيل. يمكنك متابعة التسميع الذاتي دون تسجيل.",
        "Close other microphone apps. Check the system permission if you want to record. You can still practise without recording."),
    AUDIO("صوت المكتبة", "Library playback",
        "افتح مساحة التلاوات المحلية وافحص البصمات والحقوق. المكتبة الفارغة متوقعة عند غياب تسجيلات مأذونة. لا تحمّل ملفًا مجهولًا.",
        "Check local storage and recording rights. The library stays empty until recordings are approved. Avoid unknown files."),
    PLAN("استعادة الخطة", "Resuming a plan",
        "افتح الخطة اليومية وراجع ملخص الهدف. يفتح الاستدراك أول نطاق متأخر. فتح نطاق آخر يغيّر موضع الاستكمال. لا تحذف بيانات التطبيق لاستعادة جلسة.",
        "Open your daily goal summary. Catch-up starts at the first overdue gap. A different range changes the resume point. Keep your app data.")
}
