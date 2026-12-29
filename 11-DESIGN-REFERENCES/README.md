# VELTARA visual design references

These are **original VELTARA concept wireframes in SVG image format**. They are not screenshots of a functioning APK, not the older internet images shown in chat, and not copied from an existing interface. Each file can be opened directly on GitHub and used as an implementation reference. Sample screens, task state, connection state and code are illustrative only.

## Brand and design
![VELTARA brand and palette](08-brand.svg)

- Original angular V glyph concept; candidate identity only, trademark/name availability has not been checked.
- Canvas #101820, surfaces #192631 / #20323E, primary #63E5C3, secondary #B7A7FC, text #EDF8F6, muted #A0B8BF.
- Native system typography with Bengali/Arabic fallback; 16sp normal body text, scalable fonts, strong legibility. Use consistent spacing, sufficiently large touch targets (aim 48dp), accessible color contrast and RTL.
- Visuals should serve navigation or action; avoid decorative HUD clutter. Keep user-visible connection, microphone, preview and task states honest.

## Screens
| Reference | Design |
|---|---|
| [01 — Home dashboard](01-home.svg) | New conversation, voice, project and task cards, provider status |
| [02 — Chat](02-chat.svg) | Text and voice in one thread; approval card and transcript |
| [03 — Coding Studio](03-studio.svg) | Mobile tabs, file names, editor, visual preview and export |
| [04 — Agent control](04-agent.svg) | Step list, proposed diff, approve/reject and stop |
| [05 — Voice session](05-voice.svg) | Explicit recording state, live transcript and stop |
| [06 — Screen vision](06-vision.svg) | Sharing off by default, screenshot option, permission info |
| [07 — Settings and memory](07-settings.svg) | Provider, language, memory, permissions and SPIDER future state |

### Home and conversation
![Home reference](01-home.svg) ![Chat reference](02-chat.svg)

### Coding and task flow
![Coding reference](03-studio.svg) ![Agent reference](04-agent.svg)

### Voice and vision
![Voice reference](05-voice.svg) ![Vision reference](06-vision.svg)

### Settings and brain
![Settings reference](07-settings.svg)

## External architecture inspiration (links only)
- https://github.com/open-webui/open-webui — model UI concepts
- https://github.com/Aider-AI/aider — coding workflow concepts
- https://github.com/continuedev/continue — coding integration concepts
- https://github.com/OpenInterpreter/open-interpreter — tool orchestration concepts
- https://github.com/home-assistant/android — Android architecture inspiration

These are reference links originally discussed, not code included in VELTARA; availability, current license and interfaces have not been independently verified for this planning commit. Check project licenses and applicable terms before reuse. Do not clone the visual identity of any existing product. Original diagrams above were created for this repository; no third-party photos or logos are bundled.
