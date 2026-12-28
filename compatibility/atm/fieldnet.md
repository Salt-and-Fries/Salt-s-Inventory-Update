# Force fields and BBL Routers

## Fieldnet coverage

The hosted clients load the pinned dependencies in `qa/atm/fieldnet.py`. The original client excludes SIU. Captures use real block interactions at 1280 by 900 at GUI scale two. The 1.21.1 Routers release is tested as a standalone port alongside the ATM10 force-field version. It does not ship in ATM10.

| Minecraft and loader | MFFS | Routers | Original | SIU | Desktop evidence |
|---|---|---|---|---|---|
| 1.20.1 Forge | 5.1.29 | — | [51319806643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319806643) | [51325708986](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325708986) | `8514666f`, 73 checks, 9 frames |
| 1.21.1 NeoForge | 5.4.44 | 1.2.0 | [51323812736](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323812736) | [51328837666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328837666) | `0f99732d`, 111 checks, 14 frames |
| 1.21.11 NeoForge | 5.7.1 | 1.3.0 | [51323818786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323818786) | [51328073491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328073491) | `981e56b4`, 106 checks, 14 frames |
| 26.1.2 NeoForge | 5.8.39 | 2.14.4 | [51323825007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323825007) | [51326924998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326924998) | `19d0163a`, 144 checks, 19 frames |

The original Forge release uses the hosted development mappings. These isolated clients do not establish a full pack or dedicated-server result.

## Modular Force Field System

The Coercion Deriver, Fortron Capacitor, Projector, Biometric Identifier and Interdiction Matrix retain the station artwork, slot tints and status controls. Compare the ordinary and active Deriver frames. The native player slots are excluded and the indicators remain aligned with their hit targets. On 1.21.11, [51323220052](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323220052) crashed in `ElectricTileEntity.dischargeItemIntoSelf` on an empty battery. Only that release gets the empty-stack check present in 5.8.39. The enabled-state check remains active on every release.

## BBL Routers

The older exporter and importer can also represent two pages of one router. In [51326933012](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326933012) the queued publisher action closed an unrelated active menu before replacing the original page. The adapter now checks the source page, resolves the combined block from the server menu and invokes its own open method within the session transition. The retest checks exporter to importer and back.

The later controllers require BBL Core filter slots even though the mod metadata omits that dependency. The original failures [51319813355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319813355) and [51319568526](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319568526) triggered explicit dependency pins. Include BBL Core 1.11.19 on 1.21.11 and 12.6.12 on 26.1.2. SIU preserves upgrade sockets, the item-filter page, back navigation and the combined mode switch. The 1.21.11 fallback label applies only if a translation is unavailable. The 26.1.2 manager comparison includes a live node, warning, side labels and pan and zoom controls.

### 1.21.1 filters with and without Mekanism

The extended `fieldnet` pair exercises 1.2.0 without Mekanism. Compare [51336567578](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336567578) (`7075ef7f`, 15 original frames) and [51335337481](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335337481) (`b43c96e2`, 150 checks, 18 frames). Both views show lava on export and water on import, including both pages of the combined router. The two handheld filters retain the editor, preview slot and validation colors. The probe types `minecraft` and `minecraft:logs`, checks the locked source on both sides and verifies the saved value. The first original report, [51335344131](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335344131), failed because verification looked for a held stack on block pages. The corrected check maps only held filters and their previews to item menus.

The separate `fieldchem` pair at `03496596` adds Mekanism 10.7.19.85. Compare [51335967226](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335967226) (6 original frames) and [51335960937](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335960937) (60 checks, 7 frames). The first two cells retain the fluid and the seeded chemical through both tab changes. A menu-scoped snapshot carries these filters from the server to the corresponding page. This avoids assuming the active vanilla container has the same ID as the desktop session.

The profiles do not exhaust filter combinations, alternate scales, every network topology or competing edits by two players.

### Charging a real battery and copying a Matrix sample

The `fieldnet` extension on `58767490d` places 500 L of Fortron in an
otherwise idle Deriver and supplies an uncharged battery in player slot
9. The pointer moves it into the battery socket. Both interfaces switch
from Derive to Integrate, start the machine, check the publisher's
charge reading, turn the machine off and Shift-click the charged cell
back to inventory. The desktop verifies the same mode and positive
charge on the server before returning the cell. The Interdiction
Matrix copies a diamond to the red sample row while leaving all five
diamonds on the cursor. It restores the five to inventory and clears
the sample. The desktop also tests JEI cancellation, drag, application
and direct ingredient click.

| NeoForge | Original | SIU | Paired view |
| --- | --- | --- | --- |
| 1.21.1 | [52047905637](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047905637) · 19 frames | [52047902474](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047902474) · 183 checks / 24 frames | [52048794699](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048794699) |
| 26.1.2 | [52047899007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047899007) · 20 frames | [52047895439](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047895439) · 177 checks / 25 frames | [52048798233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048798233) |

In `mffs-integrate` and `mffs-charging` the torch, direction arrow,
battery and fuel gauge keep the same alignment and change state
together. The 26.1.2 sample runs show the initial 500 L and the spent
tank in both views. In `mffs-return` the battery appears on the same
hotbar slot, visible separately on SIU. The 1.21.1 projector keeps the
entire arrow ring. `mffs-sample` retains the warning and action readouts
above the sample strip and the frequency field below it. Both profiles
also cover the BBL endpoints and their page changes. These figures are
for the complete focused profiles.

At `c149dc129` on 1.21.11, [52051685435](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051685435) captured 15 original frames
and [52051682301](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051682301) passed 140 SIU checks with 20 captures. In [52052543257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052543257),
the projector retains all four arrow edges. The first hotbar cell gets
the charged battery and the first red Matrix cell holds the copied
diamond in both views. The BBL exporter accepts its upgrade, opens
the two-row filter, then returns with the same installed upgrade. The
original header exposes `tooltip.routers.menu.item`. SIU uses Item Filter
and retains the Back arrow below the window controls. The importer
keeps both complete rows. These block-menu checks do not cover held filters.

### Forge battery display

The 5.1.29 derivation test first stalled on both clients in [52048827643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048827643)
and [52048823616](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048823616). At `7bbe35614` the original [52050756042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050756042) reported
“Charged on server, awaiting MFFS client battery state” before timing out.
SIU [52050752671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050752671) also passed `mffs-charging-server` then timed out waiting
for the displayed charge. MFFS stores energy in its Forge capability.
Forge checks the share tag for a client-visible change and the battery
leaves that tag unchanged. A visible 5.1.29 Fortron menu now sends a
session snapshot only when a battery reading or position changes. The
client mirrors the readings for the battery bar and tooltip in that
menu's physical slots, including player slots. A replacement stack can
arrive after a reading, so the current window retains the last snapshot.
No item NBT or client-to-server energy message is involved.

The Forge desktop passed 110 checks and captured 15 frames in [52052513193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052513193)
at `b5afc719b`. In `mffs-charging` the running Deriver shows the orange
charge bar in its first battery socket. In `mffs-return` the socket shows
the empty lightning marker and the same bar appears in the first
hotbar cell. A full inventory refresh then replaces the client's stack
object. `mffs-charge-exact` verifies that the new stack still displays
the exact charge fraction read from the server. The original failure
prevents a same-state visual pair for these two charging frames.

### Handheld BBL filters

Version 1.3.0 registers both handheld FilterItems and opens ConfigMenu
when the player uses either one. The published English names explicitly
say “Mod Filter Upgrade (Not Yet Implemented)” and “Tag Filter Upgrade
(Not Yet Implemented)”. The original `bbl-mod` capture in [52053301345](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053301345)
shows the untranslated `screen.routers.config_screen` heading and the
first warning. The initial SIU capture [52053298167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053298167) also exposed the key
and lacked source locks. Both trials used a legacy test driver that
stopped before typing. The corrected driver uses the new input event
format on 1.21.11. FilterItem.setMod and setTag in that jar only edit a
client preview. There is no FilterItemUpdate message in this release.
Preserve the warnings, provide a translatable Filter Preview fallback,
lock the active source and verify the sample list. The server must
remain unconfigured for these two unfinished upgrades. Routers 1.2.0
still has its own message and requires exact client and server values.

At `af9c47aee`, 1.21.1 SIU [52054570368](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054570368) (184 checks, 24 frames) and
original [52054573382](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054573382) show Set Filter with the same green query and
preview position. On 1.21.11, SIU [52054557721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054557721) (174 checks, 24 frames)
and original [52054560981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054560981) both changed the sample and kept the server
unconfigured, but both text fields looked empty. Routers 1.3.0 sends
RGB green and red to an ARGB text field. The client correction sets
opaque alpha on just those two validation colors. The driver submits
an unknown value, then a valid mod or tag, and inspects the text
inside the input borders for the expected foreground color.

In Routers 2.14.4 on 26.1.2, Shift-use opens a separate client screen
without a menu. Plain use does nothing. In [52054564146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054564146) (220 SIU checks
and 34 frames) and [52054567250](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054567250) (29 original frames) at `af9c47aee`,
mouse selection saved `minecraft`, `minecraft:logs` and a stock request
for 37 clay balls. All three reopened with populated samples. The
stock amount field and check button line up beside that preview in
both clients. The suggestion layer temporarily covers the amount
input, so the fixture sets the amount first. The original tag and stock
query captures still showed blank fields from the preceding frame.
Their server checks and reopened values were correct.

At `e602b3fae` the original 26.1.2 rerun [52056099007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056099007) captured the
dropdown after the render catch-up. The stock query matches the SIU
field, Clay Ball suggestion, amount overlap and check button. Reopening
removes the suggestion and displays 37 beside the correct item. The
1.21.1 comparison [52055418698](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055418698) also paired both filter previews.

On 1.21.11, the stock client in [52055396817](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055396817) still drew blank text.
SIU [52055393717](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055393717) restored the foreground, but the first check expected
the source RGB bytes in the framebuffer. The font rendered their
colors over black as `#00fc00` and `#fc5454`. The checks now require
bright glyphs in the original hue, excluding shadows and borders.
At `e602b3fae`, [52056102205](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056102205) passed 180 checks with 26 frames. Both
preview editors display red unknown input, then green valid text and
the sample. The corrected heading reads Filter Preview and the source
remains locked. Both server-side checks confirmed the publisher's
preview-only limitation.

Hosted comparisons [52056657193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056657193) and [52056660189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056660189) at `c1a6a3e8b` pair
both invalid and valid previews on 1.21.11 and each query and reopen
frame on 26.1.2 with the corresponding original.

## BBL Core versions

The [1.20.1 listing](https://www.curseforge.com/minecraft/mc-mods/bbl-core/files/5882230) is an audit false positive. The only Forge-tagged candidate in the 380-file project history is `core-1.21-1.0.6.jar`. Its sole loader descriptor is `META-INF/neoforge.mods.toml`, requiring NeoForge 21.0.167 or newer and Minecraft [1.21,1.22). The [other 1.20.1 listing](https://www.curseforge.com/minecraft/mc-mods/bbl-core/files/5882261) only tags NeoForge. Neither is a Forge 1.20.1 dependency.

The 1.21.11 and ATM11 `fieldnet` profiles load the exact 7541641 and 8940984 artifacts respectively. See [52056102205](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056102205) and [52054564146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054564146) for active consumers of the shared slot and filter logic. The library's `CreateWorldScreenMixin` sets the new-world flag. It adds no screen. The generic menu base requires a consumer's menu type. The current `CoreCreativeTab` declares a register without any tab entries.

The two standalone library builds were also present and verified by SHA-512 during Creative inventory interactions at `752e99f0c`. For 1.21.1 compare [52276312355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276312355) and [52276306533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276306533) in [52277149365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277149365). For 26.2 compare [52276345806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276345806) and [52276340350](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276340350) in [52277739933](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277739933). The latter is Modrinth 5JLhfU3B. Despite the filename containing 26.1.2, its Minecraft range includes 26.2 and the actual client loaded the file. No dedicated library menu appeared. These tests do not claim the 26.1.2 Routers jar runs on 26.2.
