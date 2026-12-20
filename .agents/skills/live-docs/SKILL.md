---
name: live-docs
description: Mandatory workflow that keeps expense-planner's live documentation (docs/ and CHANGELOG.md) synchronized with every feature addition, bug fix, schema change, CI/CD update, or architectural modification. Always activate before completing any code, config, or workflow change in this repository.
---

# Live Documentation Maintenance Skill

Every code, schema, build, CI/CD, or architectural change in **expense-planner** must leave the repository's live documentation completely accurate **in the same commit / pull request**.

## Trigger

Run this checklist **every time** you:
- Add, modify, or remove a feature or screen
- Edit SQLDelight schema/queries (`shared/src/commonMain/sqldelight/**`)
- Change module boundaries, dependencies, or Gradle versions
- Modify Android manifest permissions or offline-only invariants
- Add or update GitHub Actions workflows, `.devcontainer/`, or release steps
- Fix a bug that changes user-visible behavior or diagnostics
- Make a technical decision (e.g., choosing a backend, auth adapter, or iOS target)

## Required Update Mapping

Check every row that applies and update the target file **before finishing**:

| What Changed | Files You MUST Update |
| :--- | :--- |
| New / updated / removed feature or UI screen | `docs/features/README.md` (status table + notes) and `CHANGELOG.md` (`[Unreleased]`) |
| SQLDelight table, column, index, or query changed | `docs/database/schema.md` (keep table/column definitions exact) + `CHANGELOG.md` |
| Architecture, module boundary, or platform bridge changed | `docs/architecture/overview.md` + new ADR in `docs/architecture/adr-XXXX-<slug>.md` (if decision-level) |
| Build, CI/CD, release, or quota rule changed | `docs/ci-cd-and-release.md` + `CHANGELOG.md` |
| Devcontainer, Codespaces, or Antigravity workflow changed | `docs/cloud-dev.md` (and note observations in the feedback log if relevant) |
| Logging, crash handling, or test strategy changed | `docs/testing-and-diagnostics.md` |
| MVP/Post-MVP scope or phase milestone changed | `docs/roadmap.md` + `README.md` (if high-level status changed) |
| User-facing behavior or bug fix | `CHANGELOG.md` under `[Unreleased]` (`Added` / `Changed` / `Fixed` / `Removed`) |

## Quality Rules

1. **Match the code exactly**: Never document planned behavior as `Implemented` — use lifecycle statuses: `Planned`, `In Progress`, `Implemented`, `Verified` (tested on device or CI).
2. **Preserve invariants**: Double-check that docs still accurately reflect whether MVP is offline-only (`NO INTERNET permission`), local logging only, and `PRIVATE` vs `PUBLIC` repo status.
3. **Date significant updates**: Include `Last updated: YYYY-MM-DD` where sections track evolving status.
4. **Update before responding**: Treat stale documentation as an incomplete task. Summarize which documentation files were updated in your final response.
