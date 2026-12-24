package com.example.binaryflash.haptic

import android.view.HapticFeedbackConstants
import android.view.View

class Haptics(private val view: View) {
    fun tick(enabled: Boolean) = perform(enabled, HapticFeedbackConstants.KEYBOARD_TAP)
    fun result(enabled: Boolean, correct: Boolean) = perform(
        enabled, if (correct) HapticFeedbackConstants.VIRTUAL_KEY else HapticFeedbackConstants.LONG_PRESS
    )
    private fun perform(enabled: Boolean, type: Int) {
        if (enabled) view.performHapticFeedback(type)
    }
}
