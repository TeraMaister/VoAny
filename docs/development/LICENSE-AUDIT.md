# VoAny license audit — development branch

**Scope:** repository source snapshot on `dev/modular-platform-foundation`, inspected 2026-12-05.

## Findings

1. No root-level `LICENSE` file was present on the inspected branch.
2. `VoAnyLib/upstream.lock.json` pins strongSwan at `23eb1e09455f5976b9411586e5cb669798f68836` and lwIP at `77dcd25a72509eb83f72b033d219b1d40cd8eb95`.
3. The pinned strongSwan `LICENSE` states GPL version 2 or later and says static or dynamic linking with other modules forms a combined work covered by GPL. It includes a narrow special exception for LGPL code and qualifying OpenSSL code. The exact upstream text is retained in `LICENSES/strongswan-LICENSE.txt`.
4. The pinned lwIP `COPYING` contains a three-clause BSD-style license. The exact text is retained in `LICENSES/lwip-COPYING.txt`.
5. The Shizuku repository license is Apache-2.0. VoAny declares Shizuku API/provider artifacts 13.1.5. Artifact-level and transitive license metadata have not yet been resolved.
6. The Gradle file also declares AndroidX, Material Components, JUnit, AssertJ, and Mockito dependencies. This commit does not claim a complete dependency-license audit for them.
7. The source tree includes modified strongSwan Android integration code. Existing copyright/license headers must be preserved, and changes to upstream-derived files should be clearly recorded.

## Distribution implications

- Do not label the whole VoAny project MIT, Apache-2.0, or another permissive license based only on newly written files.
- Do not remove GPL headers or upstream license terms from strongSwan-derived files.
- Do not assume strongSwan's special exception covers unrelated VoWiFi code.
- Do not assume that placing GPL code in a separate Gradle module, directory, or process automatically avoids copyleft obligations.
- Before distributing APKs, identify the exact native and Java components in the binary and satisfy the applicable source, license-copy, notice, and offer requirements.
- The top-level VoAny license remains intentionally unspecified in this change. Selecting it requires confirming ownership/permissions for all original contributions and reviewing the combined-work implications.

## Not yet audited

- Full resolved Gradle runtime/test dependency graph and artifact-specific notices.
- All native code and any OpenSSL source actually packaged by the build.
- Every upstream-derived Java/C/C++ file and its individual copyright header.
- Release APK contents and the exact source offer/build materials accompanying a release.
- License status of any candidate VoWiFi project before code is copied.

This is a technical compliance inventory, not legal advice or a definitive legal opinion.
