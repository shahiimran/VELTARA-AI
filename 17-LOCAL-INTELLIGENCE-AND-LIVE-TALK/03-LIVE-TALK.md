# 03 — Live Talk, conversation and voice movement

Live Talk is a user-started conversation with VELTARA inside the application, not a phone call or call recorder. Audio and work can coexist without claiming unsupported full-duplex streaming.

## 1. Detailed capability list
| ID | Capability | Target behavior |
|---|---|---|
| LT-01 | Full-screen Voice | Start/end conversation with visible microphone state. |
| LT-02 | Animated signal | Original layered violet/cyan wave-and-ring identity reflects real session events. |
| LT-03 | Live captions | Separate partial transcript, final user words and AI reply. |
| LT-04 | Push-to-talk | Default safe first version; release sends or reviews according to preference. |
| LT-05 | Hands-free | Optional explicit active in-app voice session; visible status, easy mute/stop, no hidden background listening. |
| LT-06 | Interrupt AI | Stop speech playback and handle new input; supported barge-in is a later tested feature. |
| LT-07 | Mute/unmute | Change actual microphone acquisition; show muted state. |
| LT-08 | Camera | Off by default; user explicitly opens and selects shared frames. |
| LT-09 | Screen share | Off by default; supported system consent and visible stop, no secure-screen bypass. |
| LT-10 | Mini signal | Compact in-app call bar when navigating to a VELTARA tool; no system-wide stealth overlay. |
| LT-11 | Task card | Real task name, step counts, state and stop control. |
| LT-12 | Provider switch | Local / authorized online / optional SPIDER selection, turn boundary, context disclosure; don't silently reroute. |
| LT-13 | Call summary | User-reviewable transcript summary, optional notes or draft tasks; no automatic sensitive memory. |
| LT-14 | Voice movement | First-party app routes and safe scoped commands. |
| LT-15 | Voice editing | Identify owned preview element, propose patch and visual diff. |
| LT-16 | Text alternative | Type during call, edit transcripts, captions-only mode. |
| LT-17 | Narrate progress | Short actual milestones, optional and interruptible. |
| LT-18 | Session recovery | On disconnect, show offline/error, stop stale streams, retry only on user request or safe bounded policy. |
| LT-19 | Local ASR/TTS | Verified language and offline capability; no false offline state. |
| LT-20 | Audio controls | Device speaker/headset when OS allows, volume via system, stop playback and recording independently. |

## 2. Session lifecycle
Idle → Connecting → Listening → Transcribing → Understanding → Responding → Speaking → Listening. Muted, Working, Browsing, Sharing, Offline, Error and Ended are orthogonal status/exit states; can be shown together without implying recording. Use real observable states, not private model reasoning. Display “Preparing response” rather than an invented account of internal thoughts. Actual task work can continue only while authorized, supported and cancellable.

## 3. Voice commands
| Utterance | Result |
|---|---|
| “Task Center খোলো” | Open first-party Tasks screen. |
| “Coding Studio-তে যাও” | Open active project's Code panel. |
| “Browser workspace খোলো” | Open permitted first-party browser workspace. |
| “Home-এ ফিরে যাও” | Navigate Home; keep visible mini call state only if session active. |
| “দ্বিতীয় card দেখাও” | Resolve target in selected owned preview, ask if ambiguous. |
| “Background কালো করো” | Stage proposed scoped change; show diff and actual preview when available. |
| “এই কাজ pause করো” | Pause task; show true state. |
| “সব বন্ধ করো” | Stop active listening/playback/sharing and cancel selected running work as clearly requested. |
| “আগের version দেখাও” | Open checkpoint comparison; restoring needs review. |
| “Local Model ব্যবহার করো” | Switch only if installed/ready, at safe turn boundary; disclose failure. |

Every command has a touch/text alternative. Multilingual Bengali, English, Banglish and optional Arabic recognition require separate device tests. No arbitrary Android app control, password/OTP collection, protected-content access, access to age-restricted services or bypass of parental/system/account controls. Important effects require visible scope-specific confirmation, not just uncertain recognition.

## 4. Conversation timing
Show immediate local UI response when input begins; progressive transcript and streamed actual response where supported. A short progress message is not proof a task succeeded. Track latency using timestamps, tune only after real benchmarks. Prevent TTS feedback from becoming a new command; begin with half-duplex push-to-talk, then evaluate echo cancellation and barge-in on-device. If unavailable, keep separate speak/listen buttons. Stop must release microphone and TTS resources and cancel pending turn as appropriate.

## 5. Consent and history
Mic starts only after deliberate action and permission. Camera/Screen share are separate, explicit grants; keep status indicators and stop independent. After End, release all active capture/playback resources, show summary only from actual conversation and allow save/discard. No default raw recordings, passive monitoring, covert capture, hidden auto-replies or external effects.
