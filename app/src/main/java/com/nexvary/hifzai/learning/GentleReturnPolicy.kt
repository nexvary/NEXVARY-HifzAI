package com.nexvary.hifzai.learning

/** Optional in-app suggestion only. No alarms, notifications, streaks or efficacy claim. */
object GentleReturnPolicy {
    val choices = listOf(3, 7, 14, 30)
    fun shouldSuggest(enabled: Boolean, anchorDay: Long?, today: Long, after: Int = 7): Boolean =
        enabled && anchorDay != null && anchorDay >= 0 && today >= anchorDay && after in choices && today - anchorDay >= after
}
