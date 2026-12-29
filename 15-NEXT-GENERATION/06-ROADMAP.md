# 06 — Version roadmap and implementation handoff

This refinement is additive. Keep the existing roadmap's V0.7 GitHub and V0.8 advanced studio goals; new milestones are proposed alongside them. The first implementation request remains V0.1 unless the owner chooses otherwise.

| Stage | Minimum deliverable | Exit gate |
|---|---|---|
| V0.1 Core | Original Home/Chat/Settings, Assistant mode, real authorized provider, local history | Clean build and actual connected chat; offline and cancellation verified |
| V0.2 Live Talk | Push-to-talk, transcript, TTS, opt-in memory | Explicit permission and stop; language/failure/deletion tests |
| V0.3 Builder | Scoped files, proposed diff, basic snapshots, Learning Mode | Review and restore tests; project boundaries verified |
| V0.4 Workspace | Actual isolated website preview, mobile tabs, visual review, ZIP, iterative voice | Three-card site and targeted edit verified; contrast and responsive checks |
| V0.5 Agent | Bounded plan, approvals, status, Command Center, cancel | Denied action, stale approval, cancellation and partial failure tests |
| V0.6 Vision | See & Discuss using user-selected images; optional consented screen share | Share/revoke and region question tests; supported capture only |
| V0.7 Universe | Project isolation, project memory, authorized GitHub integration | Cross-project isolation, delete/export and approved test repo write |
| V0.8 Advanced | Time Machine polish, advanced coding/app source, parallel role pilot | Conflict handling, actual test evidence, restore and concurrency limits |
| V0.9 Brain | Optional SPIDER adapter | Contract tests; live integration only if endpoint exists |
| V1.0 Unified | Verified core release, optional daily briefing | End-to-end, privacy, accessibility, security review and supported device testing |
| V2.0 Extensions | Idea Lab, reviewed capability library | Template and revoke tests; third-party execution deferred without isolation evidence |

## 01. First sprint sequence
1. Confirm toolchain and actual Android SDK compatibility against official docs at implementation time; pin tested versions.
2. Scaffold native app and test/build configuration with no embedded credentials.
3. Implement navigation, design tokens, Bengali/Arabic/RTL-friendly text and local chat persistence.
4. Implement authorized provider interface, cancellation, errors and explicit unavailable state.
5. Verify clean build, tests and real device behavior where available; report unsupported features.
6. Do not start later-stage phone automation or plugins to make an MVP look complete.

## 02. Copyable brief for another developer or AI
Read repository README, AGENTS.md, original numbered planning folders, research where relevant, then this Next Generation section and its boards. Implement only the requested version, preserving existing files and the optional SPIDER boundary. Use original accessible Android UI and tested build tooling. Make every working feature real and mark planned ones clearly. Verify changes and provide an APK only if actually compiled, located and checked; disclose test limitations. Do not share private repository contents outside authorized access.

## 03. No fabricated schedule
Version numbers describe dependencies, not deadlines. Budget, provider, SDK versions and device support remain decisions for implementation.