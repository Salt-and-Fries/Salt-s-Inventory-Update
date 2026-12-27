# Modern Dynamics attachment windows

The [hosted profiles](../../qa/atm/flow.py) cover 1.20.1 Fabric and
1.21.1, 26.1.2, 26.2 and 26.3 NeoForge. Use the barrel-facing end of a real
pipe to mount and open an extractor, attractor or filter. Each of these
three layouts has both item and fluid versions. The profiles interact with
the two extractors in depth and compare the other four layouts at opening,
with a separate inventory and clean dismissal.

## Rendering and ownership

The [layout](../modern-dynamics/src/main/java/com/salts_inventory_update/compat/nativewindows/FlowWindow.java)
keeps the central controls, four upgrade cells on the left and the animated
redstone tab on the right. Only the visible tab rectangle takes input. A
normal rail is 82 pixels tall. A widget extending below it requires the
publisher's 98-pixel rail. The mode button for high redstone stays at its
native location as the tab unfolds from 22×22 to 112×97.

* The native `pipe-md-fluid-signal` in [52037141210](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037141210) showed water and a
  complete recipe button. Although [52037138062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037138062) passed its state checks, the
  desktop showed an empty well and clipped the button. The publisher paints
  fluids through an empty item slot. The template now permits this native
  decoration solely on fluid configuration slots. The desktop checks a
  12×12 region in the well and uses the real question-mark button to open
  the JEI upgrade category where the publisher provides it. The captured
  water, full button and successful JEI return in [52039320821](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039320821) preceded a
  separate transfer failure.
* On 1.20.1 Fabric ([52039327434](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039327434)) and 1.21.1 NeoForge ([52039314294](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039314294)) the
  legacy tab expanded but showed a plain red panel. The attachment screen
  and all three mode buttons shared a raw scissor based on the full game
  window. During desktop capture they now use the captured panel's origin,
  scale and pixel height. The four-pixel inset stays intact. The hosted
  checks count actual title and body pixels on both extractors.
* A hopper increases the active sample count from three to five. The four
  upgrade cells and fifteen sample cells are unavailable for general
  storage. The server mirrors only changed attachment samples. In [52037131266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037131266)
  the 1.21.1 publisher's nonempty stack codec rejected a cleared well.
  A session-bound clear message now sends only the index on that release.
  Nonempty variants keep the publisher's codec.
* For an item extractor the comparator unlocks advanced buttons. The
  publisher masks disabled NBT, routing and oversending values on read but
  can still store them. The server checks the advanced upgrade before
  applying those updates. The hosted fixture tries locked routing, installs
  the comparator, changes the extraction limit with both buttons, and
  changes item matching, NBT and routing. It also exercises fluid inversion.

## Input differences

On **1.21.1** the stock menu in [52039317657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039317657) moved the bucket into the
hotbar, leaving the sample empty. SIU reproduced this in [52039314294](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039314294).
File 6787236 reads the cursor during Shift-click. The hosted correction
changes only that read in `trySetFilterOnShiftClick`, on the active
server session, to use the selected player slot. The original profile
checks the precise upstream result before recovering by ordinary carried
click. The SIU profile requires a single Shift-click to populate water
with the intact bucket still in its original cell.

On **26.1.2** the stock client [52039323987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039323987) already used the correct slot.
In the desktop [52039320821](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039320821) the sample was blue but the bucket also moved.
The first native action copied a filter without changing stock. Core took
unchanged stock to mean that it should dispatch a second transfer, which
moved the bucket to the hotbar. The [server contract](../../docs/markdown/api_reference.md#desktopserverwindowhandler)
now gives one explicit native dispatch ownership of that gesture even for
a rejected transfer or sample. An unhandled gesture retains ordinary routing.

On **26.3** the original listener in file 9567172 compares left-click to
GLFW zero. The [original run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320214093)
could not open the tab. SIU adapts only the listener's comparison. The
reference driver records any missed SDL click before a diagnostic attempt
using the legacy value. Such captures carry a diagnostic suffix. Any missed
physical toggle fails the reference run even if the later steps succeed.
The SIU path always requires ordinary SDL clicks.

## Regression evidence

Before adding the comparator actions, the following focused GitHub runs proved
the rendering and single-dispatch corrections.

| Release | Original | Desktop | Observed result |
| --- | --- | --- | --- |
| 1.20.1 Fabric | [52039330900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039330900) | [52041000562](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041000562) | 135 checks, 18 frames, both flyouts legible |
| 1.21.1 NeoForge | [52040700560](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040700560) | [52041003575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041003575) | 144 checks, 19 frames, both flyouts legible, Shift sample leaves the bucket in place |
| 26.1.2 NeoForge | [52039323987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039323987) | [52040697332](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040697332) | 145 checks, 20 frames, refill survives the JEI round trip |
| 26.2 NeoForge | [52040706984](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040706984) | [52040703644](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040703644) | 145 checks, 20 frames, refill and server restoration |
| 26.3 NeoForge | [52040713922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040713922) **failed** | [52040710323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040710323) | 145 desktop checks, 20 frames with physical SDL input |

The two legacy desktop jobs at `b85c5d5c5` each counted 177 gold title
pixels and 634 light text and control pixels on both open flyouts. Water
occupied all 144 sampled pixels. Looking at the images still exposed a
colour discrepancy. The water in `pipe-md-fluid-signal` on 1.20.1 and
`pipe-md-fluid-refilled` on 1.21.1 looked lighter than the original.
The raw sprite draw had replaced the opaque well's alpha, so the final
desktop composite added the background a second time. The legacy capture
preserves that alpha during the sprite draw and restores the original colour
mask afterwards. Pair review now measures mean RGB channel changes on the
central 12×12 GUI pixels, allowing independent texture animation.

The three 26.x desktop jobs at `31e990536` kept the bucket in its original
cell after filling the empty attachment. The 26.3 reference on that revision
recorded each failed physical click in `pipe-md-open-tab`, `pipe-md-folded`,
`pipe-md-fluid-open-tab` and `pipe-md-fluid-folded`. It saved each failure
with a `-missed-physical` suffix, then tried the old button number. The two
`-signal-diagnostic` views show the expected high signal, control status
and three buttons. They were useful for comparison with the SIU signals.
The deliberate final `pipe-md-physical-tabs` assertion failed after all six
openings and the reload. These 22 reference frames do not constitute a
passing original run.

The five publisher files expose the same buttons. `IoAttachmentItem` enables
the extraction count and routing for both extractor and attractor. Filters
omit those two controls. The standard attachments do not enable a destination
stock cap or oversending button. The packet handler checks the attachment's
own supported settings before applying an update.

## Controls and artwork after the comparator extension

The item extractor starts with no comparator upgrade. Attempts to toggle
advanced routing must leave both the client and the integrated server on
the basic mode. Shift-clicking a comparator then unlocks the controls.
The test reduces, restores and reduces the extraction limit again to 8.
It checks matching, NBT comparison, routing and fluid matching on the
server, then reopens the attachment to check the saved values.

| NeoForge target | SIU | Checks / frames | Original | Paired review |
| --- | --- | --- | --- | --- |
| 26.1.2 | [52042906639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042906639) | 174 / 20 | [52041924025](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041924025) | [52043495920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043495920) |
| 26.2 | [52043921137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043921137) | 174 / 20 | [52043292005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043292005) | [52044690070](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044690070) |
| 26.3 | [52043924765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043924765) | 174 / 20 | [52040713922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040713922) **failed** | Physical SDL checks on SIU only |

The two successful pairs found no changed pixels in the six layouts'
sample grids, settings, rate controls, upgrade rails, recipe buttons or
folded tabs. The largest mean channel change for the animated water was
zero on 26.1.2 and one on 26.2. The 26.3 SIU run shows the open item
attachment at 8 with a high signal requirement, its routing arrow, both
upgrades and the full recipe control visible.

On the two older renderers, the initial paired reviews [52042785598](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042785598) and
[52042788797](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042788797) showed a mean water channel change of 86. They also found
280 physical pixels that were two RGB levels lighter on the disabled
routing arrow. The publisher's atlas contains 70 partially transparent
texels in the icon. The setting-button capture now keeps the panel alpha
during the icon blit and restores the publisher's default blend factors.
The next pairs [52044245506](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044245506) and [52044686194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044686194) measured zero changes for
the six panels, with a remaining water channel change of 28.

The original draws the hopper upgrade before the fluid sample. Finishing
the vanilla item batch disables blending. SIU draws those ordinary item
slots separately, so the sample had blended with the grey well. The
[legacy capture](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/FlowScissorMixin.java)
now disables blending just for the direct sprite draw and restores it on
exit. The original shader still discards transparent pixels.

| Legacy target | SIU at `cad247deb` | Checks / frames | Original | Paired review |
| --- | --- | --- | --- | --- |
| 1.20.1 Fabric | [52044657734](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044657734) | 162 / 18 | [52043288507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043288507) | [52045512327](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045512327) |
| 1.21.1 NeoForge | [52044654193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044654193) | 171 / 19 | [52041930436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041930436) | [52045509028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045509028) |

Both paired reviews at `628d778ec` measured zero changes to the sampled
panel regions across the six layouts. The maximum integer mean channel
change was zero for the initial water and its refill in both releases.
The Fabric sample and NeoForge open signal view now show the original
deep blue with the bucket in the separate inventory. The open flyout
keeps its title, signal choices, status and required signal readable.
Measurements cover those specific regions and animation frames.

After extracting the shared legacy fluid renderer, the 1.21.1 desktop
[52076495959](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076495959) on `12a02fdf7` retained the original water colors.
The comparison with [52041930436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041930436) in [52077503490](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077503490) measured zero grid
differences and zero mean water channel change in both filled frames.
