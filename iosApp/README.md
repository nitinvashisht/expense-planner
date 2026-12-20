# `iosApp/` — Phase 2 (SwiftUI Host)

This directory is intentionally a lightweight placeholder during MVP so Day 1 Android builds stay fast and macOS runner minutes are preserved while the repository is `PRIVATE`.

## How to Attach iOS Later (Zero Rewrite of Shared Logic)

1. Uncomment `iosX64()`, `iosArm64()`, and `iosSimulatorArm64()` in `shared/build.gradle.kts`.
2. Add the iOS `DatabaseDriverFactory.kt` using `NativeSqliteDriver` (see `shared/src/iosMain/kotlin/com/techinfo/expense/core/database/README.md`).
3. On a macOS machine or public GitHub Actions `macos-latest` runner, create `iosApp/ExpensePlanner.xcodeproj` using SwiftUI and link the generated `Shared.xcframework`.
4. Consume the exact same `SharedAppContainer`, `ExpenseRepository`, `BudgetRepository`, `AuthRepository`, and `AppLogger` interfaces from Swift.
5. Update `.github/workflows/ci-ios-check.yml` to run on `macos-latest` once the repository is `PUBLIC`.
