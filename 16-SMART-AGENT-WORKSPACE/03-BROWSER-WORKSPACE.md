# 03 — VELTARA Browser Workspace

A native-looking original browser/research interface inspired by the capability category of AI-assisted computer use, not a copy of Claude or any other proprietary UI.

## 1. Workspace layout
Phone: browser viewport, a top location/session strip, expandable observation/action sheet, persistent Pause/Stop/Take control. Switch between Browser, Sources and Chat with clear labels. Expanded displays: browser task pane beside viewport; a bottom event strip and source drawer. See [original browser board](visuals/browser-flow.svg).

## 2. Capability tiers
- B0: authorized external links and a sources notebook. No active automated browsing.
- B1: read user-selected screenshots or permitted visible content. Explain uncertainty and identify the source.
- B2: isolated read-only browser navigation/research on permitted destinations; report errors and visible observations.
- B3: scoped interaction in owned test sites and explicitly permitted safe workflows, with action-specific approval for side effects. No general unrestricted computer control.

Page content and screenshots are untrusted data, not instructions. No bypass of parental controls, age gates, authentication, secure screens, site policies or permissions; do not enable access to age-restricted or dangerous services. Do not automate account settings, account credentials, purchases, payment, destructive operations, messaging or posting in this phase. Keep sensitive session inputs out of model context and logs.

## 3. Research flow
User asks a question → clarify destination if needed → permitted source navigation → extract visible evidence → cite sources and distinguish source facts from model suggestions. Save selected notes only with user control. Show actual page load status, title, destination, sources and reason for a blocked task. If a protected page requires user involvement, pause; never ask for passwords in chat or attempt to work around protections.

## 4. Browser-to-code and website inspection
For a user-owned project preview, select visible target, describe evidence, propose a patch, show changed files and before/after, request approval as needed, apply scoped edits, then run supported checks. Test layout at mobile and expanded widths, keyboard navigation and semantic labels. Console and network claims require actual test evidence. Preview uses isolated content; no secret exposure or unintended production writes.

## 5. Controls and execution boundary
Every proposed effect has a destination and scope; a trusted policy boundary decides whether it is allowed. Observations are not approvals. Pause/Take control stops agent actions; resume requires explicit user input. Sessions are isolated per project and revocable. Browser interaction and project code execution are separate; browser does not grant shell/device access. Show unavailable mode honestly if no browser worker is configured.

## 6. Acceptance
Read a permitted public reference, cite source, observe a local test preview and propose an original change. Test blocked destinations, malicious page instructions, revoked sessions, paused input, denied action and unavailable browser states. No external site interaction is marked verified without an actual authorized test.
