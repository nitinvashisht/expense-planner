## Summary
<!-- What does this PR change and why? -->

## Type of Change
- [ ] New feature (`feat`)
- [ ] Bug fix (`fix`)
- [ ] Documentation / Live Docs (`docs`)
- [ ] CI/CD or tooling (`chore` / `ci`)

## Mandatory Checklists
- [ ] Business logic lives in `shared/src/commonMain/` (no `android.*` imports in `commonMain`).
- [ ] **Offline-only MVP check**: No `INTERNET` permission, cloud SDKs, or secrets added.
- [ ] Errors/warnings routed through `AppLogger` (local SQLDelight logging).
- [ ] Unit tests added/updated and passing (`./gradlew :shared:jvmTest :androidApp:testDebugUnitTest`).
- [ ] Debug APK builds cleanly (`./gradlew :androidApp:assembleDebug`).
- [ ] **Live Documentation updated** (per `.agents/skills/live-docs/SKILL.md`):
  - [ ] `docs/features/README.md` (if feature added/changed)
  - [ ] `docs/database/schema.md` (if `ExpenseDatabase.sq` changed)
  - [ ] `docs/architecture/overview.md` or new ADR (if architecture changed)
  - [ ] `CHANGELOG.md` (`[Unreleased]` entry)
