# Third-party notices

This file records third-party components that are pinned, declared, or visibly used by the current VoAny source tree on `dev/modular-platform-foundation`.

It is an engineering inventory, not legal advice or a representation that every transitive dependency has been audited. Do not remove upstream copyright or license headers.

## Components currently identified in the repository

### strongSwan

- Upstream: https://github.com/strongswan/strongswan
- Pinned commit: `23eb1e09455f5976b9411586e5cb669798f68836`
- Lock file: `VoAnyLib/upstream.lock.json`
- Build integration: `VoAnyLib/src/main/jni/Android.mk`
- License: GNU General Public License, version 2 or (at your option) any later version (GPL-2.0-or-later), subject to the upstream special exception reproduced in `LICENSES/strongswan-LICENSE.txt`. The complete GPL version 2 text is in `LICENSES/GPL-2.0.txt`.
- Use: native IKE/IPsec engine and Android bridge; Java sources under `org.strongswan.android` also retain upstream GPL headers.
- Local changes: VoAny contains modifications to the Android VPN service and transport integration. Review each modified upstream file and retain its original notices.
- Important: the upstream linking exception is limited to the LGPL and qualifying OpenSSL code described in the upstream license. It is not a blanket exception for arbitrary third-party libraries or VoWiFi projects.

### lwIP

- Upstream: https://github.com/lwip-tcpip/lwip
- Pinned commit: `77dcd25a72509eb83f72b033d219b1d40cd8eb95` (tag `STABLE-2_2_1_RELEASE`)
- Lock file: `VoAnyLib/upstream.lock.json`
- Build integration: `VoAnyLib/src/main/jni/Android.mk`
- License: three-clause BSD-style license in upstream `COPYING`; exact text is retained in `LICENSES/lwip-COPYING.txt`.
- Use: native TCP/IP stack integration.
- Binary redistribution condition: reproduce the copyright notice, conditions, and disclaimer in documentation and/or other materials.

### Shizuku

- Upstream: https://github.com/RikkaApps/Shizuku
- Declared artifacts: `dev.rikka.shizuku:api:13.1.5` and `dev.rikka.shizuku:provider:13.1.5`
- Declaration: `VoAnyLib/build.gradle`
- Upstream repository license: Apache License 2.0; the license text is included as `LICENSES/Apache-2.0.txt`.
- Use: Android-side Shizuku API/provider dependency.
- Verification limitation: the repository-level license was checked; the exact published artifacts, their transitive dependencies, and any artifact-specific NOTICE files still need to be checked against the resolved Gradle dependency graph.

## Other declared dependencies — audit still required

The following are declared in `VoAnyLib/build.gradle`. Their exact resolved versions and transitive dependency licenses must be captured from Gradle before a release notice can be considered complete.

| Dependency | Declared version | Status |
|---|---:|---|
| AndroidX AppCompat | 1.7.1 | Verify artifact metadata and transitives |
| AndroidX Lifecycle Process | 2.9.1 | Verify artifact metadata and transitives |
| AndroidX Preference | 1.2.1 | Verify artifact metadata and transitives |
| Google Material Components | 1.12.0 | Verify artifact metadata and transitives |
| JUnit | 4.13.2 | Test dependency; verify if redistributed |
| AssertJ | 3.24.2 | Test dependency; verify if redistributed |
| Mockito | 5.8.0 | Test dependency; verify if redistributed |

The Android Gradle Plugin and Android NDK are build tools. Record their versions in the build environment; include them in an application notice only if their code or other redistributable components are actually bundled.

## Projects researched but not currently recorded as incorporated

The following projects were discussed as possible sources. This repository snapshot does not establish that their code has been copied into VoAny. Their licenses therefore do not become VoAny dependencies merely because they were evaluated.

- https://github.com/dmitzsaz/vowifi-sms
- https://github.com/lilyzhaun/softvowifi-swu-go
- https://github.com/pagecat/vowifi_gateway
- https://github.com/fasferraz/SWu-IKEv2
- https://github.com/damonto/ims-go
- https://github.com/MercuryWorkshop/NekoIMS
- https://github.com/deeeeeeeeap/shannon-ims
- https://github.com/MddIdd/mdd-sim-gateway
- https://github.com/selvakn/gsm-sip-bridge
- https://github.com/vectorcore-mobile/vectorcore-ePDG

Do not copy or bundle code from any candidate until its exact license, file-level notices, dependencies, and compatibility with VoAny's distribution model have been reviewed. In particular, a project's top-level permissive license does not automatically relicense its bundled dependencies.

## Release checklist

- [ ] Resolve and export the complete Gradle runtime and test dependency graph.
- [ ] Identify all native objects and source trees actually included in each APK/AAB.
- [ ] Check all upstream NOTICE, COPYING, LICENSE, and file-level copyright headers.
- [ ] Include the applicable license texts and notices in the source distribution and a user-accessible in-app/about or accompanying notices location.
- [ ] Provide the corresponding source and build instructions required by applicable copyleft licenses for distributed binaries.
- [ ] Review the GPL status of the complete combined VoAny work with qualified counsel before selecting a top-level project license.
- [ ] Re-run this inventory whenever a dependency, pinned upstream commit, or release packaging rule changes.
