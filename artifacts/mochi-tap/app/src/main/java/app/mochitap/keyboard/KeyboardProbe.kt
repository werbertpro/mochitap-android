package app.mochitap.keyboard

import android.content.Context
import android.view.InputDevice

object KeyboardProbe {
    fun connected(context: Context): Boolean {
        val im = context.getSystemService(Context.INPUT_SERVICE) as android.hardware.input.InputManager
        return im.inputDeviceIds.any { id ->
            val dev = im.getInputDevice(id) ?: return@any false
            val src = dev.sources
            val keyboard = src and InputDevice.SOURCE_KEYBOARD == InputDevice.SOURCE_KEYBOARD
            val alpha = dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
            keyboard && alpha && !dev.isVirtual
        }
    }
}
