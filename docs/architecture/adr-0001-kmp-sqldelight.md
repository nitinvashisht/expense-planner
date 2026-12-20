# ADR-0001: KMP + Jetpack Compose + SQLDelight + Local-Only MVP

- **Status**: Accepted
- **Date**: `2026-12-20`

## Context

`expense-planner` needs a single-repo mobile architecture starting on Android (Kotlin), with a clean path to iOS later, cloud-only development/CI on strictly free tiers, and open-source community readiness (MIT license). No cloud backend or store release is planned for MVP.

## Decisions

1. **Kotlin Multiplatform (`:shared`) + Jetpack Compose (`:androidApp`) now, SwiftUI (`iosApp/`) later**:
   - Chosen over Compose Multiplatform UI sharing and React Native + Expo so Android starts natively in Kotlin while core logic, DB, auth, and logging stay 100% portable to iOS.
2. **SQLDelight (SQLite) for local storage**:
   - Compiles standard SQLite `.sq` files into type-safe Kotlin APIs with `Flow` observation and real SQLite drivers across Android, JVM tests, and future iOS.
3. **Local in-memory authentication behind `AuthRepository`**:
   - Avoids registering Google Cloud OAuth 2.0 credentials during initial MVP while keeping the interface ready for a `GoogleOAuthAuthRepository` adapter in Phase 2.
4. **Local-only error & crash logging (`LocalAppLogger` + `LocalCrashHandler`)**:
   - Stores bounded logs (latest 200 entries) inside the local SQLDelight `app_log` table and Android Logcat — zero cloud telemetry SDKs.
5. **No `INTERNET` permission and no cloud backend in MVP**:
   - Enforced in CI to keep MVP strictly offline and avoid starting GCP/AWS trial clocks before sync is needed.
6. **MIT License & `PRIVATE` → `PUBLIC` visibility path**:
   - Repository stays `PRIVATE` during initial scaffolding; flipping to `PUBLIC` later unlocks unlimited free standard GitHub Actions runners and community contributions.
7. **Package ID**: `com.techinfo.expense` (confirm uniqueness before future Play Store upload).

## Consequences

- Headless CI tests run real SQLite queries on Linux in seconds with zero Android emulator required.
- Installing and testing on a phone requires only downloading the debug APK artifact from GitHub Actions (no store account, no Firebase account).
- Adding Google OAuth 2.0, cloud sync, or iOS later requires adding adapters/shells without rewriting shared domain logic.
- **Note on Gradle/AGP versions**: Initial scaffold targets Gradle/AGP 8.7.3 + Kotlin 2.1.0 + SQLDelight 2.0.2 + Android SDK 35 for compatibility with `build-tools 35.0.0`. Upgrading to AGP 9.x / Kotlin 2.5.x can be tracked as a future maintenance task.
