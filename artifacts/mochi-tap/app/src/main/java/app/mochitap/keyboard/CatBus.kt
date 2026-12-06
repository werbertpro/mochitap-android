package app.mochitap.keyboard

import app.mochitap.animation.CatMood

object CatBus {
    @Volatile var listener: ((CatMood) -> Unit)? = null

    fun emit(mood: CatMood) {
        listener?.invoke(mood)
    }
}
