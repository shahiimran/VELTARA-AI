# 02 — System architecture and proposed interfaces

![Original architecture diagram](visuals/architecture.svg)

## 01. Boundaries
- **Android client:** Kotlin/Compose candidate, navigation, local drafts, transcript, owner-visible input/capture states, read-only preview surface; use system pickers.
- **Session gateway:** authenticated request validation, structured event streaming, cancellation, provider capability discovery. Python/FastAPI is a candidate, not a mandated dependency.
- **Orchestrator:** assigns bounded task roles; validates structured proposals; never grants authority from model output.
- **Capability gate:** enforces project, action, revision, expiry and policy; holds approvals independent from model context.
- **Project service:** staged changes, version snapshots, per-project stores, preview/test runners with restricted access; no arbitrary host shell.
- **Provider adapter:** capabilities for text/vision/voice/structured messages, honest unsupported status. SPIDER remains a separate optional adapter.
- **Storage:** durable project metadata and opt-in memory; separate from credentials, which use protected platform/server storage. Avoid raw screenshot/audio retention by default.

## 02. Proposed data contracts
| Record | Fields (conceptual) |
|---|---|
| Project | projectId, title, currentRevision, lastOpenedAt |
| Turn | turnId, projectId, mode, inputKind, contentRef, status |
| Task | taskId, projectId, baseRevision, goal, state, steps, budget |
| Proposal | proposalId, taskId, baseRevision, changedPaths, diffDigest, previewRef, expiry |
| Approval | approvalId, proposalId, projectId, approvedCapability, expiry, decision |
| Revision | revisionId, parentId, manifestDigest, summary, timestamp |
| Memory | memoryId, scope, sourceRef, value, consent, expiry |
| Event | eventId, taskId, sequence, type, outcome, redactedSummary, timestamp |

IDs are opaque; server validates ownership and permissions. Idempotency and ordered events protect against duplicate writes and reconnects.

## 03. Interface sketch (not a running API)
| Operation | Expectation |
|---|---|
| POST /sessions/{id}/turns | Submit text or explicitly selected input; returns turn ID |
| GET /tasks/{id}/events | Stream observable, ordered status events; resume from last sequence |
| POST /proposals/{id}/decision | Approve/reject a specific digest and revision |
| POST /tasks/{id}/cancel | Cancel pending work and stop subsequent effects |
| GET /projects/{id}/revisions | List authorized revision metadata |
| GET /capabilities | Available providers and enabled tools, no secrets |
 
Version these contracts before implementation. Validate all inputs at the service boundary. Use real authentication, encrypted transport, timeouts and bounded retries. A disconnect must not imply completion.

## 04. State and execution model
Idle → Planning → Awaiting approval → Running → Validating → Complete. Blocked, Failed and Cancelled are explicit alternate states. Only approved scoped changes can become committed revisions; uncertain effects require reconciliation. Read-only roles may run concurrently; serialize writes; fail on stale base revision.

## 05. Deployment options
Start with a configured authorized model endpoint and local client history. Add isolated server tools only when their trust boundaries can be tested. Android can use a separate supported build runner later; do not promise on-device compilation. Do not assume any specific cloud provider, SDK revision or pricing. Offline mode is limited to verified local functions.