# VELTARA — One-Command Recurring Task Engine (OCRTE)

Status: proposed specification only. No automation implementation or device tests completed.

## 1. Product goal
The user gives one Bengali or English instruction. VELTARA translates it into an inspectable, reusable routine and follows the routine until the user stops it, the selected time limit ends, or a safety condition prevents continuation. Do not require repeating the original command each cycle.

## 2. Core capabilities
1. Natural language intent and task decomposition.
2. Voice/text input and corrections mid-task.
3. Teach-by-demonstration for user-approved, non-sensitive routines.
4. Save, name, edit, replay, pause, resume and delete routines.
5. Repeat-until-stop and bounded repetitions.
6. Conditional branching and wait states.
7. Screen understanding and state verification.
8. Browser and supported Android navigation.
9. Task queue, history, live status and recovery.
10. Global voice/touch emergency stop.
11. Local/offline planning where a compatible model is available.
12. Explicit per-action approval for account-changing actions.

## 3. Examples
- Instagram Reels: open, navigate, scroll; stop when requested or when the safety timeout expires.
- YouTube Shorts: navigate and scroll; pause/resume.
- Facebook friend requests: open the request section, inspect and summarize; show candidates for user selection. Accept, reject or send a request only after explicit confirmation for each action. Do not automate bulk outreach.
- Files: locate and organize user-selected files; preview destructive changes.
- Browser research: search, compare, summarize and cite sources.
- Forms: fill user-approved fields; confirm before submission.
- Daily dashboard: open selected sources and prepare a summary on schedule, with permission.

## 4. Execution architecture
Voice/Text → Intent Parser → Task Planner → Policy Gate → State Observer → Action Adapter → Verification → Next Step → Timeline.
Saved routine store connects to the planner. Stop controller overrides every stage.

## 5. Routine schema (illustrative)
```json
{
  "name": "Reels navigation",
  "trigger": "open reels and scroll until I stop",
  "steps": ["open approved app", "find Reels", "scroll and observe"],
  "repeat": "until_stop",
  "max_duration": "configurable",
  "stop_conditions": ["voice_stop", "touch_stop", "timeout", "permission_revoked", "unexpected_screen"],
  "confirmation": "required_for_account_changes"
}
```

## 6. Live UI
- Active task, current step, elapsed time and next step.
- Pause, Resume, Stop all.
- Live action log with redaction of private content.
- Confirmation preview for account-changing or irreversible actions.
- Routine editor with reorder, enable/disable and test mode.
- Bengali-first voice feedback.

## 7. Android feasibility and safeguards
- Prefer official app APIs where available; Android intents and supported accessibility interactions only with explicit user enablement.
- Screen capture requires appropriate Android consent; do not retain sensitive screenshots by default.
- Continuous background voice recognition may be limited by Android permissions, battery and process lifecycle. Keep a visible stop control.
- Detect login, CAPTCHA, payment, unexpected screens and permission revocation; pause rather than guess.
- Do not bypass platform restrictions, automate unsolicited outreach, or evade rate limits.
- No credentials, personal profiles or private screen content in repository logs.
- Support Android interruption, app update, network loss and process restart without replaying irreversible actions.

## 8. Delivery phases
### Phase A — planner and simulator
Build task schema, Bengali parser, mock screen states, timeline and stop tests.
### Phase B — browser and local workspace
Read-only browsing, user-approved navigation, file previews and routine persistence.
### Phase C — Android integration
Explicit permissions, foreground status, app navigation and stop controls; test on supported devices.
### Phase D — teach and repeat
Record approved demonstrations, validate steps, bounded replay, correction and recovery.
### Phase E — local model and reliability
Benchmark on-device planning, battery, memory, latency, offline fallback and privacy.

## 9. Acceptance criteria
- One command starts a routine without repeated prompts.
- Stop prevents the next action and cancels pending waits.
- Account-changing actions never execute without explicit confirmation.
- Unexpected state pauses with a clear reason.
- Every executed step has a verifiable outcome; never claim success without evidence.
- Saved routine can be inspected, edited, replayed and deleted.
- Tests cover stop, timeout, permission loss, app update, offline mode and duplicate action prevention.

## 10. Decisions and limitations
This plan treats “until I stop” as bounded by configurable safety timeout and platform restrictions. The Facebook example is an inspect-and-confirm workflow, not unrestricted automatic account interaction. No APK, model, runtime behavior, app compatibility or performance is verified by this document.
