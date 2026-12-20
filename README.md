# Expense Planner

Offline-first mobile expense planner built with **Kotlin Multiplatform (KMP)** — starting with **Android (Jetpack Compose)** and structured to add **iOS (SwiftUI)** later with shared business logic, local database, and state.

> **MVP Status**: Local-only / no cloud backend / no `INTERNET` permission. All expense data, local auth sessions, and error/crash logs stay strictly on the user's device.

## Architecture at a Glance

- **`shared/`**: Kotlin Multiplatform module containing domain models, **SQLDelight** (SQLite) offline-first storage, auth abstraction (local in-memory for MVP, Google OAuth 2.0 later), local-only error/event logging, and shared state holders.
- **`androidApp/`**: Thin native Android app using **Jetpack Compose** & Material 3 (`applicationId = com.techinfo.expense`).
- **`iosApp/`**: Phase 2 placeholder for a SwiftUI/Xcode host consuming `shared/` (kept out of Day 1 CI).
- **`backend/`**: Post-MVP placeholder (no cloud backend or cloud account active during MVP).
- **`docs/`**: **Live documentation** kept in sync on every feature/modification (enforced by `.agents/skills/live-docs/SKILL.md` and `AGENTS.md`).

## Zero-Local-Setup Development (Dual Workflow)

This repository supports **both**:
1. **Antigravity** (remote agentic IDE/workspace)
2. **GitHub Codespaces** (browser devcontainer in `.devcontainer/`)

See [docs/cloud-dev.md](docs/cloud-dev.md) for setup instructions and our running Antigravity vs. Codespaces feedback log.

## Quick Commands

```bash
# Run shared KMP unit tests (JVM — no emulator required)
./gradlew :shared:jvmTest

# Run all unit tests + compile Android debug APK
./gradlew :shared:jvmTest :androidApp:testDebugUnitTest :androidApp:assembleDebug
```

The debug APK is generated at:
`androidApp/build/outputs/apk/debug/androidApp-debug.apk`

## Downloadable Android APK via CI/CD

Every push to `main` or pull request runs `.github/workflows/ci-android-pr.yml` and uploads `expense-planner-debug-apk` as a downloadable artifact. See [docs/ci-cd-and-release.md](docs/ci-cd-and-release.md) for installing on your phone and the private → public quota plan.

## Live Documentation Index

- [docs/README.md](docs/README.md) — Complete live documentation hub
- [docs/architecture/overview.md](docs/architecture/overview.md) — System & module architecture
- [docs/features/README.md](docs/features/README.md) — Feature lifecycle tracker
- [docs/database/schema.md](docs/database/schema.md) — SQLDelight SQLite schema reference
- [docs/testing-and-diagnostics.md](docs/testing-and-diagnostics.md) — Local-only error logging & testing
- [docs/roadmap.md](docs/roadmap.md) — MVP → Post-MVP roadmap
- [CHANGELOG.md](CHANGELOG.md) — Version & change history

## License

Released under the [MIT License](LICENSE). Contributions are welcome once the repository opens publicly — see [CONTRIBUTING.md](CONTRIBUTING.md).
