<div align="center">

# 🚕 FareShare

### *Effortless Shared Commute Turn-Tracking, 3D Fare Stacks & Monthly Expenditure — Built Natively for Android*

<p>
  <img src="https://img.shields.io/badge/Platform-Android%20Only-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android Only" />
  <img src="https://img.shields.io/badge/Min%20SDK-API%2026%20(Android%208.0%2B)-0D7682?style=for-the-badge" alt="API 26+" />
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin & Jetpack Compose" />
  <img src="https://img.shields.io/badge/Storage-100%25%20Offline%20SQLite-082674?style=for-the-badge&logo=sqlite&logoColor=white" alt="Offline SQLite" />
</p>

<p>
  <img src="https://img.shields.io/badge/Copyright-%C2%A9%202026%20Dhuna%20(Dhuna--pixel)-463181?style=flat-square" alt="Copyright 2026 Dhuna" />
  <img src="https://img.shields.io/badge/Rights-All%20Rights%20Reserved-2C7B91?style=flat-square" alt="All Rights Reserved" />
</p>

</div>

---

> [!IMPORTANT]
> **Platform Availability — Android Only**  
> **FareShare is available exclusively for Android** (`Android 8.0 Oreo / API 26` and higher). There is currently **no iOS, Web, or Desktop version** — the app is engineered from the ground up as a fast, offline-first native Android experience using Kotlin and Jetpack Compose.

---

## ✨ What is FareShare?

When you commute daily with friends, roommates, or colleagues (by auto-rickshaw, cab, or metro feeder), splitting ₹60 every single morning over UPI is tedious — taking turns paying the full fare is way easier. **FareShare** keeps turn-taking completely fair, playful, and 1-tap fast, while also tracking your true monthly out-of-pocket commute expenditure across both **Shared** and **Solo** rides.

---

## 📸 Emulator Feature Showcase

### 1. Dual Aesthetic Themes & Sculptural 3D Fare Stacks
Switch in one tap between **Sea-Glass Light Mode** and **Botanical Forest Dark Mode** — complete with custom ride-doodle transit wallpapers (winding dashed highways, metro station lines, auto-rickshaws, cabs, perforated fare tickets, and location pins) and frosted glass-sheen cards.

| ☀️ Sea-Glass Light Mode | 🌙 Botanical Forest Dark Mode |
| :---: | :---: |
| <img src="docs/screenshots/home-light.png" width="380" alt="FareShare Home Light Mode" /> | <img src="docs/screenshots/home-dark.png" width="380" alt="FareShare Home Dark Mode" /> |

---

### 2. 1-Tap Ride Logging & Combined Monthly Expenditure
Log daily commutes without typing a single digit using **1-Tap Common Fare Presets**, automatic daily-buddy selection, and smart next-payer suggestions — while tracking your full **Monthly Expenditure** across **Shared + Solo** rides.

| ⚡ 1-Tap Log Commute Sheet | 💳 Monthly Expenditure (Shared + Solo) |
| :---: | :---: |
| <img src="docs/screenshots/log-ride-dark.png" width="380" alt="Log Commute Bottom Sheet" /> | <img src="docs/screenshots/expenditure-dark.png" width="380" alt="Monthly Expenditure Breakdown" /> |

---

### 3. Per-Person Color-Coded History & Daily / Occasional Riders
Every commuter is assigned a signature card palette, border, accent strip, fare pill, and avatar across **Commute History**, **Turn Tracker**, and **Riders & Fares** so you can tell who paid at a glance.

| 🗂️ Color-Coded Commute History | 👥 Riders & 1-Tap Fare Presets |
| :---: | :---: |
| <img src="docs/screenshots/history-light.png" width="380" alt="Per-Person Color-Coded Commute History" /> | <img src="docs/screenshots/riders-fares-light.png" width="380" alt="Riders and Fares Setup" /> |

---

## 🚀 Key Features

- **🪙 Sculptural 3D Isometric Fare Stacks (Rolling 30-Ride Window)**
  - **Bouncy 3D Coin Towers**: Every time someone pays for a shared ride, a 3D extruded metallic coin stacks onto their tower, lifting their `Nx` count, `₹` total, and leader crown (`👑` when leading, `✦` when tied).
  - **Daily vs. Grouped Occasional Stacks**: Daily commuters get individual stacks, while occasional / non-daily riders combine their payments into a single multi-colored **Others** stack that appears *only* when they have at least one paid entry.
  - **Rolling Last-30 Window**: Tracks each person's last **30 shared rides** so height differences stay visible forever instead of maxing out at equal caps.
  - **Shared-Only Stack Integrity**: Solo rides never distort your group's stacks or turn rotation.
- **🔄 Smart Turn Tracker & Next-Payer Engine**
  - Automatically suggests whose turn it is to pay next based on rides joined since last paying, unpaid streaks, and overall pay-to-join fairness ratio.
- **📊 Complete Monthly Expenditure (`Shared + Solo`)**
  - Tracks every rupee you actually paid out of pocket each month — combining **Shared rides paid by you** and **Solo commutes** — with a visual ratio bar and breakdown by fare/vehicle type.
- **🎨 Signature Per-Person "Paid By" Cards & Dual Custom Palettes**
  - Dedicated per-person card surfaces, borders, vertical accent capsules, and avatars in both **Sea-Glass Light** (`#18376E`, `#6E5890`, `#6BBDC2`, `#9CBE9A`, `#A4BAC4`, `#7E91AF`, `#47838B`) and **Botanical Forest Dark** (`#000F12`, `#022135`, `#042E56`, `#123628`, `#206477`, `#62762D`, `#6C8752`, `#D5E5D2`, `#A2B982`) modes.
  - Custom multi-layered Android **Adaptive App Icon** (tilted sea-glass cab ticket + 3-tier 3D coin stack + monochrome themed-icon support).
- **🔒 100% Offline-First & Private**
  - Zero accounts, zero cloud servers, zero ads, and zero network permissions. All data lives locally on your Android device in SQLite.

---

## 🛠️ Tech Stack & Architecture

| Layer | Technology |
| :--- | :--- |
| **Platform** | **Android Only** (`minSdk = 26`, `targetSdk = 34`, `compileSdk = 34`) |
| **Language** | Kotlin (`JVM Target 17`, Coroutines & `StateFlow`) |
| **UI Framework** | Jetpack Compose (Material 3, Custom `Canvas` 2.5D Coins & Vector Transit Wallpaper) |
| **Architecture** | Unidirectional Data Flow (`FareShareViewModel` + `FareShareCalculator` pure domain engine) |
| **Persistence** | Native Android `SQLiteOpenHelper` (`FareShareDatabase` with ACID transactions & foreign keys) |

---

## 📦 Building & Running on Android

### Prerequisites
- **Android Studio** (Jellyfish / Koala or newer) or Android SDK Command-Line Tools
- **JDK 17+**
- An **Android phone** or **Android Emulator** running **Android 8.0 (API 26) or newer**

### Build & Install via CLI
```bash
# Clone the repository
git clone https://github.com/Dhuna-pixel/FareShare.git
cd FareShare

# Run unit tests & build the Debug APK
./gradlew testDebugUnitTest assembleDebug

# Install onto a connected Android device or running emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## ©️ Copyright & Legal Notice

**Copyright © 2026 Dhuna ([@Dhuna-pixel](https://github.com/Dhuna-pixel)). All Rights Reserved.**

- All source code, software architecture, UI/UX layouts, custom color systems, vector transit illustrations, 3D stack visual designs, adaptive launcher icon artwork, and documentation in this repository are the exclusive intellectual property of **Dhuna (`Dhuna-pixel`)**.
- **FareShare** is currently published for portfolio, personal inspection, and Android demonstration purposes.
- No part of this software, visual design, or associated assets may be copied, modified, redistributed, sublicensed, or used for commercial purposes without prior written permission from the copyright holder.
