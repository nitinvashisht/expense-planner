# Database Schema Reference (SQLDelight / SQLite)

Last updated: `2026-12-20`
Source of truth: [`shared/src/commonMain/sqldelight/com/techinfo/expense/db/ExpenseDatabase.sq`](../../shared/src/commonMain/sqldelight/com/techinfo/expense/db/ExpenseDatabase.sq)

Database file name on device: `expense_planner.db`

## Tables

### `category`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `TEXT` | `PRIMARY KEY NOT NULL` | Stable slug (e.g., `food`, `transport`) |
| `name` | `TEXT` | `NOT NULL UNIQUE` | Display name |
| `color_hex` | `TEXT` | `NOT NULL` | Hex color for UI badges |

Default seeded rows: `food`, `transport`, `bills`, `shopping`, `other`.

### `expense`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `TEXT` | `PRIMARY KEY NOT NULL` | Generated local ID (`exp-<epochMs>-<rand>`) |
| `title` | `TEXT` | `NOT NULL` | Short description |
| `amount_minor` | `INTEGER` | `NOT NULL` | Minor units (e.g., paise/cents) |
| `currency_code` | `TEXT` | `NOT NULL DEFAULT 'INR'` | ISO currency code |
| `category_id` | `TEXT` | `NOT NULL FK -> category(id)` | Category reference |
| `note` | `TEXT` | `NOT NULL DEFAULT ''` | Optional note |
| `created_at_epoch_ms` | `INTEGER` | `NOT NULL` | Creation timestamp (UTC ms) |

Index: `idx_expense_created_at` (`created_at_epoch_ms DESC`).

### `budget`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `TEXT` | `PRIMARY KEY NOT NULL` | `bgt-<monthKey>-<categoryId>` |
| `category_id` | `TEXT` | `NOT NULL FK -> category(id)` | Category reference |
| `limit_minor` | `INTEGER` | `NOT NULL` | Monthly limit in minor units |
| `currency_code` | `TEXT` | `NOT NULL DEFAULT 'INR'` | ISO currency code |
| `month_key` | `TEXT` | `NOT NULL` | Format `YYYY-MM` |

Constraint: `UNIQUE (category_id, month_key)`. Upserts use `INSERT OR REPLACE` for SQLite 3.18 (Android `minSdk = 24`) compatibility.

### `app_log`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Monotonic local row ID |
| `level` | `TEXT` | `NOT NULL` | `INFO`, `WARN`, `ERROR`, `FATAL` |
| `tag` | `TEXT` | `NOT NULL` | Component tag |
| `message` | `TEXT` | `NOT NULL` | Human-readable message |
| `stack_trace` | `TEXT` | nullable | Stack trace for errors/crashes |
| `created_at_epoch_ms` | `INTEGER` | `NOT NULL` | Timestamp (UTC ms) |

Index: `idx_app_log_created_at` (`created_at_epoch_ms DESC`). Bounded to latest **200** rows by `LocalAppLogger`.

## Schema Change Checklist
1. Edit `ExpenseDatabase.sq`.
2. When schema exists on released devices, add numbered `.sqm` SQLDelight migration files in the same folder.
3. Update this document and `CHANGELOG.md` per `.agents/skills/live-docs/SKILL.md`.
