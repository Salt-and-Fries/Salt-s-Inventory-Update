# Witchery entity menus and player screens

The [workstation and inventory profiles](witchery.md) use the same files as these focused NeoForge cases. Witchery 0.5.43 on 1.21.1 includes the Hobgoblin menu. The 0.6.5 release on 26.1.2 also registers the Imp and Demon menus. The older 1.21.1 Fabric release has none of these entity menus.

## Trading

The [trading fixture](../../qa/atm/witchtrades.py) interacts with actual entities. It checks both sides of the transaction and puts any purchased item into the separate inventory. Opening data comes from the original menu provider, including entity IDs, tabs and the Imp's chosen offers. All three windows omit the 36 original player slots. No trade slot participates in bulk storage operations.

* The Hobgoblin extends the vanilla merchant. It keeps the original two payment slots and result, its own hunger meter, and the game's offer synchronization and selection packets. The stock data pack supplies up to four offers, with a random order and optional scrolls. The compact list shows four complete rows with the original bottom edge. Data packs adding enough offers to need more room get the publisher’s seven-row list and scroll handling. The fixture locates the nine-dust and one-gold trade dynamically and buys a koboldite nugget.
* The Imp opens for a player carrying a Devil's Tongue Charm. The fixture reads the first offer generated for that individual Imp's seed and supplies the exact price. The window retains the publisher's list and the full exchange row. Both this and the Hobgoblin menu map the entire 26-pixel output well to the result slot. The desktop fixture presses the padding outside the 16-pixel item. A third-party event can add extra Imp tabs with independent openers. Those instances keep their original screen and tab-switch protocol.
* The Demon also requires the charm. The fixture sets its disposable world to Normal before spawning this monster. [The initial Peaceful run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873734255) completed the two purchases but lost the Demon before the interaction. The desktop keeps the original contract cards with their cost icons, hover behavior and server-side affordability checks. The test selects the second card and checks for a signed item and reduced maximum health.

[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874931891) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874928291) initially showed payment and the Hobgoblin result but failed to deliver it. The native button sent `ServerboundSelectTradePacket` after client prediction. Core redirected this packet in full-screen merchant mode only. A hosted native merchant now sends its selection to the same authenticated session and suppresses the vanilla packet. The server validates the offer index and moves payment. Built-in merchants and Trading Post already send the corresponding session button directly.

The first cost on Core’s ordinary merchant window occupies part of the native template’s Trades heading. Built-in click targets, hover items and scroll bounds now apply only to the built-in layout. Other windows occlude offer tooltips. A native merchant’s controller targets come from its actual active widgets clipped to the visible region. The desktop control case checks the differing hit boxes and controller targets, then buys a diamond from a vanilla villager, checking both input stacks and exactly one server use.

## Player screens

The [separate player profile](../../qa/atm/witchmagic.py) uses the ability selection and HUD editor bindings and the Ent Twig and Tarot Deck items. The twig opens the publisher's drawing canvas. Clicking the actual deck requests a three-card reading and the fixture checks the player's server attachment. These screens own the full viewport.

The Palevine Quill's selector is an overlay. The fixture teaches two sigils using the publisher’s server API, equips the quill, calls Witchery’s Alt and wheel handlers, then releases Alt and checks the selected sigil component on the client and server. It does not create a container or require a physical keyboard event.

## Hosted evidence

| Version | Trading reference | Trading desktop | Player reference | Player desktop |
| --- | --- | --- | --- | --- |
| 1.21.1 | [51873730945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873730945) | [51876042801](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876042801) | [51874575366](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874575366) | [51874934998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874934998) |
| 26.1.2 | [51874415941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874415941) | [51876046470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876046470) | [51874582958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874582958) | [51874938490](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874938490) |

The 1.21.1 trading reference used `5e8d3926b`, the 26.1.2 trading reference used `424526a2d` and both player references used `5b1672006`. The two trading desktops at `e31e6ac22` passed 21 and 37 checks, respectively. The paired captures retain the Hobgoblin's two rows of hunger icons, both payment slots and the 26-pixel output well. A single caption replaces the repeated entity name. The Imp keeps its three visible offers and status symbols with a translated name in place of a missing menu key. The Demon's three-plus-one arrangement, hearts, armor cost and selected card border match the publisher screen.

The extended trading reruns at `9b6e850d4` passed all 34 checks on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876600099) and 50 checks on [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876603523). Both runs exercised the librarian and the Hobgoblin. The 26.1.2 run also repeated the Imp and Demon transactions. Controller checks inspect the projected targets, without a physical gamepad.

Both player desktops at `f0ce702f3` passed 33 checks each. Each reference and desktop retained six Witchery frames. At GUI scale 2 the 1.21.1 ability picker has the same heading, five targets and confirmation control. The 26.1.2 readings show the same three cards across the center, hover details and draw pile, with different server rolls.

Both `magic-hud` reference and desktop frames show the publisher's default edge labels partly off-screen and overlapping text at the bottom. On 26.1.2 the Moon label is an untranslated key in both. The 1.21.1 `magic-quill` overlay shares space with the transient item name and status icons in both captures. These standalone HUD issues predate SIU. They did not prevent opening or closing the editor or selecting a sigil. Compatibility leaves these screens and the player's HUD positions alone.

These checks use isolated integrated servers. They do not cover whole-pack configuration, concurrent players, all trade and contract combinations, extra Imp tabs, changes to spell knowledge during an open screen, full HUD editing, successful symbol casting or persistence across a world restart.
