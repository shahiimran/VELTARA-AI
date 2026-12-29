# 04 — Modern design references

Original concept vector boards made for VELTARA. They are design references, **not screenshots of a working product**. No third-party photos, proprietary interface replicas or assets are bundled.

![Mobile design board](visuals/mobile-board.svg)
![Expanded workspace design board](visuals/workspace-board.svg)

## 01. Direction
Obsidian canvas, layered neutral surfaces, electric violet for primary task action, cyan for active input and green for verified success. Quiet layout rather than excessive glowing effects. Keep the older design board intact as another candidate; the next-generation palette is a proposal.

| Token | Candidate |
|---|---|
| Canvas | #0B0D14 |
| Surface | #151A26 |
| Elevated | #202738 |
| Text | #F4F6FB |
| Muted | #A9B4C8 |
| Primary | #A99BFF |
| Active input | #54DDEB |
| Success | #65E0AA |
| Warning | #F8C779 |
| Error | #FF9B9B |

Typography: native system sans with Bengali/Arabic fallback, monospaced editor only; test font scaling and RTL. Base spacing 4dp; 16dp screen margins, 12–20dp panel radius. Aim for 48dp touch targets and verified contrast, not color-only state. Respect reduced motion.

## 02. Board reading guide
- Mobile Home: project continuity, new chat, live workspace entry, next action rather than decorative data.
- Live Talk: transcript, active mic indicator, stop and text input fallback.
- See & Discuss: explicit shared frame, focus-region marker, stop sharing.
- Workspace: Files/Code/Preview tabs with actual render and activity.
- Command Center: pending review, task progress and provider state.
- Visual Change: matching before/after previews and exact approval.

Expanded window: navigation rail, conversation, editor/preview and compact observable activity panel. Keep focus on work, not ornamental telemetry.

## 03. Other design states to implement
Offline, empty project, unavailable model, denied permission, failed preview, cancelled task, expired approval, high font scaling, RTL, light theme, screen reader focus and reduced motion. Do not render mock controls as live features.

## 04. Handoff
Use the boards as layout and color references, not fixed pixel-perfect screenshots. Adapt to actual Android/window constraints; preserve original identity and verify rendered screens with real Bengali and Arabic text.