# 04 — Smart Fast and Voice Movement

## 1. Adaptive response modes
| Mode | Purpose | Runtime behavior |
|---|---|---|
| Fast | Simple factual or workspace questions | Short response; no unneeded tool or long task |
| Balanced | Conversational assistance | Context-aware answer and explicit uncertainty |
| Deep | Complex coding analysis | More deliberate analysis, relevant project context, test proposals |
| Agent | Multi-step project work | Draft plan, scoped tools, observable status, approvals |
| Vision | User-selected screenshots and previews | Consent, selected context, accurate visual observations |
| Live | Voice interaction | Clear recording state, partial transcript, interruption and stop |

Routing is a proposal: user override where supported, capability checks, budget/latency limits, and a clear fallback if a model is unavailable. No promise of specific response speed before benchmarks. Optional SPIDER adapter must pass contract tests independently.

## 2. Fast UX
Render input and local navigation promptly while long work happens separately. Stream supported answer text and actual tool progress; separate user-visible summaries from hidden reasoning. Provide cancel, retry, offline draft and provider diagnostics. Use scoped non-sensitive caches and compact context with source IDs; do not reuse confidential content across projects. Record time to first useful response and task completion time in controlled tests; pick targets from observed device/backend measurements.

## 3. Voice navigation
A user-owned command vocabulary maps to first-party app routes and scoped actions, e.g. Home, Task Center, Code Studio, Browser, Projects, Settings, Preview, pause task, stop task. Support Bengali, English and Banglish examples:
- “Task Center খোলো” → open first-party Task Center.
- “দ্বিতীয় card দেখাও” → identify target on owned preview; clarify if ambiguous.
- “Header একটু ছোট করো” → draft proposed project edit; show diff.
- “এই কাজ বন্ধ করো” → stop selected task, report real cancellation state.
- “আগের version দেখাও” → compare project checkpoints; restore only after explicit approval.

Voice navigation is not unrestricted Android control. Use explicit mic permission, push-to-talk default, active indicator, clear transcript, stop button, optional TTS and no recording retention by default. Never capture in the background without appropriate explicit consent. Do not use accessibility or voice to evade protective controls, access sensitive apps, or perform restricted activities.

## 4. Voice state model
Idle → Listening → Transcribing → Interpreting → Action preview (when applicable) → Confirmed action or Cancelled → Speaking/Idle.
If recognition fails or intent is ambiguous, show transcript and ask a brief question. Important effects require visible confirmation of exact scope, not just an uncertain spoken yes. Stop must remain available. Voice can navigate and request changes while preview is visible.

## 5. Accessibility and localization
Respect Android font scale and reduced motion; support labelled controls and keyboard/focus on expanded layouts. Use natural Bengali text, preserve technical English terms; verify Arabic/RTL layouts independently if supported. Voice is optional: every core action needs a text/touch alternative.

## 6. Acceptance
Test Bengali/English/Banglish navigation and ambiguous target clarification, microphone revoke, background transition, voice interrupt, no unsupported-route claim, provider failure, cancellation, offline draft and text-only parity.
