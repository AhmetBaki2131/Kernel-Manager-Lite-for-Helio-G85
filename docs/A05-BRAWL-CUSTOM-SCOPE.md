# A05 Brawl Custom — development scope

## Primary objective: BSD Brawl Friendly Room feature research

The first product objective is to investigate whether the BSD Brawl feature named
`ShowOpponentsInFriendlyRoom` can be independently and lawfully implemented for
A05 Brawl Custom, with the requested experience of showing opponents' selected
Brawlers directly in Brawl Stars' own Friendly Room interface.

The current repository does not contain this integration. The localization key
confirms the feature's user-facing description, but does not reveal its data
source or implementation. A technical assessment is maintained in
[BSD Friendly Room feasibility](BSD-FRIENDLY-ROOM-FEASIBILITY.md).

Do not replace this primary objective with an unrelated dashboard. Do not claim
the feature works unless a permitted, documented data interface and a verified
implementation exist. Do not invent opponent selections.

The project must not copy BSD Brawl's closed-source executable code or native
libraries, patch or repackage Brawl Stars, inject into the game process, read
private game memory, intercept or manipulate private game traffic, or bypass
anti-cheat. If the feature requires those methods and no authorized interface
exists, document the blocker rather than implementing them.

## Existing helper functionality to preserve

- CPU frequency and governor controls exposed by the installed kernel
- ZRAM and I/O scheduler management
- Device, kernel, battery and temperature information
- Live system monitoring, benchmark, profiles and settings backup/restore
- Gaming dashboard using Android-visible device metrics
- Session notes and before/after performance summaries
- A05-oriented presets that only use controls already exposed by the device kernel
- Compatibility checks and confirmation before applying system-level changes
- Optional visual themes inside this helper app

These helper features are secondary to the BSD Friendly Room research objective.

## Boundaries

This is a separate Android helper app. It must not patch, inject into, or replace
Brawl Stars; inspect or disclose hidden opponent selections; manipulate game
network traffic; automate gameplay; or bypass anti-cheat systems. It does not
promise protection from game account penalties. Root access does not change these
boundaries.

Camera/FOV changes, skins, and other in-game visual modifications are not part
of this helper scope. Themes and previews may be implemented only inside this
helper app and must not alter the game client.

## Build

GitHub Actions builds a debug APK and runs unit tests on pushes and pull requests
to `a05-brawl-custom`. The workflow uses JDK 17 and Gradle 9.3.1. The repository
currently does not include a Gradle Wrapper, so CI installs the pinned Gradle
version. The workflow's SDK package versions must match the project's actual
`compileSdk` and Android Gradle Plugin requirements.

## License

The existing MIT license is retained. Any third-party code added later must be
reviewed individually and its license notices and obligations preserved.
