package com.liquidkeyboard

import android.graphics.Color

enum class KeyboardTheme(
    val id: String,
    val displayName: String,
    val keyBackground: Int,
    val keyText: Int,
    val keyPressed: Int,
    val specialKeyBackground: Int,
    val specialKeyText: Int,
    val keyboardBackground: Int,
    val isGlass: Boolean = false,
    val glassAlpha: Float = 0.75f
) {
    LIQUID_GLASS(
        id = "liquid_glass",
        displayName = "Liquid Glass",
        keyBackground = Color.parseColor("#40FFFFFF"),
        keyText = Color.parseColor("#1A1A1A"),
        keyPressed = Color.parseColor("#60FFFFFF"),
        specialKeyBackground = Color.parseColor("#30E8E8E8"),
        specialKeyText = Color.parseColor("#1A1A1A"),
        keyboardBackground = Color.parseColor("#55F0F4F8"),
        isGlass = true,
        glassAlpha = 0.72f
    ),
    WOODEN(
        id = "wooden",
        displayName = "Wooden Mechanical",
        keyBackground = Color.parseColor("#8B5A2B"),
        keyText = Color.parseColor("#F5E6C8"),
        keyPressed = Color.parseColor("#6B3F1A"),
        specialKeyBackground = Color.parseColor("#5C3A1E"),
        specialKeyText = Color.parseColor("#E8D5B5"),
        keyboardBackground = Color.parseColor("#3E2723"),
        isGlass = false
    ),
    DARK_OLED(
        id = "dark_oled",
        displayName = "Dark OLED",
        keyBackground = Color.parseColor("#1C1C1E"),
        keyText = Color.parseColor("#F2F2F7"),
        keyPressed = Color.parseColor("#2C2C2E"),
        specialKeyBackground = Color.parseColor("#0A0A0A"),
        specialKeyText = Color.parseColor("#AEAEB2"),
        keyboardBackground = Color.parseColor("#000000"),
        isGlass = false
    ),
    LIGHT_CLEAN(
        id = "light_clean",
        displayName = "Light Clean",
        keyBackground = Color.parseColor("#FFFFFF"),
        keyText = Color.parseColor("#1C1C1E"),
        keyPressed = Color.parseColor("#E5E5EA"),
        specialKeyBackground = Color.parseColor("#F2F2F7"),
        specialKeyText = Color.parseColor("#3A3A3C"),
        keyboardBackground = Color.parseColor("#E5E5EA"),
        isGlass = false
    ),
    CYBER(
        id = "cyber",
        displayName = "Cyber Neon",
        keyBackground = Color.parseColor("#0D1B2A"),
        keyText = Color.parseColor("#00F5D4"),
        keyPressed = Color.parseColor("#1B263B"),
        specialKeyBackground = Color.parseColor("#1B263B"),
        specialKeyText = Color.parseColor("#FF006E"),
        keyboardBackground = Color.parseColor("#000814"),
        isGlass = false
    );

    companion object {
        fun fromId(id: String): KeyboardTheme {
            return entries.find { it.id == id } ?: LIQUID_GLASS
        }
    }
}
