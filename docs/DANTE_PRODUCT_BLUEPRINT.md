# DANTE — Product Blueprint

Status: approved product direction; implementation requirements, not a claim of completed features.

## Product identity

DANTE is a new Android-first personal intelligence and action platform. It is not a chat skin and must not present itself as a clone of another assistant. Its interaction model, information architecture, visual language, orchestration and internal module boundaries must be original.

Initial assistant name: DANTE. The user may change the display name and spoken invocation name in settings or by an authenticated voice command. A rename must update the UI, wake phrase configuration and spoken responses without changing package identity or data schemas.

The product UI, onboarding, notifications, settings, app labels, assets and runtime logs must not expose the upstream product's name or branding. Copyright, license, NOTICE and third-party attribution obligations must remain intact in the repository and any legally required about/open-source notices. Do not remove attribution to conceal provenance.

## Product promise

A context-aware assistant that:
- understands the user's goal and context;
- chooses the least costly reliable route to accomplish it;
- acts across Android and connected tools with explicit authority boundaries;
- performs research and multi-step work end-to-end;
- supports learning rather than merely supplying answers;
- remembers durable project context with user control;
- audits its own capabilities and proposes safe improvements.

## Core capability domains

1. Conversation and reasoning
   - Text and voice, Spanish-first (es-BO), multilingual support.
   - Persistent conversation context, named projects, task state and resumable work.
   - Intent classification, clarification only when essential, planning, execution, verification and concise reporting.
   - Fast local handling of deterministic commands; model-backed reasoning for ambiguous or complex tasks.

2. Android device operations
   - Launch and navigate apps; permitted accessibility-based UI interaction; system intents and supported Android APIs.
   - Volume, brightness, timers, alarms, reminders, connectivity settings where Android APIs permit.
   - Files and document workflows under scoped permissions.
   - Visible execution status, cancellation and audit trail.
   - No bypass of Android security boundaries or hidden control of protected screens.

3. Voice and ambient assistance
   - User-configured wake phrase; on-device keyword detection where feasible.
   - Foreground microphone service with persistent notification and clear pause/stop controls.
   - Screen-locked operation only within Android background-execution, microphone and permission rules.
   - Streaming speech-to-text, interruption handling, TTS, whisper/quiet response mode and configurable voice.
   - Offline fallback for basic commands where feasible.

4. Learning and lecture assistant
   - Explicit user-started recording/listening session with recording indicator and consent reminders.
   - Live transcription, speaker/time segmentation where supported, topic outline, definitions, equations and examples.
   - Separate teacher statements from DANTE's supplementary notes.
   - Research references with source links and uncertainty labels.
   - Produce structured notes, summaries, flashcards, review questions and exercises.
   - End with a short study plan and retrieval-practice prompts.
   - Respect local recording and privacy law; never silently record.

5. Research and knowledge work
   - Search, source evaluation, citation management, cross-checking and evidence grading.
   - PDF/document analysis, extraction, synthesis, spreadsheets, presentations and code tasks through tools.
   - Project workspaces with objectives, source files, decisions, milestones and resumable task state.
   - Show what was researched, what was inferred and what remains uncertain.

6. Agentic computer use and automation
   - Browser automation and app interaction through pluggable adapters.
   - Observe-action-verify loop; visible activity trace for consequential actions.
   - Multi-step workflows with checkpoints, retries, rollback where possible and user takeover.
   - User approval for messages, calls, purchases, payments, deletion, publishing, account changes and other irreversible/high-impact actions.

7. Skills and integrations
   - Versioned skill/plugin registry with manifests, declared permissions, provenance, signatures/checksums, compatibility and tests.
   - MCP-compatible tool gateway where appropriate.
   - Sandboxed execution for untrusted tools; network and filesystem scopes.
   - No automatic execution of arbitrary GitHub code.

8. Multi-agent orchestration
   - DANTE Core as planner/coordinator.
   - Optional Hermes endpoint (Termux localhost or LAN tunnel) for heavier coding, shell, research and multi-step execution.
   - Optional Codex integration when a supported authenticated interface is configured.
   - Other model providers and agents through adapters.
   - DANTE decides whether to execute locally, use a model, delegate to Hermes/Codex or ask the user.
   - Delegation contracts include task, allowed tools, data scope, time budget, expected artifacts, stop conditions and return schema.
   - Never assume a CLI login is an API endpoint. Verify protocol, authentication, reachability and capability before enabling an adapter.

9. Continuous improvement
   - Capability inventory, evaluation suite, error/latency/cost telemetry with user consent.
   - Identify gaps and search public repositories/skills.
   - Evaluate license, maintenance, security, permissions, supply chain, compatibility and tests.
   - Propose an improvement plan and prepare isolated branches/patches.
   - Run static analysis, tests and reproducible builds.
   - Require owner approval before installing new privileged capabilities, modifying stable releases, publishing, or self-updating.
   - Keep stable and experimental channels separate; support rollback.

## Hark Pro-inspired product principles (not a copy)

Use publicly described interaction principles as design references: persistent context, long-running projects, proactive task suggestions, end-to-end task completion, visible computer-use activity and compact contextual panels. Translate these into DANTE's own UX and architecture. Do not copy Hark's proprietary implementation, branding, layouts, assets or code.

The reasoning style must be goal-oriented and proactive:
1. infer the desired outcome and constraints;
2. inspect relevant context and available capabilities;
3. propose a plan proportionate to risk;
4. execute the safest effective sequence;
5. verify outcomes against acceptance criteria;
6. report completed work, evidence, limitations and next action;
7. retain useful project state and suggest a relevant follow-up only when justified.

## Visual direction

Original futuristic interface, not a generic sci-fi skin:
- near-black / deep black foundation;
- electric blue and cyan as functional accent colors, restrained white typography;
- custom reactive orbital/core visualization representing actual system state;
- state-specific motion: idle, listening, interpreting, planning, executing, waiting, success, warning, error;
- purposeful data panels, project cards, action queue, activity trace and contextual mini-tools;
- motion must communicate state and remain battery-conscious and accessible;
- high contrast, reduced-motion mode, scalable typography and one-handed Android ergonomics.

Suggested palette: background #030508, surface #0B111A, blue #087EFF, cyan #35D8FF, text #F2F5FA. These are initial tokens, subject to design validation.

## Calls and communication constraints

Do not promise arbitrary capture of both sides of cellular calls. Android restricts call-audio capture to privileged/system contexts. Build supported call-state awareness, user-facing call assistance and VoIP integrations where permitted. Evaluate lawful, consent-based recording/transcription paths per device and Android version.

## Device-first target

Initial validation target: Redmi Note 15 Pro 5G, Android 16 / HyperOS, ARM64. Keep architecture portable across supported Android devices.

## Non-goals

- A visual clone of any existing assistant.
- A thin chat wrapper around a single model.
- Silent recording or covert monitoring.
- Unrestricted root-level control.
- Unreviewed self-modifying code or arbitrary skill installation.
- Claims that every capability works before device-level tests pass.
