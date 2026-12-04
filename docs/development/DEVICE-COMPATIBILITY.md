# Device compatibility and test matrix

The project targets multiple Android devices, including the maintainer's TECNO CH6n (Android 12). The TECNO is a required test target, not the only supported device profile.

## Capability probes

Record these values without collecting subscriber secrets:

- Android release, API level, build fingerprint (optionally redacted in shared reports), ABI.
- Telephony feature presence and active subscription count.
- SIM state per subscription: absent, locked, ready, or unknown.
- Service state and per-transport registration state, where the platform exposes them.
- Shizuku availability, version, granted state, and UserService startup result.
- Whether the device exposes the required telephony methods and whether calls return, throw, or are denied.
- Available network transports and whether the ePDG socket can use the selected network.

## Test scenarios

| Scenario | Expected observation |
|---|---|
| SIM absent | Explicit `SIM_ABSENT`; no AKA attempt |
| SIM PIN locked | Explicit `SIM_LOCKED`; request user action |
| SIM ready and WWAN registered | Report registered; explain whether the selected mode permits proceeding |
| SIM ready and WWAN powered off | Report radio-off separately from registration; do not infer SIM absence |
| SIM ready and not registered | Permit the isolated-SIM flow if carrier/device requirements are met |
| Shizuku stopped or revoked | Report bridge unavailable and recovery action |
| Telephony API denied | Preserve exception type and stage; never collapse to a null error |
| No ePDG DNS/network | Report network or DNS stage, separate from SIM authentication |
| AKA rejected | Report authentication failure without logging challenge/response bytes |
| ePDG tunnel established, IMS registration fails | Keep ePDG and IMS outcomes separate |
| Network changes during session | Attempt bounded recovery and report each transition |

## Device families to validate

- MediaTek-based Android devices (including TECNO CH6n).
- Qualcomm-based Android devices.
- Samsung devices with One UI.
- AOSP/Pixel-like Android builds.
- Android 12 through current supported API levels.

This is a test plan, not a compatibility claim. A device is marked supported only after the relevant end-to-end tests pass.

## Safe diagnostic report

A shareable report may include app version, Android/API version, ABI, OEM/model, capability booleans, stage identifiers, error codes, exception class names, and redacted stack traces.

Never include IMSI, phone number, NAI, IMPI/IMPU, RAND, AUTN, AKA response, authentication keys, SMS content, call audio, or raw SIM/APDU payloads.
