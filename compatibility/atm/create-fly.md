# Create Fly on Fabric

These four [ports](ports.csv) belong to the Create project in the coverage ledger.
Their menus use the namespace `create` but a different provider, registry, packet
family and client factory from the other Create ports. [Release pins](../../qa/atm/createfly.json)
include file digests and the exact two-addon combination on 1.21.11 and 26.1.2.

## Ownership

- The publisher's `MenuProvider.openHandledScreen` still owns native opening.
  When a player is on SIU, `FlyMenus` retains the publisher's menu and opening
  bytes, identifies it through `CreateRegistries.MENU_TYPE` and attaches a
  desktop transport type. Fly passes null to the vanilla menu constructor.
  The desktop attachment is per instance. Other menus keep their own type.
- `FlyScreens` uses the original combined menu and screen factory. The shared
  Create layout maps the original panel, controls, slots and companion model.
  Rendering and input share a coordinate map. An ornamental ElementWidget
  supplies no independent control. Capturing it twice created a stray strip
  above the toolbox, cannon and table. A hosted check now detects that strip.
- Filter, ghost, clearing, blueprint, cannon and upload-start packets can
  consult the player's active container. `FlyActions` decodes those actions
  on the server for the specific desktop session. The publisher processes the
  actual change. File chunks still belong to the publisher's running upload.
  Ghost insertion cannot move real inventory contents.
- Fly's transformed block, item and partial-model pictures need the publisher
  pose applied once, then the desktop clip. The partial renderer retains the
  original texture owner so moving a window does not allocate a new cache key.

## Hosted openings and actions

The first pass opens a toolbox, schematicannon, schematic table, frogport,
postbox, requester, regular filter, attribute filter, package filter, linked
controller and train schedule. It checks the publisher registry key and the
live desktop projection. It also exercises a ghost copy, preserving the
three-item cursor, toggling the filter list, clearing on the server, and
Shift-transferring into and out of a focused toolbox. The original capture
uses no SIU components. Each review links the source captures in its report.

| Fabric | Original at `b94446193` | SIU revision | SIU run | Paired review |
|---|---|---|---|---|
| 1.21.11 | [51872060091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872060091) | `53c34ba2a` | [51877878591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877878591) | [51878863556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878863556) |
| 26.1.2 | [51872063933](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872063933) | `53c34ba2a` | [51877875020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877875020) | [51878868046](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878868046) |
| 26.2 | [51872067293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872067293) | `23ad59159` | [51878855794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878855794) | [51879487962](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879487962) |
| 26.3 | [51872070988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872070988) | `23ad59159` | [51878859683](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878859683) | [51879491399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879491399) |

## Additional routes

The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879647624) opened two more screens by clicking
a stock ticker for categories and its adjacent smouldering blaze burner
for requests. The [first SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879650943) exposed an unsupported
`BlazeBurnerRenderState` on the request board. This state owns the keeper's
world, heat, goggles and animation. The added picture adapter preserves that
data and clips only the moved copy. The [26.1.2 follow-up](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880378511)
keeps the keeper at the lower left with the address, order strip, search
and Send button in their original positions relative to the board.

The [26.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881404164) and [desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881400501) at `61baf9e30`
reached all fifteen openings. The [paired captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882224453) include
the factory gauge item selector opened on a tuned quarter and the crafting
blueprint placed on a wall and clicked as an entity. The same route set on
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882539187) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882535995) at `8e2c12303` opened
the schedule editor using the plus control, accepted the initial Travel to
Station instruction, showed the five-second wait, and checked that one
entry persisted in the held item on the server after closing.

## Editing and shared ownership

At `a23d2473a`, the [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883779618) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883775926)
clients each produced 254 passes and 28 captures. Selecting a diamond in
the gauge and blueprint leaves three real diamonds on the cursor. The
postbox and frogport pencil controls accept Harbor. A train instruction
stores Depot and a five-second wait. The schematicannon keeps its Skip
Missing setting on the server. The [26.3 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884706502)
showed the corner controls close to a rivet, flag and stock ribbon.
The desktop now reserves 16 pixels on the ports and 24 on the stock board.

At `9383b132a`, [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884700263) and [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884703430)
passed 263 checks with 30 captures each. The stock category editor opens
from the plus button, accepts a filter and Supplies as the label, and
retains that category after closing. The editor capture keeps the filter
and name in a single line, the confirm button below them and the player
grid outside the editor.

The [26.3 dedicated-server run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884305503) at `c95ef2789`
connected two Fabric clients, with 125 ms delay for the second. They
competed for the same five copper ingots in a toolbox. Only one received
the stack. Reopening found no ingots. Both players then opened different
schematicannons. Only the second cannon changed when that player toggled
Skip Missing. The option survived both closes. The server runs the
packaged mods without the test client fixture. Also exercised were
[Core on both sides](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884309683), [client only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884313717)
and [server only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884317368) in separate jobs without Fly.

## Parcel, requester and controller transactions

The [26.3 pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926866778) showed the toolbox lid and
drawers open, confirmed the correct viewer count on all three animated
menus, and packed five diamonds for Foundry. Two final edits failed.
The package filter sent one mutation per keystroke and could lose the
last characters while another edit awaited acknowledgment.
[FlyActions](../create/src/fly/java/com/salts_inventory_update/compat/create/FlyActions.java)
now marks the package address as a complete value. Other filter actions
remain distinct. The requester applied amounts before the menu wrote
the ghost rack. [Create's shared menu hook](create.md) defers that
configuration until the rack is saved and rechecks the block identity.

At `f8c450f5c`, [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930004246) passed 368 checks and
captured 46 frames. The requester persisted a diamond reference with
count four, the Foundry address and the partial-order setting. The
package filter retained all seven letters. The linked controller stored
all twelve bindings without consuming the three real diamonds. Both
parcel ports rejected ingots, accepted a real parcel and returned it.
The stock network packed five diamonds and then queued one more
separately. The checks read the source chest, every slot in both parcels,
the queue count and the persisted destination.

The [first 26.1.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930007681) passed those same checks but
missed the gauge, as did the [26.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930406539).
The failure capture shows the gauge in a different
quarter from the intended click. The publisher chooses the quarter with
a separate server-side raycast. [The fixture](../../functional-tests/src/main/java/org/siu/fixture/FlyMenu.java)
now waits for a synchronized active panel and uses the publisher's
rotation mapping to aim at and click its occupied quarter.
At `5067186e0`, the [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930937945) opened all
fifteen menus and the [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930934634) passed all
368 checks with 46 captures. [Create on NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930940956)
also passed all 368 on the same revision.

The [26.3 run at `8c3dbfb7b`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928788091) recorded all
368 assertions and 46 captures, then exceeded its 20-minute Gradle
timeout during shutdown. The last log entry was Flywheel stopping
its worker threads. This job failed. The [rerun at `4ab7745c6`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931692867)
completed, including shutdown. The [26.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931469353) at
`cea550e82` passed too. Both had 368 checks and 46 captures.

The [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931701444) found zero differing panel
pixels across all fifteen openings after aligning the panel bodies.
The stock ribbon and keeper, toolbox model and drawers, and table
choices retain their positions relative to each panel. The separate
player inventory and desktop controls are outside the pixel comparison.
The [1.21.11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931472434) at `cea550e82` also covered
all fifteen openings. [The paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932575632)
matched fourteen panels exactly. The fifteenth differed in 1,600 of
341,088 sampled pixels. The stock keeper's “No Packagers Linked”
caption was fainter on the desktop. The publisher interpolates its
opacity between empty ticks 10 and 15. Both capture routes now wait
18 ticks before saving that screen.

## Addon checks

The [1.21.11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932359488) and
[26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932366576) displayed the Hold W tooltip but did
not register the key hold. Fabric loads the observer's processed
resources directly. The first fixture only installed the keyboard
observer in the archive. The desktop [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932355986) and
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932363097) jobs also missed both holds. Their profiles
had not enabled the input fixture. Both now check the actual key
poll on press and release. Create Fly still tracks the hovered item,
measures the hold and opens the scene itself.

At `561a95fb6` both originals passed on
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933399191)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933402401).
The titles identify “Dragon's Breath Fluid” on a vanilla dragon's
breath bottle and “Introduction to Mechanical Grindstone” on the
Enchantment Industry item. Each check waits for the authored scene
to play, returns to inventory with Backspace and checks both copies
of the hovered stack.

The [Fly recipe checks](../../functional-tests/src/main/java/org/siu/fixture/FlyRecipe.java)
use the normal recipe and uses keys. Both the `flyjei` and `flycolor`
profiles include
[a test-only polishing recipe](../../functional-tests/atm-flyjei/data/siu_qa/recipe/polish_andesite.json)
because those Dragons Plus releases register a sanding category with
no bundled sanding recipes. Both original and desktop observers load
that recipe. It is absent from the shipped mods and the `fly` profiles.
The unmodified addon combination at `d47db88c2` completed all six
lookups, both scenes and the empty and equipped drain captures on
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934029007)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934035896).

The [standalone Dragons Plus 1.11.8 pins](../../qa/atm/flycolor.json)
cannot replace Enchantment Industry's exact dependency. The `flycolor`
profile exercises the standalone release's additional Automated Coloring
page alongside Fan Coloring on red wool. Both profiles also request the
publisher's real apple to chorus fruit conversion and packed ice to blue
ice recipe. Only `flyjei` can exercise the grindstone scene, grinding
uses, printing recipes and goggles on an installed grindstone drain.

Enchantment Industry also registers grinding and printing renderers
for individual steps in Create's Sequenced Assembly category. Neither
addon ships an assembly using those steps. The three assembly recipes
bundled in both tested Fly releases make precision mechanisms, sturdy
sheets and tracks. None references either addon step. Their appearance
in a custom datapack remains untested. The direct Grinding and Printing
pages on 26.1.2 show the same machine shadow without a machine model
in the original JEI and SIU captures.

At `0489732fa`, the standalone profiles passed both on 1.21.11
([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934467321),
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934464126))
and 26.1.2
([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934474268),
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934470879)).
Those 72 checks per desktop covered recipes and scene navigation.
They did not check player movement. Both Automated Coloring captures
show the same mixing basin, fluid input, wool and heating status.
“No Heating Required” is pale on grey in the publisher's own artwork.

## Movement while reading

At `d47db88c2`, both desktop profiles with JEI completed their recipes
but failed to use the item drain on
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934025686)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934032462).
The player had walked far from the marked platform while holding W
to read the two scenes. The profiles without JEI had a toolbox open.
On [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934039448)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934043175)
the desktop resumed with zero server sessions.

[FlyScreens](../create/src/fly/java/com/salts_inventory_update/compat/create/FlyScreens.java)
checks Ponder's live key, tooltip enable flag and scene registry. Core
consults tooltip owners on movement key press and polling, including
recipe browser items. This keeps the actual key visible to Ponder.
The fixture checks W and a remapped A, client and server position,
stack conservation, the same live toolbox after Backspace, then
movement away from the tooltip and release. It keeps the drain at its
original position and requires survival consumption and a real equipped
goggles HUD.

At `4a156b437` both addon versions passed the movement checks with
the toolbox open and no JEI. The separate `flyjei` profiles each passed
108 checks with 14 captures. They used the grindstone to convert the
drain, consumed it once, equipped goggles, then turned away. The
publisher's kinetic stress and 5,000 mB capacity readouts line up with
the original overlay.

| Fabric | Toolbox and scenes, 394 checks | Both addons with JEI | Original with JEI |
|---|---|---|---|
| 1.21.11 | [51935216976](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935216976) | [51935224086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935224086) | [51934029007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934029007) |
| 26.1.2 | [51935220745](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935220745) | [51935227541](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935227541) | [51934035896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934035896) |

The [standalone 26.1.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935234906)
passed 77 checks on the same revision. The [1.21.11 job](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935231324)
failed during JEI client initialization before any gameplay. JEI
27.53.0.109 rebuilds Minecraft's key map while registering its own keys.
Fly filters PONDER during that traversal. When Fly's binding class
initializes there for the first time, it registers the binding into the
map being iterated. The resulting concurrent modification can happen
on the render thread alone. The normal production loading order starts
Create first, while Fabric development launches shuffle the order.

[FlyJeiInitMixin](../create/src/fly/java/com/salts_inventory_update/compat/create/mixin/FlyJeiInitMixin.java)
resolves the existing Fly key class before JEI client registration.
It never constructs a second binding. The 1.21.11 desktop `flycolor`
fixture uses Fabric Loader's `fabric.debug.loadLate` to put Create and
Dragons Plus after JEI. It checks actual initializer order, repeats
the key reset and verifies that Options and the key registry share
one Ponder binding before testing its in-game actions.

The Fly ports without either addon also exercised the mechanical press
at `4db11cc77`. On 26.2
([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935837914),
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935834770))
and 26.3
([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935844421),
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935841068))
both desktop runs passed 381 checks with 48 captures. The native
scene title, press, depot, playback controls and navigation stay in
the same positions. Different world backdrops remain visible behind
the guide.

## Addon evidence by target

The desktop also filters the JEI catalog to Mechanical Press, hovers
the catalog result with an apple in inventory, holds W into its
authored scene and checks the same filter, apple and position on
return. W works again over the apple. The active ingredient's tooltip
includes the Ponder hint and kinetic stress. Bulk Ending retains the
original apple, fan, dragon's breath and chorus fruit artwork.

| Fabric target | Dragons Plus with Enchantment Industry | Standalone Dragons Plus 1.11.8 |
|---|---|---|
| 1.21.11 | [125 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936234043) at `2d7df3f28` | [97 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936978653) at `dd17f5131` |
| 26.1.2 | [125 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936237172) at `2d7df3f28` | [94 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936243585) at `2d7df3f28` |

The 1.21.11 rerun verified JEI initialization before Fly and one
Ponder binding after the two resets. Holding W over a Mechanical
Press in the catalog and over Dragon's Breath in inventory opened
both scenes. Walking resumed over the apple and stopped on release.
Bulk Coloring retains the fan, dye, cycling wool input and red wool
output seen in [51934467321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934467321). The narrower SIU recipe
window leaves the separate inventory accessible to its left.

On the same Fabric version at `e70ddfa48`, [51937354501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937354501)
passed 407 checks with Fly and no JEI. [51937351107](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937351107)
passed 60 records with JEI and no Fly, including recipe transfer,
server crafting and a resource reload. These controls do not
exercise every possible mod initialization order.
