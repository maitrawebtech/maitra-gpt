# 🎨 How to Add Your Logo to MaitraGPT

## 1. App Launcher Icon (what appears on phone home screen)

Create PNG versions of your logo at these exact sizes and place them here:

  res/mipmap-mdpi/ic_launcher.png        →  48  x 48  pixels
  res/mipmap-hdpi/ic_launcher.png        →  72  x 72  pixels
  res/mipmap-xhdpi/ic_launcher.png       →  96  x 96  pixels
  res/mipmap-xxhdpi/ic_launcher.png      →  144 x 144 pixels
  res/mipmap-xxxhdpi/ic_launcher.png     →  192 x 192 pixels

  Do the same for ic_launcher_round.png (same sizes, use circular crop)

  TIP: Use Android Studio → File → New → Image Asset
       to auto-generate all sizes from one image!

## 2. In-App AI Avatar (the glowing circle on Home screen)

  Place your image at:  res/drawable/ai_avatar.png  (recommended: 512x512 PNG)

  Then in HomeScreen.kt find:
  ┌────────────────────────────────────────────────┐
  │  // ► REPLACE THIS ICON WITH YOUR LOGO:        │
  │  // Image(painterResource(R.drawable.ai_avatar)│
  │  //       contentDescription = "MaitraGPT",    │
  │  //       modifier = Modifier                  │
  │  //           .size(100.dp)                    │
  │  //           .clip(CircleShape))              │
  │                                                │
  │  Icon(Icons.Filled.Psychology, ...)  ← DELETE  │
  └────────────────────────────────────────────────┘

  Uncomment the Image(...) lines and delete the Icon(...) line.

## 3. Quick method via Android Studio

  Right-click res/ folder → New → Image Asset
  → Launcher Icons (Adaptive and Legacy)
  → Browse to your logo file
  → Next → Finish
  
  This auto-generates ALL icon sizes automatically! ✅
