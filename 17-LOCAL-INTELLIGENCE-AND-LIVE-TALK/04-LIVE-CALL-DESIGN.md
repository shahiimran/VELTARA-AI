# 04 — VELTARA Signal: original Live Call UI reference

![Full call, voice states and live website discussion mockups](visuals/live-call-board.svg)
![Voice state identity board](visuals/signal-states.svg)

The boards are original vector layout references created for VELTARA, not screenshots of a working APK or the earlier chat-generated photos. They specify a distinctive layered, off-axis ring / ribbon signal rather than recreating a proprietary assistant's orb or call screen.

## 1. Portrait layout
- Header: VELTARA wordmark, active provider label and visible capture status; optional elapsed session time only when measured.
- Main: large animated signal with space around it, actual current state label, short transcript card. No decorative system telemetry.
- Bottom: microphone/mute, camera, share screen, more actions (captions, provider, typed input), End. Touch targets at least 48dp; labels and screen reader descriptions.
- Full-screen voice remains comfortable at narrow widths and larger fonts. When keyboard or caption expands, shrink the signal rather than hiding controls.
- On wide screens, put conversation and owned preview side-by-side; portrait uses stacked preview and voice panel.
- When navigating within VELTARA, use a small in-app call strip with actual mic state, Expand and End; never obscure permission or approval controls.

## 2. Interaction and animation states
| State | Visual treatment | Evidence / behavior |
|---|---|---|
| Idle | Low-motion violet arc | Not recording. |
| Listening | Cyan accent and audio amplitude envelope | Actual active microphone; no amplitude if muted. |
| Understanding | Segmented orbit and transcript | Final/partial transcript clearly marked. |
| Preparing response | Slowly drifting violet ribbon | Response not delivered yet; no invented thought stream. |
| Speaking | Adaptive wave bands and captions | Actual playback or visible response, stop available. |
| Working | Small task card and real step status | Count from actual completed steps or indeterminate progress. |
| Browsing | Owned/permitted session preview with page title | Show loaded page evidence, not a generated fake. |
| Local AI active | Cyan provider chip | Verified active on-device runtime. |
| Offline | Clear offline banner, local option if available | No silent online fallback. |
| Completed | Brief green accent, result card | Only after verified output. |
| Error | Warm amber accent, concise error + retry | Real failure or unavailable capability. |
| Muted / sharing | Explicit mic-off or screen-sharing label | Reflect real independent capture state. |

Keep motion soft, optional and responsive to real input; no simulated waveform or progress in production. Reduced-motion switches to static state icons/text and a simple meter. Audio visualization uses only transient amplitude data, not stored audio. Status must be readable without color. Animation should pause when view is inactive. Do not promise frame rate until profiling.

## 3. Design tokens (proposal, compatible with FLOW)
| Token | Color |
|---|---|
| Canvas | #0B0D15 |
| Surface | #151A29 |
| Elevated | #20263A |
| Main text | #F1F5F9 |
| Secondary | #AAB4C8 |
| Action violet | #A78BFA |
| Active cyan | #67E8F9 |
| Success | #86EFAC |
| Warning | #FBBF84 |
| End/stop | #FCA5A5 |

Typography: native system sans, scalable 16sp body, Bengali/Arabic fallback and RTL verification. Design for 16dp safe margins, 4dp spacing grid, 16–24dp panel corners; adaptive rather than fixed dimensions. Verify contrast, focus and captions on actual device; no third-party logo, exact interface or artwork replication.

## 4. Raster alternatives
For tools that cannot read SVG, use the equivalent [Live Call PNG](visuals/live-call-board.png), [Signal States PNG](visuals/signal-states.png), [Workspace and Model Manager PNG](visuals/workspace-model-board.png) and [Architecture PNG](visuals/local-architecture.png). PNGs are rendered from these original vector mockups; no third-party images are bundled.
