package com.mochitap.app.animation

class MoodController {
    private val recent = ArrayDeque<Long>()
    private var forcedUntil = 0L
    private var forced = CatMood.IDLE
    var mood: CatMood = CatMood.IDLE
        private set
    var leftLift = 0f
        private set
    var rightLift = 0f
        private set
    private var nextPaw = 0

    fun onTap(now: Long, paw: Int) {
        recent.addLast(now)
        while (recent.isNotEmpty() && now - recent.first() > 700L) recent.removeFirst()
        val use = if (paw == 0 || paw == 1) paw else nextPaw
        nextPaw = 1 - use
        if (use == 0) leftLift = 1f else rightLift = 1f
        if (now >= forcedUntil) {
            mood = if (recent.size >= 5) CatMood.FAST else CatMood.TYPING
        }
    }

    fun force(target: CatMood, now: Long, holdMs: Long = 1600L) {
        forced = target
        mood = target
        forcedUntil = now + holdMs
    }

    fun tick(now: Long, restSleep: Boolean, speed: Float) {
        val decay = 0.18f * speed.coerceIn(0.5f, 2f)
        leftLift = (leftLift - decay).coerceAtLeast(0f)
        rightLift = (rightLift - decay).coerceAtLeast(0f)
        if (now < forcedUntil) {
            mood = forced
            return
        }
        val last = recent.lastOrNull() ?: 0L
        mood = when {
            now - last < 280L && recent.size >= 5 -> CatMood.FAST
            now - last < 520L -> CatMood.TYPING
            restSleep && now - last > 8000L -> CatMood.SLEEP
            else -> CatMood.IDLE
        }
    }
}
