package app.mochitap.accessibility

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import app.mochitap.animation.TypingClock
import app.mochitap.keyboard.CatBus

/**
 * Opcional. Reage a "houve uma tecla" e descarta o conteúdo.
 * onKeyEvent devolve false: a tecla segue para o app em foco.
 */
class MochiAccessibilityService : AccessibilityService() {
    private val clock = TypingClock()
    private var last = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
            pulse()
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && !isModifier(event.keyCode)) {
            if (event.repeatCount == 0 || event.repeatCount % 3 == 0) pulse()
        }
        return false
    }

    override fun onInterrupt() = Unit

    private fun pulse() {
        val now = SystemClock.uptimeMillis()
        if (now - last < 45L) return
        last = now
        CatBus.emit(clock.hit(now))
    }

    private fun isModifier(code: Int): Boolean = when (code) {
        KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT,
        KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT,
        KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT,
        KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT,
        KeyEvent.KEYCODE_CAPS_LOCK -> true
        else -> false
    }
}
