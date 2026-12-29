# 05 — VELTARA FLOW original design direction

![Mobile FLOW dashboard concept](visuals/mobile-flow.svg)
![Expanded browser workspace concept](visuals/browser-flow.svg)

These are original SVG wireframes, not screenshots or an implemented UI. Use a distinct product appearance, never copy third-party assistant interfaces, trademarks or assets.

## 1. Design language
- Background ink #0B0D15; surfaces #141826; raised #1B2132; primary text #F1F5F9; secondary #AAB4C8.
- Violet #A78BFA for primary action; cyan #67E8F9 for browser/vision; green and amber/red for meaningful status with labels, never color alone.
- Soft corners, subtle layered surfaces and minimal glow. Use contrast-tested text and compact but spacious groups, no decorative clutter.
- Responsive cards, 48dp-target touch controls, large-text layouts, high-contrast and reduced-motion option. Test actual Android font scaling.

## 2. Navigation
A task-oriented Home with active task plus four quick actions, a universal chat/voice composer and five bottom destinations: Home, Chat, Tasks, Projects, Settings. Browser, Code, Preview and Vision are project tools, reachable by quick actions or workspace tabs. A tool sheet avoids ten bottom tabs. Put task pause and stop close to status.

## 3. Screen inventory
1. Home: active project, real progress, quick actions and composer.
2. Chat: streaming messages, attachment context tray, mode switch, citations and artifact cards.
3. Task Center: queue, dependency view, inbox, task detail, state and cancellation.
4. Browser: viewport, location, sources drawer, safe controls.
5. Coding Studio: file tree, editor, diagnostic/diff panel, preview.
6. Live Voice: explicit push-to-talk, transcript, stop, text alternative.
7. Visual Review: select an owned-preview region, compare before/after, scoped approval.
8. Projects: projects, search, templates, artifacts, checkpoints, health.
9. Settings: authorized provider availability, permissions, memory, language and accessibility.

## 4. Adaptive workspace
Phone: one primary panel and bottom sheets; retain task state across tab switches. Tablet/desktop-sized displays: side-by-side task/chat, preview/browser and collapsible activity. When keyboard is visible, maintain composer and target accessibility. Use responsive layout checks instead of shrinking desktop UI into phone dimensions.

## 5. Key microinteractions
A visible listening state, actual progress events, discreet transition between workspaces, reviewable change previews, explicit stop and a reason when something is blocked. Avoid fake animated progress, meaningless badges or dark-pattern permission prompts. Use native system permission flows; no background capture by default.

## 6. Visual review gates
Check all screens at small phone and wider sizes, long Bengali labels, large text, light/dark settings where available, contrast and focus. Verify action affordances and statuses. Visual boards are layout guides, not a guarantee of matching implementation.
