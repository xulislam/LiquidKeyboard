package com.liquidkeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo

class LiquidKeyboardService : InputMethodService() {

    private var keyboardView: LiquidKeyboardView? = null
    private var currentTheme: KeyboardTheme = KeyboardTheme.LIQUID_GLASS

    override fun onCreateInputView(): View {
        currentTheme = ThemeManager.getCurrentTheme(this)
        keyboardView = LiquidKeyboardView(this).apply {
            setTheme(currentTheme)
            setOnKeyListener { keyCode, primaryCode ->
                handleKey(keyCode, primaryCode)
            }
        }
        return keyboardView!!
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Refresh theme in case user changed it in settings
        val newTheme = ThemeManager.getCurrentTheme(this)
        if (newTheme != currentTheme) {
            currentTheme = newTheme
            keyboardView?.setTheme(currentTheme)
        }
    }

    private fun handleKey(keyCode: Int, primaryCode: Int) {
        val ic = currentInputConnection ?: return

        when (primaryCode) {
            LiquidKeyboardView.KEYCODE_DELETE -> {
                ic.deleteSurroundingText(1, 0)
            }
            LiquidKeyboardView.KEYCODE_ENTER -> {
                ic.performEditorAction(EditorInfo.IME_ACTION_DONE)
            }
            LiquidKeyboardView.KEYCODE_SHIFT -> {
                keyboardView?.toggleShift()
            }
            LiquidKeyboardView.KEYCODE_SYMBOLS -> {
                keyboardView?.toggleSymbols()
            }
            LiquidKeyboardView.KEYCODE_SPACE -> {
                ic.commitText(" ", 1)
            }
            else -> {
                val char = primaryCode.toChar()
                val text = if (keyboardView?.isShifted() == true) {
                    char.uppercaseChar().toString()
                } else {
                    char.toString()
                }
                ic.commitText(text, 1)
                // Auto unshift after letter
                if (keyboardView?.isShifted() == true && char.isLetter()) {
                    keyboardView?.setShifted(false)
                }
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false
}
