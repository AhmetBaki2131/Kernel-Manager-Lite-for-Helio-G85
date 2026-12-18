# A05 Brawl Custom — development scope

This branch adapts the existing Kernel Manager Lite Android application for safe,
device-level gaming support on the Samsung Galaxy A05 (SM-A055F, Helio G85).

## Existing functionality to preserve

- CPU frequency and governor controls exposed by the installed kernel
- ZRAM and I/O scheduler management
- Device, kernel, battery and temperature information
- Live system monitoring, benchmark, profiles and settings backup/restore
- Light/dark theme and the existing AI-assisted diagnostics

## Planned safe additions

- A dedicated gaming dashboard using Android-visible device metrics
- Session notes and before/after performance summaries
- A05-oriented presets that only use controls already exposed by the device kernel
- Clear compatibility checks and confirmation before applying system-level changes
- Optional visual themes inside this helper app

## Boundaries

This is a separate Android helper app. It must not patch, inject into, or replace
Brawl Stars; inspect or disclose hidden opponent selections; manipulate game
network traffic; automate gameplay; or bypass anti-cheat systems. It does not
promise protection from game account penalties. Root access does not change these
boundaries.

Camera/FOV changes, skins, and other in-game visual modifications are not part
of this safe helper scope. Themes and previews may be implemented only inside
this helper app and must not alter the game client.

## Build

GitHub Actions builds a debug APK and runs unit tests on pushes and pull requests
to `a05-brawl-custom`. The workflow uses JDK 17 and Gradle 9.3.1, matching the
repository's Android Gradle Plugin 9.1.1 configuration. The repository currently
does not include a Gradle Wrapper, so CI installs the pinned Gradle version.

## License

The existing MIT license is retained. Any third-party code added later must be
reviewed individually and its license notices and obligations preserved.
