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

Remaining scenarios include populated orders, submitting stock requests
and linked controller bindings. The addons load with the pinned Fly releases. Their
recipe pages, Ponder and wearable overlays need separate interaction checks.
The newer standalone Dragons Plus pin cannot replace Enchantment Industry's
exact dependency.
