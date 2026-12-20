package com.stampbook.shared.domain

import kotlin.random.Random
import kotlin.time.Clock

/** Small id + clock helpers so tests can inject fixed values later if needed. */
object Ids {
    fun newId(): String {
        val alphabet = "0123456789abcdef"
        return buildString(32) {
            repeat(32) { append(alphabet[Random.nextInt(alphabet.length)]) }
        }
    }
}

fun interface EpochClock {
    fun nowMs(): Long
}

object SystemEpochClock : EpochClock {
    override fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
