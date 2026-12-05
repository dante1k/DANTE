# DANTE

**An Android-first personal intelligence and action platform.**

DANTE is being developed as an original assistant experience for Android: Spanish-first conversation, context-aware task orchestration, user-controlled memory, research and learning workflows, voice interaction, and carefully permissioned device operations.

## Product direction

- **Identity and experience:** original DANTE product identity, near-black interface, electric-blue/cyan accents, reactive system-state visualization, accessible motion and one-handed navigation.
- **Reasoning and execution:** goal-oriented planning, deterministic local commands, task checkpoints, visible execution state and outcome verification.
- **Voice:** explicit microphone controls, foreground-service operation and screen-locked behavior only where Android permits it.
- **Memory and projects:** durable project context, resumable tasks, user review and retention controls.
- **Research and learning:** source evaluation, citations, lecture sessions started by the user, transcripts, structured notes and study materials.
- **Integrations:** optional authenticated Hermes delegation and a Codex adapter only after a supported interface and authentication contract are verified.
- **Security:** least privilege, scoped tools, approval gates, audit history, signed skills and no silent recording or arbitrary code execution.

## Engineering status

This branch is the DANTE next-generation implementation track. Product specifications and architecture documents describe the target; they are not proof that every capability is implemented.

Use the capability matrix and acceptance criteria in:
- `docs/DANTE_PRODUCT_BLUEPRINT.md`
- `docs/DANTE_ARCHITECTURE.md`
- `docs/DANTE_IMPLEMENTATION_ROADMAP.md`
- `docs/DANTE_SOURCE_INVENTORY.md`

A feature is considered complete only when its implementation, automated tests, device-level evidence where required, and release artifact are available. Android background microphone behavior, accessibility-based control, call support, Hermes, and Codex must be verified on supported environments before being advertised as operational.

## Build

Requirements: JDK 17, Android SDK platform 36, Android build tools 35.0.0.

```bash
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`. The branch CI workflow uploads it as a short-lived Actions artifact after a successful build.

## Legal and third-party notices

This repository contains third-party and upstream-derived components. Their copyright notices, licenses, attribution and required notices are retained. DANTE's product identity does not imply ownership of third-party code. See `LICENSE` and `NOTICE` before redistribution.
