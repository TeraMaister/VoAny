# Rust + Slint Migration Plan

Status: planning document only. This branch intentionally does not change the existing application code or the `main` branch.

## Goals

- Make Rust the primary application/UI and domain-logic language.
- Use Slint for the application UI, with a custom Material 3-inspired visual system and Light / Dark / System themes.
- Keep Kotlin limited to Android platform integration: Activity/lifecycle, permissions, Shizuku, Telephony/SubscriptionManager, Telecom, foreground services, notifications, and Android system APIs.
- Preserve the existing VoAny feature set and network behavior while migrating incrementally.
- Keep the existing strongSwan and lwIP native implementations; do not rewrite protocol stacks merely to increase the Rust percentage.

## Verified current repository baseline

The current `main` branch is an Android Gradle project with two modules:

- `VoAnyApp` (application ID `li.power.app.voany`, minSdk 31, targetSdk 36): launcher UI, dial pad, Messages, Contacts, Settings, Shizuku permission flow, and self-managed Android Telecom call integration.
- `VoAnyLib` (Android library, arm64-v8a): public VoAny facade and foreground service, SIM bridge, IMS/SIP/SMS implementation, strongSwan integration, lwIP adapter and native code.

Build configuration currently specifies JDK 17+, Android SDK 36, NDK 27.1.12297006, and arm64-v8a. The existing GitHub Actions workflow builds the debug APK and AAR on Ubuntu. OpenSSL is built during CI; the documented local build has additional provisioning requirements.

Important current source files:

- `VoAnyApp/src/main/java/li/power/app/voany/MainActivity.java`
- `VoAnyApp/src/main/java/li/power/app/voany/TelecomBridge.java`
- `VoAnyApp/src/main/java/li/power/app/voany/CallActivity.java`
- `VoAnyLib/src/main/java/org/voany/lib/VoAny.java`
- `VoAnyLib/src/main/java/org/voany/lib/VoAnyService.java`
- `VoAnyLib/src/main/java/org/voany/lib/NetworkPolicy.java`
- `VoAnyLib/src/main/java/org/voany/android/SimBridge.java`
- `VoAnyLib/src/main/java/org/voany/android/ims/ImsController.java`

The app currently uses Java, not Kotlin. Therefore the Kotlin-only Android bridge is a migration target, not a description of the current code.

## Critical Slint / Android integration constraint

Slint's current Rust Android backend uses `android-activity` and requires the app's entry Activity to be `android.app.NativeActivity` or a subclass. The current launcher is a normal `Activity`. The migration must therefore introduce and validate a Kotlin `NativeActivity` subclass and its JNI/native hand-off before replacing the existing launcher.

The preferred packaging route is to retain Gradle and build a Rust `cdylib` for `arm64-v8a` with `cargo-ndk`, then package it in the existing Android application. The Slint Android backend documents this Gradle + cargo-ndk path. The existing Gradle application/library modules and manifest merge need to be handled carefully; do not replace the current manifest wholesale.

References:
- Slint Android guide: https://docs.slint.dev/latest/docs/slint/guide/platforms/mobile/android/
- Slint Android Rust API: https://docs.slint.dev/latest/docs/rust/slint/android/

## Target architecture

```text
VoAnyApp (Gradle application)
  Kotlin Android adapter
    - NativeActivity subclass / Slint startup hand-off
    - Shizuku permission and binder lifecycle
    - SubscriptionManager / Telephony callbacks
    - Telecom ConnectionService and call notifications
    - foreground-service and VPN consent / Android permissions
    - lifecycle-safe event delivery to Rust
  Rust application layer
    - Slint screens, navigation, state and theme
    - connection orchestration and explicit state machine
    - diagnostics model, event normalization and log export
    - typed interface to Android adapter
  Existing VoAnyLib / native dependencies (retained during migration)
    - strongSwan IKEv2/IPsec and ePDG integration
    - lwIP and userspace ESP
    - current IMS/SIP/RTP/SMS implementation until parity is proven
    - current SIM authentication bridge until the Kotlin/AIDL adapter is proven
```

Rust must not receive an Android `Context` as a long-lived global or own Android component lifecycles. Kotlin owns Android framework objects and sends typed events/results across a narrow JNI boundary. Avoid synchronous JNI calls on the Android main thread.

## Feature parity checklist

The new UI must not imply success from partial status. Show independent, timestamped states for:

- Shizuku availability and authorization
- selected SIM and SIM readiness
- WWAN registration state (including UNKNOWN)
- network isolation / eligibility to connect
- ePDG / IKE tunnel state
- IMS / SIP registration state
- Telecom account availability and call state
- SMS send/delivery state
- selected network backend (lwIP or Android VpnService)

Retain and expose the current app's workflows: SIM refresh and explicit SIM selection; Shizuku authorization; start/stop service; lwIP / Android VPN backend selection; diagnostics and log access; DialPad; Messages; Contacts; call answer/reject/hangup; SIP/IMS settings and advanced ePDG overrides. Verify each against the current implementation before moving its UI.

## Migration stages

### Stage 0 — baseline and safety (no behavior changes)

1. Build and test the current `main` workflow; record the APK artifact and commit SHA.
2. Record existing behavior and test cases for SIM gating, Shizuku restarts, service stop/retry, ePDG, IMS registration, SMS, outgoing/incoming calls, and network changes.
3. Keep all experiments on this branch. Never force-push or modify `main` during prototyping.

### Stage 1 — Slint Android shell

1. Add a separate Rust workspace/crate producing an Android `cdylib`.
2. Pin a Slint release and enable its Android Activity backend.
3. Add a Kotlin `NativeActivity` subclass and verify Slint starts on arm64-v8a inside the existing Gradle packaging.
4. Implement only a read-only shell with mock/demo status. Do not start SIM, VPN, IMS, or Telecom services from the demo UI.
5. Add System / Light / Dark theme switching and Material 3-inspired tokens (surface, surface-container, primary, secondary, error, typography, shape, spacing, focus and touch targets).

### Stage 2 — Android adapter and read-only state

1. Move Android-specific entry/lifecycle and framework calls behind Kotlin interfaces.
2. Expose a versioned, typed JNI boundary; start with events and snapshots rather than arbitrary method calls.
3. Connect read-only Shizuku, SIM and service status to Slint.
4. Verify lifecycle, rotation/configuration changes, process recreation, binder death/reconnect, and background service survival.

### Stage 3 — safe control actions

Migrate one action at a time (SIM refresh/select, service start/stop, backend selection). Each action must preserve the current fail-closed policy: only a READY selected SIM with verified NOT_REGISTERED WWAN state may connect. UNKNOWN, HOME, ROAMING, inactive SIM, or lost Shizuku authorization must never be displayed as ready.

### Stage 4 — communication features

Migrate Messages, Contacts, DialPad, Telecom call controls, settings and diagnostics one feature at a time. Keep Telecom and notification ownership in Kotlin/Android. Do not migrate SIP/IMS protocol logic until parity tests and device tests pass.

### Stage 5 — Rust domain migration

Move suitable pure logic (state machine, policy, parsing, diagnostics normalization and testable orchestration) to Rust first. Keep strongSwan and lwIP native code intact. Migrate protocol logic only where there is a clear correctness, maintenance or security benefit and a regression suite.

### Stage 6 — release gate

Require successful CI builds, unit tests, static checks, APK installation, and physical-device tests. Test at minimum Shizuku unavailable/restarted, SIM absent/disabled/dual-SIM, WWAN HOME/ROAMING/NOT_REGISTERED/UNKNOWN, Wi-Fi loss/roam, ePDG reconnect, SIP registration failure, service stop, incoming/outgoing calls, microphone/notification permissions, and SMS failures.

## Licensing and distribution gate

Before shipping a Slint-enabled build, review the exact Slint version's license and applicable commercial terms for the intended distribution model. The upstream Slint source identifies GPL-3.0-only plus royalty-free/software commercial license alternatives; do not assume that adding Slint is license-neutral. Preserve all existing upstream notices and produce a dependency/license inventory for the final APK.

## Out of scope for the initial prototype

- Replacing strongSwan with a Rust IPsec stack.
- Replacing lwIP or the current userspace ESP implementation.
- Rewriting all SIP/IMS/RTP/SMS code before feature parity is established.
- Removing the current Android Telecom integration.
- Changing registration safety policy or relaxing the fail-closed behavior.
- Replacing the existing build pipeline before the Rust library is proven to package correctly.

## Acceptance criteria for the first prototype

- Existing `main` remains unchanged.
- A separate branch builds a debug APK with a Slint screen on arm64-v8a.
- The existing application package ID and required Android permissions/services are retained.
- The first screen is explicitly demo/read-only and cannot accidentally start a tunnel or make a call.
- Dark, Light and System themes work.
- The prototype has no regression claim until real device tests are completed.
