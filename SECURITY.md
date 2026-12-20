# Security Policy

## MVP Security Posture

During the MVP phase, **expense-planner** is strictly offline-only:
- No `INTERNET` permission is declared in the Android manifest.
- No cloud backend, analytics SDK, or third-party telemetry is active.
- Data and diagnostic logs stay solely on the local device.

## Reporting a Vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.

Instead:
1. Use GitHub's **Private Vulnerability Reporting** (Security → Advisories → Report a vulnerability) once enabled on the repository.
2. Include steps to reproduce, affected version/commit, and potential impact.

Maintainers aim to acknowledge reports within 7 days and coordinate a fix before public disclosure.

## Secrets Hygiene

Never commit:
- Keystores (`*.jks`, `*.keystore`, `*.p12`)
- OAuth client secrets or `google-services.json`
- `.env` files with credentials
- Personal financial exports or unredacted device databases
