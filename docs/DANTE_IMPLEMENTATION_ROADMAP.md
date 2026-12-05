# DANTE Implementation Roadmap

This roadmap applies the complete product direction. A phase is not complete until its acceptance checks pass and evidence is recorded.

## Phase 0 — Source and legal audit
- Map current repository structure, modules, build system, dependencies and tests.
- Identify inherited code and all licenses/NOTICE obligations.
- Identify product-specific branding, package identifiers, resources and app identity.
- Produce a dependency/provenance inventory and threat model.
- Preserve mandatory copyright and license notices.
Acceptance: source map, build baseline, legal audit and migration plan reviewed.

## Phase 1 — Product foundation
- Establish original DANTE app identity, navigation and design system.
- Define module boundaries and architecture decision records.
- Create feature flags and capability registry.
- Add CI, unit tests, lint, dependency checks and reproducible build metadata.
Acceptance: app builds; identity and navigation work; CI passes.

## Phase 2 — DANTE experience
- Build original black/electric-blue/cyan UI.
- Reactive core visualization tied to real state.
- Home dashboard, projects, conversation, action queue, panels and activity trace.
- Accessibility, reduced motion and battery-aware animations.
Acceptance: design review and device UI tests.

## Phase 3 — Intelligence core
- Intent classification and deterministic local command router.
- Goal-oriented task planner and task graph.
- Model/provider abstraction.
- Persistent projects, resumable tasks and user-controlled memory.
- Verification/reporting protocol.
Acceptance: scenario tests for simple commands, research tasks and multi-step projects.

## Phase 4 — Android voice and device control
- Foreground microphone service and visible notification.
- Wake phrase and speech pipeline.
- TTS, quiet/whisper mode, interruption handling.
- Supported device controls and accessibility adapter.
- Screen-locked behavior under Android 16 restrictions.
Acceptance: real-device tests with battery, privacy and permission checks.

## Phase 5 — Research, learning and documents
- Source search, evidence evaluation and citations.
- Lecture transcription with explicit recording controls.
- Structured notes, supplemental notes, examples and review exercises.
- PDF, spreadsheet, document and presentation workflows.
Acceptance: end-to-end academic scenario with source traceability.

## Phase 6 — Agentic tools and skills
- Skill registry, manifests, signatures and sandbox.
- Browser/computer-use adapters.
- MCP gateway and tool discovery.
- Workflow execution, checkpoints, visible actions and cancellation.
Acceptance: untrusted skill cannot exceed declared permissions.

## Phase 7 — Hermes and Codex
- Verify Hermes runtime/API and implement authenticated local adapter.
- Health checks, task submission, progress, cancellation and artifact return.
- Verify Codex supported integration and implement adapter if viable.
- Intelligent routing and delegation policies.
Acceptance: DANTE delegates a scoped task, tracks it and verifies returned artifacts; gracefully handles offline/unauthenticated state.

## Phase 8 — Communication and call assistance
- Call-state support and communication preparation.
- VoIP integrations where documented and permitted.
- Consent-based recording/transcription routes.
Acceptance: device/provider compatibility matrix; no unsupported cellular-audio claims.

## Phase 9 — DANTE Evolution
- Capability self-audit and evaluation suite.
- GitHub discovery and dependency/security review.
- Isolated experimental branches and patch proposals.
- CI, signing, staged release and rollback.
Acceptance: a proposed skill update is evaluated and tested without changing stable installation.

## Phase 10 — Release
- Privacy and security review.
- License compliance and notices.
- Device compatibility tests.
- Signed APK/AAB build.
- GitHub Actions release workflow and downloadable artifact.
- Release notes, checksums and rollback plan.
Acceptance: installable artifact verified on target device; no release claim without successful CI.

## Non-negotiable project controls
- Never force-push or modify main during development.
- Never delete license/NOTICE material to hide upstream provenance.
- Never commit secrets or personal data.
- Never claim a feature works without test evidence.
- Keep a visible matrix: planned / implemented / tested / released.
