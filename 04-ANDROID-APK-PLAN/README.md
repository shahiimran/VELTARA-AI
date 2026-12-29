# Native Android APK implementation and build plan

This is a plan, not an APK or build-ready source repository.

## Prototype V0.1
- Kotlin/Compose single-activity app: Home, Chat, Settings; disabled or explicitly planned tabs for Agent and Studio.
- Text messaging with configurable HTTPS backend URL and model connection indicator.
- Local conversation persistence, copy response, cancel streaming.
- No unnecessary permission requests. No API keys in source, Gradle files or compiled app.
- Bengali text, scalable fonts, keyboard insets, contrast and touch target checks.
- Clearly distinguish connected backend mode from mock/demo data.

## Later additions
V0.2 voice input/TTS and memory. V0.3 project editor. V0.4 isolated web preview. V0.5 agent task and approvals. V0.6 screen vision. V0.7 GitHub authorized integration. V0.8 advanced studio/build handoff. V0.9 SPIDER integration. V1.0 validation.

## Build workflow, once source exists
1. Choose supported versions of Android Gradle Plugin, Gradle wrapper, Kotlin, Compose, JDK and SDK using official compatibility documentation at implementation time. Pin them and record tested configuration.
2. Implement minimal app with build files, AndroidManifest, source, resources and unit tests. Include gradlew and wrapper.
3. Run `./gradlew testDebugUnitTest lintDebug assembleDebug` on a configured Android build machine.
4. CI should use a pinned JDK, SDK and dependencies; run clean checkout build and upload the debug APK artifact only after tests pass. Do not commit personal signing keys.
5. Verify produced APK exists, record checksum, inspect manifest and install/test on an authorized Android device; debug APK is not a production distribution.
6. For release builds, owner-controlled signing and store policies are separate tasks. Keep signing credentials in protected CI secrets.

Phone-only workflow: edit and manage Git using Android-compatible tools; compile in a supported cloud/CI environment if local Termux toolchain cannot run Android SDK. Do not alter system safeguards to build or test.

## MVP acceptance
- Clean clone builds without private local paths.
- App opens; screen rotation/resuming retains expected state; test on a relevant Android device.
- Chat supports Unicode Bengali, request cancellation, retry and useful offline/error states.
- Provider URL and keys are protected; no sensitive chat, token or raw screenshot in logs.
- APK is labeled verified only after actual successful build and test; record unsupported features honestly.
