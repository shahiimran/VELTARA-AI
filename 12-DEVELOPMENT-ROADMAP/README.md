# Development roadmap

| Release | Minimum deliverable | Gate to exit |
|---|---|---|
| V0.1 | Home, chat, provider config, local history | Clean debug build, actual chat with authorized test provider, offline/error UX |
| V0.2 | Voice, transcript, TTS, opt-in memory | Permission refusal handled, Bengali text/voice tested, memory delete verified |
| V0.3 | Coding, workspace, file manager, diff | Scoped edits/approval/restore pass tests |
| V0.4 | Website builder, isolated live preview, ZIP | Three-card demo site, approved visual change and export verified |
| V0.5 | Task planner, execution, progress, stop | Agent steps and approval/cancellation tests |
| V0.6 | User-authorized screenshot/vision | Explicit share permissions, stop and privacy tests |
| V0.7 | GitHub authorized integration | Read + approved safe write to test repo, no unrelated modification |
| V0.8 | Advanced editor, knowledge notes, app source generation | Review/test/export; build artifact only if real SDK build succeeds |
| V0.9 | Optional SPIDER Brain adapter | Contract and integration tests against real endpoint if available |
| V1.0 | Integrated verified release | End-to-end testing, security and privacy review, usable mobile layout |

No deadlines or budgets are guessed. Prioritize V0.1; future features may be deferred when unsupported. Test each version on a real supported device and a clean build. Track bugs, acceptance evidence, limitations and version changes. Future research features are not V1.0 release blockers.

## First implementation backlog (ordered)
1. Confirm Android build toolchain and supported device/API levels.
2. Scaffold minimal native app and tokens; add CI debug build with lint/tests.
3. Chat local state and navigation, accessible Bengali-friendly input.
4. Backend health + mock tests + actual configured provider adapter.
5. Streaming UI, local records, offline/cancel/error handling.
6. Document run/build/testing; deliver verified debug APK when build tooling available.
