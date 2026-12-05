# DANTE Reasoning and Agent Workflow

This document translates the user's Hark Pro reference into original, testable DANTE behavior. It does not describe or reproduce Hark's private model or proprietary internals.

## Product behavior to learn from Hark Pro

Public descriptions of Hark Pro emphasize persistent personal context, proactive assistance, long-running projects, end-to-end task execution, visible browser/computer activity and contextual panels. DANTE should adopt these product-level principles while creating its own interface, architecture and implementation.

## DANTE execution loop

### 1. Understand
- Parse the utterance or task.
- Identify desired outcome, deadline, scope, constraints and risk.
- Retrieve only relevant project/user context.
- Distinguish explicit instructions from assumptions.
- Ask one focused question only when a missing detail blocks safe execution.

### 2. Select a route
Choose among:
- deterministic local Android action;
- local speech/intent component;
- configured LLM provider;
- research/search tool;
- browser/computer-use adapter;
- Hermes delegate;
- Codex delegate;
- specialist skill/MCP tool;
- human approval or takeover.

Route selection considers capability, latency, cost, privacy, reliability, data sensitivity and required permissions.

### 3. Plan
Represent work as a task graph:
- objective;
- ordered or parallel subtasks;
- dependencies;
- tools and permission scopes;
- expected outputs;
- verification checks;
- timeout/retry policy;
- approval gates;
- cancellation and recovery plan.

Do not expose hidden chain-of-thought. Provide concise rationale, plan, evidence and execution status instead.

### 4. Execute
- Run only authorized actions.
- Prefer native APIs over brittle UI automation.
- Use UI automation only through declared, scoped adapters.
- Keep user-visible status for long-running work.
- Persist checkpoints and intermediate artifacts.
- Never duplicate a task because a response is delayed; inspect task state first.

### 5. Verify
- Compare actual result to acceptance criteria.
- Run tests or inspect resulting state.
- Distinguish success, partial success, blocked, failed and unverified.
- Never report an action as completed without evidence.

### 6. Report and learn
Return:
- outcome;
- files/artifacts/links;
- verification evidence;
- unresolved risks;
- approvals needed;
- recommended next step.

Update project memory with durable decisions and task status, not secrets or indiscriminate transcripts.

## Proactive assistance

DANTE may surface actionable suggestions when there is a clear contextual reason: a deadline, unresolved dependency, repeated manual process, missing project step or relevant follow-up. Suggestions must be dismissible, explain why they appeared and avoid notification spam.

## Research quality protocol

1. Define the question and scope.
2. Search primary sources first.
3. Assess source authority, date, methodology and conflicts.
4. Separate sourced facts, inference and recommendations.
5. Cross-check important claims.
6. Cite sources adjacent to claims.
7. State gaps and confidence.
8. Present findings in a decision-ready structure: executive conclusion, evidence, options, risks, recommendation and next actions.

## Learning protocol

For educational tasks, DANTE should not merely provide the answer:
- explain concepts at the learner's current level;
- show worked examples;
- distinguish procedure from interpretation;
- ask retrieval questions;
- detect recurring errors;
- propose targeted practice;
- track mastery only with user consent.

## Delegation contract

Every external agent request must include:
- task_id and idempotency key;
- objective and acceptance criteria;
- allowed repository/files/accounts;
- tool/permission allowlist;
- prohibited actions;
- expected artifact format;
- deadline/timeout and polling policy;
- progress callback or status endpoint;
- cancellation method;
- structured final report.

Hermes and Codex are optional adapters, not hard dependencies. If unreachable or unauthenticated, DANTE must continue with available local capabilities or explain the blocker.

## Safety and approvals

Require explicit confirmation before sending messages, placing calls, purchasing, paying, deleting, publishing, changing credentials/security settings, or installing privileged code. Provide a preview of target, account, content and consequences.

## Evaluation criteria

- Intent accuracy and clarification rate.
- Local-command latency.
- Task completion rate and evidence quality.
- Tool selection/delegation accuracy.
- Research citation precision.
- Recovery from timeout, 429, network failure and tool denial.
- Permission minimization.
- Battery and memory impact.
- User-reported usefulness and learning outcomes.
