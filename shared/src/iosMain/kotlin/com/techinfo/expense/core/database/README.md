# `shared/src/iosMain` (Phase 2 Placeholder)

When iOS development begins on a macOS runner:
1. Uncomment the `iosX64()`, `iosArm64()`, and `iosSimulatorArm64()` block in `shared/build.gradle.kts`.
2. Add `DatabaseDriverFactory.kt` in `com/techinfo/expense/core/database/` using `NativeSqliteDriver`:

```kotlin
package com.techinfo.expense.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.techinfo.expense.db.ExpenseDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = ExpenseDatabase.Schema,
            name = "expense_planner.db",
        )
}
```
