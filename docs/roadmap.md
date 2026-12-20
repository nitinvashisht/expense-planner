# Roadmap

Last updated: `2026-12-20`

## Phase 1 — MVP (Offline-Only Android)
- [x] KMP monorepo scaffold (`:shared`, `:androidApp`, `iosApp/` placeholder, `backend/` placeholder)
- [x] Offline-first SQLDelight schema (`category`, `expense`, `budget`, `app_log`)
- [x] Local in-memory auth (`AuthRepository` interface)
- [x] Local-only error/crash logging + Diagnostics viewer tab
- [x] Live documentation suite + `.agents/skills/live-docs/SKILL.md`
- [x] GitHub Actions CI uploading downloadable debug APK
- [ ] Budgets management UI in Jetpack Compose
- [ ] Expense edit screen + category filters + monthly summary view
- [ ] Local export/import (CSV/JSON via Android SAF)
- [ ] Headless screenshot tests (Roborazzi/Paparazzi) on Linux CI

## Phase 2 — Community Launch & Cross-Platform Expansion
- [x] Switch `nitinvashisht/expense-planner` from `PRIVATE` to `PUBLIC` (unlocks unlimited free standard Linux/macOS CI + CodeQL)
- [ ] Enable Dependabot alerts, Secret scanning + Push protection, CodeQL, GitHub Discussions, and `good first issue` labels
- [ ] Add **Google OAuth 2.0** implementation of `AuthRepository`
- [ ] Attach **iOS SwiftUI shell** (`iosApp/`) consuming `:shared` and enable `macos-latest` CI
- [ ] Coordinated **AGP 9.1+ / Kotlin 2.5.x / SQLDelight 2.4.x / `kotlinx-datetime 0.8+` / `core-ktx 1.20+` / `compileSdk 37`** upgrade PR (picks up upstream Kotlin compiler vulnerable-dep fixes)

## Phase 3 — Optional Cloud Sync & Store Publishing
- [ ] Choose backend host (Google Cloud/Firebase vs AWS — see `backend/README.md`)
- [ ] Optional opt-in crash reporting (e.g., Firebase Crashlytics)
- [ ] Production signing keystores + Google Play / App Store publishing
