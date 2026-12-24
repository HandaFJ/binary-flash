package com.example.binaryflash.storage

import android.content.Context
import com.example.binaryflash.model.StatsSummary

class StatsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("binary_flash_prefs", Context.MODE_PRIVATE)

    fun load(key: String) = StatsSummary(
        bestTimeMs = prefs.getLong("${key}_best", -1L).takeIf { it >= 0 },
        currentStreak = prefs.getInt("${key}_streak", 0),
        maxStreak = prefs.getInt("${key}_max", 0),
        totalAttempts = prefs.getInt("${key}_attempts", 0),
        totalCorrect = prefs.getInt("${key}_correct", 0),
    )

    /** 設定別と全体を更新し、設定別ベストを更新したら true */
    fun record(key: String, correct: Boolean, ms: Long): Boolean {
        val isNewBest = update(key, correct, ms)
        update(GLOBAL, correct, ms)
        return isNewBest
    }

    private fun update(key: String, correct: Boolean, ms: Long): Boolean {
        val old = load(key)
        val streak = if (correct) old.currentStreak + 1 else 0
        val newBest = correct && (old.bestTimeMs == null || ms < old.bestTimeMs)
        prefs.edit().apply {
            if (newBest) putLong("${key}_best", ms)
            putInt("${key}_streak", streak)
            putInt("${key}_max", maxOf(old.maxStreak, streak))
            putInt("${key}_attempts", old.totalAttempts + 1)
            putInt("${key}_correct", old.totalCorrect + if (correct) 1 else 0)
        }.apply()
        return newBest
    }

    companion object { const val GLOBAL = "all" }
}
