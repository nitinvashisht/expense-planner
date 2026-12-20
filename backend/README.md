# `backend/` — Post-MVP Placeholder

**MVP Decision**: There is **no cloud backend** in MVP. Everything runs locally on device using SQLDelight (SQLite) and `LocalInMemoryAuthRepository`, with no `INTERNET` permission.

## Future Hosting Evaluation (When Sync Is Needed)

When you are ready to introduce optional cloud sync and Google OAuth 2.0:

| Option | Free / Starter Notes (Verified Dec 2026) | Fit with `expense-planner` |
| :--- | :--- | :--- |
| **Google Cloud / Firebase** | Firebase Spark plan (\$0, no card): Auth (email/Google), Firestore daily free quota, Crashlytics (unlimited), App Distribution. Always-free (with billing account): Cloud Run (2M req/mo), Firestore (1 GiB), Cloud Storage (5 GB). \$300 / 90-day trial. | Strong synergy with planned Google OAuth 2.0 so auth and optional crash/backend services live in one project. |
| **AWS** | Post-July 2025 Free plan: \$100–\$200 credits for 6 months (won't auto-charge unless upgraded). Always-free: Lambda (1M req/mo), DynamoDB (25 GB), SNS. | Good alternative if you prefer AWS serverless, though splits auth/monitoring across two clouds. |

Do not create cloud projects with ticking trial clocks until a Post-MVP sync milestone is approved.

## Reserved Subdirectory

- `api-contract/` — Reserved for a contract-first OpenAPI specification once backend development starts.
