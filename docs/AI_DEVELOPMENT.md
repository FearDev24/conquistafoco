# AI-assisted development

The individualized workflow for Conquista Foco is specification-first:

- read START_HERE.md and the frozen V1 specification before changing behavior;
- translate a requirement into a small Compose/domain/data change;
- run the Gradle test task with the repository wrapper;
- record device-only checks separately;
- do not invent streaks, currency, login or direct Capi control.

Audit evidence on 2026-12-07: JDK 21.0.11 plus the local Android SDK completed the wrapper test command successfully with 57 actionable tasks. This is not a Play Store, emulator or physical-device release claim.
