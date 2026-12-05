# DANTE Architecture

Status: target architecture. Modules are proposed; implementation status must be tracked separately.

## Architectural principles

- Android-native Kotlin application.
- Clear separation between UI, domain, orchestration, tools and persistence.
- Local-first for wake word, simple commands, privacy-sensitive state and device controls where feasible.
- Provider-agnostic model gateway.
- Tool adapters with typed contracts and permission scopes.
- Offline and degraded-mode behavior.
- Observable, testable, versioned interfaces.

## Proposed module map

### Android application
- :app — application entry point, navigation, dependency wiring.
- :feature:home — assistant home, live status and action queue.
- :feature:conversation — text/voice conversation and project context.
- :feature:projects — long-running tasks, artifacts and milestones.
- :feature:panels — contextual mini-tools and dashboards.
- :feature:settings — identity, provider, privacy, permissions and integrations.
- :feature:learning — lecture capture sessions, notes, flashcards and study plans.

### Core domain
- :core:domain — entities, use cases and business rules.
- :core:orchestrator — intent routing, planning, task graph, state machine and verification.
- :core:memory — user-approved memory, project state, retrieval and retention policies.
- :core:models — provider-neutral model request/response abstractions.
- :core:skills — skill manifests, registry, compatibility and policy checks.
- :core:security — secrets, permission policy, approval gates and audit log.
- :core:observability — structured events, metrics and diagnostics.

### Android capabilities
- :platform:voice — wake phrase, speech-to-text, TTS, audio focus and foreground service.
- :platform:device — supported system APIs, intents and device capability detection.
- :platform:accessibility — explicit accessibility-based interaction adapter.
- :platform:files — scoped document and media access.
- :platform:notifications — action notifications and persistent microphone status.

### Integrations
- :integration:mcp — MCP client/gateway where supported.
- :integration:hermes — authenticated adapter to Hermes running in Termux or a secured tunnel.
- :integration:codex — adapter only after verifying a supported CLI/API contract and authentication flow.
- :integration:browser — browser automation/computer-use provider adapter.
- :integration:providers — LLM provider adapters.
- :integration:research — search and source/citation providers.

### Backend/agent execution (optional)
- Localhost service on the Android device or Termux for agent runtime.
- Optional remote service for tasks unsuitable for mobile hardware.
- Strict network binding, authentication, request signing, replay protection and user-visible connection status.

## Hermes connectivity

Target: DANTE can configure a Hermes endpoint, verify health, authenticate, inspect advertised capabilities, submit a task, stream/poll status, cancel and retrieve artifacts.

Requirements:
- default bind to loopback only;
- if LAN access is needed, require explicit user action and authenticated encrypted tunnel;
- store tokens in Android Keystore or a protected local secret store;
- never put tokens in logs, Git, crash reports or task artifacts;
- task-scoped capabilities and directory allowlists;
- explicit approval for destructive shell or Git operations;
- protocol/version negotiation and health check;
- retry with backoff, idempotency and cancellation.

Do not assume Termux's CLI is automatically an HTTP API. Implement only against a verified Hermes API, documented plugin/bridge or a purpose-built local relay.

## Codex connectivity

Treat Codex as a separate provider/agent adapter. Verify:
- supported installation/runtime on target environment;
- authentication mode and token handling;
- whether a documented API, CLI protocol or MCP interface exists;
- streaming, cancellation, workspace scoping and usage limits.

Do not treat a ChatGPT subscription login as a generic API key. Never hard-code credentials.

## Voice and locked-screen operation

- Android foreground service for microphone use, started in a permitted state.
- Persistent notification with pause/stop.
- On-device wake-word engine where practical.
- Speech pipeline with audio focus, VAD, streaming transcription and TTS.
- Battery policy, thermal throttling and user-configurable listening mode.
- Test on Android 16 / HyperOS; background restrictions vary by OEM.

## Call support

- Use Telecom/Telephony APIs for permitted call-state integration.
- Do not claim general cellular call audio capture.
- Add supported VoIP integrations only with provider permissions and consent.
- Provide manual speakerphone/transcription workflow only where lawful and technically supported.

## Security model

- Least privilege and progressive permission requests.
- Separate tool permissions from model reasoning.
- Signed skill packages and provenance checks.
- Sandbox untrusted scripts.
- Secrets encrypted at rest.
- Audit trail for consequential actions.
- Human approval for high-impact actions.
- No self-update without signed build, tests, owner approval and rollback.

## Data model (initial)

UserProfile, AssistantIdentity, Project, Task, TaskStep, Artifact, MemoryItem, SkillManifest, ToolCapability, ProviderConfig, AgentEndpoint, ApprovalRequest, AuditEvent, RecordingSession, TranscriptSegment, Citation, EvaluationRun.

## Architecture decision record requirements

Every significant choice records context, options, decision, consequences, security impact and migration plan under docs/adr/.
