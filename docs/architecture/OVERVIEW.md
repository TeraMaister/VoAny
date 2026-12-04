# VoAny modular platform architecture

This document describes the development direction for this fork. The upstream `main` branch is kept untouched; all work starts on `dev/modular-platform-foundation`.

## Goals

- Preserve the existing Android application, Shizuku integration, native strongSwan/ePDG path, and Telecom integration.
- Separate SIM credential access from the network used to reach the ePDG.
- Support multiple SIM access providers over time: Android telephony, USB CCID/PCSC, and a remote SIM service.
- Make device and carrier capabilities observable instead of assuming that every Android vendor exposes the same telephony behavior.
- Keep protocol implementations behind narrow interfaces so alternative implementations can be tested without replacing the UI.

## Proposed layers

1. **Android application** — setup, permissions, diagnostics, call UI, Android Telecom.
2. **Session orchestration** — owns lifecycle and state transitions; coordinates SIM, underlay network, ePDG, and IMS.
3. **SIM provider API** — subscription discovery and AKA challenge/response. Initial provider remains the existing Shizuku-backed Android telephony bridge.
4. **Network provider API** — selects and observes the IP network used for ePDG traffic (Wi-Fi or a selected cellular network where Android permits it).
5. **ePDG transport** — SWu IKEv2, EAP-AKA/AKA-prime, IPsec, NAT-T, rekey and recovery.
6. **IMS service** — P-CSCF discovery, IMS registration, SIP messaging, call signalling and media.
7. **Diagnostics and compatibility** — capability probes, structured stage errors, device/Android/modem metadata, and redacted logs.

## Session state model

`STOPPED -> CHECKING_SIM -> SIM_READY -> RESOLVING_EPDG -> CONNECTING_EPDG -> REGISTERING_IMS -> READY`

Recoverable states include `WAITING_FOR_NETWORK`, `REAUTHENTICATING`, and `RECOVERING`. Terminal or user-action states include `SIM_NOT_READY`, `SIM_AUTH_FAILED`, `CARRIER_NOT_PROVISIONED`, and `UNSUPPORTED_DEVICE`.

Every transition should carry a stable stage identifier and a typed error code. UI text is derived from that data; callers should not have to parse exception message strings.

## SIM/network separation

The SIM provider supplies authentication operations. The network provider supplies IP connectivity. These are independent interfaces: a future external CCID reader can authenticate SIM A while the phone's default or explicitly selected network (for example, SIM B data) carries the ePDG tunnel.

This is a target architecture, not a claim that every Android device can bind every socket or VPN to every cellular subscription. Network binding depends on Android APIs, permissions, OEM behavior, and the active Shizuku execution context. Capability detection and device testing are required.

## Security constraints

- Never write IMSI, MSISDN, NAI, IMPI/IMPU, RAND, AUTN, AKA responses, Ki/OPc, or derived key material to logs.
- Do not add APIs that export SIM secrets. SIM authentication remains challenge/response.
- Remote SIM transport must be authenticated and encrypted; no unauthenticated public listener.
- Keep Shizuku Binder methods narrowly scoped and validate subscription/provider identifiers.
- Treat carrier profiles and server-provided configuration as untrusted input.

## Implementation sequence

1. Add structured diagnostics around the existing SIM bridge and identify the current `Cannot verify SIM registration: null` failure path.
2. Introduce typed session stages/errors without changing the successful upstream connection path.
3. Define SIM and network provider interfaces and adapt the existing Shizuku bridge as the first provider.
4. Add capability reporting and device test coverage.
5. Prototype USB CCID/PCSC on Android after validating reader support and permissions.
6. Evaluate remote SIM provider transport and IMS component reuse only after the local provider interfaces are stable.

## Non-goals for the first milestone

- Rewriting the native strongSwan stack.
- Porting Linux gateway projects wholesale into Android.
- Claiming universal carrier compatibility.
- Extracting or storing SIM long-term authentication secrets.
