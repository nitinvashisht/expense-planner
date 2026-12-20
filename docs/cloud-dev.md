# Cloud Development Guide (Antigravity + GitHub Codespaces)

Last updated: `2026-12-20`

You can develop, test, and build **expense-planner** with **zero local machine setup** using **either** option below — both operate on the exact same repository, Gradle build, and live-doc rules.

## Option 1: Antigravity (Recommended for Agentic Trial)

- Antigravity automatically discovers:
  - [`AGENTS.md`](../AGENTS.md) — MVP offline-only invariants and build verification rules
  - [`.agents/skills/live-docs/SKILL.md`](../.agents/skills/live-docs/SKILL.md) — Mandatory live documentation workflow
- Typical workflow:
  1. Ask Antigravity to plan or implement a feature in `shared/` and/or `androidApp/`.
  2. Antigravity runs `./gradlew :shared:jvmTest :androidApp:testDebugUnitTest :androidApp:assembleDebug`.
  3. Antigravity updates `docs/` and `CHANGELOG.md` via the `live-docs` skill.
  4. Commit & push to trigger GitHub Actions and download the APK to your phone.

## Option 2: GitHub Codespaces (Familiar Browser IDE)

- Configured via [`.devcontainer/devcontainer.json`](../.devcontainer/devcontainer.json) and [`.devcontainer/setup.sh`](../.devcontainer/setup.sh).
- Installs JDK 21, Android SDK 35 (`build-tools 35.0.0`), and writes `local.properties` automatically.
- **Free tier note**: Personal GitHub accounts get **120 core-hours + 15 GB storage/month** free (60 hours on a 2-core machine). Standard 2-core Codespaces lack KVM hardware acceleration for interactive Android emulators — use unit tests in Codespaces and sideload the CI-built APK onto a real phone for UI testing.
- **Note**: Firebase Studio is NOT used here (closed to new workspaces June 2026; sunsetting March 22, 2027).

## Switching Between Both

Because both options use the exact same Git repository and Gradle wrapper (`./gradlew`), you can code a feature in Codespaces, push to a branch, and continue reviewing/testing/documenting in Antigravity (or vice versa) with zero configuration drift.

## Antigravity vs. GitHub Codespaces Feedback Log

Record real observations here as you test both workflows:

| Date | Tool | What Worked Well | Friction / Bug / Feedback |
| :--- | :--- | :--- | :--- |
| `2026-12-20` | Antigravity | Interactive planning, live doc & skill scaffolding, verified Gradle/SDK build | *(Add your observations after trying your first feature PR)* |
| `2026-12-20` | Codespaces | Standard `.devcontainer/` config ready | *(Add observations after launching your first Codespace)* |
