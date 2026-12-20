# CI/CD & Release Guide (GitHub Actions)

Last updated: `2026-12-20`

## Workflows

| Workflow | Trigger | Runner | Purpose |
| :--- | :--- | :--- | :--- |
| [`ci-android-pr.yml`](../.github/workflows/ci-android-pr.yml) | Push / PR to `main`, manual | `ubuntu-latest` | Runs `:shared:jvmTest`, `:androidApp:testDebugUnitTest`, `:androidApp:assembleDebug`, checks no `INTERNET` permission, uploads **downloadable debug APK** (`retention-days: 7`). |
| [`security-and-deps.yml`](../.github/workflows/security-and-deps.yml) | Push / PR to `main`, weekly | `ubuntu-latest` | Enforces offline-only manifest, zero `android.*` imports in `commonMain`, and presence of core live docs. |
| [`release-android.yml`](../.github/workflows/release-android.yml) | Tag `v*.*.*`, manual | `ubuntu-latest` | Attaches preview APK to a GitHub Pre-release (unsigned debug build during MVP; signing secrets added in Phase 2). |
| [`ci-ios-check.yml`](../.github/workflows/ci-ios-check.yml) | Manual (`workflow_dispatch`) | `ubuntu-latest` (placeholder) | Guarded until `iosApp/` exists and repository goes `PUBLIC`. |

### Workflow Compatibility Notes
- **SHA-256 repository format**: `nitinvashisht/expense-planner` uses Git's SHA-256 object format, so all workflows must use **`actions/checkout@v7`** (earlier `v4` fails to fetch refs).
- **Android SDK setup**: Workflows use **`android-actions/setup-android@v4`** with explicit `platform-tools platforms;android-35 build-tools;35.0.0` (earlier `v3` fails trying to install the removed `tools` package).

## How to Download & Try the Android App on Your Phone

1. Push a commit to `main` (or trigger **Android & Shared CI** manually from the GitHub **Actions** tab).
2. Open the completed workflow run → **Artifacts** → download **`expense-planner-debug-apk`**.
3. Unzip `androidApp-debug.apk` on your phone (or copy it over), enable **Install unknown apps**, and install.
4. No Play Store account, Firebase account, or signing keystore is required during MVP (debug APKs use Android's automatic debug keystore).

## Private vs. Public Repository Quotas (Verified Dec 2026)

| Repo Visibility | Standard Linux Runner | Standard macOS Runner | Artifact Storage |
| :--- | :--- | :--- | :--- |
| **`PRIVATE`** (current) | Draws from \$12/mo free allowance (~2,000 min/mo) | \$0.062/min (~193 min burns the whole \$12/mo) | 500 MB free (shared with Packages) |
| **`PUBLIC`** (planned later) | **Free & unlimited** | **Free & unlimited** | Generous OSS limits + free CodeQL |

> Keep `ci-ios-check.yml` manual-only until the repo is switched to `PUBLIC`.

## Phase 2: Signed Releases & Store Publishing Costs
- GitHub Secrets needed when signing release builds: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
- Fork PRs must **never** receive signing secrets.
- Store fees (only when ready to publish publicly): Google Play Console **\$25 one-time** (new personal accounts require 12+ closed testers for 14 days); Apple Developer Program **\$99/year**.
