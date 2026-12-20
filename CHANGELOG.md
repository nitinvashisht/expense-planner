# Changelog

All notable changes to **expense-planner** are documented in this file.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0] - 2026-12-20

### Added
- Kotlin Multiplatform (`:shared`) and Jetpack Compose Android (`:androidApp`, package `com.techinfo.expense`) monorepo scaffold.
- Offline-first SQLDelight (SQLite) schema with `category`, `expense`, `budget`, and `app_log` tables.
- Local in-memory authentication (`LocalInMemoryAuthRepository`) behind `AuthRepository` interface (ready for future Google OAuth 2.0 adapter).
- Local-only error, event, and uncaught-crash logging (`LocalAppLogger` + `LocalCrashHandler`) persisted on device in SQLDelight — zero cloud SDKs.
- Android MVP screens: Local Sign-In, Expenses list & Add Expense dialog, and Diagnostics (local log viewer/clear).
- Strict offline Android manifest (no `INTERNET` permission).
- Placeholders for future iOS SwiftUI host (`iosApp/`) and Post-MVP backend (`backend/`).
- GitHub Actions workflows (`ci-android-pr.yml`, `ci-ios-check.yml`, `release-android.yml`, `security-and-deps.yml`), Dependabot, issue/PR templates, and `CODEOWNERS`.
- GitHub Codespaces devcontainer (`.devcontainer/`) and Antigravity agent rules/skill (`AGENTS.md`, `.agents/skills/live-docs/SKILL.md`).
- Live documentation suite in `docs/` and MIT `LICENSE`.
