# GlassKeyboard (Android)

A floating **Glassmorphism** Android keyboard built with **Kotlin + Jetpack Compose**, featuring English & Myanmar Unicode layouts and daily productivity tools.

## Features Included
- **Frosted Glass Floating UI** (Real-time background blur on Android 12+ with glowing Shift/AI feedback)
- **EN / မြန်မာ Unicode Layout** + Dedicated language switch key
- **Inline Live Translator (EN ⇄ MM)** & **AI Rewrite** (Formal, Casual, Grammar Fix, Shorter — powered by Gemini API)
- **Inline Math Calculator** (Type `15000*3=` to auto-replace with `45,000`)
- **Smart Snippets** (Type `/kpay ` to auto-expand your saved text)
- **Burglish → Burmese** smart suggestions (e.g., `mingalaba` → `မင်္ဂလာပါ`)
- **Clipboard History & Quick Notes** drawer built right into the keyboard
- **Auto Zawgyi → Unicode** fixer
- **Spacebar Trackpad** (slide left/right to move cursor) & **Swipe-Left Backspace** (word delete)
- **App-Aware Toolbar** (adapts shortcuts for Chat vs Productivity apps)

## How to Build APK via GitHub Actions (No Android Studio Needed)
1. Create a new repository on GitHub.
2. Unzip `GlassKeyboard-Android.zip` and upload/push all files (including the `.github` folder) to the `main` branch.
3. Open the **Actions** tab on GitHub — the **Build GlassKeyboard APK** workflow will run automatically.
4. Once finished, download **GlassKeyboard-APK** from the Artifacts section and install `app-debug.apk` on your Android phone.
5. Open the **GlassKeyboard** app to enable & select the keyboard, and optionally add your Gemini API Key for AI Rewrite & Live Translator.
