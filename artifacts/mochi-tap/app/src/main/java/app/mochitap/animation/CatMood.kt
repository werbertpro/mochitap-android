package app.mochitap.animation

enum class CatMood {
    IDLE, TYPING, FAST, TOUCH, HAPPY, SLEEP, SURPRISE, LOVE, CELEBRATE
}

/**
 * Conta só a cadência. Não guarda tecla, texto nem código.
 */
class TypingClock {
    private val hits = ArrayDeque<Long>()

    fun hit(now: Long): CatMood {
        hits.addLast(now)
        while (hits.isNotEmpty() && now - hits.first() > 700L) hits.removeFirst()
        return if (hits.size >= 7) CatMood.FAST else CatMood.TYPING
    }
}
