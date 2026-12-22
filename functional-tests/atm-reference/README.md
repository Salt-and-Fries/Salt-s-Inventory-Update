# Native reference captures

Use the `packaged` suite of the GitHub-hosted `remote.yml` workflow. Run each integrated
profile and its `reference-` counterpart on separate runners. For example, compare
`powah-26.2` with `reference-powah-26.2`. The workflow invokes
`python -B -m qa.atm.reference --profile PROFILE` under the same Xvfb setup as the
packaged client. The accepted profiles are `atm10-client`, `atm11-client`, `powah-26.2`,
`powah-26.3`, `tanks-1.21.1`, `tanks-26.1.2`, `tanks-26.2` and `tanks-26.3`. Staging is
shared with the packaged client to keep pack settings, upstream files and loader versions
identical.

The Gradle init script compiles the observer in its own source set. The client uses
the staged upstream mods plus this observer. The observer and evidence verifier reject
loaded SIU modules. No SIU classes are used to construct native menus.

Each session creates a disposable flat survival world with the same seed, screen size
(1280 × 900), GUI scale (2), placement coordinates, client use packets and settling
intervals as the corresponding integrated cases. The chest case picks up a stack through
the original screen and checks the server cursor and player inventory. Tank cases use
the native gauge to empty and refill a water bucket, check both server and client state
and capture the tooltip. Normal runs end with the player inventory after a resource reload.

## Comparing captures

Match each PNG by filename to the packaged SIU run. Before comparing, check both commit
SHAs and the versions in `results.json`. Native results include the menu identifier,
screen class, slot count, GUI scale and timing of each frame. The native `run.json`
records frame hashes. The time includes setup and waits and is unsuitable for an FPS
comparison. A successful capture only verifies that the native route and framebuffer
were available. Review the actual images and gestures separately.

## Powah comparison

The first SIU runs used commit `37602d606e1dfebec3ca5133b32edc6b07cac4dc`. The first
native runs used `c71e79b722c9dd40beea9f56f68fa64c6466852f`. Both native runs failed
after collecting nine usable opening frames each.

| Minecraft / NeoForge / Powah | Native | SIU |
| --- | --- | --- |
| 26.2 / 26.2.0.90 / 8.0.1-alpha | [51135149056](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135149056) | [51132841389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132841389) |
| 26.3 / 26.3.0.100 / 9.0.0-alpha | [51135156991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135156991) | [51132848420](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132848420) |

The 18 paired machine frames preserve the native Energy Cell slots, the wide Energy
Hopper panel, the Discharger's seven battery wells and the dark Ender Cell with all
twelve channels. The Discharger reads `0/4k FE` and `4M FE/t` in both versions of
both clients. The Furnator fuel slot, Magmator and Thermo Generator gauges, Player
Transmitter card and status light and Solar Panel's short red fill also match.
SIU moves the title into the frame, keeps the configuration tabs attached on the right
and separates the player inventory. No clipped machine artwork, overlapping titles or
duplicate player slots were visible in these opening frames at scale 2.

The first cable fixture clicked the north block boundary of an isolated cable, outside
its actual outline. With no selected arm, Powah sent the 8-byte position alone.
`CableMenu` tried to read another 4 bytes for the direction and disconnected on both
versions. SIU opened the default North side. The native observer retains the original
synthetic case under `--cable-boundary`, after reload, and fails on disconnection.
For gameplay, both fixtures now raycast from the player's eyes to a cable arm connected
to a Basic Energy Cell and check the non-default South side.

All four connected-arm runs passed at `dc2e537f7156047b4f1ba50e8f47295beaf0746a`.
The four cable frames show the same left selector, centered South label and right
settings button. SIU surrounds the entire original row with a frame and title bar.
Each run also completed the other nine machine openings, closes and resource reload.

| Minecraft | Native | SIU |
| --- | --- | --- |
| 26.2 | [51137430300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137430300) | [51137446446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137446446) |
| 26.3 | [51137437052](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137437052) | [51137454623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137454623) |

These focused comparisons do not establish filled-machine behavior, reactor assembly,
tab or channel interactions, tooltip accuracy, other GUI scales or full-pack performance.

## Adding a case

Add a case label and block ID to `qa/atm/reference.py` and its integrated counterpart
in `InWorldGameplayHarness.addStagedClientInteractions`. Keep the GUI package expectation
in `SCREEN_PACKAGES` and the required integrated frame in `qa/atm/client.py`. The Powah
case list already comes from the packaged profile. For a nonstandard opening state,
add preparation in `NativeReference.place` or a dedicated interaction after the normal
open step. The `Client` and `ModernGame` sources isolate version-specific Minecraft calls.
