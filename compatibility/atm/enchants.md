# Enchanted items and tooltip providers

The [enchants profiles](../../qa/atm/enchants.json) load the listed publisher
archives on the original client and on SIU. [EnchantedItems](../../functional-tests/src/main/java/org/siu/fixture/EnchantedItems.java)
creates a Sharpness II book and sword by command, plus a plain book.
The custom name **Arcana** uses Prism's parsed color `#36cbcf`.
The probes observe Iceberg's actual post-render stack and inspect the
localized tooltip lines independently. Each new hover must report its
own item. Hovering the plain book and returning to Arcana expose stale
or duplicated descriptions. LibTooltips, where present, supplies the
debug stick with a Shift hint, animated text and a hidden cutoff.

## Pack configurations

The ATM10 override `only_on_books` is enabled in the 1.21.1 NeoForge
profile. The sword keeps its Sharpness level, attack damage and speed
without the additional description. The 26.1.2 NeoForge profile uses
the publisher defaults, so that description appears exactly once on
both enchanted items. The tooltip above the inventory stays beside
the relevant slot. Shift expands LibTooltips into a multiline panel
and releasing it restores the compact hint. The bottom wrapped line
is visible even when the panel touches the viewport edge.

At `b83582804` the 1.21.1 NeoForge pair [52078909391](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078909391)
and [52078906096](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078906096) and 26.1.2 NeoForge pair
[52078915844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078915844) and [52078912552](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078912552)
all showed 312 colored Arcana pixels on first hover and return,
and zero on the other books and sword. The rendered colors were
`#35c9cd` on 1.21.1 and `#36cbcf` on 26.1.2 on both clients.
The 26.1.2 pair works without Bookshelf, which these newer
Enchantment Descriptions releases no longer require.

## Legacy Prism and Bookshelf

The [first Forge probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080615261)
could not read the color. Prism 1.20.1 exposes a different mapped
method for its single integer color getter. The fixture now locates
it by signature. Both 1.20.1 pairs show the same 312 teal pixels
on Arcana and none on the sword or plain book. The Sharpness
explanation remains visible below the level on both enchanted items.
Both legacy Bookshelf clients use `/bookshelf hand ID`. The reply
names the held sword on the original and on SIU. The additional
Forge-only LibTooltips hint expands in place on Shift.
The paired sheets for [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083084097)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083087249)
use the 1.20.1 captures in the table below.

## 1.21.11 slot lookup

NeoForge [52078918808](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078918808) and Fabric
[52078925034](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078925034) both showed the correct name, color and
enchantment level but omitted the Sharpness explanation. Iceberg
saw the correct item. The original clients [52078921870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078921870)
and [52078928315](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078928315) included the explanation. In files
8693048 and 8693045, Enchantment Descriptions consults the hovered
slot on an `AbstractContainerScreen`. The desktop hosts several menus
without becoming a single vanilla container screen.

The first fix at `672c5b9f8` supplied the stack during
`Screen.getTooltipFromItem`. The NeoForge comparison
[52081314804](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081314804) / [52081311588](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081311588)
matched. On Fabric the desktop [52081318005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081318005)
passed the event and text checks but the screenshot omitted the
explanation shown in [52081321505](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081321505). Iceberg
`LLsFLOI1` recomputes the lines in
`GuiGraphicsMixin.preRenderTooltip` via `ItemStack.getTooltipLines`
after the screen helper has returned. The new image check requires
the 1,380 dark gray glyph pixels measured on both originals for the
enchanted book, sword, return and chest at GUI scale two in English.
The plain book must have zero. This guards the final image in
addition to checking the localized text.

The 1.21.11 Compatibility client checks the publisher's exact slot
accessor before enabling [the scope](../versions/1.21.11/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/EnchantmentHover.java).
During the desktop's client-thread call to `ItemStack.getTooltipLines`
an empty publisher lookup can see that same stack. A nested call
restores the prior item even on failure. The publisher still controls
whether descriptions are enabled, how they are formatted and which
items qualify. The Creative search context cannot supply ordinary
player and chest hovers.

At `d39ebce8a`, both 1.21.11 pairs in the table passed the
rendered-image check. The paired sheets for
[NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083526754)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083530213)
confirmed a single
explanation in each enchanted tooltip, including the chest. The
plain book has only its name. [EnchantmentHoverTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081280821)
exercised the lookup guard and nesting, including exception cleanup,
on the earlier `672c5b9f8` scope. The in-game pairs exercise the
subsequent change in where that scope is entered.

## Transfer and command evidence

On the pack versions the second phase moves Arcana into a real
chest, opens the block, hovers its first slot and Shift-clicks the
book back to the player. Both chest tooltips had the same 312
colored pixels and one description. SIU keeps the lower player slots
out of the chest. The server must report one book, an empty chest
and an empty cursor. With Bookshelf installed the player equips
the same enchanted sword and submits `/bookshelf hand id` through
chat. The reply must equal `minecraft:diamond_sword`. That exercises
Bookshelf's command and copyable text in a privileged hosted world.
It does not exercise every generic library adapter.

| Minecraft and loader | Revision | Original | SIU | Desktop checks / captures |
|---|---|---|---|---|
| 1.20.1 Forge | `39d7b78a4` | [52082084389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082084389) | [52082080983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082080983) | 42 / 11 |
| 1.20.1 Fabric | `39d7b78a4` | [52082092026](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082092026) | [52082087688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082087688) | 33 / 8 |
| 1.21.1 NeoForge | `fc4895d9e` | [52080598267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080598267) | [52080593583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080593583) | 49 / 12 |
| 1.21.11 NeoForge | `d39ebce8a` | [52082651631](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082651631) | [52082648695](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082648695) | 35 / 7 |
| 1.21.11 Fabric | `d39ebce8a` | [52082645613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082645613) | [52082641936](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082641936) | 35 / 7 |
| 26.1.2 NeoForge | `fc4895d9e` | [52080607283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080607283) | [52080602853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080602853) | 49 / 12 |
| 1.21.1 Fabric | `e41ad21dc` | [52109037961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109037961) | [52109034397](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109034397) | 33 / 8 |
| 26.1.2 Fabric | `e41ad21dc` | [52109045767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109045767) | [52109041678](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109041678) | 33 / 8 |
| 26.2 NeoForge | `e41ad21dc` | [52109053317](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109053317) | [52109049349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109049349) | 42 / 11 |
| 26.2 Fabric | `e41ad21dc` | [52109061517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109061517) | [52109057431](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109057431) | 33 / 8 |
| 26.3 NeoForge | `c8d64c935` | [52109479396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109479396) | [52109475741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109475741) | 44 / 11 |
| 26.3 Fabric | `c8d64c935` | [52109487151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109487151) | [52109483271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109483271) | 35 / 8 |

The six additional pairs match the exact Enchantment Descriptions, Iceberg, Prism and Bookshelf releases in the [archive inventory](route-files.csv). Both NeoForge ports also load their exact LibTooltips release. The displayed Sharpness II explanation follows Arcana and the sword in these default configurations. The plain book shows only its own name. Returning to Arcana recovers the same name color and single explanation. The longer Shift panel on 26.2 and 26.3 NeoForge uses the lower right of the screen on both clients. Even the wrapped final line is visible at the tested size. Releasing Shift restores the three-line hint. The Bookshelf chat response matches the equipped sword throughout these pairs. These are inventory and command cases. The transfer coverage described above is specific to the chest profiles.

The 26.3 pairs also observe [Framework's screen events](configuration.md). No other pair depends on Framework for this profile.
