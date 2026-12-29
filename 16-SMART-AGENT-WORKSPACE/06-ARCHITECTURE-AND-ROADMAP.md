# 06 — Architecture, milestones and verification

## 1. Proposed component flow

```mermaid
flowchart TD
 U[Text, push-to-talk, user-selected images] --> UI[Android FLOW workspace]
 UI --> R[Mode router and provider adapters]
 UI --> T[Task coordinator and event store]
 R --> T
 T --> P[Scope, policy and approval boundary]
 P --> B[Permitted browser workspace]
 P --> C[Scoped project workspace and test sandbox]
 B --> E[Observed evidence and sources]
 C --> E
 E --> T
 T --> UI
 UI --> A[Task inbox, preview, artifacts and stop]
```

Use explicit output contracts for task events and proposals. Treat model and webpage instructions as untrusted; authorization and validation must happen outside model outputs. Use project-specific isolation, bounded tools/time/resources, redacted logs, explicit revocation and approvals. Persist minimal data. Do not implement unrestricted remote device operation or access to age-restricted services. Keep SPIDER integration optional and independent.

## 2. Version refinement (no renumbering)
| Existing release | FLOW addition | Exit gate |
|---|---|---|
| V0.1 Core | Original FLOW Home/Chat/Settings, text mode and local navigation | Actual chat with authorized provider; build and cancellation verified |
| V0.2 Live Talk | Push-to-talk, first-party voice routing, transcript and stop | Permission, revoke, recognition and text fallback |
| V0.3 Builder | Scoped files, task drafts, actual diffs and checkpoints | File boundaries and restore test |
| V0.4 Workspace | Real website preview, responsive inspector, voice edit proposal | Own-site preview and approved revision tested |
| V0.5 Agent | Persistent tasks, queue, status, pause/stop, approval inbox | Denied/revoked approval, retries, cancellation, disconnect |
| V0.6 Vision | User-selected screenshot discussion; optional B0/B1 browser | Consent/revoke, visible evidence and safe links |
| V0.7 Universe | Isolated projects, artifact library, permitted authorized repo integration | Isolation and approved test repository write |
| V0.8 Advanced | Browser B2 research, owned-site B3 pilot, role coordination, mode routing | Source evidence, blocked paths, sandbox tests and concurrency limits |
| V0.9 Brain | SPIDER adapter and provider diagnostics | Adapter contract tests; live only if actually configured |
| V1.0 Unified | Verified integrated experience; smart notifications and responsive polish | End-to-end, accessibility, privacy and actual device checks |
| V2.0 Extensions | Reviewed template library and capability modules | Revocation, isolation and compatibility |

V3 is the design iteration, not an APK version or deadline. Follow original milestones; no skipping proof gates.

## 3. Quality matrix
- Task: persistent state, cancellable effects, replay of real events, failed step and stale approval handling.
- Browser: read-only initial capability, safe policy enforcement, isolation, prompt-injection handling, explicit ownership and consent for test site, take control.
- Voice: mic and consent states, no unapproved effects, ambiguous speech, supported languages, stop.
- Fast: latency metrics under actual configured providers, offline fallback, honest missing capability, no fabricated speed.
- Coding: scoped edits, actual file references, lint/test/preview evidence, restore.
- UI: narrow phone and wider screen, large fonts, readable color pairs, non-color labels, accessibility and controllable motion.
- Security: no credentials in source/logs, no surveillance, bypass, restricted access or unsafe actions; approved scopes outside model; age-appropriate use.

## 4. Implementation handoff
Read repository AGENTS.md and all relevant numbered sections, including this supplement. Build only the requested version. Implement the core Android app before advanced tools. Use an original UI and current officially verified SDK/build tools at implementation time, not assumed versions. Test every claimed capability. Mark unavailable and proposed features, preserve existing research and privacy, and report actual results. No promise of a functioning APK from a documentation-only change.
