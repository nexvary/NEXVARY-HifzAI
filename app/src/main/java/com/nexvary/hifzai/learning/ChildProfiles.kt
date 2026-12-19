package com.nexvary.hifzai.learning

import android.content.Context

/** No names supplied by a keyboard, dates, verses, recordings, or identifiers outside this file. */
internal class ChildProfiles(context: Context) {
    private val store = context.getSharedPreferences("local_short_sessions_v1", Context.MODE_PRIVATE)
    data class Profile(val slot: Int, val attempts: Int, val recalled: Int) {
        init { require(slot in 1..8 && attempts >= 0 && recalled in 0..attempts) }
        val alias get() = listOf("قمر", "نجم", "غيمة", "وردة", "نخلة", "نسيم", "بدر", "فجر")[slot - 1]
    }
    fun all(): List<Profile> = (1..8).mapNotNull { slot ->
        if (!store.contains("a$slot")) null else Profile(slot, store.getInt("a$slot", 0), store.getInt("r$slot", 0))
    }
    fun create(supervised: Boolean): Profile {
        require(supervised)
        val slot = (1..8).first { !store.contains("a$it") }
        check(store.edit().putInt("a$slot", 0).putInt("r$slot", 0).commit())
        return Profile(slot, 0, 0)
    }
    fun record(slot: Int, recalled: Boolean) {
        val before = all().single { it.slot == slot }
        check(before.attempts < Int.MAX_VALUE)
        check(store.edit().putInt("a$slot", before.attempts + 1)
            .putInt("r$slot", before.recalled + if (recalled) 1 else 0).commit())
    }
    fun delete(slot: Int) {
        require(slot in 1..8)
        check(store.edit().remove("a$slot").remove("r$slot").commit())
    }
    fun clear() = store.edit().clear().commit()
}
