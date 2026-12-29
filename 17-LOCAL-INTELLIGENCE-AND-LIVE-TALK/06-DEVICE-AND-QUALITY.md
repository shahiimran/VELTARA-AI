# 06 — Moto G96 device evaluation, privacy and acceptance

## 1. Device-first measurement
Target the owner's Moto G96 Android phone without assuming its exact RAM/storage configuration or acceleration support. Inspect device facts via authorized supported means when testing, then record model/runtime version, quantization, context, thread count, power/network condition and OS version. Keep UI responsive, allow cancel and use safe bounded workloads.

| Metric | How to record (planned) |
|---|---|
| Model footprint | Actual file size and storage delta |
| Load time | Cold/warm elapsed time measured on device |
| Time to first useful text | From accepted input to first displayed meaningful token |
| Generation speed | Output tokens divided by actual generation interval, with tokenization noted |
| Memory | Safe available device/runtime measurements; peak and sustained values |
| Thermal and battery | Observe supported system state during short bounded tests; stop under unsafe/resource pressure |
| Voice | ASR latency, transcript quality and TTS start time; Bengali/English/Banglish and optional Arabic examples |
| Cancellation | Time to observed stop and released resources |
| UI | Interaction smoothness, frame/jank evidence if available, font scale / portrait / landscape |
| Offline | Verify no unauthorized network requests and actual feature behavior without connection |

Set performance thresholds after baseline; no fabricated benchmark numbers, compatibility guarantee or claim of ChatGPT-class capability. Start with one compatible small model. Check resource limits before download/load. Unload inactive model; degrade context or safely stop rather than force through OS limits. Do not modify protective controls or promise background execution.

## 2. Acceptance test matrix
| ID | Test | Pass condition |
|---|---|---|
| QA-01 | No model installed | Honest unavailable state; app navigation, notes and drafts still work. |
| QA-02 | Import a compatible licensed model | Source/format/integrity verified, correct installed state. |
| QA-03 | Bad file or insufficient disk | Reject without partial ready state; useful error. |
| QA-04 | Load/generate/unload | Real response; clear resource release and cancel; no fake output. |
| QA-05 | Offline/local-only | Verified no off-device model/audio/frame traffic; supported features genuinely work. |
| QA-06 | Hybrid consent | Denial keeps context local; no silent fallback or cross-project leakage. |
| QA-07 | Memory deletion | Removed entry absent from retrieval/cache; no unapproved personal data. |
| QA-08 | Mic permission refusal | Text and touch usable; no recording. |
| QA-09 | Interrupt/mute/end | Actual audio stops; stale turn events not played; release resources. |
| QA-10 | Unsupported language | Editable transcript/typing fallback; no made-up speech. |
| QA-11 | Camera/Screen share | Explicit consent, independently visible stop, revoke stops frames, sensitive surfaces respected. |
| QA-12 | Voice navigation | Correct own-app route, ambiguous command clarification, no unsupported OS action. |
| QA-13 | Voice website edit | Real staged diff and preview; denied/stale approval has no write. |
| QA-14 | Call plus task | Actual progress independent of speech; clear end/cancel semantics. |
| QA-15 | Minibar and rotate | Active state survives supported navigation; no hidden capture. |
| QA-16 | Low-memory/thermal | Graceful pause/unload or stop; user data retained safely. |
| QA-17 | Security | Untrusted model/page/file instructions cannot grant access; scope enforced regardless of provider. |
| QA-18 | UI accessibility | 48dp controls, labels, large text, contrast, RTL/Unicode, reduced motion. |

## 3. Data boundaries
Raw audio/screenshots are ephemeral by default. Model credentials use protected storage, never source, APK or logs. Consent covers specific destination and data. Do not infer/store sensitive personal data or monitor other apps. Local models must not weaken independent safety policy: age-appropriate workflows only; no surveillance, prohibited content, unrestricted control, bypass, dangerous/age-restricted services, unauthorized network actions or arbitrary code execution. Treat external project research as historical; newer scoped design constraints still apply.

## 4. Evidence and release
Record actual tests, limitations and supported capability list. A model card reads “untested” until a reproducible supported test succeeds. A voice control reads “unavailable” when provider/permission is missing. Build APK only through verified compatible SDK tooling, inspect resulting file/checksum, run tests, and report what real-phone tests are possible. This document is not device or runtime test evidence.
