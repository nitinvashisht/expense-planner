# Feature Lifecycle Tracker

Last updated: `2026-12-20`

Statuses: `Planned` → `In Progress` → `Implemented` → `Verified` (tested in CI and/or physical device)

| Feature | Module(s) | Status | Notes |
| :--- | :--- | :--- | :--- |
| Local in-memory sign-in / sign-out | `shared/core/auth`, `androidApp` | `Verified` (unit tests + APK build) | Email validation + in-memory session (resets on restart). No internet required. Physical device check pending. |
| Default expense categories seed | `shared/core/database` | `Verified` (unit tests) | Seeds 5 default categories (`food`, `transport`, `bills`, `shopping`, `other`). |
| Add, list, total, delete expenses | `shared/feature/expenses`, `androidApp` | `Verified` (unit tests + APK build) | Stored locally in SQLite via SQLDelight using integer minor units (`INR` default). Physical device check pending. |
| Monthly category budgets (data layer) | `shared/feature/budgets` | `Verified` (unit tests) | Repository + `INSERT OR REPLACE` upsert/query (SQLite 3.18 / minSdk 24 safe); Android UI screen pending. |
| On-device error, event & crash logging | `shared/core/telemetry`, `androidApp` | `Verified` (unit tests + APK build) | Bounded SQLite `app_log` (latest 200 rows) + `LocalCrashHandler` + Logs UI tab. Physical device check pending. |
| Live currency / `MoneyFormatter` helper | `shared/core/model` | `Verified` (unit tests) | Formats and parses decimal inputs into minor units (`Long`). |
| Budgets management screen (Android UI) | `androidApp` | `Planned` | Expose `BudgetRepository` in Jetpack Compose UI. |
| Local export / import (CSV or JSON) | `shared`, `androidApp` | `Planned` | Backup/restore offline expenses via Android Storage Access Framework. |
| Local SQLite persistent session option | `shared/core/auth` | `Planned` | Optional offline profile persistence across restarts. |
| Google OAuth 2.0 sign-in | `shared/core/auth`, `androidApp` | `Planned` (Phase 2) | Requires Google Cloud OAuth client ID + SHA-1 fingerprint. |
| iOS SwiftUI app shell | `iosApp`, `shared/iosMain` | `Planned` (Phase 2) | Consumes existing `:shared` module. |
| Optional cloud sync backend | `backend/` | `Planned` (Post-MVP) | Evaluate GCP/Firebase vs AWS when needed. |
