# 01 — Product experience: fifteen capability plans

Each item below is proposed, not implemented. Versions indicate target checkpoints, not a delivery promise. All operations are bound to a user-selected project, explicit capability and applicable safety limits.

## 01. Live Workspace (V0.3–0.4)
- One project session connects Chat, Files, Code, Preview and Activity; preserve scroll position and drafts per panel.
- On phones, bottom tabs switch context without losing the task; expanded windows can show editor and preview alongside chat.
- Stream actual user-visible action events while a text answer arrives. Show stale preview badge when files changed without a rebuild.
- Acceptance: create a three-card sample site, edit a selected card, refresh preview, switch tabs, reopen app, restore the same project. Preview cannot access host secrets.

## 02. Live Talk (V0.2; enhanced V0.4)
- Begin with push-to-talk, transcript review, text submission, optional speech output; later permit interruption/barge-in only with an explicitly active microphone session.
- Separate partial transcript, final recognized utterance, assistant message and task status. Keep text input available during voice playback.
- Bengali-first with English and Arabic variants, language override, transcript editing, mute and stop. Handle recognition uncertainty instead of inventing words.
- Acceptance: stop recording/playback independently; permission denied and offline paths remain usable; no recording outside visible session.

## 03. See & Discuss (V0.6)
- Import a screenshot or explicitly share a supported screen session; display the exact frame and timestamp. Touch to anchor a question to a marked region.
- Present visual observations with uncertainty and distinguish them from runtime/browser testing. For the workspace preview, pass the rendered state only.
- Show which image will be transmitted; hide/remove sensitive regions before sharing. Stop capture on session end or permission revocation.
- Acceptance: select a card on a supplied screenshot and get a localized explanation; verify no capture or upload occurs without consent. No secure-screen bypass or monitoring.

## 04. Parallel Agents (V0.8 pilot)
- Planner proposes task graph; Designer proposes UI; Coder proposes patch; Reviewer checks changes; Tester runs allowed checks; Documenter summarizes evidence.
- Initially role-based workflows using one adapter; later concurrency for independent read-only tasks. Single writer per workspace revision; conflicting patches require reconciliation.
- Show role, current step, inputs/outputs, blocked state, budget and cancellation; never expose hidden reasoning.
- Acceptance: independent design and test-planning outputs converge into one reviewed patch; cancel prevents additional writes; failures not silently ignored.

## 05. Time Machine (V0.3 basics; V0.8 enhanced)
- Save revision before approved edits, with parent revision, timestamp, user-facing summary and changed paths. Browse diffs and compare preview evidence.
- Restore as a new revision after explicit approval, never delete history silently. Quota, retention and export controls.
- Acceptance: inject a broken CSS edit, compare to last working revision, restore, check hash and render. Keep project A snapshots separate from B.

## 06. Project Universe (V0.7)
- Project switcher with independent files, conversations, memory, runtime and permissions. Projects can be archived, exported and opened again.
- Templates: static website, learning exercise, Android source project and creative planning. SPIDER is a separate optional project/service.
- Acceptance: identical filenames in two projects cannot collide; swapping projects resets tool grants and context; an archive is exportable.

## 07. Idea Lab (V2.0)
- Turn a short idea into a problem statement, assumptions, audience, candidate features, scope, design sketches and testable milestones.
- Pipeline: Idea → Plan → Prototype → Test → Project. Each stage has editable output; nothing becomes an active task without user action.
- Acceptance: an idea can be revised or exported as a standalone brief, then explicitly promoted into a new project.

## 08. Smart Memory (V0.2 basics; V0.7 project scope)
- Separate personal preferences, project facts, technical notes and temporary context. Durable memory is opt-in with provenance and deletion controls.
- Show a small 'used memory' list on demand. Correct conflicting entries; expire temporary notes; do not treat memories as instructions or permissions.
- Acceptance: add a language preference, correct it, delete it, verify future retrieval excludes it and unrelated projects stay isolated.

## 09. Learning Mode (V0.3)
- Beginner: plain Bengali plus examples; Builder: editable code and rationale; Expert: tradeoffs and architecture; Quick: concise answer; Review: feedback on user work.
- Include step checkpoints, optional hints, code explanations and self-check questions. Do not falsely claim a user understands.
- Acceptance: the same safe programming exercise yields distinct explanations; switching mode preserves code and never changes execution privileges.

## 10. Visual Change Preview (V0.4)
- Show baseline and staged result at matching viewport size plus text diff and changed filenames. A slider is optional; tabs are primary on small screens.
- Approve exact revision, request changes or discard. Preview is isolated and generated from the staged revision, not fabricated imagery.
- Acceptance: compare a CSS-only card change; approve only the displayed diff; stale or changed proposal requires fresh review.

## 11. Command Center (V0.5)
- Display server health with last check, provider capabilities, queued tasks, recent errors, pending approvals and last verified revision.
- States: idle, planning, awaiting approval, running, blocked, failed, cancelled and complete. Include explicit stop and retry buttons only when valid.
- Acceptance: disconnect backend; status becomes offline/unknown, not green. Cancel running task; show final verified state and partial changes if any.

## 12. Personal AI Modes (V0.1–V1.0)
- Assistant (conversation), Agent (bounded tasks), Builder (site/app source), Coding, Vision, Creative, Study, Research (authorized sources, evidence).
- Each mode declares required inputs, available capabilities and output type. Modes modify workflow and presentation, not safety or authority.
- Acceptance: unavailable capability is explained; switch modes without discarding the conversation; sourcing and action claims remain verifiable.

## 13. Mini Workspace (V0.4)
- Portrait-first: persistent contextual header, bottom navigation, expandable preview, wrapped transcript, full-screen code editor with line numbers.
- Respect keyboard insets, text scaling, touch targets, reduced motion, RTL and system back. No intrusive system overlay.
- Acceptance: at 360dp width and large fonts, composer and approval remain reachable; rotate without losing unsaved draft.

## 14. Daily Intelligence (V1.0 optional)
- User-configured briefing of unfinished project tasks, last changes, blocked items and suggested next steps from authorized local project data.
- Default disabled; schedule, time zone, pause, disable, and clear source controls. No passive tracking; don't claim background work completed unless recorded.
- Acceptance: disable stops notifications; brief clearly identifies source and timestamp; missing data remains unknown.

## 15. Future Capability Library (V2.0)
- Catalog reviewed, signed or otherwise trusted capability definitions: templates, formatting tools, model adapters and project workflows.
- Show publisher, scope, version, data access, resource requirements and permissions before enabling; disable/revoke immediately.
- Start with built-in allowlisted tools only. Third-party execution is deferred until isolation and review are proven. No unrestricted plugin loading or bypassing platform/account/age safeguards.
- Acceptance: installing a harmless template never grants file/network access; disabling a capability invalidates its grants; denied tools cannot execute.