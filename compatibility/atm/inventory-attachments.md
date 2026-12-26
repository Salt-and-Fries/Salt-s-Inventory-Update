# Inventory attachments

These focused GitHub Actions clients open the publisher's UI and the
desktop attachment. Separate SIU-free references establish the original
artwork. A result covers the named release, loader and revision. It does
not establish full-pack layout or dedicated-server behavior.

## Extreme Sound Muffler

The original launcher is an 11-pixel square beside the player model. In
Character the same widget paints its muted-speaker icon and hover label.
A click opens the publisher's sound editor. Right-dragging a survival
button saves its position through the loader's config writer. The test
reopens Character and checks the saved coordinates. Creative uses its
own offset in the preview area. Closing during a drag cancels the grab
and leaves both stored positions intact.

The [published builds](../../qa/atm/esm.json) use `InvButton` on 1.20.1
and `ESMInv` on later releases. The two pack targets take the original
files from their [pack locks](../../qa/atm/esm.py). Fabric Loader displays
4.06 as 4.6. The [first Fabric 26.3 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885566311)
completed the in-game checks but failed release verification. The
fixture now normalizes numeric version fields exactly as Loader does
while preserving the archive name, release ID and SHA-512 check.
On 1.21.11 NeoForge the focused launch uses 21.11.45, the minimum
declared by Extreme Sound Muffler 4.05.

The [Forge 1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886930666)
and [NeoForge 26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886329256)
show the top-right placement beside the model. In the 26.3 Character
capture, the icon stays clear of the armor and crafting cells and
the hover text appears below it, matching the original. Both 1.20.1
Forge captures show the speaker without a text caption.

| Minecraft / loader | Desktop | Revision | Checks / captures |
|---|---|---|---|
| 1.20.1 Fabric | [51887357686](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887357686) | `434001bb4` | 41 / 7 |
| 1.20.1 Forge | [51887354561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887354561) | `434001bb4` | 41 / 7 |
| 1.21.1 Fabric | [51888615707](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888615707) | `b6535f9d3` | 41 / 7 |
| 1.21.1 NeoForge | [51887367247](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887367247) | `434001bb4` | 41 / 7 |
| 1.21.11 Fabric | [51888612343](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888612343) | `b6535f9d3` | 41 / 7 |
| 1.21.11 NeoForge | [51888609098](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888609098) | `b6535f9d3` | 41 / 7 |
| 26.1.2 Fabric | [51888619715](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888619715) | `b6535f9d3` | 41 / 7 |
| 26.1.2 NeoForge | [51142089532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51142089532) | `e356be69a` | 41 / 7 |
| 26.2 Fabric | [51888626272](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888626272) | `b6535f9d3` | 41 / 7 |
| 26.2 NeoForge | [51888622963](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888622963) | `b6535f9d3` | 41 / 7 |
| 26.3 Fabric | [51887351593](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887351593) | `434001bb4` | 41 / 7 |
| 26.3 NeoForge | [51885563199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885563199) | `da60bc07d` | 41 / 7 |

## TrashSlot

The [Forge 1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886933858)
and [NeoForge 26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886326160)
place the trash can in a continuous tab below the bottom-right corner
of the player inventory. SIU preserves the frame and icon, anchored to
the movable Inventory. The empty slot capture checks both glyph and
backplate pixels. The occupied capture shows the stack count. The moved
tab follows its parent without overlapping player cells.

The hosted checks deposit and recover one item and a whole stack, move
the attachment and verify saved position, use Delete and Shift-Delete,
attempt a locked-slot deletion on the server, toggle visibility and
check the hint. A locked matching source stays intact even in bulk
deletion. The attachment hides in creative and restores the last stored
stack on return. The [release pins](../../qa/atm/trashslot.json) use
the same Balm dependency as other inventory actions. For 1.21.11 the
audited 21.11.5 files come from CurseForge. Modrinth stops at 21.11.4.

A pending hint also survives a non-container background draw. The modern
Balm event can reach the desktop between container callbacks. TrashSlot
requires the native container's coordinates for its hint. Compatibility
lets the native handler run on its intended screens and leaves the hint
pending otherwise. See the [full-pack reproduction](pack-checks.md#storage-and-attachment-follow-up).
At `2ea4b955b`, the background regression, subsequent pickup and other
slot actions passed 72 checks with eight captures on each of 1.21.11
NeoForge [51936478058](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936478058) and Fabric [51936481785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936481785), 26.1.2 NeoForge [51936474323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936474323),
26.2 NeoForge [51936487972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936487972) and 26.3 Fabric [51936484952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936484952).

| Minecraft / loader | Desktop | Revision | Checks / captures |
|---|---|---|---|
| 1.20.1 Fabric | [51888629578](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888629578) | `b6535f9d3` | 70 / 7 |
| 1.20.1 Forge | [51887360784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887360784) | `434001bb4` | 70 / 7 |
| 1.21.1 Fabric | [51888633331](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888633331) | `b6535f9d3` | 70 / 7 |
| 1.21.1 NeoForge | [51161079623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161079623) | `ba8585e30` | 70 / 7 |
| 1.21.11 Fabric | [51887363781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887363781) | `434001bb4` | 70 / 7 |
| 1.21.11 NeoForge | [51888636806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888636806) | `b6535f9d3` | 70 / 7 |
| 26.1.2 Fabric | [51888640234](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888640234) | `b6535f9d3` | 70 / 7 |
| 26.1.2 NeoForge | [51887372486](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887372486) | `434001bb4` | 70 / 7 |
| 26.2 Fabric | [51888647129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888647129) | `b6535f9d3` | 70 / 7 |
| 26.2 NeoForge | [51888643780](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888643780) | `b6535f9d3` | 70 / 7 |
| 26.3 Fabric | [51885575667](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885575667) | `da60bc07d` | 70 / 7 |
| 26.3 NeoForge | [51885572573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885572573) | `da60bc07d` | 70 / 7 |

## Fancy Tab Sections

Starcatcher and wd's Selling Bin use the publisher's section art and
header order. The [Starcatcher fixture](../../qa/atm/fishing.py) supplies
both providers with Lib Tooltips and Fancy Tab Sections. The 26.1.2
profile takes the four files directly from ATM11.

The 1.20.1 and 26.3 comparisons show the green, yellow and blue Selling Bin bars in
their original order, plus Starcatcher's animated header and hook icons.
The separate HUD hotbar leaves less height in Creative. Moving the index
toggle to the top of the left strip keeps the title and page arrows free.
Four section icons fit beneath it at the tested size. Scrolling the strip
reaches the later icons without scrolling the grid. Selecting one jumps
the grid to its section. The 1.21.1 and 26.2 desktop captures show the
hook icon's “Hooks, Bobbers & Baits” tooltip above the grid.

The tests exercise single and Shift collapse, the fixed first banner,
index visibility, tooltip, wheel, jump, item pickup, a vanilla category
and return after reloading resources.

| Minecraft / loader | Original | Desktop | Desktop revision | Checks / captures |
|---|---|---|---|---|
| 1.20.1 Forge | [51887797086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887797086) | [51887787486](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887787486) | `511bdc58e` | 47 / 8 |
| 1.21.1 NeoForge | Same layout | [51887790848](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887790848) | `511bdc58e` | 47 / 8 |
| 26.1.2 NeoForge | [51172112440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51172112440) | [51174720250](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51174720250) | `2b27a1784` | 47 / 8 |
| 26.2 NeoForge | Same layout | [51887793941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887793941) | `511bdc58e` | 47 / 8 |
| 26.3 NeoForge | [51886332212](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886332212) | [51885569531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885569531) | `da60bc07d` | 47 / 8 |
