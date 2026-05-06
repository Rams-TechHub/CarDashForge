# CarDashForge

CarDashForge is a modern, driving-safe Android launcher for car head units, built with Kotlin, Jetpack Compose, and Material 3.

## Vision

Build a premium, landscape-first launcher that feels fast, readable, and safe while driving, with a clear path from a strong Phase 1 foundation to production-grade daily use.

## Current Status

The project has moved from an empty Compose template to a functional launcher foundation:

- Home launcher intent is configured in the manifest (`HOME`, `DEFAULT`, `LAUNCHER`).
- App architecture is in place: MVVM + Repository + Hilt DI + Coroutines/Flow.
- Main navigation shell is implemented: onboarding, home, app drawer, settings.
- Car-focused dashboard UI is implemented with glassmorphic surfaces and large touch targets.
- Split-screen layout base is present with draggable ratio control.
- App drawer loads installed apps and supports search.
- OBD and trip data repositories are scaffolded with live data hooks.
- Runtime permission flow is implemented for location, Bluetooth, and notifications.
- Boot receiver is present for startup behavior testing.

## Tech Stack

- **Language:** Kotlin (100%)
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM + Repository
- **DI:** Hilt
- **Async/Data:** Coroutines + Flow + StateFlow
- **Navigation:** Navigation Compose
- **Location:** Google Play Services Location
- **Min/Target SDK:** 29 / 35

## Implemented Modules

- **App Entry**
  - `CarDashForgeApp` (`@HiltAndroidApp`)
  - `MainActivity` (`@AndroidEntryPoint`)
- **Navigation**
  - `CarDashNavHost` with onboarding permission gate
- **Screens**
  - `OnboardingScreen`
  - `HomeDashboardScreen`
  - `AppDrawerScreen`
  - `SettingsScreen`
- **Data/Domain**
  - `AppsRepository` + Android package manager implementation
  - `TripRepository` + location implementation
  - `ObdRepository` + Bluetooth OBD scaffold

## Permissions and Safety

Declared and handled for runtime flow:

- Location: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`
- Bluetooth: `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT` (+ legacy for API <= 30)
- Notifications: `POST_NOTIFICATIONS`
- Boot: `RECEIVE_BOOT_COMPLETED`

Onboarding includes:

- Request flow for required runtime permissions
- Recovery path to app settings for permanently denied permissions

## Testing Readiness (Current)

Current debug build is successful and suitable for on-device validation of:

- Launcher selection and default HOME behavior
- Onboarding permission UX
- Dashboard rendering and split panel gestures
- App drawer loading/search and app launch intent behavior

## Production Roadmap

See [ROADMAP.md](./ROADMAP.md) for detailed phased milestones, acceptance criteria, and release path.

## Next Priority Work

1. Replace OBD mock values with real ELM327 PID polling pipeline.
2. Upgrade trip computer to robust continuous tracking and trip session persistence.
3. Integrate MediaSession for real playback metadata and controls.
4. Persist settings/profile/theme/split presets via DataStore.
5. Add production QA suite, telemetry, crash monitoring, and release hardening.

## Run and Verify

1. Build:
   - `./gradlew :app:assembleDebug` (Linux/macOS)
   - `.\gradlew.bat :app:assembleDebug` (Windows)
2. Install on test head unit or emulator.
3. Grant runtime permissions in onboarding.
4. Set CarDashForge as default launcher.
5. Validate dashboard, drawer, settings, and startup behavior.

## Notes

- OBD data path currently includes a scaffold and placeholder values for UI wiring.
- Media and navigation panels are foundation widgets pending full app integration.
- This repository is now structured for iterative delivery to production quality.
