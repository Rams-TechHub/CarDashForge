# CarDashForge 🚀

CarDashForge is a modern, high-performance, driving-safe custom Android launcher designed for Android Automotive and aftermarket car head units, built with 100% Kotlin, Jetpack Compose, and Material 3 glassmorphic design.

---

## 🌟 Key Features

* 🚀 **Default Launcher Core**: Manifest set as default `HOME` launcher with boot completion auto-start.
* 🏎️ **Sports Cockpit Tachometer**: Hardware-accelerated 60fps Compose Canvas tachometer gauge with dynamic redline glow (>6000 RPM) and digital speed readout.
* 🚘 **CAN Bus & MCU Integration**: Interactive 2D vector vehicle status graphic with live door open indicators (Driver, Passenger, Rear, Trunk) and active gear badge (`P`/`R`/`N`/`D`).
* 🩺 **OBD2 Telemetry & DTC Diagnostics Scanner**: Real-time ELM327 polling over Bluetooth SPP or Wi-Fi TCP (`192.168.0.10:35000`) for Speed (`010D`), RPM (`010C`), Coolant Temp (`0105`), and Fuel Level (`012F`). Includes a **Check Engine DTC Code Scanner** (`03`) and **MIL Code Clearer** (`04`).
* ❄️ **Integrated HVAC Climate Bar**: Always-accessible dual-zone glass climate control bar ($\pm0.5^\circ\text{C}$ adjustments, fan speed display, A/C toggle).
* 🎵 **Media & Audio Focus Engine**: Real-time system `MediaSession` controller (album art, track position/duration, play/pause/skip) with native `AudioFocusRequest` handling and steering wheel key intercepts.
* 🛍️ **Forge Store Marketplace**: Curated car app installer, custom driving theme presets (**Electric Cyan**, **Neon Purple**, **Amber Racing**, **Emerald Green**, **Crimson Red**), and layout shortcuts.
* 🛡️ **Burn-in Protection Screensaver**: Clock screensaver with anti-burn-in drift animation for car OLED/LCD displays.

---

## 🏗️ Architecture & Tech Stack

* **Language:** Kotlin 100%
* **UI:** Jetpack Compose + Material 3 + Custom Glassmorphic Surfaces
* **Architecture:** MVVM + Repository Pattern
* **Dependency Injection:** Hilt
* **Async & Data:** Coroutines + StateFlow
* **Storage:** DataStore Preferences + Room Database (`TripDatabase`)
* **Navigation:** Navigation Compose
* **Location:** Google Play Services Location (Fused Location)
* **Min SDK / Target SDK:** 29 (Android 10) / 35 (Android 15)

---

## 🛠️ Build & Installation

### Debug Build
```bash
./gradlew :app:assembleDebug
```

### Production Release Build
```bash
./gradlew :app:assembleRelease
```

Output APK will be generated in `app/build/outputs/apk/release/app-release.apk`.
