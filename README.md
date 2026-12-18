# Liquid Keyboard

**Open-source customizable Android keyboard** featuring a **Liquid Glass** theme and several other carefully designed themes.

## Features

- Real system Input Method (IME)
- **5 themes**:
  - **Liquid Glass** – translucent glassmorphism style
  - **Wooden Mechanical** – warm wood + mechanical feel
  - **Dark OLED** – pure black / high contrast
  - **Light Clean** – minimal light theme
  - **Cyber Neon** – dark with neon accents
- Live theme preview in Settings
- QWERTY + Symbols layouts
- Shift, Backspace, Enter, Space
- Clean Material 3 settings UI
- MIT licensed – free to use, modify, and redistribute

## How to enable the keyboard

1. Install the APK
2. Open **Liquid Keyboard** app
3. Tap **Enable Liquid Keyboard** → turn the toggle ON
4. Tap **Select as current keyboard** → choose Liquid Keyboard
5. Pick a theme and apply

## Building from source

### Requirements
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17+
- Android SDK 34

### Steps
```bash
git clone <your-repo-url>
cd LiquidKeyboard
# Open in Android Studio, or:
./gradlew assembleDebug
```

The debug APK will be at:
`app/build/outputs/apk/debug/app-debug.apk`

### Project structure
```
app/src/main/java/com/liquidkeyboard/
├── LiquidKeyboardService.kt   # InputMethodService
├── LiquidKeyboardView.kt      # Custom themed keyboard view
├── Theme.kt                   # Theme definitions
├── ThemeManager.kt            # Persistence
└── SettingsActivity.kt        # Theme picker + enable UI
```

## Customization

Themes are defined in `Theme.kt`. You can easily add new ones by extending the `KeyboardTheme` enum with new colors and the `isGlass` flag.

## License

MIT License – see LICENSE file.

---

Made for customization and learning. Feel free to expand with swipe typing, dictionaries, more languages, or advanced glass blur (RenderEffect on API 31+).
