# Testing & Local Diagnostics

Last updated: `2026-12-20`

## Automated Testing (Zero Emulator Required)

- **Shared pure KMP tests (`shared/src/commonTest/`)**: Tests `MoneyFormatter` and future pure Kotlin logic.
- **Shared SQLDelight tests (`shared/src/jvmTest/`)**: Tests real SQLite queries, category seeding, expense CRUD, budgets, local auth, and local logging using `JdbcSqliteDriver.IN_MEMORY`.
- **Android unit tests (`androidApp/src/test/`)**: Smoke test verifying Android integration with `:shared`.

Run everything with:
```bash
./gradlew :shared:jvmTest :androidApp:testDebugUnitTest :androidApp:assembleDebug
```

> **Note on cloud device farms**: We intentionally avoid **Firebase Test Lab** because Google deprecated it (shutting down **September 30, 2027**; its Google Cloud replacement requires billing with no Spark free tier). Optional headless UI screenshot tests (e.g., Roborazzi/Paparazzi) can be added later on free Linux GitHub Actions runners.

## On-Device Error & Crash Logging (Local Only)

No cloud crash-reporting SDK (Firebase Crashlytics, Sentry, PostHog) is included in MVP. Instead:
- **`LocalAppLogger`** writes `INFO`, `WARN`, `ERROR`, and `FATAL` logs to both Android **Logcat** and the local SQLite **`app_log`** table (automatically capped at the latest **200** rows).
- **`LocalCrashHandler`** hooks `Thread.setDefaultUncaughtExceptionHandler` in `ExpenseApp.kt` so uncaught crashes are saved locally before the OS closes the app.
- Open the **Logs** tab inside the app to inspect entries, tap **Log Test Error** to verify logging works, or **Clear Logs**.

## Manual Device Verification Checklist (After Installing APK)
- [ ] Sign in locally with a name + valid email (verify invalid email shows error & writes `WARN` log).
- [ ] Add an expense with title, decimal amount, category, and optional note.
- [ ] Force-close and reopen the app → verify expenses persist from SQLite (note: local in-memory sign-in intentionally asks to sign in again).
- [ ] Delete an expense and confirm the total updates immediately.
- [ ] Open **Logs** tab → tap **Log Test Error** → verify stack trace appears and persists after restart.
- [ ] Turn on Airplane Mode → confirm all app flows still work with zero errors.
