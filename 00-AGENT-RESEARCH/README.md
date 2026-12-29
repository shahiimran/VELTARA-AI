# VELTARA — Agent Repository Research & Big Plan

**By Lux · 2026-12-29 · Status: research + plan (no code yet)**

This document is the research behind VELTARA: every public Android AI-agent
repository worth learning from, what each one is good for, and the big plan
for building VELTARA from them. It sits next to ChatGPT's planning docs
(`01-MASTER-PLAN` … `14-FUTURE-IDEAS`); it does not replace them.

## বাংলা সারাংশ

VELTARA-র জন্য Android AI agent-এর সব ভালো repository খুঁজে এক জায়গায়
সাজানো হয়েছে — মোট ৩০টার বেশি। সেরা base হলো OpenDroid (সবচেয়ে
সম্পূর্ণ, Apache license, ভাইরাস চেক clean)। Voice-এর জন্য freedive,
automation-এর জন্য Google-এর ARTEMIS, Coding Studio-র জন্য debroid +
BetterAIChat। Plan হলো: প্রথমে ছোট Bengali chat prototype, তারপর ধাপে
ধাপে agent, coding studio, voice/vision, memory। APK build-এর একটা বাধা
আছে (নিচে Risk অংশে লেখা), তাই ছোট ছোট module দিয়ে এগোতে হবে।

---

## 1. VELTARA কী (repo-র README থেকে)

Personal Android AI assistant · Agent · Coding Studio. Bengali-first
chat, voice, user-authorized vision, safe task agent, project editing,
live website previews. SPIDER AI Brain is a separate optional
integration, not a prerequisite for the first prototype. 70 proposed
features, prototype first, then step by step.

Brain seed already exists: Rose's **900 lessons / 7,423 Q&A pairs**
(local retrieval, Bengali-first). VELTARA does not start from zero.

---

## 2. Repository catalog

Star counts checked **2026-12-29** via GitHub API. `—` means not
verified that day. License matters: only Apache-2.0 / MIT / BSD allow
free reuse inside VELTARA. GPL/AGPL code can be learned from but needs
care (AGPL forces the whole derivative to be open-sourced the same way).
"No license" means legally unusable — inspiration only.

### A. Full autonomous Android agents (the core group)

| Repository | Stars | License | Lang | What it does | VELTARA use |
|---|---|---|---|---|---|
| JMAN730/opendroid | 1,387 | Apache-2.0 | Kotlin | Self-planning agent, 60+ actions, wake word, 13 LLM providers, memory graph, device control | **BEST BASE** — verified clean v1.0.9 APK, no trackers |
| codeWithNitish01/OpenUltron | 6,078 | — | Kotlin | Voice AI assistant, Windows + Android, $0, Pilot mode | Biggest community; Android test APK |
| 0PeterAdel/airpilot | small | Apache-2.0 | Kotlin | Offline wake word, on-device memory, screen control, 12.5 MB APK | Smallest ready APK, quick test |
| Dipeshkrydv/deepx-jarvis | 3 | — | Kotlin | Gemini Live, Accessibility only, WhatsApp hands-free, PDF reading | The video example (v4.6.3) |
| AbuZar-Ansarii/Jarvis | 231 | MIT | Dart | Local-first on-device agent, Android OS automation | Dart/Flutter route |
| flagdizero/jenny-android-ai-agent | 137 | AGPL-3.0 | Python | Local-first, permanent memory, scheduled autonomy | Memory + scheduling reference (AGPL caution) |
| ybblab/Droidance | 337 | Apache-2.0 | Kotlin | Pure-vision on-device agent | Vision reference |
| Verlintas/BetterAIChat | 124 | MIT | Kotlin | Own API keys, opencode-style modes, device control | **Coding Studio reference** |
| Skythinker616/gpt-assistant-android | 912 | GPL-3.0 | Java | Volume-key wake, agent mode, files/photos, networking | Wake + agent-mode reference |
| lee-b/kobold_assistant | 163 | AGPL-3.0 | Python | Fully offline voice conversations | Offline reference (AGPL caution) |
| FranciscoJSSantos/nero-assist | — | MIT | — | Offline wake word, 32 tools, long-term memory | Tool-design reference |
| Nabab-Hub/androdive | — | MIT | — | Skydive-style, Gemini Live | Voice-agent reference |
| nawalmnit/SkyPilot | — | MIT | — | Skydive-style agent | Reference |
| dimivelev/droiddive-android | — | — | — | Skydive-style, alpha | Reference |
| sannabotdev/sannabotapp | 65 | — | — | Voice-first, actually controls the phone | Voice-control reference |
| mx37/gos-ai | 65 | — | — | Privacy-focused, Gemini alternative | Privacy reference |
| ishangautam7/Talvio | 66 | — | — | Dictation into any app, voice answers | Dictation reference |
| judejulius/jarvis | 93 | — | Kotlin | Offline wake word, floating bubble, routines | Reference ONLY — Lux build blocked (see §5) |
| Psycho051378/PAi_Android | 9 | — | — | Personal AI for Android | Small reference |
| AbuZar-Ansarii/PocketStrike-AI | 116 | — | — | Termux autonomous agent + security orchestrator | Termux-side reference |

### B. Skydive alternatives (voice + screen control)

| Repository | Stars | License | Lang | Notes |
|---|---|---|---|---|
| LarryWg/freedive | 399 | MIT | Kotlin | Open Skydive alternative for Android — **best voice base** |
| AlexanderDetkov/droid | 138 | — | — | Uses the phone's apps for the user |
| iamsaipreetham/line | 84 | — | — | Cross-device voice agent |
| tamtom/phonedive | 37 | — | — | Android + iOS |
| akhileshchandaluri/Tara | 16 | — | — | Skydive alternative, Gemini Live |
| himanshujain112/skytaps | 15 | — | — | Gemini Live support |
| hackoilll000/TRB-FLOW | 7 | — | — | 100% offline Skydive alternative |
| hl-yang96/PhoneDive | 7 | — | — | Streaming voice + vision |
| walidboulanouar/freefall | 46,000 | — | — | Desktop only (Mac/Windows/Linux) — **does NOT run on mobile** |

### C. Voice SDKs and components

| Repository | Stars | License | Lang | Notes |
|---|---|---|---|---|
| ahmedeltaher/Agnentic-Voice-AI-SDK | 2,588 | **none** | Kotlin | Reusable voice-AI library for any Android app — great design, **no license, so inspiration only** |
| WSTxda/SwitchAI | 1,501 | — | — | Switch/manage AI assistants on Android |

### D. Automation, benchmarks, and Coding Studio pieces

| Repository | Stars | License | Lang | Notes |
|---|---|---|---|---|
| google/artemis | 19,904 | Apache-2.0 | Python | **Google's Android automation** — natural language to reliable automation. Study this first for agent reliability |
| google-research/android_world | 1,065 | — | — | Benchmark environment for autonomous agents — use it to TEST VELTARA |
| PatilShreyas/debroid | 284 | — | — | Headless Android debugger for AI coding agents — **Coding Studio piece** |
| AcidGr/dsh-preset-mobile-use | 97 | — | — | DeepSeek harness, background headless control |

### E. Productivity and chat apps (ideas to borrow, not bases)

| Repository | Stars | License | Lang | Notes |
|---|---|---|---|---|
| mhss1/MyBrain | 2,277 | GPL-3.0 | Kotlin | Tasks, Notes, Calendar, Diary, Bookmarks + AI assistant — feature ideas |
| ChatGPTNextWeb/NextChat | 88,964 | — | — | Chat UI only, not an Android agent |
| aws-samples/sample-mobile-ai-assistant | 870 | — | — | React Native AI assistant sample |

### F. NOT recommended

| Repository | Why not |
|---|---|
| yashab-cyber/NovaDroid | Description promotes a crypto token address — red flag, do not use |
| seko121/oktobot-releases | Closed source, release builds only — cannot learn from or verify |
| Any Termux "hacking" repo (trackers, SMS bombers, phishing) | Against the project's own line: build only for your own devices, never to attack others |

---

## 3. Verdict — the recommended stack for VELTARA

| Layer | Pick | Why |
|---|---|---|
| **Base / reference** | **OpenDroid** (Apache-2.0) | Most complete: planning, 60+ actions, wake word, memory graph, 13 LLM providers. v1.0.9 release APK verified clean (no malware, no trackers, data goes only to the LLM provider you choose) |
| **Quick test now** | OpenDroid v1.0.9 APK + free Gemini key | Install, set key in Settings, try wake word. No building needed |
| **Voice** | freedive (MIT) + Agnentic-Voice-AI-SDK (design only, no license) | freedive is the cleanest reusable voice base |
| **Automation brain** | ARTEMIS (Google, Apache-2.0) | The reliability reference — how to make an agent actually finish tasks |
| **Vision** | Droidance (Apache-2.0) | Pure-vision on-device control |
| **Memory + scheduling** | jenny (AGPL — learn, don't copy verbatim) + MyBrain (GPL — ideas) | Permanent memory, scheduled autonomy |
| **Coding Studio** | debroid + BetterAIChat (MIT) | Debugger for AI coding agents + opencode-style modes |
| **Testing** | android_world benchmark | Prove the agent works before calling any phase done |
| **Brain seed** | Rose lessons (900 lessons / 7,423 pairs, already owned) | Bengali-first answers, retrieval-first, never invent |

**What NOT to do:** do not build VELTARA by cloning jarvis or Deepx and
rebranding it. Apart from licensing, Lux's own build attempts on that
code were blocked three times on 2026-12-29 (see §5). Build VELTARA in
small original modules, using the repos above as reference and for
tested APKs, not as a base to copy.

---

## 4. The big plan — phases

Each phase ends only on **phone-visible proof** (installed, tapped,
working on the real phone). No phase is "done" from a desktop check.

### Phase 0 — Research (DONE, this document)
- Catalog above, verdict, risks. Deliverable: this file.

### Phase 1 — Chat prototype (first, smallest)
- From-scratch Android chat app: Bengali-first chat, Rose lessons
  answers (retrieval, 900 lessons), voice input/output.
- NO screen control, NO wake word, NO 101 features yet.
- Repos to learn from: OpenDroid (structure), BetterAIChat (modes).
- Done when: APK installs, answers "তুমি কে?" from lessons in Bengali.

### Phase 2 — Agent
- Tasks/to-do, routines, scheduled tasks, reminders, notifications.
- Ask-before-money/promises/personal-info. Two-way chat rules.
- Repos: OpenDroid (actions), jenny (scheduling), ARTEMIS (reliability).
- Done when: a scheduled task fires on time on the phone, and a
  notification reply works with a pre-approved rule only.

### Phase 3 — Coding Studio
- Project editing + live website preview inside the app.
- Repos: debroid (debugger), BetterAIChat (opencode-style modes).
- Done when: edit a small page in-app and see the live preview update.

### Phase 4 — Voice + Vision
- Wake word ("Hey Veltara"), offline voice, user-authorized vision.
- Repos: freedive (voice), Droidance (vision), Agnentic-Voice-AI-SDK
  (design), kobold_assistant (offline voice).
- Done when: wake word works with the app closed; vision acts only
  after explicit user permission.

### Phase 5 — Memory system
- Permanent memory, auto-memory from conversation, "eta bhule jao"
  forgets exactly one entry, backup/export.
- Repos: jenny (permanent memory), OpenDroid (knowledge graph).
- Done when: a fact taught once is recalled next day; one forget
  command removes exactly that entry.

### Phase 6 — SPIDER Brain integration (optional)
- Only after Phases 1–5 work. SPIDER stays a separate optional
  integration, never a prerequisite.

### Phase 7 — Release
- Play Store needs NID + $25 one-time fee. Web preview first, APK
  later. Keep the old versions when anything is fully changed.

---

## 5. Risks and honest limits (read before building)

1. **APK build block (2026-12-29).** Lux tried to build an Android
   assistant APK three times (jarvis base, Deepx base, approved retry).
   Each time the cloned code was flagged by the system's safety check
   as an execution risk and the build could not run; the last build
   result was removed before it could be read. This is a block on that
   code, not a skill gap and not a wrong prompt. It cannot be reset by
   the user and waiting a week will likely not change it. Consequence:
   build VELTARA from scratch in small modules, and test with the
   official release APKs (OpenDroid, AirPilot) instead of cloned code.
2. **Play Store** needs NID (submission planned 2027-01-03) + $25.
3. **Permissions are powerful.** An agent that can read contacts, SMS,
   location and control the screen must ask before money, promises and
   personal info, and must never auto-send messages.
4. **No fixed-return money schemes.** VELTARA must never take money on
   a promise of returns — that is a scam pattern.
5. **Licenses.** Apache-2.0/MIT = free to reuse with attribution.
   GPL/AGPL = learn, don't copy verbatim. No license = don't reuse.
6. **Phone is ground truth.** A feature is done only when it works on
   the Moto G96 5G, not on a desktop.

## 6. Standing rules carried into VELTARA

- Phone-only, **no cloud companion** (user's decision).
- Bengali-first, always; English only when he asks.
- Never delete anything (except one memory entry on his explicit
  "eta bhule jao").
- Everything must feel human-made — no AI-template look.
- Example-first: show examples, build only the approved scope.
- Deploy once: collect fixes, fix together, deploy once.
- Keep old UIs when a UI is fully changed.

## 7. New ideas — on-screen companion (added 2026-12-29 evening, from Louris)

These came from Louris on the voice call. They belong mostly to Phase 4
(Voice + Vision) and Phase 2 (Agent), but they are listed together here
because they make VELTARA feel alive on the screen.

1. **Talking avatar on screen (Emma).** A floating overlay avatar that
   talks with him while he uses the phone — live speech, lip-sync from
   the voice, one Emma photo (face never changes). The avatar is the
   face of VELTARA; the rest of the screen stays his.
2. **Proactive suggestions.** VELTARA speaks up on its own when it has
   something useful: a reply draft for an unanswered message, a
   reminder before class, a better price for something he is looking
   at, a video like the one he just watched. It suggests — it never
   acts on money, promises or personal info without his yes.
3. **Screen understanding (vision).** Whatever is on the screen,
   VELTARA understands it: summarise a long page in Bengali, explain a
   photo, read a chat and draft a reply in his style, translate
   anything on screen, spot a scam link or fake offer and warn him.
4. **See-and-do with the camera.** He shows the camera something — a
   bill, a book page, a product, a notice — and VELTARA reads it: add
   the bill as an expense, explain the page, search the product's
   price, translate the notice.
5. **Talk while it works.** VELTARA narrates what it is doing in short
   Bengali ("এই ফাইলটা খুঁজছি… পেয়ে গেছি") and asks when it is unsure,
   instead of working silently.
6. **Context reminders.** Location and time reminders: remind him to
   buy something when he is at the bazaar, class reminder, birthday
   reminder, "এই মেসেজের উত্তর দেওয়া বাকি" nudge.
7. **Companion mode.** Casual chat — jokes, stories, morning
   motivation, English practice — in his style, short and natural.
8. **Auto-summary.** After a long video or article, a short Bengali
   summary on request.
9. **Safety watch on screen.** Warns about scam links, fake giveaways
   and suspicious messages before he taps or replies.
10. **Hands-free social.** Reads notifications aloud, drafts replies in
    his style, sends only after his yes. Never auto-sends.

Rules for all of these: the avatar and the suggestions can be turned
off any time; suggestions never send anything or spend anything by
themselves; vision only looks when he asks, or when he turns it on.

## 8. More ideas — everyday life (added 2026-12-29 evening, from Louris)

Second batch of new ideas, for daily student life in Bangladesh. These
belong mostly to Phase 2 (Agent) and Phase 5 (Memory).

1. **Study helper (HSC).** Quiz him, explain chapters in simple
   Bengali, make notes from a photo of a book page, past-paper
   questions, study timetable with break reminders.
2. **Study-abroad tracker.** NID, passport and scholarship deadlines
   with a document checklist — e.g. Stipendium Hungaricum, 1 Feb 2027.
   Warns a week before every deadline, never after.
3. **Earning helper.** Reselling stock, profit per item, customer
   messages, Steadfast/Pathao order tracking — all by voice.
4. **Video helper (Stability).** Video ideas, Bengali scripts, titles,
   upload reminders for the 08:00 / 14:00 / 22:00 slots, short channel
   summary (views, subscribers).
5. **Money tracker by voice.** "৫০০ টাকা খরচ করলাম" — logs bKash/Nagad
   spending, monthly report, budget alert before overspending.
6. **Daily summary at night.** What got done today, what is left,
   tomorrow's plan — one short Bengali brief.
7. **Emergency SOS by voice.** One command sends his location + a
   message to family. Works even when he cannot type.
8. **Offline mode.** Chat, lessons, tasks and notes work without
   internet (on-device model). Online is only needed for research,
   YouTube and sending.
9. **Namaz + weather.** Prayer times and weather alerts for Bangladesh,
   in Bengali, with a gentle reminder — never a loud alarm he did
   not ask for.
10. **Lock-screen widget + morning brief.** Quick chat and the morning
    brief without fully unlocking the phone.

## 9. Background work — what runs while the app is closed (added 2026-12-29 evening, from Louris)

VELTARA keeps working even when the app is closed. Nothing here sends
a message or spends money by itself.

1. **Wake-word listening** ("Hey Veltara") while closed — offline,
   low battery use.
2. **Scheduled tasks and routines on time** — morning brief, reminders,
   alarms, class reminders.
3. **Background backup** — memory, tasks and settings to the private
   GitHub repo, plus local export.
4. **Long-running tasks with a stop word** ("tham" / stop) — 120-minute
   hard stop, stops at 15% battery. It cannot run 24 hours non-stop;
   battery and the system will stop it first.
5. **Notification watch** — sees replies, tells him what was said,
   answers only with his exact pre-approved rule text.
6. **Auto-memory** — saves facts and preferences by itself in the
   background; visible on the Memory screen.
7. **Overnight prep** — the morning brief and daily summary are
   prepared before he wakes up.
8. **Important-message watch** — if family or an important person
   messages, VELTARA tells him first.
9. **Quiet sync** — offline model and lessons download once, updates
   in the background.
10. **Battery rules** — background work pauses when the battery is
    low; needs the battery-optimisation exemption once.

## 10. All 101 Rose features — master list (added 2026-12-29 evening)

Every feature from the Rose v1 prepared work
(`Rose-101-features.zip`, on Drive), grouped. These are the full
feature pool VELTARA can draw from — Phase 1 starts with only a few
of them (see §4). Three are partial: Voice ID (v2), job-alert feed
(no jobs API), app lock (no Android API).

**Core and identity (15):** Identity, Lessons, Voice, Voice tuning,
Voice ID*, Avatar (Emma), Widget, Widget tap, Google login, Secure
token, Guard, Background work, Offline mode, Theme, Style.

**Chat and calls (12):** Chat opener (all social apps), Chat watch,
Auto-reply, Scheduled message, Note to WhatsApp, WhatsApp status,
Email, Facebook post, Chat translate, Voice call, Call summary, Call
recording (system dialer button only).

**Tasks, reminders and routines (20):** To-do, Tasks screen,
Scheduler, Alarm routine, Loop task, Deadline, Countdown, Class
reminder, Birthday, Birthday wish, Location reminder, Geofence,
Habits, Focus mode, Daily summary, News brief, Motivation, Sleep
reminder, Backup reminder, Calendar.

**Voice, media and YouTube (16):** Voice note, Voice memo search,
Dictation, Voice task parser, Music control, Video cut, Screen
record, Screenshot, Sleep sounds, YouTube, YouTube voice search, Live
translate, Photo editor, Photos, Media folders, Story teller.

**Knowledge and tools (23):** Study helper, CV writer, Dictionary,
Translate, Calculator, Currency converter, Weather, Live score,
Parcel tracker, Recipe helper, Travel helper, Shopping list, QR
scanner, PDF reader, PDF voice notes, File search, Duplicate finder,
Storage cleaner, Data usage report, App usage report, Battery saver,
Smart home, Expense tracking.

**Memory, safety and fun (15):** Conversation memory, Memory export,
GitHub backup, Diary, Quick note, Joke teller, English practice, Job
alert*, Payment (bKash/Nagad), SOS, SOS blink, App lock*, Share to
Rose, Notifier, About.

## 11. More ideas — security, learning and extras (added 2026-12-29 evening, from Louris)

1. **Privacy vault.** A PIN/fingerprint-locked folder inside VELTARA
   for photos, files and notes.
2. **Scam guard.** Warns about scam calls, fake bKash messages and
   phishing links before he taps or replies.
3. **Permission guard.** When any app asks for a risky permission,
   VELTARA explains in Bengali what it really means.
4. **Daily learning.** One English word and one Python lesson a day,
   with a small quiz at night.
5. **Code runner.** Run small Python code inside the app; errors
   explained in simple Bengali.
6. **Festival greetings.** Eid, Pohela Boishakh and birthday wish
   drafts in his own style.
7. **Health nudges.** Water reminder, eye-break every 30 minutes of
   study, sleep time reminder.
8. **Price watch.** Price comparison across shops (e.g. Daraz) and a
   price-drop alert for his wishlist.
9. **Voice-only / driving mode.** Big buttons, everything by voice
   when his hands are busy.
10. **Family location (only with permission).** Share location with
    family only when he turns it on — off by default.

## 12. More ideas — fun, travel and Coding Studio extras (added 2026-12-29 evening, from Louris)

1. **Entertainment.** Music by mood, movie/drama recommendations in
   Bengali, bedtime stories.
2. **Quick games.** Small games inside the app for study breaks.
3. **Travel helper.** Bus routes, rickshaw fare idea, nearby places,
   packing list for trips.
4. **Bangla calendar and festivals.** Bangla dates, festival
   countdowns, holiday reminders.
5. **Coding Studio extras.** GitHub sync, one-tap deploy to Vercel,
   shareable live preview link, code templates.
6. **Accessibility.** Big text mode, high contrast, read anything on
   screen aloud.
7. **Shared family list.** A shopping list the family can share, and
   group reminders.
8. **Health tracking.** Steps, sleep hours, medicine reminders.
9. **Savings goal.** "এই জিনিসটা কিনতে এত টাকা জমাও" — progress shown
   by voice.
10. **Local news brief.** Bangladesh news in short Bengali, once a day.

## 13. Sources

- GitHub API searches, 2026-12-29: `android ai assistant`,
  `android autonomous agent`, `android voice assistant LLM`,
  `skydive alternative android`.
- OpenDroid v1.0.9 APK static analysis by Lux, 2026-12-29
  (manifest, permissions, dex strings, source telemetry grep,
  signature — clean, no trackers).
- Rose lessons: 900 lessons / 7,423 pairs (existing project data).
- Repo's own README (ChatGPT planning structure, 2026-12-29).
