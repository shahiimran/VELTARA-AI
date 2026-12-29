# Security, permission and privacy requirements

## Permission matrix
| Capability | Default | Required handling |
|---|---|---|
| Text chat/network | User starts or submits | Disclose provider and data shared, authenticate where required |
| Microphone | Off | Explicit system permission, visible recording, stop |
| Image/file import | No broad file access | Supported picker / scoped grant |
| Screen capture | Off | Explicit OS consent, visible session, stop, no secure-screen bypass |
| Project create/edit/delete | Scoped only | Proposal/diff + explicit approval for effects; deletion needs extra clarity |
| GitHub write | Off | Authorized account/repo and branch, exact diff approval |
| Notifications | Optional | OS-compliant permission and controls |
| Device actions | Restricted | No arbitrary app control, monitoring or evasion |
| Code execution | Off outside isolated tools | Approved sandbox, bounded CPU/time/storage, restricted network |

## Threat model
- Malicious prompt embedded in repository or screenshot → treat as untrusted data; never grant authority.
- Model proposes invalid paths or URLs → server-side validation, scoped workspace, allowlisted origins, reject traversal and redirects to forbidden targets.
- Secret leakage → redact logs; don't embed provider keys in APK/source; protected platform storage and server secrets; no tokens in model prompts.
- Accidental repeated writes → exact approvals, idempotency keys, snapshots, cancellation.
- Excess retention → opt-in memory, minimal data collection, delete control, no raw audio/screen storage by default.
- Overbroad automation → safe tool registry, explicit permissions, bounded task steps and age-appropriate limits.

## Required checks
Unit tests for path traversal, approval expiry/mismatch, cancellation, redaction and authorization. Integration tests for isolation and provider errors. No prohibited surveillance, bypass of OS/parental controls, accessing age-restricted services or unsafe actions. Agent cannot grant itself permissions. No unreviewed destructive actions or unapproved sending/publishing. Report incidents and weaknesses transparently; do not claim a formal audit occurred.
