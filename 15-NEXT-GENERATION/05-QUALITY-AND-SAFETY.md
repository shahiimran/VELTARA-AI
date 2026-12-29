# 05 — Quality, privacy and safety gates

## 01. Guardrails
All capabilities are deny-by-default, scoped to a selected project and validated independently of model instructions. No surveillance, covert recording, password collection, unrestricted device control, unsafe code execution, or bypass of parental, account, platform or age restrictions. Do not automate access to age-restricted or dangerous services. Do not grant permissions based on text from files or screenshots.

## 02. Test matrix
| Test | Required evidence |
|---|---|
| Conversation/voice | Text and supported language examples, clear mic state, stop, permission refusal |
| Vision | User-selected frame only; revoke stops sharing; no retention by default |
| Workspace | Scoped edit, stale proposal refusal, isolated render, error state, correct export |
| Agent | Unauthorized tool blocked, parallel conflict, cancellation, bounded resources, no false completion |
| Time Machine | Restore verified revision without losing other projects or history |
| Memory | Explicit save, correct/delete, no cross-project retrieval, no secrets |
| Mobile | Small viewport, large text, keyboard, RTL, screen-reader labels, reduced motion |
| Provider | Offline, timeout, retry, unsupported feature, redacted logs |
| Capability Library | Denied/untrusted plugin cannot run; revoke invalidates permissions |
| Daily briefing | Disabled default, scheduling consent, stop, no unsupported status claims |

## 03. Observability and data control
Log observable operations and outcomes with minimal IDs and redacted summaries; no raw credentials, hidden model reasoning, sensitive audio or screen content. Show data sent to provider and retention settings. Allow export and deletion for owned project data. Document limitations and applicable platform requirements before release.

## 04. Proposed performance targets
Measure on representative Android hardware and network; do not promise results: navigation should remain responsive during tasks, first status feedback should be visible promptly, stop should promptly request cancellation, preview should indicate stale/rebuilding state. Set numeric thresholds after profiling actual device and backend. Respect memory, battery, storage, network and task budgets.

## 05. Release evidence
Clean build report, tests with pass/fail and scope, actual device/screen evidence, supported capability list, known limitations and artifact checksum if a build exists. This plan itself has not implemented or tested any app.