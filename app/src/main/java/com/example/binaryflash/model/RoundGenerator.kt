package com.example.binaryflash.model

import kotlin.random.Random

object RoundGenerator {
    private const val MAX_RETRY = 20

    fun generate(s: GameSettings, random: Random = Random.Default): FlashRound {
        val min = if (s.excludeZero) 1 else 0
        val max = (1 shl s.bits) - 1
        val values = mutableListOf<Int>()
        repeat(s.count) {
            var v = random.nextInt(min, max + 1)
            if (s.preventConsecutiveDuplicate && max > min) {
                var retry = 0
                while (v == values.lastOrNull() && retry++ < MAX_RETRY) v = random.nextInt(min, max + 1)
                // リトライ上限に達した場合も重複させない
                if (v == values.lastOrNull()) v = if (v == max) min else v + 1
            }
            values += v
        }
        return FlashRound(values.map { it.toString(2).padStart(s.bits, '0') }, values)
    }
}
