# Create on 1.20.1 and 1.21.1

These are the three original Create targets. The [newer Fabric ports](create-fly.md)
use a separate menu registry and network handlers. The hosted `create`
profiles share world setup and `fly-*` image names with those ports,
but check each menu against `com.simibubi.create.content` and the game's
`create:` registry entries. Each [profile](../../qa/atm/create.py) uses the
publisher JAR rather than a substitute menu.

| Profile | Release | Original run at `6d42999e8` |
| --- | --- | --- |
| `create-1.21.1` | ATM10 NeoForge 21.1.268, Create 6.0.10, file 7963363 | [51922821392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922821392) |
| `create-1.20.1` | Forge, Create 6.0.8, file 7178761 | [51922830586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922830586) |
| `create-1.20.1-fabric` | Fabric, Create 6.0.8.1 build 1744, version HAqwA6X1 | [51922833784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922833784) |

Each reference opened the 15 routes below and captured inventory after
resource reload. The Frogport and Postbox share a menu. The hosted checks
complement the [older development suite](../../functional-tests/create-window-overhaul/suite.py).
That suite also covers add-ons, machinery and alternative window sizes.
Its historical results are separate from these packaged runs.

## Desktop behavior

The adapters retain Create's atlases, native menu and validation code.
The SIU title strip carries window controls. The toolbox summary, filter
rules, parcel slots and request selectors remain with their original
panels. Only the actual parcel slots participate in inventory sorting.
The [comparison tool](../../qa/atm/FrameReview.java) aligns the controls
and slots as a group for each opening. It does not align individual cells
to hide offsets. Separate player windows, title controls, companions,
reference-only inventory labels and desktop-only actions need visual review.

| Opening | Interaction and server witness |
| --- | --- |
| Red Toolbox | Deposit and withdraw a real stack through the visible slots. Check both server transitions. |
| Schematicannon | Open settings and persist Skip Missing. |
| Schematic Table | Verify the native table and widgets on opening. No schematic files are uploaded. |
| Frogport and red Postbox | Use the pencil, type Harbor and confirm each block's saved address. |
| Stock Ticker | Add a filter and save the Supplies category. |
| Blaze Burner beside a Stock Ticker | Interact with the active stock keeper to open the request board. |
| Redstone Requester | Place a ghost reference, scroll from one to four, type Foundry and allow partial requests. Check the saved count, type, policy and destination after menu removal. |
| Factory Gauge | Place a tuned gauge with its item, select a panel and copy a reference. |
| Crafting Blueprint | Hang the blueprint with its item and interact with the entity. Check the ghost slot and the full returned stack. |
| List Filter | Set deny mode, insert a reference and clear it. |
| Attribute Filter | Add a rule from a sample, verify the server's selected rule count, clear it and verify again. |
| Package Filter | Edit the destination and read it from the held item after closing. |
| Linked Controller | Fill all twelve frequency references from three diamonds. Verify the saved bindings, unchanged real stack, empty cursor and released hand slot. |
| Schedule | Add a Travel to Station instruction, name it Depot, accept and read the station from the held schedule. |

The original package filters and addresses accept legacy character events.
The first desktop pilots used the later event object in the harness. After
correcting that input path, [the 1.21.1 pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923956270)
and [the Forge pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923959409) both showed Depot in the
instruction editor and recovered it from the saved server schedule, but
timed out checking the text field. The newer port registers that field
directly on its screen. Here it belongs to the nested editor overlay. The
client check now reads the overlay and the server check remains independent.

At `00b637046`, [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925152233),
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925157185) and
[Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925162182) each passed 313 checks with
38 captures. The compact editor keeps its text and blinking caret between
the trash and confirm buttons. Accepting restores the timeline with Depot,
the five-second wait and the add controls. The server read the destination
after the hand slot was released. The requester also retained its exact
quantity after closing, when saving a generic ghost rack alone could
otherwise reduce each count to one.

The aligned opening comparisons on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925867671),
[Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925997962) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926001114)
reported 14 of 15 measured panels identical on each port. In each case
the schedule differed at four of 181,152 pixels. The aligned request
board matched all 341,088 sampled pixels, including search, list and
footer. These counts do not cover the exterior 3D previews.

The side-by-side images exposed a separate defect. The toolbox lid stayed
closed on the desktop, including during transfer, while the corresponding
native preview opened. Create's animated container behavior recounts
only the player's current vanilla menu. It therefore lost detached
viewers of toolboxes and parcel ports on the next update. The toolbox's
automatic restock predicate also missed the player editing that toolbox.

[CreateOpenersMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/CreateOpenersMixin.java)
keeps Create's own player scan and open/close notifications. It increments
the count once for a nearby player whose visible detached menu has the
expected class and the very same holder, excluding anyone already counted
through the active menu. The [toolbox check](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/CreateToolboxMixin.java)
passes the same ownership information to Create's normal unequip logic.
No synthetic player menu is installed. Both the player and the physical
container must remain the same for the session to qualify.

At `2258d1259` the [1.21.1 original Create adapter](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926863810)
and [26.3 Fly adapter](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926866778) both showed the lid fully
open alongside the checkmark in `fly-toolbox-open`, with both drawers
extended outside the panel. The active server counts were one for the
toolbox and both parcel ports. All returned to zero after closing. The
toolbox also reported the active viewer during editing and cleared that
state on release. These two jobs still had separate logistics failures.

## Parcel and order checks

After each empty port capture, the desktop attempts to insert eight iron
ingots. The ingots must stay on the cursor. A real cardboard parcel then
moves in and out again. Both server transitions check inventory totals.
[The first logistics run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925851351) confirmed these
transactions. The stock board showed Foundry, the Request Sent banner
and 11 remaining diamonds, but its server package assertion failed.
A sent banner alone cannot prove that the packager made the requested
delivery. The probe reads the chest and the packager's complete nine-slot
parcel and records the actual contents on disagreement.

[The next 1.21.1 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926863810) found all sixteen diamonds in the
chest and no parcel. Create projects the expected item count locally, even
if the order never arrives. Desktop handled Create's periodic stock
polling as a mutation, competing with actual orders. On 1.21.1 polling
now uses the publisher's own read-only block query. Stock actions keep
their authenticated order. The older `create:main` channel multiplexes
polls and orders, so all messages for this menu keep their order there.
No purchase, item or quantity is inferred from client state.

At `8c3dbfb7b`, [the ATM10 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928781002) and
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928784321) each passed 368 checks with 46
captures. [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929610186) at `9cc034f6d` matched
those totals. Its requester showed the Send Diamond x4 tooltip over the
ghost slot, with the Foundry label and partial-order controls still clear.

Searching for diamond, selecting one and scrolling up four times produced
one Foundry package of five diamonds.
Ordering another without removing the first retained the held parcel
and queued exactly one more with one diamond. The chest still held ten
diamonds and all eight iron ingots. The address persisted on close.
The request board's second receipt also showed ten remaining.

The requester writes its ghost inventory on removal. The configuration
must apply after that write, or the original menu can reset amounts to
one. The [shared menu hook](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/CreateHolderMixin.java)
stores the final action on the actual menu. It rejects another target
position and checks world, chunk and block identity again at removal.
This replaces two static weak maps and allows the Fabric port to use the
same ordering. The 1.21.1 package filter uses the publisher's address
packet directly. Adjacent unsent complete edits may replace each other.
This removes a synthetic rename channel for that field. The separate
stock keeper close still saves address and hidden categories together.

## Ponder and movement

[PonderFocus](../shared/src/main/java/com/salts_inventory_update/compat/create/PonderFocus.java)
uses the standalone Ponder library bundled by these releases. The library
owns key remaps, loader modifiers, tooltip visibility, scene registration
and playback. SIU yields a movement binding when the hovered item has
an active scene. The [Fly versions](create-fly.md) bundle a different
Ponder implementation with the same default W shortcut.

At `4db11cc77` all three originals opened the mechanical press scene
and returned to inventory. The Fabric desktop passed 381 checks.

| Version and loader | Original | Desktop |
|---|---|---|
| 1.20.1 Fabric | [51935831710](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935831710) | [51935828579](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935828579) |
| 1.20.1 Forge | [51935825336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935825336) | [51935822039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935822039) failed walking after Ponder |
| 1.21.1 NeoForge | [51935818955](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935818955) | [51935815534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935815534) failed walking after Ponder |

Forge and NeoForge both suppress `KeyMapping.isDown()` for in-game
bindings in a GUI. The movement handlers then apply their own input
to the player. They also polled the raw keyboard a second time, bypassing
the tooltip reservation and the hosted fixture's physical key input.
The handlers now consume the same per-key result as Core. The regression
check observes the player's actual movement input after the loader callback,
including press and release with the cursor over and away from a scene.

Both desktop reruns at `e70ddfa48` passed 381 checks and captured
48 frames each. [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937357980) and
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937361416) suppressed walking while
the player held W over the Mechanical Press. Returning from Ponder
left the same desktop available. W moved the player over an apple
and releasing W cleared forward input.

The standalone window controls suite initially omitted its simulated
held key on [51937341262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937341262), [51937344747](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937344747) and
[51937347867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937347867). Those runs sent keyboard events while
the hardware polling path continued to see W as released. The source
and packaged launchers now install the same polling fixture as the
ATM tests when checking the controls or running complete Core checks.
[51937337880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937337880) stopped before gameplay because the Forge
mapping for a protected constructor used duplicate parameter names.
The Ars fixture now supplies explicit parameter names.

At `3e9efa9b1`, the four standalone reruns passed with forward input
in both cursor and camera mode and no movement on release. The checks
ran on [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938610679),
[1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938613918),
[1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938620383) and
[26.3 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938617318), with 118, 118, 118 and
129 records respectively.


## Ponder in the ATM10 Create build

Create 6.0.10 includes Ponder 1.0.82+mc1.21.1 on NeoForge 21.1.268. Compare original [51935818955](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935818955) at `4db11cc77` with desktop [51937361416](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937361416) at `e70ddfa48` in [52344702437](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52344702437). The desktop run recorded 381 checks and 48 frames across its scenes. The Mechanical Press hover shows the W hint and stress information in both the original inventory and the SIU desktop with the toolbox open. Holding W reaches the same native playback view. Backspace restores the desktop. Away from Ponder items, W over an apple moves the player and release stops movement. This verifies the embedded provider through a real Create item on the pack loader. The comparison uses the existing hosted captures from the two listed revisions.

## Processing plugins

The `milltabs` profiles at `51b7c132e` combine JEI and Create with Crafts & Additions 1.3.3 on Forge, 1.7.2 on NeoForge or 1.3.4 on Fabric. Forge and NeoForge also include Aquatic Ambitions 2.0.2 and 2.0.4 respectively.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52347046804](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347046804) | [52347040956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347040956) | [52348212003](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348212003) |
| 1.21.1 | NeoForge | [52347058921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347058921) | [52347053089](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347053089) | [52348220199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348220199) |
| 1.20.1 | Fabric | [52347070999](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347070999) | [52347065060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347065060) | [52348226613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348226613) |

The original and SIU captures show rolling a Copper Sheet into wire, charging a Book and using the Blaze Burner to find liquid fuels. Reviewed the sheet, book and straw tooltips, animated machine areas, heat labels, fluid slots, durations and separate inventory. Both non-Fabric profiles include the dead Brain Coral Block, fan, revival output and tooltip. Each desktop recorded 55 checks and ten captures on Forge and NeoForge, 45 and eight on Fabric. Browser checks use keyboard input and verify the plugin category, inventory clearance and server stack.

Aquatic Ambitions 1.1.2+1.20.1 on Fabric (5410303) requires exactly [Create 0.5.1-f build 1417](https://modrinth.com/mod/Xbc0uyRg/version/h2HgGyvA). Crafts & Additions 1.3.4 requires 6.0.7.0 or newer. The separate `tidetabs` pair at `b54535a8e` leaves both dependency constraints intact. Original [52347510535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347510535) and SIU [52347505097](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52347505097) show the older Conduit Channeling layout and input hover in [52348450723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348450723). The desktop recorded 25 passing checks and four captures. This establishes the recipe route on the older dependency, without extending that result to all historical Create machines.

## Bells & Whistles, Copycats+, Rechiseled Create and Hypertubes

The `kinetic` client profiles exercise the publishers' own creative categories, global search and hotbar delivery to the integrated server. The first pass at `3dd57db50` (Forge desktop retry at `9912e13fc`) also covers the Mechanical Chisel as a JEI catalyst and the Hypertube lesson.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52348752392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348752392) | [52350714568](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52350714568) | [52352319106](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52352319106) |
| 1.21.1 | NeoForge | [52348740756](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348740756) | [52348732684](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348732684) | [52349915917](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52349915917) |
| 1.20.1 | Fabric | [52348768676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348768676) | [52348758373](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52348758373) | [52349923373](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52349923373) |


The extension at `cc5766127` repeats those routes with the configuration browser and entrance controls. Both Forge and NeoForge recorded 106 checks and 26 captures each. Fabric recorded 77 and 19 without Hypertubes.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52353456884](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353456884) | [52353448998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353448998) | [52355365720](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355365720) |
| 1.21.1 | NeoForge | [52353443311](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353443311) | [52353437000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353437000) | [52354939980](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354939980) |
| 1.20.1 | Fabric | [52353468448](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353468448) | [52353463125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353463125) | [52354945847](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354945847) |


* Bells & Whistles supplies Andesite Grab Bars. The original tab and search results both place the same block in the hotbar. Fabric uses the separate [0.4.5 port](https://modrinth.com/mod/gJ5afkVv/version/m0GUubvz).
* Copycats+ supplies a Beam from its decorative group and a Cogwheel from its functional group. The settings check opens Create's own mod list with the pause screen as parent, searches for Copycats, clicks the result and opens Common Config. Reviewed the three feature rows, search field and return controls. Back navigation reaches the same pause screen and resumes play. The test also checks the translated Fill Copycat binding. The mod's JEI integration refreshes item visibility. It has no independent recipe panel.
* Rechiseled Create 1.1.1 registers the Mechanical Chisel with Rechiseled's chiseling category. U from the inventory reaches that plugin. Compared the rows of variants and Acacia Planks hover with the original. The separated player inventory stays clear of the recipe.
* Hypertubes uses the native W lesson and action bar. Holding W reaches Creating a Hypertube and returns. The wrench changes a placed entrance to automatic and back to manual. The green and orange prompts agree with each server-side lock state, the wrench remains held and no menu opens. The escape binding has a translated label. This covers the entrance feedback and tutorial, not the physics of a long tube network.

## Dragons Plus and Enchantment Industry

The `dragonworks` pair uses Dragons Plus 1.11.9 with Enchantment Industry 1.4.1 for Create 6.0.8 on Forge, 2.4.2 on NeoForge and 2.5.4 on Fabric. Forge and Fabric ran at `b4f5e5f5f`, NeoForge at `de1c81181`.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52353014280](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353014280) | [52353008998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353008998) | [52354544347](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354544347) |
| 1.21.1 | NeoForge | [52354526473](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354526473) | [52354520689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354520689) | [52355518787](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355518787) |
| 1.20.1 | Fabric | [52353024939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353024939) | [52353019725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52353019725) | [52354550388](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354550388) |


A second NeoForge pair at `de1c81181` uses ATM10's exact 2.5.4b file 9104664. See original [52354538043](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354538043), desktop [52354532354](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52354532354) and comparison [52355680854](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355680854). These are isolated profiles. Each 2.x desktop recorded 111 checks and 20 captures. Forge recorded 101 and 18.

* W on Dragon's Breath enters the publisher's fluid lesson. The second lesson shows the Enchanting Guide on Forge or the Mechanical Grindstone on the 2.x releases. Reviewed both the presentation and return to inventory.
* R on Chorus Fruit, Blue Ice, Polished Rose Quartz and Red Wool reaches Bulk Ending, Freezing, Sanding and both Coloring routes. The two wool tooltips display the native cycling inputs. U on a Nugget of Experience reaches Disenchanting on Forge or Grinding on 2.x. A Written Book also reaches Printing in 2.x. Checked native process illustrations, ingredient hovers, inventory clearance and the server stack.
* The NeoForge publisher hides sanding when there is no catalyst. Both stock observers showed this with the shipped Rose Quartz recipe ([52352623992](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52352623992), [52352617970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52352617970), [52352635393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52352635393), [52352629862](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52352629862)). In file 8900055, `FanSandingCategory.isHandled` requires a nonempty catalyst tag or an integration contribution. Its sanding tag includes only the optional `#c:quicksands`. The 1.20.1 jars instead supply sand. Both 1.21.1 test observers add sand to the common tag to exercise the populated layout. No pack, player recipe, production tag or visibility rule changes. The populated screenshots do not imply that a stock pack has an eligible catalyst.

### The Forge Enchanting Guide

The 1.x guide has a real slot editor. Its menu places 36 player slots before the book template at index 36. The desktop follows that slot as the anchor for the 185 by 34 body, retains the red strip, pointer and floating book, and supplies the player grid separately. The item source is protected only while the held editor owns it. For a placed enchanter the block position identifies the owner. Edits are restricted to the corresponding action, exact book and a valid selection before the original Forge receiver processes them.

The original updates its wheel selector only when the guide is the active Minecraft screen. With a desktop in front, [52351068795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52351068795) showed a copied book and a stale empty selector. Each guide now refreshes its own options when the template changes. The native Shift-click handler also treated the menu index as the physical inventory index. The targeted read now resolves that slot only inside a registered desktop session. A translation override left the original empty label overflowing in [52355507087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355507087). The final per-selector formatter measures the text, uses the short localized empty label when needed and leaves the original tooltip intact.

Compare original [52355512788](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355512788) at `241dac37e` and desktop [52357818442](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52357818442) at `6586cc839` in [52358909652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52358909652). Reviewed the five guide states. The desktop records 49 checks and seven frames including the world and inventory. Shift-copy, clear, cursor-copy, wheel selection, close, sneak-install on a captured Blaze, reopen, change and save cover both packet destinations. The server retains one original book, Unbreaking III on installation and Sharpness II after the block edit. The empty label fits the measured field. Base Create without the addon at `241dac37e` passed on Forge [52355524389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355524389) and Fabric [52355530648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52355530648) with 381 checks and 48 frames apiece.
