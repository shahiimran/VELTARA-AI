# 02 — Mission Control and durable Task System

## 1. Task experience
From Chat, create a draft task for a requested output. Show a short objective, permitted project scope, expected artifacts, dependencies and approval needs. User can edit the scope, reorder independent subtasks, cancel or proceed. Status cards open a detail panel, not a separate chatbot.

Task center tabs: All, Running, Waiting, Done. Use urgency only when user assigns it. Show blocked jobs with their actual blocker. All tasks have an easily reachable Stop control; a paused task must not issue more actions.

## 2. Proposed record contract
- task_id, project_id, user-visible objective, requested output and permitted resource identifiers
- status, stage, created/updated timestamps, optional user-specified due date and priority
- ordered steps with dependency IDs, status, human-readable action summaries and evidence references
- approval record scoped to exact proposed effects, expiry and revocation state
- checkpoint, artifact references, error code and retry budget
- cancellation flag, supported execution location, model/provider availability

Do not store passwords, tokens, sensitive page inputs or private reasoning in task records. Store short observable summaries and action results, not hidden reasoning.

## 3. State transitions
Draft → Ready → Running → Testing → Completed.
Running may enter Waiting, Needs approval, Blocked, Paused, Failed or Cancelled.
Waiting/Paused may resume only after scope, prerequisites and permissions are rechecked. Terminal tasks cannot silently restart. Failed or cancelled tasks can be cloned as a new draft. A dependency failure blocks dependent effects. Completed requires genuine requested outputs and recorded verification, not a generated percentage.

Progress = completed eligible steps / current eligible steps; show counts and update on plan changes. Use indeterminate status for unmeasurable work. Never fabricate a timer or completion.

## 4. Persistence and coordination
Persist task state and task events independently of the chat screen. Use a bounded queue, deduplicate retries and isolate project files. Cloud workers may continue only if actually configured and authorized; the Android client alone does not guarantee background execution. On reconnect, reconcile task events, show last verified state, and never assume a disconnected job succeeded. Cancellation prevents new effects and reports actions already completed.

## 5. Multi-agent roles
Planner drafts scope; Designer proposes original UI; Coder proposes changes; Reviewer checks changes; Tester reports real test evidence; Documenter summarizes outcomes. Start with one orchestrator and role-based work, not a claim of six models. Keep bounded concurrency, enforce scope outside models, resolve file collisions before merge. Each role has no more permissions than the approved task.

## 6. Acceptance
- Create a four-step local website task; test allowed edit, preview, pause, resume, stop and result export.
- Simulate disconnected worker and expired approval; show waiting/blocked state and reapproval, no automatic effects.
- Cancel a queue of dependent work and verify no new actions.
- Verify all artifacts are linked to genuine existing files and errors remain visible.
