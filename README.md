# 🤖 MaitraGPT — AI Assistant for Android

A premium futuristic AI assistant for Android built with Kotlin + Jetpack Compose + Gemini API.

---

## 📁 Project Structure

```
MaitraGPT/
├── app/src/main/
│   ├── java/com/maitra/maitragpt/
│   │   ├── MaitraApplication.kt         ← App entry, notification channels
│   │   ├── accessibility/
│   │   │   └── MaitraAccessibilityService.kt
│   │   ├── ai/
│   │   │   └── GeminiEngine.kt          ← Gemini API + intent parsing
│   │   ├── automation/
│   │   │   ├── AppLauncher.kt           ← Open apps by name
│   │   │   ├── ContactManager.kt        ← Find contacts, make calls
│   │   │   └── WhatsAppAutomation.kt    ← Send WhatsApp messages
│   │   ├── database/
│   │   │   ├── ChatDao.kt
│   │   │   ├── ChatMessage.kt
│   │   │   ├── Converters.kt
│   │   │   └── MaitraDatabase.kt
│   │   ├── di/
│   │   │   └── AppModule.kt             ← Hilt dependency injection
│   │   ├── services/
│   │   │   ├── MaitraForegroundService.kt  ← Main background brain
│   │   │   ├── FloatingBubbleService.kt    ← Floating overlay button
│   │   │   ├── BootReceiver.kt             ← Auto-start on reboot
│   │   │   └── MaitraNotificationListener.kt
│   │   ├── settings/
│   │   │   └── SettingsManager.kt       ← DataStore preferences
│   │   ├── ui/
│   │   │   ├── MainActivity.kt
│   │   │   ├── chat/
│   │   │   │   ├── ChatScreen.kt        ← Premium chat UI
│   │   │   │   └── ChatViewModel.kt
│   │   │   ├── home/
│   │   │   │   └── HomeScreen.kt        ← Futuristic home UI
│   │   │   ├── navigation/
│   │   │   │   └── NavGraph.kt
│   │   │   ├── settings/
│   │   │   │   ├── SettingsScreen.kt
│   │   │   │   └── SettingsViewModel.kt
│   │   │   ├── components/
│   │   │   │   └── GlowComponents.kt    ← Reusable neon UI helpers
│   │   │   └── theme/
│   │   │       ├── Color.kt             ← Cyberpunk palette
│   │   │       ├── Typography.kt
│   │   │       └── Theme.kt
│   │   └── voice/
│   │       ├── SpeechRecognitionManager.kt
│   │       └── TextToSpeechManager.kt
│   ├── res/
│   │   ├── drawable/                    ← Icons + logo placeholder
│   │   ├── mipmap-anydpi-v26/          ← Adaptive icon config
│   │   ├── values/strings.xml
│   │   ├── values/themes.xml
│   │   └── xml/accessibility_service_config.xml
│   └── AndroidManifest.xml
├── gradle/libs.versions.toml            ← All dependency versions
└── README.md
```

---

## 🚀 Setup Guide

### Step 1 — Open in Android Studio
- File → Open → Select this `MaitraGPT` folder
- Wait for Gradle sync (first time ~3-5 min)

### Step 2 — Get Gemini API Key (FREE)
1. Go to: https://aistudio.google.com
2. Sign in with Google account
3. Click "Get API Key" → Create API Key
4. Copy the key (starts with `AIza...`)

### Step 3 — Run on Phone
- Enable Developer Options on your phone
- Enable USB Debugging
- Connect phone via USB
- Click ▶️ Run in Android Studio

### Step 4 — Grant Special Permissions (ONE TIME)
After installing, enable these manually:

| Permission | Path |
|---|---|
| Overlay | Settings → Apps → MaitraGPT → Display over other apps → ON |
| Accessibility | Settings → Accessibility → Installed Apps → MaitraGPT → ON |
| Notification Access | Settings → Apps → Special app access → Notification access → MaitraGPT → ON |

### Step 5 — Add API Key in App
- Open app → tap Settings (⚙️)
- Paste your Gemini API key
- Tap "Settings Save Karo"

---

## 🎨 Adding Your Logo

### Option A — App Icon (Launcher)
Replace these files with your logo PNG:
```
app/src/main/res/mipmap-mdpi/ic_launcher.png       (48x48)
app/src/main/res/mipmap-hdpi/ic_launcher.png        (72x72)
app/src/main/res/mipmap-xhdpi/ic_launcher.png       (96x96)
app/src/main/res/mipmap-xxhdpi/ic_launcher.png      (144x144)
app/src/main/res/mipmap-xxxhdpi/ic_launcher.png     (192x192)
```
Also replace `ic_launcher_round.png` files (same sizes, circular crop recommended).

### Option B — In-App AI Avatar (Home Screen)
1. Add your image to:
   ```
   app/src/main/res/drawable/ai_avatar.png
   ```
2. In `HomeScreen.kt`, find the comment:
   ```kotlin
   // ► REPLACE THIS ICON WITH YOUR LOGO:
   // Image(painterResource(R.drawable.ai_avatar), ...)
   ```
3. Uncomment the Image() line and delete the Icon() line below it.

---

## 🗣️ Voice Commands (Hinglish)

| Command | Action |
|---|---|
| "Hey GPT" | Wake assistant |
| "YouTube kholo" | Opens YouTube |
| "Instagram kholo" | Opens Instagram |
| "Rahul ko WhatsApp pe hello bhejo" | Sends WhatsApp message |
| "Deepika ko call karo" | Calls contact |
| "Screen pe kya dikh raha hai?" | Reads screen aloud |
| "App band karo" | Closes current app |
| "Mausam kaisa hai?" | Asks about weather (AI answers) |

---

## 🎨 UI Color Palette

| Color | Hex | Usage |
|---|---|---|
| DeepVoid | `#05070F` | Background |
| NeonBlue | `#00C8FF` | Primary accent |
| NeonPurple | `#9B30FF` | Secondary accent |
| NeonCyan | `#00FFD0` | Tertiary |
| AccentGreen | `#00FF88` | Active/success |
| AccentRed | `#FF3366` | Error/mic active |

---

## 🔧 Tech Stack

- **Kotlin** + **Jetpack Compose**
- **Gemini 1.5 Flash** (AI brain)
- **Hilt** (Dependency Injection)
- **Room** (Local chat database)
- **DataStore** (Settings)
- **SpeechRecognizer** (Voice input)
- **TextToSpeech** (Voice output)
- **AccessibilityService** (App control)
- **ForegroundService** (Background runtime)

---

Built with ❤️ for Ishan by MaitraGPT
