# System architecture

```mermaid
flowchart TD
    U[User voice or text] --> A[Native Android client]
    A --> C[Conversation UI and streaming client]
    A --> V[Consented voice and vision inputs]
    C --> B[Backend gateway]
    V --> B
    B --> R[Model provider adapter]
    B --> P[Agent orchestrator]
    B --> M[Opt-in memory store]
    P --> G[Permission and approval gate]
    G --> T[Scoped project tools]
    T --> S[Project workspace and snapshots]
    S --> W[Isolated web preview]
    R --> X[Optional SPIDER Brain adapter]
    T --> E[Redacted activity events]
    E --> A
```

## Recommended technology (proposed, validate versions before coding)
| Layer | Approach |
|---|---|
| Android | Kotlin + Jetpack Compose; Material-compatible original design |
| UI state | ViewModel + immutable state + coroutine flows |
| Local data | Room/SQLite, Android app-private storage, Storage Access Framework for imports/exports |
| Networking | HTTPS, authenticated endpoints, cancellable streaming events with timeouts |
| Backend | Python + FastAPI; provider adapter; task and tool registry |
| Inference | Existing compatible model provider first; SPIDER adapter later |
| Voice | Android recognizer/TTS or consented provider streaming; capabilities vary |
| Vision | User-selected screenshot or OS-consented MediaProjection capture |
| Preview | Isolated local web preview with no privileged native JS bridge |
| Build | Gradle wrapper, pinned compatible SDK/toolchain, CI verification |

## Major modules (suggested source tree)
```text
android/
  app/
  core-ui/
  core-network/
  feature-chat/
  feature-studio/
  feature-agent/
  feature-settings/
backend/
  app/
    api/
    providers/
    tasks/
    tools/
    memory/
  tests/
design/
tests/
```
Do not create empty modules merely for architecture. Start in app and split when warranted.

## Proposed API contracts
- GET /health → service state, supported capabilities, no secret configuration.
- POST /v1/chat/stream → authenticated request with conversation_id, messages and approved attachment IDs; stream assistant_delta, assistant_done, error.
- POST /v1/tasks → proposed task ID and plan; no effects yet.
- GET /v1/tasks/{id}/events → ordered status, step, diff and result events.
- POST /v1/tasks/{id}/approve → approve specific action hash, scope, expiry; backend validates user and task state.
- POST /v1/tasks/{id}/cancel → cancellation result.
- GET /v1/projects/{id}/files → approved relative project tree.
- POST /v1/projects/{id}/export → user-authorized ZIP.

Schema and transport can evolve before implementation. Give events monotonically increasing sequence IDs, idempotency keys for effects, and typed errors. Keep ephemeral content separate from saved memory. Android client must not assume an endpoint exists until negotiated.

## Boundaries
Models return responses or action proposals; they do not receive unconstrained shell, device, credential or filesystem access. Treat screen content and repository files as untrusted data. Authorize tool inputs separately from model text; never expose hidden chain of thought. Show actual action logs, tests and output.
