# A05 Brawl Custom — project scope

## Product goal

Build a useful, low-overhead Android companion for the Samsung Galaxy A05
(SM-A055F/DS, MediaTek Helio G85, 4 GB RAM). Preserve the existing Kotlin and
Jetpack Compose project and improve its real device tools instead of creating a
new app from scratch.

## Priority: Gaming Dashboard

- Read RAM, battery level/temperature/status, and Android thermal status from
  supported Android APIs. Show unavailable values honestly.
- Provide a user-controlled play-session timer.
- Refresh only while the relevant screen is visible; avoid frequent polling and
  background work that does not help the user.
- Keep the interface responsive on a 4 GB device and use existing dependencies.
- Do not claim to measure another app's FPS or change game performance unless a
  supported, verifiable API actually provides that data.

## Existing functionality to preserve

- CPU and GPU controls only for values exposed by the installed kernel
- ZRAM and I/O scheduler management
- Device, kernel, battery, and temperature information
- Benchmarks, profiles, logs, and settings backup/restore
- SysFS explorer and root terminal
- AI analysis, diagnosis, and history where configured

Kernel writes require compatible device nodes and may require root. A control
must report unsupported or failed operations instead of showing success when a
write did not take effect.

## Out of scope

- Showing, tracking, or analyzing opposing players' Brawlers or loadouts
- Any `ShowOpponentsInFriendlyRoom` or BSD Brawl integration
- Reading game memory, capturing/decrypting private game traffic, injecting
  into or modifying a game process, or bypassing anti-cheat
- Fabricated performance metrics or buttons with no working action

## Build and verification

The Android CI workflow runs unit tests, builds a debug APK, and uploads it as
an artifact on pushes and pull requests to `a05-brawl-custom`. It uses JDK 17,
Gradle 9.3.1, Android API 36.1, and Build Tools 36.1.0. The repository does not
include a Gradle Wrapper; CI installs the pinned Gradle version. Report test,
build, and artifact results from actual workflow runs.

## License

The existing MIT license is retained. Review third-party code and preserve its
license notices and obligations before adding it.
