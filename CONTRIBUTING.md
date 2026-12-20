# Contributing to Expense Planner

Thank you for your interest in contributing! This project is licensed under the [MIT License](LICENSE).

## Core Principles

1. **MVP is offline-only**: Do not add network clients, analytics/crash SDKs, cloud secrets, or `INTERNET` permission in `androidApp/src/main/AndroidManifest.xml` during the MVP phase.
2. **Code shared logic once**: Business rules, models, SQLDelight queries, validation, and state live in `shared/src/commonMain/`. Keep `androidApp/` focused on Jetpack Compose UI and Android platform bridges.
3. **Keep documentation live**: Every feature, schema change, workflow change, or bug fix that alters behavior **must** update the relevant docs in `docs/` and `CHANGELOG.md` in the same PR. (Coding agents follow `.agents/skills/live-docs/SKILL.md`.)
4. **Zero-secret development**: All tests and builds must pass without external API keys or cloud accounts.

## Development Workflow

You can develop using **either** zero-local-setup option (details in [docs/cloud-dev.md](docs/cloud-dev.md)):
- **GitHub Codespaces** (uses `.devcontainer/devcontainer.json`)
- **Antigravity** (reads `AGENTS.md` and `.agents/skills/live-docs/SKILL.md`)

## Before Opening a Pull Request

1. Branch from `main` using a descriptive prefix (`feat/`, `fix/`, `docs/`, `chore/`).
2. Add or update unit tests in `shared/src/commonTest/` (or `androidApp/src/test/`).
3. Run:
   ```bash
   ./gradlew :shared:jvmTest :androidApp:testDebugUnitTest :androidApp:assembleDebug
   ```
4. Update live documentation (`docs/features/README.md`, `docs/database/schema.md` if SQL changed, `CHANGELOG.md`).
5. Fill out the PR template checklist completely.

## Reporting Bugs & Ideas

- Use the GitHub Issue Templates in `.github/ISSUE_TEMPLATE/`.
- For bugs on a device, attach logs exported from the in-app **Diagnostics** screen (all errors are stored locally on the device).
- For security vulnerabilities, follow [SECURITY.md](SECURITY.md) instead of opening a public issue.
