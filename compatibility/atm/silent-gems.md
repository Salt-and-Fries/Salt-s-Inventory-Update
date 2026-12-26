# Silent’s Gems

## What the player can open

**Forge 1.20.1** has a Flower Basket and a Gem Bag. The held-item route
opens the real container with 27 working slots and 36 player slots. A
poppy and a diamond respectively survive closing and reopening the items.
In both pairs of `silent-held-*-loaded` captures the item sits in the first
well of the same nine-by-three grid. The desktop removes the lower grid
and the Inventory label. The held item remains visible in the hotbar. The
short Gem Bag title leaves room for the window controls. Flower Basket
uses the overflow button. Neither title covers the first row.

**NeoForge 5.x** still contains container registration code, but its
register is empty. Each run checks the live menu registry for new
`silentgems:` entries. The inventory test hovers Sparkling Bone Meal
and checks the actual item tooltip for one italic description. Iron
Potato has a description string in the translation file but the item
does not supply it on hover. The original 1.21.1 and 26.1.2 frames show
the same two lines as the detached inventory. All five desktop frames
show the item name and complete italic second line without clipping
or duplicate text. No Gems-specific window is needed on these releases.

## Hosted evidence

[Release pins](../../qa/atm/silent.py) and [item checks](../../functional-tests/src/main/java/org/siu/fixture/SilentFixture.java)
run alongside Silent Gear. Totals include those machines. Blank original
cells share the same tooltip layout and have a separate desktop run.

| Minecraft | Loader | Gems | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- | --- | ---: |
| 1.20.1 | Forge | 4.7.0 | [51907756266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907756266) | [51907752409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907752409) | 146 / 18 |
| 1.21.1 | NeoForge | 5.1.3 | [51910411355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910411355) | [51909787198](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909787198) | 150 / 21 |
| 1.21.11 | NeoForge | 5.1.3 |  | [51908853202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908853202) | 136 / 19 |
| 26.1.2 | NeoForge | 5.1.4 | [51908840532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908840532) | [51908837042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908837042) | 150 / 21 |
| 26.2 | NeoForge | 5.2.0 |  | [51908848970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908848970) | 150 / 21 |
| 26.3 | NeoForge | 5.3.0 |  | [51908845104](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908845104) | 150 / 21 |

Forge ran at `706da0da0`. The 1.21.1 desktop ran at `4db9b09c5`
and its reference at `30befc81b`. The other four targets ran at
`7fc3ce67c`. The earlier 1.21.1 [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908828786)
and [reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908832811)
had the same Starlight Charger caption. The font shader yielded
`#3f3f3f` in both captures. The visual check now uses the observed
1.21.1 color. The storage check covers a server round trip in the
same session, with no claim about restarting a server.
