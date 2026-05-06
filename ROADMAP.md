# CarDashForge Product Roadmap

## Product Direction

CarDashForge should become a dependable daily launcher for Android head units with:

- Fast startup and smooth 60fps interactions on low-end hardware
- Driving-safe UX with high readability and minimal distraction
- Stable integration with vehicle telemetry (GPS + OBD)
- Reliable media/navigation workflows with split-screen ergonomics

## Guiding Principles

- Safety first: large targets, reduced cognitive load, predictable interactions
- Reliability over novelty: stable core launcher behaviors before advanced effects
- Performance budget discipline: optimize recomposition and memory from day one
- Modular architecture: each feature should be independently testable and replaceable

## Phase Snapshot

## Phase 1 - Foundation (Completed/In Progress)

### Delivered

- Launcher intent wiring and default HOME capability
- Compose + Material 3 UI framework with premium visual baseline
- Onboarding, Home, App Drawer, Settings screens
- Split panel base with adjustable ratio
- Runtime permission gating and recovery path
- App list loading/search and launch intent support
- Repository architecture with Hilt dependency graph

### Remaining in Phase 1

- Full weather panel integration
- Persistent user preferences using DataStore (theme, split ratio, layout presets)
- Multi-page home screen support (2-3 pages with swipe)
- Chinese head unit compatibility layer (FYT/MTK/Rockchip common fixes + helper guide)
- Better empty/error/loading states across widgets
- Accessibility audit and contrast validation for night/day
- Basic OBD2 connection module

## Phase 2 - Core Car Intelligence

### OBD2 Production Integration

- Implement robust Bluetooth SPP connection lifecycle
- Add ELM327 command queue and PID polling scheduler
- Parse and normalize key metrics: RPM, speed, coolant temp, fuel level
- Add reconnect strategy and fallback behavior when OBD is unavailable

### Trip Computer Hardening

- Session-based trip tracking (start/stop/reset)
- Distance/average speed reliability improvements
- Optional persistent trip history (local storage)

### Media and Navigation

- Integrate Android `MediaSession` for active player metadata and controls
- Add deep-link launch support for preferred navigation apps
- Support panel swapping presets (music/map/apps/trip)

### Forge Store - Basic Version

- Curated list of recommended car-optimized apps with direct Play Store links
- Built-in Theme & Icon Pack browser and downloader
- One-tap installation support for compatible packages
- Featured, Trending, and Categories sections

## Phase 3 - Customization and Ecosystem

### Forge Store (Full Marketplace)

- Dedicated "Store" tab in the bottom dock
- Categories: Themes, Icon Packs, Widgets, Layout Presets, Plugins
- In-app downloading and installation of themes, widgets, and icon packs
- User ratings, reviews, and search functionality
- "Complete Looks" bundles (e.g., Cyber Night, Luxury Glass, Sport Performance)
- Developer upload portal (future)

### Advanced Customization

- Full Theme Engine with glassmorphic intensity, accent color picker, and dynamic theming
- Icon Pack support (Material You, Metallic, Neon, Minimal, etc.)
- Multi-page home screen support with drag & drop
- User Profiles (multiple drivers with separate layouts)
- Cloud backup & sync of layouts, themes, and favorites (optional)

### Screensaver & Idle Mode

- Beautiful clock + weather + subtle animation when idle
- Customizable screensaver styles

## Phase 4 - Release Hardening

- Crash and ANR monitoring integration
- Structured logging and diagnostics screen
- Battery and thermal profiling on head units
- Startup latency optimization and memory pressure handling
- Automated test suite expansion (unit + instrumentation + UI smoke)

## Acceptance Criteria by Milestone

## Milestone A - Device Functional

- App can be selected as default launcher
- Permission flow is reliable on Android 10-14
- Home, Drawer, Settings are navigable without dead ends

## Milestone B - Driving Ready

- Real speed/trip data updates continuously
- OBD metrics show stable live values when connected
- Media controls reflect active playback accurately

## Milestone C - Production Candidate

- No critical crashes in extended on-road testing
- Stable cold/warm start behavior after reboot
- UX validated for readability and touch ergonomics day/night

## Engineering Workstreams

- **Platform:** manifest, permissions, boot behavior, compatibility
- **UI/UX:** dashboards, panel interactions, readability, polish
- **Data:** OBD pipeline, trip computations, persistence
- **Quality:** test automation, diagnostics, performance profiling

## Documentation Plan

- Keep `README.md` updated with architecture and setup changes
- Track roadmap changes in this file with milestone dates
- Add dedicated docs when features mature:
  - `docs/obd-integration.md`
  - `docs/media-integration.md`
  - `docs/release-checklist.md`

## Immediate Next Sprint (Recommended)

1. Real OBD2 Bluetooth connection + basic PID poller
2. MediaSession integration for now playing widget
3. DataStore persistence for settings and split presets
4. Multi-page home screen + drag & drop shortcuts
5. Chinese head unit compatibility helper
6. Glassmorphic UI polish pass
7. Basic Forge Store UI (Themes & Icon Packs section)

## Monetization Strategy

CarDashForge will use a **Freemium + Hybrid** model to maximize user adoption while generating sustainable revenue.

### Core App Monetization

- **Free Core Launcher** - Fully functional base version (Home screen, App Drawer, Split panels, GPS-based trip computer, basic customization)
- **CarDashForge Pro** (one-time purchase or annual subscription)
  - Remove all limits on pages, widgets, and themes
  - Advanced OBD-II features (DTC reading, full gauge dashboard, logging)
  - Priority support and early access to new features
  - Ad-free experience
- **One-time Unlock** preferred over subscription for car users (lifetime access)

### Forge Store (Marketplace) Monetization

- **30% Revenue Share** on all paid items (standard for in-app stores)
- **Themes & Icon Packs**
  - Free + Premium packs ($1.99 - $4.99 one-time)
  - "Complete Look" bundles
- **Widgets & Panels**
  - Advanced widgets (OBD Gauges Pro, Smart Weather, etc.)
- **Layout Presets**
  - Professional dashboard layouts created by team or community
- **Plugins & Extensions**
  - Steering wheel modules, advanced voice commands, hardware integrations
- **Developer Program**
  - Third-party developers can publish with approval
  - Revenue share model (70% to developer, 30% to CarDashForge)

### Additional Revenue Streams

- **White-label / OEM Licensing** - Sell customized versions to Chinese head unit manufacturers
- **Sponsored Featured Content** in Forge Store (ethical, car-related only)
- **Optional Cloud Sync Subscription** (backup, sync across vehicles, extra storage)
- **Affiliate / Referral Program** - Reward users for bringing new users

**Goal:** Keep the core experience excellent and free to drive massive adoption, while offering high-value premium upgrades that feel worth paying for.
