package com.example.binaryflash.model

enum class GamePhase { READY, COUNTDOWN, FLASHING, ANSWERING, RESULT }

enum class DifficultyPreset(val label: String, val bits: Int, val count: Int, val displayMs: Long, val blankMs: Long) {
    BEGINNER("初級", 3, 4, 1000, 300),
    INTERMEDIATE("中級", 4, 5, 700, 200),
    ADVANCED("上級", 6, 7, 450, 150),
    CUSTOM("カスタム", 4, 5, 700, 200)
}

data class GameSettings(
    val preset: DifficultyPreset = DifficultyPreset.INTERMEDIATE,
    val bits: Int = 4,
    val count: Int = 5,
    val displayMs: Long = 700L,
    val blankMs: Long = 200L,
    val excludeZero: Boolean = true,
    val preventConsecutiveDuplicate: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
) {
    val key get() = "b${bits}_c${count}_d${displayMs}_k${blankMs}"
    val maxSum get() = count * ((1 shl bits) - 1)

    fun withPreset(p: DifficultyPreset) =
        if (p == DifficultyPreset.CUSTOM) copy(preset = p)
        else copy(preset = p, bits = p.bits, count = p.count, displayMs = p.displayMs, blankMs = p.blankMs)
}

data class FlashRound(val numbers: List<String>, val values: List<Int>) {
    val decimalSum: Int = values.sum()
    val binarySum: String = decimalSum.toString(2)
}

data class RoundResult(
    val round: FlashRound,
    val userAnswer: Int?,
    val isCorrect: Boolean,
    val elapsedAnswerMs: Long,
    val settings: GameSettings,
)

data class StatsSummary(
    val bestTimeMs: Long? = null,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val totalAttempts: Int = 0,
    val totalCorrect: Int = 0,
)
