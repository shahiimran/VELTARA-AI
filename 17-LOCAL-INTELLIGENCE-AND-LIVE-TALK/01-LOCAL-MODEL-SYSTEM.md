# 01 — Local Intelligence and Model Manager

## 1. Numbered capabilities (all proposed)
| ID | Capability | Expected behavior |
|---|---|---|
| LI-01 | Local Brain | On-device licensed model inference, no network required once installed if supported. |
| LI-02 | Device compatibility | Check ABI, available memory, storage, runtime and capabilities before import/load. |
| LI-03 | Model catalog | User-visible model card, source, version, license, size, context and tested device status. |
| LI-04 | Download manager | Explicitly initiated download with real byte progress, pause/resume and cancel if supported. |
| LI-05 | Import | Android document picker for compatible model file; copy into app-private storage if necessary. |
| LI-06 | Integrity | Validate file format, size, source metadata, checksum when published; reject corrupt/untrusted files. |
| LI-07 | Load/unload | Single heavyweight model active initially; visible loading, warm, stopping and failed states. |
| LI-08 | Profiles | Model, context, threads, generation limits and supported settings per profile. |
| LI-09 | Storage control | Model sizes and disk availability; explicit confirmation of deletion; keep conversations independent. |
| LI-10 | Performance lab | Record actual load time, first useful token latency, generation rate, memory, battery and thermal observations. |
| LI-11 | Chat | Bengali-first conversational model; test real output and Unicode rendering. |
| LI-12 | Coding | Small snippets, code explanation, scoped patch proposals; no unrestricted execution. |
| LI-13 | Reasoning | More deliberate bounded response workflow when supported, not a promise of frontier quality. |
| LI-14 | Vision | Optional compatible image model; user-selected frames only, unsupported state otherwise. |
| LI-15 | Retrieval | Local searchable notes, project documents and optional embeddings. |
| LI-16 | Speech recognition | Local ASR candidate; supported language packs and offline availability explicitly checked. |
| LI-17 | Speech synthesis | Local TTS candidate, listen/stop and language availability. |
| LI-18 | Router | Local Only, Online Only, Hybrid Smart, Ask Before Switching. |
| LI-19 | Local memory | Project scope, opt-in durable personal facts, review/edit/delete/export. |
| LI-20 | SPIDER adapter | Optional independent interface; unavailable until verified. |
| LI-21 | Resource governor | Low-memory, configurable context, thermal/battery awareness, unload idle models. |
| LI-22 | Diagnostics | Truthful provider capability, error and model status; no secrets in logs. |
| LI-23 | Offline workspace | Local notes, editor, drafts, task management and owned static preview independent of model. |
| LI-24 | Fallback control | Clear missing model/no network states; never silently upload local context. |
| LI-25 | Safe local agent | Local model proposes structured actions; separate permission checks and exact approvals. |

## 2. Runtime evaluation
Candidate technologies, not verified compatibility claims:
- llama.cpp with a documented Android-compatible native integration and GGUF files: first text-model proof candidate.
- MLC LLM: alternative acceleration/runtime candidate; compare actual supported model formats and device behavior.
- MediaPipe LLM Inference: evaluate supported model and Android APIs as documented at implementation time.
- ONNX Runtime: future task-specific inference (e.g. embeddings or speech) where an appropriate compatible model exists.

No model weight files are included. Review official documentation, supported model format, ABI, SDK, model and runtime licenses before choosing. Avoid bundling multiple runtimes in the first APK. Use a small interface; add one working runtime and benchmark it before adding alternatives. Do not assume mobile GPU acceleration or interchangeable model formats.

## 3. Model tiers
| Tier | Candidate experiment | Intended use |
|---|---|---|
| Small start | Approx. 0.5–1B parameter quantized text model, if compatible | Simple chat, summaries, intent experiments |
| Optional next | Approx. 1–3B parameter quantized text model, subject to device tests | Improved code explanation and chat |
| Specialized | Separate small embeddings, ASR or TTS model | Retrieval and voice |
| Advanced | Larger or multimodal model only after resource proof | Vision or more complex tasks |

These sizes are starting experiment ranges, not memory/speed predictions. Quantization, context/KV cache, runtime overhead, shared system memory and thermals affect feasibility. Do not promise that a given size or architecture works on the Moto G96. Test one at a time; report Bengali, English, Banglish and optional Arabic quality separately.

## 4. Model lifecycle
Absent → Downloading/Importing → Validating → Installed → Loading → Ready → Generating → Ready → Unloading. Interrupted, low-memory, incompatible, corrupt, failed and cancelled are explicit alternate states. Verify an import before activation. Recheck resource limits at load and generation, cancel promptly, close native resources and avoid duplicate downloads. A partial file is never shown as a ready model.

## 5. Storage and network
A model manifest stores id, architecture, format, quantization, source, license, version, checksum, local size, supported modalities, verified runtime and benchmark references. Avoid broad file permissions. Resume only if the server supports a safe validated range; otherwise explain restart. Use user-selected source and allowed licensed content; no unreviewed plugin execution or arbitrary scripts. Model files and personal data stay out of GitHub; publish only safe metadata and test summaries.
