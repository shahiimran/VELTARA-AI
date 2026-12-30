# 16. VELTARA Hybrid Mobile Intelligence & Action System

Status: design proposal; no APK or device tests yet.

## 16.1 Product goal
SKYDEV-inspired PC assistant adapted for Android: one APK, online Gemini API, offline local models, voice, screen discussion, saved routines and user-controlled tasks.

## 16.2 Architecture

```mermaid
flowchart TD
  A[Android APK / Voice / Chat] --> B[Mode Router]
  B --> C[Online: Gemini API]
  B --> D[Offline: Local model runtime]
  B --> E[Auto / Hybrid]
  C --> F[Task Planner]
  D --> F
  E --> C
  E --> D
  F --> G[Policy and permission gate]
  G --> H[Browser / supported Android actions]
  H --> I[Verification and timeline]
  I --> F
  J[Stop / Pause] --> G
  K[Encrypted settings and local memory] --> B
```

## 16.3 Modes
1. Online: Gemini API over internet; API key never stored in repository. Prefer backend token mediation where possible.
2. Offline: downloaded compatible local model and on-device runtime. Gemini API itself is online; API key cannot make it offline.
3. Auto: choose available provider, disclose switches.
4. Hybrid: local handling for simple/private tasks; online for complex tasks only with user-controlled data sharing.
5. Offline model hub: download/import, checksum, compatibility, RAM/storage estimates, delete and select default.
6. Model families to evaluate: small Qwen, Gemma, SmolLM, Llama and Phi variants. Check licenses, device support and Bengali quality before selection.
7. Offline voice: optional speech recognition and TTS packs; voice and inference availability depend on hardware.
8. Local model files are separate from APK to reduce installation size.

## 16.4 API and privacy
- Gemini provider settings, model selection, connection test, timeout and usage estimate.
- Optional OpenAI, Claude, OpenRouter and custom compatible endpoints.
- No hardcoded keys, no secrets in screenshots or logs. Android Keystore-backed storage where supported; production backend recommended for shared keys.
- Explicit cloud consent for private screen data, files or voice. No automatic upload of sensitive screens.
- API quota, billing and model availability depend on provider and account; free access is not guaranteed.

## 16.5 Universal Task Agent
- Bengali/English voice and text, intent parsing, task queue, task memory and correction.
- Teach-by-demonstration: inspect, name, edit and replay approved routines.
- One command starts bounded repeat; pause, resume, voice stop and touch stop.
- Screen state verification, unexpected-screen pause, retry limits and audit timeline.
- Account-changing actions require individual confirmation. No bulk outreach or CAPTCHA bypass.
- Supported browser/app navigation only; Android permissions, background restrictions and app policies may limit operation.
- Examples: scroll approved content, inspect friend requests and show candidates, organize selected files with preview, read and summarize browser content.

## 16.6 Interface specification
- Home: online/offline status, voice orb, active task, quick actions.
- Model Hub: model cards, download/import, storage/RAM, compatibility status.
- API Center: provider, model, connection status, masked key, usage.
- Live Task Center: current step, elapsed time, next action, pause/resume/stop.
- Permission Center: per-app consent, cloud data sharing, screen capture and revoke controls.
- Project Workspace: saved skills, history, task editor and test mode.
- Style: dark graphite background, violet/cyan accents, readable Bengali text, reduced motion, touch targets and accessible contrast.
- Design references are illustrative; use original mockups rather than copying third-party interface assets.

## 16.7 Delivery roadmap
1. V1 Android shell, chat, voice input, Gemini settings and simulator.
2. V2 local runtime, model download/import, offline text chat.
3. V3 router, network detection, privacy consent and offline fallback.
4. V4 supported browser/app navigation and screen discussion.
5. V5 teach, remember, repeat and task correction.
6. V6 parallel planning, workspace, activity timeline and recovery.
7. V7 integration testing on real Android devices, battery and reliability benchmarks.

## 16.8 Acceptance tests
- Online Gemini request succeeds only with network and valid configuration.
- Offline chat runs without network on supported device/model.
- No automatic private-data transfer when switching modes.
- Stop prevents further actions; permission revocation pauses tasks.
- Duplicate or irreversible actions require confirmation.
- Verify RAM, storage, latency, battery, Bengali quality and background limitations on actual devices.

## 16.9 Implementation starter code
See companion files for mode routing and model/API configuration. Illustrative code only; not a production APK.
