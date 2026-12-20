# Agent Instructions — `expense-planner`

These instructions apply to all AI coding agents working in this repository (including **Antigravity** and agents running inside **GitHub Codespaces**).

## Mandatory Project Rules

1. **MVP is strictly local-only / offline-first**:
   - Do **not** add `android.permission.INTERNET`, HTTP clients, Firebase/Sentry/analytics SDKs, or cloud credentials during MVP.
   - All persistence (expenses, categories, budgets, and error/crash logs) must use local SQLDelight (`shared/src/commonMain/sqldelight/`).
   - Authentication stays behind `AuthRepository` using `LocalInMemoryAuthRepository` until Google OAuth 2.0 work begins.

2. **Keep shared logic portable for future iOS (SwiftUI)**:
   - Put models, database queries, repositories, validation, and shared state holders in `shared/src/commonMain/kotlin/com/techinfo/expense/`.
   - Keep `androidApp/` limited to Jetpack Compose UI, Material 3 theming, and Android platform bridges (`AndroidDatabaseDriverFactory`, `LocalCrashHandler`).
   - Do not import `android.*` packages inside `shared/src/commonMain/`.

3. **Keep Live Documentation Always Updated (REQUIRED)**:
   - On **every** new feature, schema edit, bug fix, CI/workflow change, or architectural modification, read and follow the repository skill at `.agents/skills/live-docs/SKILL.md` **before finishing your task**.
   - Never merge or finish a code change that leaves `docs/` or `CHANGELOG.md` stale.

4. **Log Errors Locally**:
   - Route caught errors and diagnostic events through `AppLogger` (`shared/core/telemetry`) instead of swallowing exceptions or using `println`.

5. **Verify Changes**:
   - Run `./gradlew :shared:jvmTest :androidApp:testDebugUnitTest :androidApp:assembleDebug` when modifying Kotlin, SQLDelight, resources, or Gradle config.
   - Verify no `INTERNET` permission appears in the merged Android manifest during MVP.

6. **Ask Instead of Assuming**:
   - When adding a new cloud service, backend stack, paid dependency, or breaking schema migration, confirm with the maintainer first.
