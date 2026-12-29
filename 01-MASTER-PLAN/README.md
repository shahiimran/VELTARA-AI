# VELTARA — Master product specification

## Mission
Build a mobile-first assistant, coding workspace, and user-controlled agent in one native Android application. VELTARA is a proposed original product; do not reproduce any proprietary assistant interface. Use SPIDER AI Brain as a separate future service through an adapter, preserving its identity.

## North-star interaction
1. The user speaks or types in Bengali, English or Arabic.
2. VELTARA displays the live transcript and responds in the chat; optionally reads the response aloud.
3. The user asks for an original website, e.g. a dark gaming showcase with three cards.
4. The agent proposes a plan, shows visible actions and creates files within the selected project after approval.
5. The studio renders an isolated local HTML preview, showing code and preview together or in mobile tabs.
6. A follow-up voice request such as "make the second card blue" modifies only the intended files; display a reviewable diff and refreshed preview after approval.
7. Offer project export ZIP. APK build support is a separate build pipeline, not synonymous with website preview.

## Requirements and scope
- Android-first, portrait layout, responsive landscape where useful; works for a user developing from a phone rather than requiring a desktop.
- Bengali default, English and Arabic according to user preference. Test Unicode rendering and RTL.
- All 70 features are proposed, not implemented; each is subject to device/platform/model capabilities.
- Start with real text chat plus local conversation state. Add voice, then safe project file tools and web preview.
- AI model provider is configurable; no claim that VELTARA trains its own foundation model, accesses any screen or builds APKs unless actually available and tested.
- All features must clearly distinguish preview/demo, offline capability, connected provider, planned and implemented states.

## Functional experience
- Home: recent conversations/projects and connection status.
- Chat: streaming answers; text input remains usable during voice session; transcripts and response cards.
- Studio: files, code, diff, preview, activity.
- Agent: plan, approval, execution state, pause/cancel, outcome.
- Voice/Vision: explicit start/stop, permission and sharing status.
- Settings: provider, language, privacy, memory, storage and diagnostics.
- Use the original visual reference board in [design references](../11-DESIGN-REFERENCES/README.md).

## Definition of done
A feature is considered shipped only when it has a concrete implementation, a repeatable test, observable outcome and a clear failure behavior. Prioritize a working MVP over a large nonfunctional UI. See [roadmap](../12-DEVELOPMENT-ROADMAP/README.md).

## Non-goals
Unrestricted control of Android, background surveillance, silent screen capture, bypassing OS/parental/account restrictions, unrestricted terminal execution, unapproved purchases or sending messages, autonomous installation or arbitrary remote code execution. A local model is optional; model training from scratch is a distinct research effort. Never store embedded API secrets in an APK or repository.
