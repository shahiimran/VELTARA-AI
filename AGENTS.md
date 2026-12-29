# VELTARA implementation handoff

Read README.md and the numbered planning folders before editing. This is a planning-only repository, not source code for an existing app.

When asked to build VELTARA:
1. Read the master plan, all 70 features, APK plan, roadmap, security requirements and visual design references.
2. Implement only the requested version; default to V0.1. Do not present mock features as working.
3. Build an original Android UI using the wireframes as layout guidance, not a copy of another product. Preserve Bengali support and mobile readability.
4. Preserve SPIDER AI Brain as an optional external model adapter. Do not assume its API is available.
5. Use compatible, pinned Gradle/SDK configuration; no fabricated versions, commands or results. Check current official docs for compatibility.
6. Implement scoped project tools and explicit approval; no surveillance, bypass of protective controls or unbounded device actions. Never add credentials to source.
7. Run tests, inspect actual rendered UI if possible, report errors and fixes. Only deliver an APK after a successful build and verified file; report what device testing was possible.
8. Keep changes reviewable, do not touch unrelated files or publish private repo contents. Update docs when implementation diverges.

## Copyable implementation task
"Implement VELTARA V0.1 from this repository's specifications and original design references. Create a native Kotlin/Compose Android project, accessible Home/Chat/Settings, Bengali-friendly conversation UX, configurable authorized backend connection, cancellation, local history and clear offline states. Set up compatible Gradle wrapper and test/build CI. Preserve the documentation. Build a debug APK only if toolchain is available; verify the actual artifact, disclose test and functionality limitations. Do not implement unsafe or unapproved device automation."
