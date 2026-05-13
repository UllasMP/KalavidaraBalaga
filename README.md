# Kalavidara Balaga — Android Frontend

## Project Structure
```
KalavidaraBalaga/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/kalavidara/
│       │   ├── MainActivity.java          ← Home screen + troupe list
│       │   ├── BookingActivity.java       ← Booking inquiry form
│       │   └── TroupeDetailActivity.java  ← Troupe profile / portfolio
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml          ← Home screen layout
│           │   ├── activity_booking.xml       ← Book artist form layout
│           │   ├── activity_troupe_detail.xml ← Troupe detail layout
│           │   ├── item_troupe_card.xml       ← Reusable troupe card
│           │   └── item_category_chip.xml     ← Art category chip
│           ├── menu/
│           │   └── bottom_nav_menu.xml
│           ├── values/
│           │   ├── colors.xml
│           │   ├── strings.xml
│           │   └── styles.xml
│           ├── color/
│           │   └── nav_item_color.xml
│           └── drawable/
│               ├── circle_bg.xml
│               ├── circle_bg_white.xml
│               ├── badge_bg.xml
│               └── ic_back.xml
└── build.gradle
└── settings.gradle
```

## Screens

| Screen | Description |
|--------|-------------|
| **Home (MainActivity)** | Search bar, 3 quick-action cards (Book/Explore/Profile), Art category horizontal scroll, Featured troupes list |
| **Booking (BookingActivity)** | Event name, date, location, district dropdown, art type radio buttons, contact form, submit |
| **Troupe Detail (TroupeDetailActivity)** | Hero banner, stats (members/instruments/own-sound), instruments list, service area, portfolio placeholder, Call + Book buttons |

## How to Use in Android Studio

1. Open Android Studio → **File → New → Import Project**
2. Select the `KalavidaraBalaga` folder
3. Let Gradle sync complete
4. Run on emulator (API 23+) or physical device

## Dependencies (auto-downloaded by Gradle)
- `androidx.appcompat:appcompat:1.6.1`
- `com.google.android.material:material:1.10.0`
- `androidx.coordinatorlayout:coordinatorlayout:1.2.0`

## Color Palette
- Primary (Terracotta): `#B5451B`
- Accent (Gold): `#E8A020`
- Background: `#FFF8F4`
- Green (available badge): `#2E7D32`

## GitHub Safety

Before pushing this project to GitHub:

- Do not commit `app/google-services.json`
- Do not commit `local.properties`
- Do not commit signing keys like `.jks` or `.keystore`

This repo includes a `.gitignore` that already excludes those files.

Anyone cloning this project must add their own local:

- `app/google-services.json`
- `local.properties`
