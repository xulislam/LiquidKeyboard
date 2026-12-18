package com.liquidkeyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class SettingsActivity : AppCompatActivity() {

    private lateinit var previewContainer: LinearLayout
    private lateinit var themeContainer: LinearLayout
    private var selectedTheme: KeyboardTheme = KeyboardTheme.LIQUID_GLASS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        selectedTheme = ThemeManager.getCurrentTheme(this)

        previewContainer = findViewById(R.id.preview_container)
        themeContainer = findViewById(R.id.theme_container)

        findViewById<MaterialButton>(R.id.btn_enable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        findViewById<MaterialButton>(R.id.btn_select).setOnClickListener {
            // Shows the system input method picker
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.showInputMethodPicker()
        }

        findViewById<MaterialButton>(R.id.btn_apply).setOnClickListener {
            ThemeManager.setTheme(this, selectedTheme)
            Toast.makeText(this, "Theme applied: ${selectedTheme.displayName}", Toast.LENGTH_SHORT).show()
            updatePreview()
        }

        buildThemeCards()
        updatePreview()
    }

    private fun buildThemeCards() {
        themeContainer.removeAllViews()
        val themes = KeyboardTheme.entries

        themes.forEach { theme ->
            val card = layoutInflater.inflate(R.layout.item_theme_card, themeContainer, false) as MaterialCardView
            val title = card.findViewById<TextView>(R.id.theme_name)
            val colorBar = card.findViewById<View>(R.id.color_bar)

            title.text = theme.displayName
            colorBar.setBackgroundColor(theme.keyBackground)

            card.setOnClickListener {
                selectedTheme = theme
                updateSelectedCards()
                updatePreview()
            }

            // Highlight current
            if (theme == selectedTheme) {
                card.strokeWidth = 4
                card.strokeColor = 0xFF1B2A41.toInt()
            } else {
                card.strokeWidth = 0
            }

            themeContainer.addView(card)
        }
    }

    private fun updateSelectedCards() {
        for (i in 0 until themeContainer.childCount) {
            val card = themeContainer.getChildAt(i) as MaterialCardView
            val name = card.findViewById<TextView>(R.id.theme_name).text.toString()
            if (name == selectedTheme.displayName) {
                card.strokeWidth = 4
                card.strokeColor = 0xFF1B2A41.toInt()
            } else {
                card.strokeWidth = 0
            }
        }
    }

    private fun updatePreview() {
        previewContainer.removeAllViews()
        val preview = LiquidKeyboardView(this).apply {
            setTheme(selectedTheme)
            // Make it non-interactive for preview
            isClickable = false
            isFocusable = false
        }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (resources.displayMetrics.widthPixels * 0.55f).toInt()
        )
        previewContainer.addView(preview, params)
    }
}
