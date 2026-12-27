# Occultism and Modonomicon

These are isolated GitHub Actions clients and integrated servers, each using
the same original builds as its corresponding pack. [The fixture](../../qa/atm/occultism.py)
selects files from the [pack locks](../../qa/atm/README.md). ATM10 uses 1.21.1
NeoForge with Occultism 1.228.0 (10080419) and Modonomicon 1.123.4 (10412313).
ATM11 uses 26.1.2 NeoForge with Occultism 1.268.1 (10302953),
Modonomicon 2.26.0 (10414142) and Code Defined GUI 1.13.0. Occultism
1.268.1 loads its JEI plugin on client logout while opening a world. Without
JEI even the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234856746) failed, as did [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234876415).
Both ATM11 profiles now include its pack JEI and Mezz Config. This leaves
standalone upstream launch without JEI unresolved.

| Profile | ATM10 original | ATM10 desktop | ATM11 original | ATM11 desktop |
| --- | --- | --- | --- | --- |
| occultism | [cda2fb34](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234851665) | [1a5506b7](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237529959) | [5390ea4f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235980341) | [1a5506b7](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237535562) |
| satchels | [0614a539](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239051162) | [76e768e6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248039847) | [281f5c12](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243535680) | [76e768e6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248045219) |
| occnet | [0a565218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243117650) | [10840d4d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249676926) | [0614a539](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239046053) | [10840d4d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249682034) |
| spirits, first three entities | [44bbae6b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246591449) | [44bbae6b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246601560) | [44bbae6b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246596228) | [44bbae6b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246606465) |

## Machines and inherited menus

The dimensional mineshaft (10 machine cells) and dimensional battlefield
(28 machine cells) open through their actual blocks. Compare the empty and
loaded controls with the original title and texture. SIU removes the lower
36 player slots from the host and exposes them in the inventory window.
On 26.1.2 the native layout required extra title clearance and emitted a
duplicate title. The padding correction followed the first desktop runs. The reruns on
[ATM10 at 5ae740f9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251408094) and [ATM11 at 602b91fd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252287813)
also passed. The loaded ATM11 mineshaft has one SIU title above the native
progress strip and working cells.
The same profiles use the Iesnium Anvil and Spirit Grindstone, taking
actual repair results with Shift and checking input consumption on the
server. Each desktop run recorded 36 checks and eight captures.

## Satchels and tablet

The large storage satchel grows from 117 cells on ATM10 to 119 on ATM11.
The last row and item shading must follow the upstream build. The six common
cases use the main hand, offhand, worn Curios backpack hotkey, both ritual
tiers and ender storage. A matching decoy checks that item type alone never
selects a lock. The probes cover restricted ritual ingredients, final-slot
persistence, forced source replacement, lock release and a new session.
ATM11 adds both hands of the wormhole tablet and keeps the full ring artwork.
The server binds each session to the actual source reference.

The desktop runs recorded 108 checks with six captures and 144 with eight.
At GUI scale 2 in a 1280 × 900 frame, the largest panel cannot fit wholly
beside a centered, locked player inventory. The fixture moves the inventory
to check separation and restores its lock. SIU leaves the chosen lock intact.
Further checks should include player-selected positions and narrow viewports.

## Storage controller, stable wormhole and storage remote

The original requests and periodic replies have no desktop session ID.
`OccultStorage` accepts only known operations from the authenticated, visible
menu, checks the loaded controller and link, and routes replies to that
window. The original controller still determines stock, crafting and cost.
The list uses virtual controls distinct from real crafting and player slots.
Snapshots use an ordered stream per session, capped at 16 MiB with at most
24 KiB per fragment. This shares the Refined Storage Classic framing covered
by [a831ce97](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240048732).

The [first ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243106823) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243112240) withdrawal probes
exposed a cursor loss. Native take and insert handlers send their held-item
reply before broadcasting state. All five published builds use this order.
The original workaround copied the cursor at the moment the outgoing reply
was intercepted. The [shared cursor API](../../docs/markdown/desktop_window_api.md)
now protects the temporary menu cursor from those broadcasts and commits
the result once the server handler returns. The unaddressed mouse reply
stays suppressed so another open terminal cannot receive it. No extra
thread-local cursor state or reliance on the order of replies is needed.
Search later exposed an obsolete hover target on the clear button in
[ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248029404) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248034889). Dispatch now uses the
current native cell hit test and handles mode tabs independently.

The two 10840d4d jobs each recorded 85 checks and 11 captures. They use
actual controller contents (23 emeralds and seven diamonds), a linked
wormhole and a bound remote. They withdraw diamonds, allow only two to fit
back, repeat insertion against full storage and check all five remaining
on the cursor. They also exercise search, clear, mode selection, JEI
emerald-block transfer into the actual remote grid, collection and
conservation. The shared JEI bridge retains station coverage in
[ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243122955) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243128031) at 0a565218.
Reruns with the shared cursor guard at `2eca38256` passed on both pack
loaders, [51893712093](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893712093) and [51893715041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893715041). Each recorded
97 checks and 13 frames. These include the partial and full returns,
the remote recipe, and the linked wormhole.

### Concurrent terminals and populated lists

The original storage menu releases **all** reservations owned by a player
on removal. That works when the player has only one menu. With two desktop
windows, closing the wormhole left the still-open controller available to
another player. Both [52062017183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062017183) and [52062020864](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062020864) reproduced this.
Scoping release to the server menu alone was insufficient. On an integrated
server the client calls `removed` against the same static map
([52063161441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063161441), [52063164589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063164589)). The hosted client menu now leaves
reservation cleanup to the server. The detached server menu releases its
own source only when the UUID matches. A repeated use that toggles the
window shut no longer reserves that position again on return from open.
Ordinary menus keep the upstream release path.

The `occnet` profiles use the publisher's access check with a second
server identity. Initially both terminals reject that player. Closing either
one frees just that position. Reopening, toggling the other window, leaving
with the wormhole open and returning to the save each check the expected
pair of permissions. This exercises a shared JVM and two server identities.
A second network connection and a dedicated server remain untested.

| Release | Original at `de5782864` | Desktop at `de5782864` | Desktop checks / frames |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52064303080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064303080) | [52064300004](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064300004) | 145 / 15 |
| NeoForge 1.21.1 | [52064290226](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064290226) | [52064287207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064287207) | 146 / 16 |
| NeoForge 26.1.2 | [52064296638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064296638) | [52064293599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064293599) | 146 / 16 |
| NeoForge 26.2 | [52064309155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064309155) | [52064306285](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064306285) | 146 / 16 |
| NeoForge 26.3 | [52064315195](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064315195) | [52064312075](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064312075) | 146 / 16 |

The [shelf fixture](../../functional-tests/src/main/java/org/siu/fixture/OccultShelf.java)
seeds 144 item types with seven of each. `occnet-listed` opens with four
rows. `occnet-rows` grows the list to five using the native control on
NeoForge. Forge keeps its fixed four rows. `occnet-tail` scrolls to the
last occupied entry, then a click withdraws that specific item. The server
checks the other 143 quantities as well. The 26.3 original withdraws three
on primary click, the same button issue documented below.

The two light panels showed white text against light gray for their
capacity readouts. The upstream widget constructor treated the intended ink
as a margin. `15a20a3fe` samples the active panel texture at resource
load and chooses dark or light ink for the hosted readout. A missing texture
logs a warning and uses the standard light-panel ink until reload. On 1.21.1
the upper readout moves one GUI pixel away from the clear button. Modern
dark panels keep their white labels. The table above predates this change.

At `f13d0d561` the [26.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066469010) and
[26.3 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066472413) matched the toolbar and capacity
glyphs exactly. All 44, 55 and 55 cell positions agreed on the four-row,
five-row and scrolled displays, including ten empty cells at the end.
The comparator uses the common quantity glyph because tied stacks can
appear in a different order in separate processes.
On [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065855696) at `c010ed57f`, the [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067190069)
at `423158f62` found zero differences in the toolbar and capacity glyphs
and all 36 counts in both states. The [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066729438)
at `2aba52e02` checked all three layouts with the same result.
At `4adcde36f` the [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067712415) matched all
three layouts with zero incorrect counts or changed glyph pixels. For the
upper readout after resize, the original `1008 / 1008` tooltip covered
part of the label. That check uses the unoccluded original at the same
row count after scrolling, before withdrawal. On the light panel the
captured font color changed from `#FCFCFC` to `#3F3F3F` against
`#C6C6C6`, increasing contrast from roughly 1.66:1 to 6.17:1.

### Connected machines

At `c010ed57f`, the 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065847236) and
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065844074) and 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065852829)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065850010) include a second pass with a tame
Djinni managing a furnace. Each desktop ran 162 checks and saved 18 frames.
The side well in `occnet-order` shows five iron ore and the Machines tab
shows the connected furnace. Selecting that furnace moved all five into
storage, emptied the well and queued one order for exactly five. On reopening,
`occnet-order-return` shows the ore in storage. The server still had one
order and no ore in the player inventory or cursor. The manager's movement
was disabled to hold this state for inspection. Delivery by AI, smelting and
retrieval are outside this check.

## Spirits and guidebooks

Use the owner's empty hand while crouching to open a Foliot or transporter.
A timer on a 26.1.2 transporter crashes the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244235933) and
[unadjusted desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244539224) because the native layout lacks
`frame.main.age_bar`. The standard transport ritual has no expiry.
The reference therefore records a timed standard Foliot and permanent
transporter. SIU also exercises the timed transporter by supplying that
single missing native node. Both classic filters (14 virtual cells and
text) and modern item filters retain upstream persistence and ownership.
The entity tests verify real slot contents and close on removal.
[ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248055382) also checks the physical list filter.

The legacy spirit labels share the controller's margin issue. The publisher
also formats the name with explicit gold, which overrides a widget's text
color. SIU samples the two spirit atlases on resource reload and keeps the
bold name, italic job and original wording. On light panels it removes
only the leading gold code and applies a deeper gold. Dark panels keep
the publisher's gold when it has sufficient contrast. Normal screens
retain the original colors.

The [native carrier](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093347357) and [SIU carrier](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093343938)
showed the name changing from `#fca800` to `#5f3300` and the job from
`#fcfcfc` to `#3f3f3f` on `#c6c6c6`. Calculated contrast rose from
1.14 to 6.27 for the name and from 1.66 to 6.17 for the job.
The [Ars wrappers](ars.md) and standalone spirit menus use the same
labels. Forge [52092096151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092096151) and NeoForge [52092107027](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092107027) at
`ceae7bd34` each passed 89 standalone checks with ten captures.
[OccultCapacityTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092561923) at `e817c421f` exercises
the palette with light, medium and dark samples and checks native ABGR
channel order. The dark samples are unit coverage. A resource pack can
still place a pattern behind a label that differs from its sampled point.

Both calling books, the modern familiar tablet and the Dictionary of Spirits
use standalone screens. The managed-machine book needs two linked endpoints
for upstream synchronization. The fixture links it to a placed furnace.
Modonomicon's node view and double-page reader stay native. The original
node view saves state on `onClose` and uses the Escape handler to close the
screen stack. [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252309141) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252314161)
at 602b91fd passed 77 and 84 checks respectively. Both clicked the
introduction node, entered the double-page reader, returned to the overview
and used Escape before reopening the desktop. Neither retained a hosted menu.
The originals at c570556e also completed the introduction, back and Escape
sequence on [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253331353)
and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253336652).
The desktop filters include the final text deletion in the classic editor
and a real filter item on the modern transporter.

## Additional releases

The [release pins](../../qa/atm/occultism.json) extend the four hosted profiles
to Forge 1.20.1 (1.158.0, 8194681), NeoForge 26.2 (1.256.1, 9405797) and
NeoForge 26.3 (1.272.1, 10302959). The 26.2 JEI build supplies MezzConfig
0.6.6 internally. On 26.3 its successor needs the separate 0.7.6 library,
and Modonomicon 2.26.0 requires at least NeoForge 26.3.0.119.

Forge's station group contains only the Dimensional Mineshaft. Its 117-cell
storage bag supports the hand and belt routes. This release has no Battlefield,
Iesnium Anvil, Spirit Grindstone, Ritual Satchel, Ender Satchel or tablet menus.
The Forge [station run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900765230) at `3f0e160f8` passed
24 checks and captured four frames. In `occult-miner-loaded` all three output
rows remain visible, with the seven emeralds in the upper left and space
between the item input and the progress bar.

Forge [offhand use](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900769087) exposed a wrong source in
Occultism 1.158.0. Its item use method advertises slot −1 for the offhand,
but the validity check interprets that value exclusively as a Curios bag.
The [Forge correction](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/OccultOffhandMixin.java)
supplies the actual offhand inventory index to both the server constructor and
the native opening bytes on SIU connections. The equipped key retains its
original sentinel and the native source checks remain enabled.
The unmodified [Forge run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064977054) closed the offhand
screen immediately. At `f13d0d561`, [52066410471](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066410471) first verifies the
server rejects that filled bag with an empty Curios slot. Equipping an
empty second bag lets the original screen stay open for comparison. The
offhand captures show the same 13-by-9 layout with the item in the last
cell. Only the original needs the second equipped bag. It is removed
before the separate worn-bag hotkey check.

Forge also uses a six-argument machine reference and an older guide map.
The original [click location](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900772938) landed on the
locked second entry. The unlocked introductory node sits two rows higher,
at (62, 176) at the hosted 1280 × 900 scale 2. The 26.3
[Escape timeout](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898975063) was a separate input error.
The observer now sends the platform Escape key and the default inventory
binding instead of fixed GLFW numbers.

| Desktop probe | Revision | Checks | Captures |
| --- | --- | ---: | ---: |
| 1.20.1 satchels [51902803115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902803115) | `0de0b8ca5` | 55 | 5 |
| 1.20.1 spirits and guides [51902806894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902806894) | `0de0b8ca5` | 89 | 10 |
| 1.20.1 network [51902920415](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902920415) | `4b09ee5e3` | 106 | 13 |
| 1.21.1 network [51902931341](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902931341) | `4b09ee5e3` | 106 | 13 |
| 26.3 network [51902916202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902916202) | `4b09ee5e3` | 106 | 13 |
| 26.2 network [51898971003](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898971003) | `b68332f02` | 97 | 13 |
| 26.3 spirits and guides [51900757674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900757674) | `3f0e160f8` | 96 | 11 |

The [original Forge guide](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902015617) at `337d9f06e` recorded eight frames.
Both `occult-intro` captures retain the two-page spread, close mark, dimmed
map and category tabs. The two earlier Forge desktop attempts at that
revision failed before startup on an unrelated Crafting Tweaks mixin.

The [first Forge network run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900778073) projected the later upward-expanding
item grid onto Forge's fixed-height panel. This left a large blank band
above the list and cut off the machine tab. The [layout](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/OccultStorageWindow.java)
now recognizes the positive crafting grid origin. It anchors the tab pair
at the first crafting row and measures the title before centering the body.
Against the [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902923886), `occnet-controller` retains the
complete search strip, both item counts,
both tabs and the order slot. `occnet-machines` selects the entire furnace
tab. The partial-capacity check fills the second physical storage slot to
two below its limit and removes only those fixture items after the test.
Later builds use the global limit.

On [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900761603), left click withdrew three of seven diamonds.
The common publisher handler treated SDL left as packet button 1, meaning
half a stack. The [26.3 translation](../versions/26.3/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/OccultTerminalButtonMixin.java)
applies to the hosted controller, wormhole and remote, leaving the event
passed to child widgets intact. Alongside full withdrawals on every route,
the wormhole now verifies a secondary click withdraws three, a second
deposits one and the primary click returns the last two. Client and server
must agree at each step. The [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902927242)
shows the same purple strip, dark body and controls as the hosted terminal.
In `occnet-filled` the recipe browser and inventory remain separate. Nine
emeralds are in the grid and fourteen remain on the network.

Additional routes on `36452a949` use the same checks with these release pins.

| Profile | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- |
| 1.20.1 occultism | [52064974158](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064974158) | [51900765230](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900765230) at `3f0e160f8` | See Forge station above |
| 26.2 occultism | [52064948016](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064948016) | [52064944871](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064944871) | 60 / 10 |
| 26.3 occultism | [52064954119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064954119) | [52064951317](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064951317) | 60 / 10 |
| 26.2 satchels | [52064959692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064959692) | [52064956780](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064956780) | 156 / 10 |
| 26.3 satchels | [52064965337](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064965337) | [52064962665](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064962665) | 156 / 10 |
| 26.2 spirits | [52064971110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064971110) | [52064968255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064968255) | 96 / 11 |

In the 26.3 `occult-battle-loaded` pair, seven emeralds occupy the first
slot of the five-by-five array. The other three inputs and the progress
strip remain exposed beneath a single title. The 26.2
`satchel-tablet-offhand` pair retains the entire vortex, center cell and
eight surrounding cells with the compass in the upper left. These are
scale-2 checks. Narrow layouts and alternate resource packs need separate
review.

## Independent Modonomicon targets

Across the twelve Modonomicon releases listed in [targets](targets.csv) the
book manager owns normal book screens. This does not demonstrate every
book's content, Fabric behavior or the newer optional associated-entry
tooltip. The pack's ATM11 Dictionary of Spirits contains no associated-item
entries. A content pack defining one is needed to test holding Alt over a
linked stack. The listing's 26.1.2 NeoForge 2.27.0 also differs from the
actual ATM11 build.

## Fireproof Boats shared chest route

The [boat fixture](../../qa/atm/boats.py) also exercises inherited storage.
All originals at 8614c079 use `minecraft:generic_9x3`, 27 physical boat
slots and 36 player slots. The early desktop observer treated a synthetic
Shift as held on older clients even when the game saw a plain click. Real
hosted Shift input now confirms quick transfer. Each desktop recorded 25
checks and three captures, including the same real boat after reopening.
The server verifies the 11 diamonds and seven emeralds. Removing the ridden
boat closes the session. Both layouts retain the original title, including
the shorter Forge name. Alternate scales and multiplayer still need checks.

| Release | Original at 8614c079 | Desktop |
| --- | --- | --- |
| 1.20.1 Forge, 4962737 | [51250253113](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250253113) | [602b91fd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252303829) |
| 1.21.1 NeoForge, 6426055 | [51250257606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250257606) | [01e91147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251936166) |
| 26.1.2 NeoForge, 9143580 | [51250262317](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250262317) | [602b91fd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252298532) |

At `4adcde36f` a second crimson chest boat has the same title and menu type
as the first but holds three diamonds. The server checks the exact entity
backing the open menu and both cargoes. Moving only the second boat beyond
reach closes its session while the first remains nearby. Returning it,
reopening, then riding the first boat preserves each load. All three
desktops passed 50 checks with seven frames. The five paired storage
views per release have zero changed pixels across the entire 324 × 108
grid, including the item counts. All title glyphs match in the themed
title bar at GUI scale two.

| Game | Original | SIU | Comparison at `e6277bc13` |
| --- | --- | --- | --- |
| 1.20.1 Forge | [52067737032](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067737032) | [52067734011](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067734011) | [52068721070](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52068721070) |
| 1.21.1 NeoForge | [52067743204](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067743204) | [52067740315](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067740315) | [52068724004](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52068724004) |
| 26.1.2 NeoForge | [52067749857](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067749857) | [52067746550](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067746550) | [52068726804](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52068726804) |
