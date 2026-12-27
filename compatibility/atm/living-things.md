# Living Things

The [isolated clients](../../qa/atm/living.py) use the twelve
[publisher pins](../../qa/atm/living.json). Files 8769733 and 9225477
match the packs on NeoForge 1.21.1 and 26.1.2. The comparison client
loads the same release without SIU.

## Elephant cargo

An adult, tamed elephant accepts a saddle and chest. Crouch and use the
animal on foot, or ride it and press the inventory key. Both paths call
`ElephantEntity.openInventory`. The original wraps a simple container
in a three-row chest menu. The container remains valid after the
elephant moves out of reach, and even after the animal drops its cargo
on death. Keeping this menu alive on a desktop would expose stale
contents after the items had entered the world.

[ElephantCargoMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/ElephantCargoMixin.java)
uses the equipped animal as the server menu provider.
[ElephantCargo](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/ElephantCargo.java)
retains the publisher's 27 slots and vanilla chest menu type. Opening
and every subsequent validity check require the same living, tamed
adult, a chest and the same backing inventory. A player must be in
the same level and riding or within eight blocks. Other nearby players
remain eligible under the original interaction rules.

The [fixture](../../functional-tests/src/main/java/org/siu/fixture/LivingThings.java)
equips the animal by normal interactions and moves seven emeralds to
slot 26. It checks menu validity with the elephant temporarily moved
24 blocks away, restores its position, closes the window and opens
the same cargo while mounted. After death, exactly seven emeralds
must have dropped. The desktop additionally requires the server menu
to be invalid, the session gone and the rider dismounted. The original
records validity for comparison without requiring a publisher defect.

## Lexicon and Ancient Blaze

The Lexicon opens the publisher's Patchouli landing page on NeoForge
1.21.1. Without Patchouli, the earlier Lexicon shows the publisher's
notice and wiki link. Newer versions send the disabled-book message.
The checks preserve the held book and require the specific page or a
fresh response. They do not follow external links.

The Ancient Blaze keeps its AI active at three quarters health. Both
clients match the live server event ID, name, yellow color and health
fraction, open player gear, then verify that removing the entity clears
the bar. The character panel leaves the bar visible at the top, while
the original inventory darkens it behind the menu.

## Hosted comparisons

| Target | File | Commit | Original | Desktop | Checks / frames |
| --- | ---: | --- | --- | --- | ---: |
| Fabric 1.21.1 | 8769735 | `d502b2999` | [52048387237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048387237) | [52048383233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048383233) | 36 / 10 |
| NeoForge 1.21.1 | 8769733 | `d502b2999` | [52048373388](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048373388) | [52048370276](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048370276) | 36 / 10 |
| Fabric 26.1.2 | 9225479 | `c67de9cbf` | [52049823477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049823477) | [52049819569](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049819569) | 36 / 10 |
| NeoForge 26.1.2 | 9225477 | `d502b2999` | [52048380071](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048380071) | [52048376792](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048376792) | 36 / 10 |
| Fabric 1.20.1 | 8715663 | `c1a6a3e8b` | [52056666233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056666233) | [52056663300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056663300) | 36 / 10 |
| NeoForge 1.21.11 | 9196996 | `c1a6a3e8b` | [52056672710](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056672710) | [52056669663](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056669663) | 36 / 10 |
| Fabric 1.21.11 | 9196997 | `c1a6a3e8b` | [52056678712](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056678712) | [52056675827](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056675827) | 36 / 10 |
| NeoForge 26.2 | 9227498 | `eae6f232f` | [52056935306](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056935306) | [52056932580](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056932580) | 36 / 10 |
| Fabric 26.2 | 9227500 | `eae6f232f` | [52056940938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056940938) | [52056938127](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056938127) | 36 / 10 |
| NeoForge 26.3 | 9230655 | `eae6f232f` | [52056946672](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056946672) | [52056943763](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056943763) | 36 / 10 |
| Fabric 26.3 | 9230656 | `eae6f232f` | [52056952346](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056952346) | [52056949408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056949408) | 36 / 10 |

On these pairs the original logs show `distantValid=true` and
`deadValid=true`. Both are false on the desktop. In both views the
emeralds are in the lower-right cell before and after mounting. The
desktop separates the inventory and keeps the mount health display
below the windows. The original Lexicon page, missing-Patchouli
message and disabled-book response each match their desktop captures.
The last seven pairs also record `dropped=7` on both clients. On
Fabric 1.20.1 the missing-Patchouli notice appears as a title. On
1.21.11, 26.2 and 26.3 the publisher's message appears in chat.
The Forge 1.20.1 pair with the same cargo and boss checks appears
below with the additional flight gear tests.

The distance probe exercises the server's validity predicate within
one tick. Death exercises actual session invalidation. A second network
client and a mounted dimension change have not been exercised.

## Soul fire, flight and Aurora controls

The two [FlightGear](../../functional-tests/src/main/java/org/siu/fixture/FlightGear.java)
scenarios share the Living Things clients. They exercise three independent
mods alongside the inventory.

| Release | Original | SIU | Desktop checks / captures for the whole profile |
|---|---|---|---|
| 1.20.1 Forge | [52051287268](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051287268) at `0ba2eff3b` | [52052693172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052693172) at `8cfac6568` | 52 / 15 |
| 1.21.1 NeoForge | [52051300845](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051300845) at `0ba2eff3b` | [52051297491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051297491) at `0ba2eff3b` | 50 / 15 |

* Blue Flame turns the fire cyan in the world and on the inventory
  model. The effect indicator remains visible beside the SIU window.
  Both clients and their servers check the burning flag and the mod's
  Forge capability or NeoForge attachment, then check both clear after
  extinguishing. The first Forge desktop run [52051284105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051284105) timed out
  at a combined close, extinguish and gear setup step. Separating those
  transitions showed the client still waiting on vanilla fire state.
* Moving an elytra from inventory slot 9 to the chest slot and back
  changes Caelus `canFallFly` from `DEFAULT` to `ALLOW` and back on each
  side. The inventory model, occupied slots and empty cursor agree with
  the original. Actual flight is outside this inventory check.
* Auroras registers one unbound **Reload Aurora Configs** key. It
  reloads configuration without opening a screen. The fixture checks
  its registration and translation, leaving the action unbound.
