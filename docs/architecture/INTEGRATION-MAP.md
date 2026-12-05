# VoAny third-party integration map

This is the integration plan for the projects researched in the VoAny development conversations. It deliberately distinguishes reusable source, reference implementations, test tools, and separate Linux services. A project is not an incorporated dependency merely because it appears here.

## Target topology

```text
Android VoAny APK
  UI / diagnostics / session coordinator
       |                  |
  SIM provider API    Network provider API
       |                  |
  Shizuku / future     Android Network binding
  CCID / modem         selected Wi-Fi/mobile underlay
       \                 /
        ePDG engine boundary
          strongSwan (current baseline)
                 |
           IPsec tunnel
                 |
          IMS provider boundary
        SIP registration / SMS / calls

Optional Linux companion (separate deployment, not in APK)
  PC/SC or modem -> SIM bridge -> SWu/ePDG client -> IMS client
  optional SIP/PSTN gateway, Asterisk, management UI
```

The SIM identity/authentication source and IP underlay are independent. A second SIM's data connection is not automatically usable as the ePDG underlay: Android/OEM routing and socket binding must explicitly support it.

## Candidate-by-candidate disposition

| Project | Verified repository license | Role | Integration decision |
|---|---|---|---|
| `dmitzsaz/vowifi-sms` | MIT | Linux PC/SC + IMS SIP SMS client | Reference for IMS MESSAGE/SMS behavior. Not directly portable: requires Linux XFRM, PC/SC and network namespace. Port protocol behavior only after file/dependency audit; preserve MIT notice if code is copied. |
| `lilyzhaun/softvowifi-swu-go` | MIT | Go SWu client library | Candidate reference for IKEv2/EAP-AKA/IPsec lifecycle. Not a drop-in Android module: README describes Linux networking drivers; go.mod includes Linux netlink/netns/water dependencies and Go 1.24. Keep as a separate experimental engine until Android TUN/network backend and crypto/security review exist. |
| `pagecat/vowifi_gateway` | MIT at repository root | Linux multi-SIM VoWiFi-to-SIP gateway | Companion/reference architecture only. README describes Python SWu code based on GPL-3.0 SWu-IKEv2, Asterisk and other components. Root MIT does not override those component licenses. Do not copy the bundled engine wholesale. |
| `fasferraz/SWu-IKEv2` | GPL-3.0 | Python SWu/IKEv2 emulator/client | Protocol test/reference only. Do not copy into the APK without deciding to comply with GPL-3.0 for the combined distribution and auditing Python dependencies. |
| `damonto/ims-go` | GPL-3.0 | Go IMS/VoWiFi library | Separate research/test implementation. No direct APK copy until copyleft and Go/Android portability are reviewed. |
| `MercuryWorkshop/NekoIMS` | AGPL-3.0 | Desktop/Linux/Windows IMS client based on BareSIP | Reference for IMS SIP, SMS and media integration. Not an Android library; keep separate. Any network service deployment also needs AGPL review. |
| `deeeeeeeeap/shannon-ims` | PolyForm Noncommercial 1.0.0 | Go SWu/IMS stack | Excluded from product integration unless the licensor grants the required permission. Do not copy code or distribute derivatives under VoAny. |
| `fasferraz/USIM-https-server` | GPL-3.0 | Remote USIM authentication API example | Do not deploy as-is: README explicitly says the basic API lacks authentication/authorization and exposes IMSI/AKA outputs/APDU operations. If remote SIM is implemented, design a new authenticated, mutually authenticated, challenge-only protocol. |
| `MddIdd/mdd-sim-gateway` | GPL-3.0-only | Full Linux multi-SIM gateway | Strong reference for operations, device management and companion deployment. Keep as independent product/service; do not transplant its code into the APK. Audit its own third-party notices before any reuse. |
| `vectorcore-mobile/vectorcore-ePDG` | Apache-2.0 | Server-side ePDG for EPC/AAA/PGW | Not an Android client component. Optional lab/core-network backend only; requires Linux kernel XFRM/BPF and EPC infrastructure. Apache notice obligations apply if redistributed. |
| `MengMengCode/VoCat` | Custom Research & Evaluation License | Modem control panel and lab toolkit | Excluded. Its license imposes non-commercial and other restrictions; do not copy or bundle. |
| `fasferraz/NWu-Non3GPP-5GC` | Not yet verified | NWu/5GC test client | Test/lab reference only until license and dependency audit are complete. |
| `fasferraz/GBA_ME` | Not yet verified in this audit | GBA test/emulator | Not part of the Android release; verify license before reuse. |
| `herlesupreeth/carrier_wifi_http_server` | Not yet verified in this audit | Carrier Wi-Fi certificate helper | Optional lab/service reference only; verify license and security model first. |
| `votg-project` | No verified repository/license file | Early VoTG proof of concept | Do not copy. License and source provenance are unclear; reported SIM connector is closed-source. |
| `strongswan/strongswan` | GPL-2.0-or-later with upstream special exception | Existing Android IKE/IPsec engine | Retain current pinned implementation and notices. The exception is limited to LGPL and qualifying OpenSSL code; it is not a general exception for all candidates. |
| `RikkaApps/Shizuku` | Apache-2.0 repository license | Android privileged bridge | Existing declared dependency. Confirm artifact-specific and transitive notices from Gradle resolution before release. |
| `lwip-tcpip/lwip` | Three-clause BSD-style COPYING | Native TCP/IP stack | Existing pinned dependency; retain COPYING and binary notice. |

## Integration order

### Phase A — Android client baseline
1. Keep strongSwan as the first and only production ePDG engine.
2. Wire the existing Shizuku SIM bridge through `SimProvider`.
3. Wire Android `Network` selection through `NetworkProvider`; report unsupported OEM behavior rather than silently falling back.
4. Add `EpdgEngine` and `ImsProvider` contracts. These are boundaries, not working implementations.
5. Add end-to-end diagnostics for SIM readiness, AKA, DNS, IKE_AUTH, Child SA, tunnel routes, P-CSCF discovery and IMS REGISTER.

### Phase B — IMS/SMS
1. Use `vowifi-sms` as a behavioral reference for SIP MESSAGE and AKA challenge flow.
2. Evaluate an Android-compatible SIP implementation independently; verify codec and patent/licensing implications before enabling voice.
3. Implement SMS first, then SIP registration, then call signalling/media. Do not claim voice support from SIP registration alone.

### Phase C — external SIM and modem
1. Implement a USB CCID provider using Android USB Host APIs and a maintained CCID/APDU library whose license is verified.
2. Add modem AT/PCSC providers behind `SimProvider`.
3. For remote SIM, design a new mutually authenticated TLS protocol with authorization, replay protection, rate limits and strict data minimization. Never use the unauthenticated example server as-is.

### Phase D — optional Linux companion
1. Package compatible Linux components as a separate companion service, not inside the Android APK.
2. Use the Linux gateway projects as operational references, not as a single codebase to merge.
3. Keep Asterisk/desktop IMS clients and server-side ePDG/AAA/PGW deployments separate from the Android client.
4. Define a narrow authenticated control API between VoAny Android and a companion service only if remote control is actually needed.

## Security requirements

- Never log IMSI, MSISDN, IMPI/IMPU, RAND, AUTN, RES, CK/IK, Ki/OPc, APDU payloads or derived keys.
- Never expose SIM long-term secrets to an HTTP API.
- Remote SIM endpoints require mutual TLS or an equivalent strong device-bound authentication design; TLS without client authentication is insufficient for a privileged SIM bridge.
- Keep debug key export, AKA MAC bypasses and permissive certificate validation disabled.
- Bind remote control APIs to loopback/LAN/VPN explicitly; never expose unauthenticated SIP control or admin endpoints to the public Internet.
- Treat successful unit/loopback tests as insufficient evidence of carrier interoperability.

## Build and release policy

The Android APK includes only code that is Android-compatible, buildable with the project's pinned toolchain, and license-cleared. Linux-only tools, test emulators, server infrastructure, and restricted projects are not APK dependencies.

Before adding any source from a candidate project, record the exact commit, file paths copied, modifications, license text, copyright notices, transitive dependencies and tests in `THIRD_PARTY_NOTICES.md`. Update the license audit and CI artifact checks in the same change.
