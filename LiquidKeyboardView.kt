package com.liquidkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class LiquidKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        const val KEYCODE_DELETE = -5
        const val KEYCODE_ENTER = -4
        const val KEYCODE_SHIFT = -1
        const val KEYCODE_SYMBOLS = -2
        const val KEYCODE_SPACE = 32
    }

    private var theme: KeyboardTheme = KeyboardTheme.LIQUID_GLASS
    private var shifted = false
    private var symbolsMode = false
    private var onKeyListener: ((Int, Int) -> Unit)? = null

    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val keys = mutableListOf<Key>()
    private var pressedKey: Key? = null

    private val qwertyRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
        listOf("123", "space", "↵")
    )

    private val symbolsRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")"),
        listOf("-", "_", "=", "+", "[", "]", "{", "}", "\\", "|"),
        listOf("ABC", ";", ":", "\"", "'", ",", ".", "/", "?", "⌫"),
        listOf("123", "space", "↵")
    )

    data class Key(
        val label: String,
        val code: Int,
        var x: Float = 0f,
        var y: Float = 0f,
        var width: Float = 0f,
        var height: Float = 0f,
        val isSpecial: Boolean = false
    )

    init {
        buildKeys()
    }

    fun setTheme(newTheme: KeyboardTheme) {
        theme = newTheme
        invalidate()
    }

    fun setOnKeyListener(listener: (Int, Int) -> Unit) {
        onKeyListener = listener
    }

    fun isShifted(): Boolean = shifted

    fun setShifted(value: Boolean) {
        shifted = value
        buildKeys()
        invalidate()
    }

    fun toggleShift() {
        setShifted(!shifted)
    }

    fun toggleSymbols() {
        symbolsMode = !symbolsMode
        buildKeys()
        invalidate()
    }

    private fun buildKeys() {
        keys.clear()
        val rows = if (symbolsMode) symbolsRows else qwertyRows

        rows.forEachIndexed { rowIndex, row ->
            row.forEach { label ->
                val code = when (label) {
                    "⌫" -> KEYCODE_DELETE
                    "↵" -> KEYCODE_ENTER
                    "⇧" -> KEYCODE_SHIFT
                    "123", "ABC" -> KEYCODE_SYMBOLS
                    "space" -> KEYCODE_SPACE
                    else -> {
                        val c = if (shifted && label.length == 1 && label[0].isLetter()) {
                            label.uppercase()[0]
                        } else {
                            label[0]
                        }
                        c.code
                    }
                }
                val isSpecial = label in listOf("⌫", "↵", "⇧", "123", "ABC", "space")
                val displayLabel = when {
                    label == "space" -> " "
                    label == "⇧" && shifted -> "⬆"
                    else -> if (shifted && label.length == 1 && label[0].isLetter()) label.uppercase() else label
                }
                keys.add(Key(displayLabel, code, isSpecial = isSpecial))
            }
        }
        requestLayout()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        // ~5 rows, reasonable height
        val height = (width * 0.72f).toInt().coerceAtMost(720)
        setMeasuredDimension(width, height)
        layoutKeys(width.toFloat(), height.toFloat())
    }

    private fun layoutKeys(totalWidth: Float, totalHeight: Float) {
        val rows = if (symbolsMode) symbolsRows else qwertyRows
        val rowHeight = totalHeight / rows.size
        val horizontalPadding = 6f
        val verticalPadding = 6f

        var keyIndex = 0
        rows.forEachIndexed { rowIndex, row ->
            val y = rowIndex * rowHeight + verticalPadding
            val h = rowHeight - verticalPadding * 2

            // Calculate widths
            val weights = row.map { label ->
                when (label) {
                    "space" -> 4.5f
                    "⇧", "⌫", "123", "ABC", "↵" -> 1.5f
                    else -> 1f
                }
            }
            val totalWeight = weights.sum()
            val availableWidth = totalWidth - horizontalPadding * 2
            val unitWidth = availableWidth / totalWeight

            var x = horizontalPadding
            row.forEachIndexed { i, _ ->
                val w = unitWidth * weights[i]
                if (keyIndex < keys.size) {
                    keys[keyIndex].x = x
                    keys[keyIndex].y = y
                    keys[keyIndex].width = w - 4f
                    keys[keyIndex].height = h
                }
                x += w
                keyIndex++
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Background
        bgPaint.color = theme.keyboardBackground
        if (theme.isGlass) {
            bgPaint.alpha = (theme.glassAlpha * 255).toInt()
        } else {
            bgPaint.alpha = 255
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val cornerRadius = 14f

        keys.forEach { key ->
            val isPressed = key == pressedKey
            val bgColor = when {
                isPressed -> theme.keyPressed
                key.isSpecial -> theme.specialKeyBackground
                else -> theme.keyBackground
            }
            val textColor = if (key.isSpecial) theme.specialKeyText else theme.keyText

            keyPaint.color = bgColor
            if (theme.isGlass && !key.isSpecial) {
                keyPaint.alpha = (0.85f * 255).toInt()
            } else {
                keyPaint.alpha = 255
            }

            val rect = RectF(key.x, key.y, key.x + key.width, key.y + key.height)
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, keyPaint)

            // Subtle border for glass / depth
            if (theme.isGlass || theme == KeyboardTheme.WOODEN) {
                keyPaint.style = Paint.Style.STROKE
                keyPaint.strokeWidth = 1.5f
                keyPaint.color = if (theme.isGlass) 0x40FFFFFF else 0x33FFFFFF
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, keyPaint)
                keyPaint.style = Paint.Style.FILL
            }

            // Text
            textPaint.color = textColor
            textPaint.textSize = when {
                key.label == " " -> 14f
                key.label.length > 1 -> min(key.width, key.height) * 0.32f
                else -> min(key.width, key.height) * 0.42f
            }

            val textY = key.y + key.height / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
            val display = if (key.label == " ") "space" else key.label
            canvas.drawText(display, key.x + key.width / 2f, textY, textPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val key = findKey(event.x, event.y)
                if (key != pressedKey) {
                    pressedKey = key
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                pressedKey?.let { key ->
                    onKeyListener?.invoke(key.code, key.code)
                }
                pressedKey = null
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                pressedKey = null
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun findKey(x: Float, y: Float): Key? {
        return keys.find { key ->
            x >= key.x && x <= key.x + key.width &&
                    y >= key.y && y <= key.y + key.height
        }
    }
}
