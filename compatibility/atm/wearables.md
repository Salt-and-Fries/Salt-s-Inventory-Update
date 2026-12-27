# Curios, Accessories and Aether equipment

## What opens

The Character window owns the equipment controls. Curios and
Accessories each attach one panel four pixels above Character.
Clicking the other provider transfers the selection. Aether's Cloud
changes the contents of Character itself and embeds a session without
creating another inventory. Normal inventory remains independent.

Curios G opens a grid beside the player model in the original client.
The desktop moves that grid above Character, keeps the order of the
native slot icons and reserves space above the right edge for the
cosmetic tab. The purple tab and slot backgrounds identify cosmetics.
An eight-pixel render switch remains clickable at its rightmost pixel,
including when a scrollbar takes space out of the grid. The QA
datapack supplies eleven visible groups and 35 items' worth of
equipment space with matching cosmetic slots.

The native Accessories H action opens the original screen on 1.20.1.
On 1.21.1 the original client first offers a choice between the classic
and experimental screens. Both native styles were captured. The attached
desktop panel exposes all available pairs directly. Each functional slot
shares a row with its cosmetic slot, 19 pixels center to center. Only
the functional slot has a render switch. Character supplies the player
preview. The desktop does not copy the original screen's second preview
or put another copy of inventory below the slots.

## Hosted equipment runs

Each original runs the publisher files without Core or Compatibility.
The desktop figures count passed checks and captured frames, including
the shared launch and shutdown checks. These are small hosted clients
with an integrated server. They do not measure the performance of a
full pack or a separate dedicated server.

| Target | Curios | Accessories | Original | Desktop | Checks / frames |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 Forge | 5.14.1 | beta49 | [51915194640](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915194640) | [51915552079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915552079) | 110 / 21 |
| 1.20.1 Fabric | — | beta.49 | [51915198168](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915198168) | [51916189725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916189725) | 42 / 6 |
| 1.21.1 NeoForge | 9.6.1 | beta.54 | [51914374671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914374671) | [51915547225](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915547225) | 110 / 21 |
| 1.21.1 Fabric | — | beta.54 | [51914428029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914428029) | [51914416507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914416507) | 41 / 6 |
| 1.21.11 NeoForge | 14.0.0 | — | [51915206340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915206340) | [51915543577](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915543577) | 75 / 15 |
| 26.1.2 NeoForge | 15.0.1 | — | [51915209948](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915209948) | [51915539987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915539987) | 75 / 15 |
| 26.2 NeoForge | 16.0.1 | — | [51915214648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915214648) | [51915536042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915536042) | 75 / 15 |
| 26.3 NeoForge | 17.0.2 | — | [51914432111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914432111) | [51915532505](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915532505) | 75 / 15 |

The Forge and NeoForge desktop runs above used `307fe279e`. The
Fabric 1.21.1 pair used `0a57c7b84`. Fabric 1.20.1 used `fd4f721b8`
for the desktop. The other originals used
`0a57c7b84` on 1.21.1 and 26.3 and `15d67ed05` elsewhere.
The 1.20.1 standalone Curios file defaults to `CuriosScreenV2`.

* Curios transfers a diamond stack in and out of both pages. The
  integrated server then grows the ring group from eight to 100.
  At GUI scale three the scrollbar, tooltip and cosmetic tab remain
  visible. Scrolling and moving Character to each corner keep the
  panel inside the screen. Shrinking to eight invalidates a queued
  click for ring 99. The server must leave the cursor unchanged.
  The [initial 26.3 attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914420534)
  had no overflow. Modern Curios defers modifier updates until
  its datapack configuration has loaded. The fixture applies that
  configuration through the publisher before editing capacity and
  checks both server sizes independently of the client layout.
* Accessories equips a stick and cosmetic feather with native slot
  validation, distinct markers and typed custom data. The checks
  inspect both live provider inventories and their render flag.
  They move Character, close it, reopen through H and return the
  same tagged items. On paired releases they switch from Accessories
  to Curios and back while holding seven diamonds. Each transition
  must leave one session and preserve the carried stack.

## Cloud and nested providers

ATM10's Aether 1.5.10 includes Accessories beta.48. The
[original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914991675)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914988029)
ran at `b3d41a907`. Both move the player preview to the left
and place the two columns of equipment between armor and crafting.
The iron ring moved from inventory to the upper ring slot. The same
Cloud layout appeared with Fabric 1.21.1 Aether 1.5.11 at `fd4f721b8`
in original [51916206601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916206601) and desktop [51916202852](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916202852).

The original checks stopped short of comparing H from Cloud. Opening
general Accessories on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088046300) and
[Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088043147) disproved the earlier expectation that
the equipped ring should also appear there. Aether reserves six unique
groups on these releases. SIU appended every capability container after
enumerating the groups, so the generic window exposed Cloud-only gear.
The 1.21.1 menu now follows `SlotGroupLoader.getGroups(level, true)`,
skips the reserved group and tracks the backing containers of displayed
groups only. Public slots such as the general ring remain available.

The [NeoForge pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091218993) and
[Fabric pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090556307) show the general provider with
no equipped Aether ring. The profiles verify the private slot on both
sides, return to Cloud, remove the ring and require exactly one in the
player's inventory. See [all four runs](vessels.md#skyroot). The separate
public-group Wearables controls passed on NeoForge [52090212371](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090212371)
at `d4944419d` and Fabric [52089607379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089607379) at `e8c5c1b13`.

Forge 1.20.1 has a different ownership rule. Aether 1.5.2 embeds Curios
5.6.1 and marks all six of its groups private. With the published
defaults, the [original Cloud](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914999490)
and the [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916948572)
keep the iron ring out of a general Curios panel. The desktop verified
the six private groups, no general launcher and the ring's return.
The separate `cloudcurios` fixture adds eleven public groups. On this
older API a tag qualifies the diamond for the head group. The newer
`curios:all` validator alone had left the slot rejecting diamonds in
[51916952306](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916952306). No eligibility rule changes in the shipped mod.
The corrected original [51918026861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918026861) and desktop
[51918023682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918023682) ran at `de109df3b`. The desktop
passed 92 checks across 19 captures. The original's narrow scroll
column became an attached four-row grid with the same helmet,
necklace and bag sequence. Equipment and the purple cosmetic grid
both accepted and returned the four diamonds. The ring remained
exclusive to Cloud throughout the provider switch. The new
[native provider capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088049487) also verifies the
switch via G with the ring still reserved by Cloud.
With the Aether-only setup, [51919093627](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919093627)
also pressed G in Cloud. The desktop applies the same availability
check to the shortcut and the hidden button, so neither replaces
the equipped view with an empty grid.

The current Curios menu separates the newer reset callback from
the base slot layout. Both releases check the actual slot counts and
backing inventories. This avoids loading an interface absent from
5.6.1 while preserving the callback on 5.14.1. The latter passed all
110 checks on the [standalone Forge profile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916960431)
at `c77e6aa92`.

## Keyboard and persistence

With persistent windows enabled, dismissing a workspace hides its
equipment session. The first world shortcut must restore it. In
[51917211933](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917211933) H reopened the desktop but then toggled
the restored Accessories panel closed. Both providers now ask Core
to resume the workspace first and select the requested panel only
when the current Character lacks that live view. A button on the
active desktop can still close the selected panel. The probes check
the same session ID before and after dismissal, one live session
and a visible owner. Forge [51918788374](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918788374) and Fabric
[51918791113](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918791113) passed these checks on 1.20.1 at `cea8941b3`.

The timing of a synthetic keystroke matters here. Injecting a queued
click in the middle of the end-of-tick listeners could skip SIU's
Curios listener ([51918244465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918244465)) or the Accessories
listener ([51918785029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918785029)). World probes now feed a
press and release through the keyboard handler at tick start.
Desktop probes use the same keyboard handler while the window
is open. The tests do not change either provider's key bindings.

## Equipment, Inventory and the recipe browser

With JEI installed, the [ATM10 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919556532)
and [ATM11 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919195918)
passed the keyboard and search checks. Typing G and H into the focused
filter leaves the panels alone. With focus released, G opens Curios and
H toggles the browser on the active desktop. On 1.21.1, switching to
Accessories and back via Character keeps the same JEI tab and the
filtered crafting table result. Closing the panel leaves the browser,
Character and Inventory open. These clients use selected pack files.

The 1.21.1 captures above also showed the first Inventory column
under the equipment panel at GUI scale 3. The panel already had its
final size when it docked, so the old resize check missed it. On first
attachment Core now checks for an overlap and fits an automatically
placed Inventory around the visible windows, including the browser.
Manually placed, pinned or explicitly locked Inventory stays put.
Switching providers after a deliberate drag tests that distinction.

Reviewed the replacement frames at `e6df23b69`. Both provider grids
now leave all nine Inventory columns visible. The layouts with JEI
keep the browser clear on the right.

| Desktop | Run | Checks / frames |
| --- | --- | --- |
| 1.20.1 Forge | [51920599422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920599422) | 128 / 23 |
| 1.20.1 Fabric | [51920602628](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920602628) | 49 / 7 |
| 1.21.1 NeoForge | [51920676559](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920676559) | 163 / 29 |
| 26.1.2 NeoForge | [51920673288](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920673288) | 107 / 20 |

The remaining desktop runs at `f9bfcb8b4` covered the same initial
placement and persistence with one provider. The 1.21.1 Fabric
[Accessories capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922012055)
passed 48 checks and produced 7 frames. Curios on
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922016019),
[26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922020225)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922024422)
passed 82 checks and produced 16 frames each. All four resumed with
the equipment grid above Character and with the first column of
Inventory accessible. The JEI interaction cases run on the two
pack releases in the table above.

## Fabric 1.20.1 rendering

The first [visible equip](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915202502)
crashed when Accessories beta.49 loaded its vertex consumer without
Sodium. The publisher ships a plugin to check for Sodium but neither
mixin configuration lists that plugin. The 1.20.1 Compatibility plugin
checks for the Fabric provider and the absence of Sodium's writer
class. On the affected consumer it removes the unavailable interface
and its exact bulk-write method together, retaining all vanilla
vertex operations. The published files remain unchanged. The
standalone hosted profile checks that the consumer loads without the
writer and renders both equipped items before and after the toggle.

The Aether profile covers the other rendering path. Original
[51917222101](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917222101) and desktop [51917218127](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917218127)
ran with Sodium 0.5.13 and Indium 1.0.36 at `18c579a33`.
The desktop confirmed the writer was present and switched from
Cloud to the general Accessories panel and back with the ring in
place. Both clients showed the same eight equipment cells in two
columns and the same ring position. The hosted launcher uses the
Minecraft 1.20.1 LWJGL 3.3.1 distribution for this pair. Loom's
3.3.2 snapshot triggered Sodium's startup check in the earlier
[51916193887](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916193887) and [51916198943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916198943)
runs. Sodium's checks stay enabled.

The Fabric comparison sheets for [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918030439)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918033624)
also show the original flame, freezing arrow, incubation meter and
book pages. The workstations retained the native slot arrangement
without the inventory underneath. The Book of Lore kept the
inspected item and the two navigation arrows on the book window.
Next and Previous changed the description in the original order.

## Publisher diagnostics

[The original Forge 1.20.1 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914424372)
reported two upstream mixin errors. Accessories beta49's private
interface injector for inventory predicate matching was rejected,
and a bundled Fabric API villager trade callback could not capture
its local variable. The hosted equipment interactions passed with
the same files. Inventory predicates over worn gear and those
villager trade callbacks remain outside the equipment checks.
