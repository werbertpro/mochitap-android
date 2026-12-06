package com.mochitap.app.keyboard

import java.util.concurrent.CopyOnWriteArrayList

data class PawTap(val atMs: Long, val paw: Int)

object TypingBus {
    private val listeners = CopyOnWriteArrayList<(PawTap) -> Unit>()

    fun add(listener: (PawTap) -> Unit) {
        listeners.add(listener)
    }

    fun remove(listener: (PawTap) -> Unit) {
        listeners.remove(listener)
    }

    fun tap(paw: Int) {
        val event = PawTap(System.currentTimeMillis(), if (paw < 0) 0 else paw % 2)
        listeners.forEach { it(event) }
    }
}
