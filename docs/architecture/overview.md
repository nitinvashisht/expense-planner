# Architecture Overview

Last updated: `2026-12-20`

## High-Level Design

`expense-planner` is a **Kotlin Multiplatform (KMP)** monorepo built for:
- **Phase 1 (MVP)**: Native **Android** UI (Jetpack Compose) over shared Kotlin logic, **100% offline-first** on-device storage (**SQLDelight / SQLite**), local in-memory authentication, and local-only error/crash logging.
- **Phase 2 (Future)**: Attach a thin **iOS SwiftUI** shell (`iosApp/`) consuming the exact same `:shared` module without rewriting business rules, schema, or validation.

```mermaid
flowchart TD
    subgraph Shared["shared/ (Kotlin Multiplatform - commonMain)"]
        M["Models & MoneyFormatter"]
        AUTH["AuthRepository + LocalInMemoryAuthRepository"]
        LOG["AppLogger + LocalAppLogger"]
        EXP["ExpenseRepository"]
        BGT["BudgetRepository"]
        DB["SQLDelight (ExpenseDatabase.sq)"]
        CONT["SharedAppContainer"]
    end

    subgraph Android["androidApp/ (MVP - Jetpack Compose)"]
        APP["ExpenseApp + LocalCrashHandler"]
        UI["MainActivity (Sign-In, Expenses, Logs)"]
        ADRV["AndroidSqliteDriver"]
    end

    subgraph JVM["shared/jvmMain (Headless CI Tests)"]
        JDRV["JdbcSqliteDriver (In-Memory)"]
    end

    subgraph IOS["iosApp/ (Phase 2 - SwiftUI)"]
        IDRV["NativeSqliteDriver (Planned)"]
    end

    CONT --> AUTH
    CONT --> LOG
    CONT --> EXP
    CONT --> BGT
    EXP --> DB
    BGT --> DB
    LOG --> DB

    APP --> CONT
    UI --> CONT
    ADRV --> DB
    JDRV --> DB
    IDRV -.-> DB
```

## Module Boundaries

| Module | Allowed Dependencies | Responsibility |
| :--- | :--- | :--- |
| `shared/src/commonMain` | Pure Kotlin, coroutines, datetime, SQLDelight runtime | Domain models, SQL schema, repositories, validation, formatting, interfaces |
| `shared/src/androidMain` | Android SDK, `sqldelight-android-driver` | Android `DatabaseDriverFactory` actual |
| `shared/src/jvmMain` | `sqldelight-sqlite-driver` | In-memory SQLite driver for Linux CI unit tests |
| `shared/src/iosMain` | *(Phase 2)* `sqldelight-native-driver` | iOS `DatabaseDriverFactory` actual |
| `androidApp` | `:shared`, Jetpack Compose, Material 3, AndroidX | UI screens, navigation, theming, `LocalCrashHandler` |
| `iosApp` | *(Phase 2)* `Shared.xcframework`, SwiftUI | Native iOS UI shell |
| `backend` | *(Post-MVP)* Placeholder only | Reserved for future optional cloud sync API |

## MVP Invariants (Enforced by CI)

1. **No `android.permission.INTERNET`** in `androidApp/src/main/AndroidManifest.xml` (verified by both `ci-android-pr.yml` and `security-and-deps.yml`).
2. **No `android.*` imports** in `shared/src/commonMain/`.
3. **No cloud SDKs or secrets** required to build, test, or run the app.
4. **Monetary safety**: All money amounts are stored as integer **minor units** (`Long`, e.g., `25050` = `INR 250.50`) to eliminate floating-point rounding bugs.
