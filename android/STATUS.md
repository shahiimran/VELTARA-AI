# Implementation status — 0.3.0-dev (31 December 2026)

## Verification
Commit `7b2667d`, [GitHub Actions run](https://github.com/shahiimran/VELTARA-AI/actions/runs/52967232612):

| Check | Result |
|---|---|
| `:core` unit tests | 29 passed (the provider tests use a local fake server) |
| Android lint (`lintDebug`) | passed (no errors) |
| `assembleDebug` | passed; 16,141,442 bytes, sha256 `9c4c6bc71cada45983461834a4c5475e096d04a4b1314101df8c2c6bfe4e95f6` |
| API 34 emulator | 7 tests passed, listed below |

Emulator tests: open the app's screens; run a task and pause it by typed voice command; with phone control on,
open Android Settings, tap, go back, scroll and go home; type into a text box; ask before pressing "পাঠান";
refuse a password screen; repeat scrolling by itself until a touch on the floating ■ stops it; open a section,
scroll inside it and stop when the app is left.

**Not verified:** a physical phone; Instagram, YouTube, Facebook or any app other than Android Settings and VELTARA;
a real AI provider, including Gemini and a local server; the microphone and speech recognition in any language;
loading real websites; file import/export dialogs; Keystore behaviour across restarts; large fonts, TalkBack and
visual review of the screens (CI screenshots have not been reviewed).

## Phone control (added at the owner's request, outside the original 14 items)
| Feature | State |
|---|---|
| Open app, tap, scroll, back, home, recents, type | Implemented |
| Ask before send/delete/pay-like buttons; refuse money, password, OTP and permission screens | Implemented; recognises them by app name and on-screen words, so it can miss some |
| One command, scroll until stopped | Implemented: default 10 minutes, at most 30; ends on leaving the app, screen off, CAPTCHA or a refused screen |
| Multi-step routines, teach-and-repeat, saved routines, pause/resume of a routine | Not built |
| Speaking "stop" without pressing a button | Not built: there is no background listening. Press ■ or 🎤 |

## Newer plans in the repository
| Plan | Done here | Not done |
|---|---|---|
| `06-AI-AGENT/ONE-COMMAND-RECURRING-TASKS.md` | Part of Phase A/C: command parser, bounded repeat, stop and unexpected-screen rules, live status | Task schema, simulator, timeline, saved routines, Phases B, D, E |
| `07-HYBRID-MOBILE-AI` | Part of V1: chat, voice input, Gemini settings | Local runtime, model download, offline mode without a separate server, Auto/Hybrid routing, cloud consent per item |

## The 14 Phase 1 items
| # | Item | State |
|---|---|---|
| 1 | Dark UI (FLOW palette) | Implemented; appearance not reviewed |
| 2 | Home dashboard | Implemented |
| 3 | Chat | Implemented: streaming, stop, retry, history; needs your provider |
| 4 | Project workspace | Implemented: text files |
| 5 | Task Center | Implemented: persistent; steps are ticked by the user, nothing runs by itself |
| 6 | Settings, provider | Implemented: OpenAI-compatible only (with Gemini and phone-server presets); key encrypted with Android Keystore |
| 7 | Smart Fast / Balanced | Implemented: model choice, instruction and token limit |
| 8 | Push-to-talk | Implemented; untested on a device |
| 9 | Voice navigation | Implemented: fixed vocabulary; parser unit-tested |
| 10 | Browser workspace | Basic: user-driven; page summary after approval; saved sources |
| 11 | Activity and progress | Implemented |
| 12 | Pause / resume / stop | Tasks: all three. AI requests: stop only (a stopped reply cannot be resumed). Browser "Pause AI" stops the request and blocks new ones |
| 13 | Files and artifacts | Implemented: create, edit, delete, import, export, ZIP, save a reply |
| 14 | Implemented vs future | Listed in Settings |

## Known limitations
- No autonomous agent or AI-planned phone or browser actions, built-in offline model, Code Studio, live preview, vision, TTS, memory, SPIDER adapter or background work.
  "Code Studio" opens a screen saying it is not built.
- UI text is mixed Bangla and English and is not localised through resources; Arabic/RTL is not covered.
- Unsaved editor changes are lost when leaving the editor. Deletes cannot be undone.
- App data is one JSON file (chat capped at 500 messages); Android backup is off.
- Debug builds only; each CI build has a different signature, so uninstall before updating.
- The repository plans start at V0.1 (Home, Chat, Settings). Tasks, voice, projects and browser from later
  versions were added because the Phase 1 request asked for them; none of the later release gates are met.
