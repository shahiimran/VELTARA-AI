# 02 — Local-first architecture and model routing

![Architecture concept](visuals/local-architecture.svg)

```mermaid
flowchart TD
  UI[VELTARA Chat / Live Talk / Workspace] --> SESSION[Session controller]
  SESSION --> ROUTER[Capability and execution-location router]
  ROUTER --> LOCAL[Local runtime adapter]
  ROUTER --> ONLINE[Optional permitted online inference adapter]
  ROUTER --> SPIDER[Independent optional SPIDER adapter]
  LOCAL --> RESP[Text and structured proposals]
  ONLINE --> RESP
  SPIDER --> RESP
  RESP --> GATE[Independent scope and approval gate]
  GATE --> TASK[Task Center and scoped project tools]
  TASK --> UI
  RESP --> UI
  MEMORY[Opt-in local and project memory] --> SESSION
```

## 1. Provider-neutral contract
Each adapter reports available capabilities, languages when verified, context limits, execution location, streaming, cancellation and resource state. Proposed methods: capabilities(), load(modelId), streamChat(request), cancel(turnId), unload(). Optional image/audio methods must be separately negotiated; no dummy results. A model supplies response text or a typed action proposal, not authority or credentials. SPIDER adapter is deferred until actual API/source and authorization are available.

## 2. Routing modes
| Mode | Behavior |
|---|---|
| Local Only (default local-first) | No online inference, remote ASR, frame upload or remote embeddings. Missing capabilities display unavailable; local tools remain usable. |
| Online Only | Use only an explicitly configured permitted online provider; label the destination and data sent. No automatic provider shopping. |
| Hybrid Smart | Propose suitable enabled path by capability, resource budget and user preference; a switch sending new content off-device requires explicit approval. |
| Ask Before Switching | Show selected provider, reason, data categories and consent each time a provider switch is needed. |

No cloud companion service is required. Local providers must not silently hand data to another provider; offline means verified network-free behavior, not merely an offline badge. If cloud access is not configured or not appropriate, leave the request local or explain the limitation. Respect account, device, platform, parental and age restrictions.

## 3. Smart Fast and quality
- Fast: native app commands and lightweight local responses; no model needed for deterministic navigation.
- Balanced: local conversation where the chosen model is available.
- Deep/Coding: use a capable approved provider, actual project context and explicit quality limits; smaller model may produce draft only.
- Agent: task planner plus independent policy gate; no model gets direct arbitrary device/shell access.
- Vision/Live: capability discovery and explicitly enabled mic/camera/screen inputs; if unavailable fall back to typed conversation or a user-selected image.
- Route selection must be inspectable: provider label, Local/Online boundary, reason, and retry/stop. No fabricated latency or confidence numbers.

## 4. Local state and memory
Use app-private Room/SQLite as a candidate, with conversation, task events, project notes, model manifests and user-approved memory separately stored. Local search works without embeddings; optionally index selected project texts with a licensed local embedding model, recording source IDs. User can review, correct, delete and export memory; deletion also clears corresponding retrieval index/cache. No automatic sensitive-data storage; do not put private conversations, credentials or model files into the repository. Local memory retrieval does not grant permissions.

## 5. Voice/data path
A user-started visible session passes audio to the selected authorized ASR, transcript to the shared conversation controller and response text to approved TTS. Use offline ASR/TTS only if verified offline; text fallback always works. Do not stream audio or frames to an online service without explicit disclosure and authorization. Keep raw audio and screenshots off durable storage by default.

## 6. Runtime isolation
Native inference runs away from UI thread with bounded context, cancellation and resource limits. Avoid concurrent heavyweight model loads initially; coordinate speech/runtime memory pressure. Keep preview/test execution isolated and scoped to user-owned project. All data from models, pages, images and files is untrusted. Maintain independent safety checks in every mode, including offline/local providers.
