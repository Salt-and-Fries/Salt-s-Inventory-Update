# FTB sidebar

FTB Library supplies one group of buttons. Inventory owns the group and
keeps it in the configured viewport corner as the player moves the window.
A machine opened on its own gets no copy. FTB decides which controls are
available, draws icons and tooltips, saves the layout and dispatches each
command. Teams, Quests, the Chunks map and claims screen, Library settings
and Ultimine settings all use the publisher's screens. Essentials opens a
four-row chest titled **Trash Can** through the server's menu provider.
The [Smart Filter editor](ftb-filter.md) has a separate owner and test.

## Release scope

The two pack releases use their exported NeoForge files. The other six
profiles use the [sidebar pins](../../qa/atm/ftb.json) and shared
[Library and Architectury pins](../../qa/atm/fts.json). Values are the
versions of the original mods.

| Minecraft | Loader | Library | Chunks | Teams | Quests | Essentials | Ultimine |
|---|---|---|---|---|---|---|---|
| 1.20.1 | Forge and Fabric | 2001.2.13 | 2001.3.9 | 2001.3.2 | 2001.4.22 | 2001.2.4 | 2001.1.8 |
| 1.21.1 | NeoForge, ATM10 | 2101.1.41 | 2101.1.25 | 2101.1.12 | 2101.1.42 | 2101.1.10 | 2101.1.16 |
| 1.21.1 | Fabric | 2101.1.41 | 2101.1.25 | 2101.1.12 | 2101.1.42 | 2101.1.10 | 2101.1.17 |
| 1.21.11 | NeoForge and Fabric | 2111.1.1 | 2111.1.1 | 2111.1.1 | 2111.1.5 | 2111.1.1 | 2111.1.1 |
| 26.1.2 | NeoForge, ATM11 | 26.1.2.13 | 26.1.2.11 | 26.1.2.5 | 26.1.2.10 | 26.1.2.5 | 26.1.2.7 |
| 26.1.2 | Fabric | 26.1.2.13 | 26.1.2.11 | 26.1.2.5 | 26.1.2.10 | 26.1.2.5 | 26.1.2.8 |

The newer NeoForge Ultimine files in the audit, 2101.1.17 and 26.1.2.8,
contain the same sidebar definition as their respective pack releases.
The 26.1.2.8 command also changes the translation key on the configuration
chooser. The NeoForge gameplay profiles use the versions installed by the
packs.

## Input and verification

On 1.20.1 FTB rebuilds grouped buttons each frame and dispatches on press.
Ultimine has no sidebar entry there and the Library layout has no editor.
Later versions dispatch on release and support right-click editing. A
pointer can cross into a different icon between frames. The native group
still remembers the previous target, so a bounds check on the group alone
could activate the wrong action. SIU checks the last painted icon's own
16 by 16 rectangle before forwarding normal clicks. This check leaves
FTB's drag editor and empty-layout settings shortcut available.

The hosted `reference-ftb-*` profiles open an inventory without SIU and
hover the real Chunks map control. The `ftb-*` profiles read the native
control identifiers and positions before opening SIU, compare them again
after moving Inventory and use pointer input to open each destination.
On 1.21.1 the Quests checks require Escape to return directly to the
existing desktop, with one sidebar in its original position. Other
versions use the inventory key to resume when FTB exits to the world.
They also exercise stale input, editor cancellation on releases with
editing, the server's Trash Can menu and a standalone furnace.

### Hosted launcher results

| Target | Without SIU | Desktop | Desktop checks / captures |
|---|---|---|---|
| 1.20.1 Forge | [51882142182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882142182) `3d2750fe2` | [51884367147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884367147) `351bd155e` | 117 / 14 |
| 1.20.1 Fabric | [51882806891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882806891) `a4a5a3e3e` | [51883292707](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883292707) `5cdda0a69` | 91 / 14 |
| 1.21.1 NeoForge | [51881121125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881121125) `6aa035e7e` | [51883571224](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883571224) `fc93b4647` | 109 / 17 |
| 1.21.1 Fabric | [51883564080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883564080) `fc93b4647` | [51883556942](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883556942) `fc93b4647` | 109 / 17 |
| 1.21.11 NeoForge | [51882799497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882799497) `a4a5a3e3e` | [51882787165](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882787165) `a4a5a3e3e` | 109 / 17 |
| 1.21.11 Fabric | [51883567616](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883567616) `fc93b4647` | [51883560482](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883560482) `fc93b4647` | 109 / 17 |
| 26.1.2 NeoForge | [51882803197](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882803197) `a4a5a3e3e` | [51884370680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884370680) `351bd155e` | 136 / 17 |
| 26.1.2 Fabric | [51881127988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881127988) `6aa035e7e` | [51883998267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883998267) `5a4d22291` | 110 / 17 |

Counts are the PASS records and framebuffer captures for the complete
focused run. Each reference uses the original inventory and no SIU JARs.
The 1.20.1 layout has nine controls in three groups. The modern layout
has eleven, with the claim icon in the second row on both 1.21.11 loaders
and in the third on the pack releases. In the paired `ftb-inventory`
captures, the icon order, spacing, Map highlight and **FTB Chunks: Map**
tooltip agree. The desktop leaves the world visible around the independent
three-row Inventory. The minimap remains under Chunks' control.

The historical runs above recorded a return to the world from Quests.
On 1.21.1 FTB's sidebar action clears the current screen before opening
the book. SIU skips that clear when the desktop is active so FTB's
native Back action can restore the same windows. Map, claims, Teams,
Library and the Ultimine chooser return directly to the desktop. All
paths compare the restored group with the original, including its button
identifiers and positions. The isolated test world has no pack quest
chapters. These tests cover opening and leaving the native screens.
Quest progression, team administration and claim ownership are separate
from launcher behavior.

In `ftb-trash-filled`, the player picks up three poppies from the separate
Inventory and deposits them in slot zero of the four-row Trash Can.
On 1.21.1 a repeat press on the trash icon brings that same window
forward and keeps its contents. SIU identifies the Essentials command
provider so ordinary chests with the same name remain independent.
The server verifies the contents and empty cursor. After closing the
window and using the same icon again, `ftb-trash-empty` shows an empty
slot. The server verifies the poppies are absent from the new menu,
Inventory, the cursor and nearby drops. This matches the transient
container that FTB Essentials creates for each invocation of `/trashcan`.

On 1.20.1 Forge and 26.1.2 NeoForge the operator checks click the four
restricted icons. The integrated server confirms night then day, rain
then clear, creative then survival. Each action leaves one sidebar with
the same layout. FTB 2001 changes the weather parameters, while FTB
26.1.2 adjusts the rain level. These tests verify the immediate effect.
They do not measure its duration or simulate a non-operator joining a
dedicated server.

### Ultimine chooser

The [ATM11 release capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882791501)
showed the untranslated title `key.ftbultimine` above Client Config,
Server Config and Back. Ultimine 26.1.2.7 sends that key in its chooser
packet but omits the entry in its language files. Version 26.1.2.8 sends
`ftbultimine.config`, which is present in both releases. Compatibility
uses that localized caption on 26.1.2 only when the original translatable
key is absent from the active language and the new key is available.
This is a client-side adjustment to the FTB Library chooser's title.
It requires no Ultimine classes, writes no language files and leaves
the command, permissions and client/server choices with FTB.
Both hosted 26.1.2 runs checked the heading on the actual widget. The
two `ftb-ultimine` captures show **FTB Ultimine Configuration** in the
same position, centered over the three controls.

At `6aa035e7e` GitHub passed the [Fabric staging tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881103918)
and [profile catalog tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881100243).

### Ultimine 2001.1.8 in the world

Neither 1.20.1 release registers the settings launcher. Its selection
UI belongs to the world HUD. [The 1.20.1 probe](../../functional-tests/src/main/java/org/siu/fixture/UltimineHud.java)
holds the configured Ultimine key over three adjacent gold blocks,
holds Shift and sends one wheel step through Minecraft. In all four
clients the top-left **Shapeless** preview counts three blocks, the
expanded list highlights **Small Tunnel** with one block and releasing
the keys removes the overlay. The pickaxe stays selected. The server
confirms the chosen shape and the end of the key press. No desktop
window opens. This tests selection and cancellation without mining.

| Release | Original at `ba94ddbb6` | SIU at `52cdb886c` | SIU checks / captures |
|---|---|---|---|
| Forge file 7880472 | [52060787114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060787114) | [52060212260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060212260) | 211 / 25 |
| Fabric file 7880470 | [52060784060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060784060) | [52060219296](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060219296) | 185 / 25 |

The original pilots hit Java's class constant limit during compilation.
The FTB steps now live in their own nested probe. No gameplay checks
were removed.

## FTB Ranks in chat

The [rank fixture](../../functional-tests/src/main/java/org/siu/fixture/FtbRanks.java)
uses the normal chat box before visiting the sidebar. An isolated world
defines a temporary `siuwatcher` rank. The operator adds the nearest
player with `/ftbranks add @p siuwatcher`, sends **Watcher report**,
revokes the rank and sends **Regular report**. The client verifies the
actual styled text. The server checks the player's name and the
Brigadier permission predicate for `/me`, which is denied only while the
rank is active. The fixture removes the temporary rank afterwards.
The initial selector `@s` failed here because the command requires a
player selector. The isolated world has one player.

| Target | Ranks | Original | SIU | Paired review |
|---|---|---|---|---|
| NeoForge 1.21.1 | 2101.1.5 | [52054551192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054551192) | [52053279944](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053279944) | [52055035171](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055035171) |
| NeoForge 26.1.2 | 26.1.2.5 | [52054554507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054554507) | [52054223957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054223957) | [52055038590](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055038590) |
| Fabric 26.1.2 | 26.1.2.5 | [52054234007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054234007) | [52054230627](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054230627) | [52055041711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055041711) |

The NeoForge originals use `af9c47aee` to record the same Ranks pins as
the desktops. The 1.21.1 desktop uses `14a0627aa`. The 26.1.2 desktop
and both Fabric observations use `eafdbf394`. In the three comparisons
at `f365ad2af`, the selector and completion appear above the input,
membership messages remain readable, the assigned player has a cyan
**Watcher** prefix and the first report is bold aqua. After removal,
the next message has the ordinary name and white text. The prompt
changes from `<rank>` to `server:siuwatcher` on 26.1.2.

Five additional pairs at `a2c17d3ce` show the same rank change through
the original chat box and SIU. On Forge and NeoForge the player name
is Dev. Fabric uses a different generated name on each launch. In all
five comparisons the aqua prefix and bold report clear after removal.
The earlier chat history retains its original formatting.

| Target | Ranks | Original | SIU |
|---|---|---|---|
| Forge 1.20.1 | 2001.1.7 | [52058281077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058281077) | [52058277728](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058277728) |
| Fabric 1.20.1 | 2001.1.7 | [52058287423](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058287423) | [52058284221](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058284221) |
| Fabric 1.21.1 | 2101.1.5 | [52058293591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058293591) | [52058290645](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058290645) |
| NeoForge 1.21.11 | 2111.1.0 | [52058299454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058299454) | [52058296636](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058296636) |
| Fabric 1.21.11 | 2111.1.0 | [52058305478](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058305478) | [52058302402](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058302402) |

**Upstream stale name on NeoForge 26.1.2.** The first
[52053288796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053288796) original and [52053285753](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053285753) desktop both retained
`Dev` after assignment. Ranks 26.1.2.5 caches ranks by player for the
current tick and asks NeoForge to refresh names within the command.
NeoForge retains the result. On both clients the subsequent checks
logged `Dev` after assignment with `/me` already denied and
`Watcher Dev` after revocation with `/me` already allowed. This
persisted through the wait for the reply and closing chat. Only on
this release, `rank-assigned-refresh` and `rank-revoked-refresh`
record the prior display before explicitly calling the normal
`Player.refreshDisplayName()` hook. The next checks require the exact
updated name. The pictures show the result after those refreshes.
SIU does not change rank formatting or permissions. On Fabric the
publisher's `PlayerDisplayNameCallback` supplies the current name on
request. Separate connected players and remote permission providers
remain untested.

## Forge launch issue

Both the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881114263)
and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881110817)
1.20.1 Forge launches stopped before world creation at
`ftbchunks-common.mixins.json:UtilMixin`. The installed Forge development
runtime uses named methods. FTB Chunks 2001.3.9 embeds nine SRG method
selectors directly in six mixin classes, with no reference map.
The normal remapper translated method calls but left those annotations
untouched. The hosted remapper now translates the exact constants in a
QA copy of the SHA-512-pinned release using the runtime's own method table.
The piston injector and its call site refer to different methods. Each
gets its own mapping, with the original signature retained. The mapper
checks a byte-identical inverse and records the artifact hashes.
Released mods and player installations need no changes for this issue.

## Protecting the disposable Essentials menu

The 2001 release builds the four-row chest in the `trashcan` method
on `dev.ftb.mods.ftbessentials.command.MiscCommands`. Later releases
move it to `commands.groups.MiscCommands`. The server
[identifies the menu provider](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/FtbTrash.java)
by its enclosing command. This avoids comparing the literal 2001 title,
translated modern labels or an anonymous class number. The condition
applies only to the disposable provider's vanilla four-row menu.
If Essentials changes its provider implementation, recheck the actual
sidebar route before accepting a new release.

Protocol 7 sends the instance's manual-only role alongside visibility.
Visibility and storage are independent even for hidden windows. A
[block-backed disposal chest](railcraft.md#void-chest-and-accidental-disposal)
uses the same role. An ordinary four-row container deliberately titled
**Trash Can** remains sortable. In these hosted clients Shift+Sort deposits
five emeralds and a direct bulk request deposits five diamonds in the
ordinary chest, with both stacks still present after closure. The same
requests leave those stacks with the player at the Essentials menu.
The poppies and four apples sent by directed transfer disappear after
closing. Opening the same icon again returns a fresh empty menu.

| Target | Checkout | Desktop | Checks / frames |
| --- | --- | --- | --- |
| 1.20.1 Forge | `26939f17e` | [52032650646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032650646) | 157 / 14 |
| 1.21.1 NeoForge | `bd600ece6` | [52033309746](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033309746) | 176 / 20 |
| 26.1.2 NeoForge | `bd600ece6` | [52033316558](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033316558) | 203 / 20 |
| 26.1.2 Fabric | `bd600ece6` | [52033313115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033313115) | 150 / 17 |

At `593073be2` the Forge 1.20.1 original [52034438384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034438384) and 26.1.2
NeoForge original [52034444945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034444945) used the sidebar button, deposited the
poppies by hand, then Shift-clicked four apples. Both recorded the
empty, filled and reopened states and verified the server contents.
The `ftb-trash-filled` captures show the same tooltip and three poppies
in the first cell on both sides. Each desktop shows the remaining
apples and protected stacks in a separate inventory. The two sorting
controls are absent on the disposable window.

## Crafted output and the chest with the same title

With FastWorkbench loaded, a normal four-row chest exposed a separate
crafting failure in [52035858313](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035858313). The publisher's result slot ignores
`set`. The server saw four planks still in that slot after attempting
to commit the transfer. The destination policy had correctly identified
an ordinary chest.

At `b02cd90d5`, the FastWorkbench integration registers the exact
result class for both client display and authoritative transfer. The
server uses the physical result container for commit and rollback only
for that class at slot zero of the two vanilla crafting menus.
The native take operation still consumes inputs. Display-only adapters
remain unable to request server writes.

Both the player grid in the sidebar scenario and the crafting table
in the FastWorkbench scenario exercised a full destination, space for
four planks across two partial stacks, and an empty destination. On
each pass the server checked the logs, planks and empty cursor.
The sidebar scenario separately verified deliberate disposal and an
empty reopened Trash Can.

| Target | Sidebar | Workbench |
| --- | --- | --- |
| 1.20.1 Forge | [52037650531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037650531) without FastWorkbench | [52037660303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037660303) |
| 1.21.1 NeoForge | [52037643668](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037643668) | [52037657189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037657189) |
| 26.1.2 NeoForge | [52037640655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037640655) | [52037653943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037653943) |
| 26.1.2 Fabric | [52037647034](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037647034) without FastWorkbench | No publisher build in this fixture |

Each table profile passed 86 checks with 11 frames. The API suite
also exercised invalid ownership and registration cleanup. All 28
tests passed on Fabric 1.20.1 at `b02cd90d5` in [52037634059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037634059).
The 26.3 fixture initially lacked stack defaults for the planks.
After binding their normal capacity, all 28 passed in [52038214998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038214998)
at `8ac1e387e`.

### Recipe optimizations on the character, table and furnace

FastFurnace uses the vanilla furnace interface. FastSuite's
`TestMenu` backs a temporary crafting container used by its diagnostic
code. It has no player opening route. Keep both in the same scenario
as FastWorkbench to exercise the actual recipe and result paths.

| Target | FastWorkbench / FastFurnace / FastSuite | Original | SIU | Paired review |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | 8.0.4 / 8.0.2 / 5.1.2 | [52041887873](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041887873) | [52043452637](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043452637) | [52044693988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044693988) |
| NeoForge 1.21.1 | 9.1.3 / 9.0.1 / 6.0.7 | [52041895409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041895409) | [52043446047](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043446047) | [52044238790](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044238790) |
| NeoForge 26.1.2 | 10.0.0 / 10.0.0 / 7.0.0 | [52041902907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041902907) | [52043449406](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043449406) | [52044242194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044242194) |

Each SIU run at `6fd3ba5ad` passed 86 steps and checks with 11
captures. The original pairs show the same crafting grids, furnace
input, burn indicator and output, with the player slots separated on
the desktop. Check the recipe book setting on both crafting views
before and after restoration. The server exercises blocked, partial and
successful result transfers. After crafting and smelting, the reloaded
inventory contains the four planks, table and iron ingot. Core now
dispatches each physical quick move once, even if the source count
happens to match after a successful transfer.

## FTB XMod Compat

The [FTB fixture](../../qa/atm/ftb.py) writes a disposable Expedition
quest and reward table in the loader's own format. An Echo Shard search
must find the crate with the configured reward and drop rates. A Heart
of the Sea search must show the Nautilus Shell task. The test clicks
the recipe link, checks the exact quest ID, closes the detail and
returns through the recipe browser. The integrated server checks the
original subject and cursor. Compare `ftb-crate`, `ftb-reward` and
`ftb-reward-detail`. The newer quest page uses plain item icons where
1.21.1 uses slot backgrounds. Both keep the publisher's task and reward
geometry, with the inventory outside the SIU browser. The two pack
versions also exercise [Jade's quest barrier and JEI bindings](jade.md).
The audited pack quest files did not supply GuideME or Patchouli page
links to exercise here.

| Version and loader | XMod | Original | SIU | SIU checks and frames |
|---|---|---|---|---|
| 1.20.1 Forge | 2.1.3 | [52061892630](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061892630) | [52061889449](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061889449) | 232 and 28 at `d987df520` |
| 1.20.1 Fabric | 2.1.3 | [52066452337](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066452337) failed | [52067718756](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067718756) | 206 and 28 at `4adcde36f` |
| 1.21.1 NeoForge | 21.1.15 | [52066438190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066438190) | [52066434825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066434825) | 276 and 38 at `f13d0d561` |
| 1.21.1 Fabric | 21.1.15 | [52066459152](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066459152) | [52066455710](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066455710) | 213 and 28 at `f13d0d561` |
| 1.21.11 NeoForge | 21.11.0 | [52063181547](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063181547) failed | [52065136951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065136951) | 215 and 28 at `faf279f4c` |
| 1.21.11 Fabric | 21.11.0 | [52063188483](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063188483) failed | [52065139912](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065139912) | 215 and 28 at `faf279f4c` |
| 26.1.2 NeoForge | 26.1.2.6 | [52066445180](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066445180) | [52067177405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067177405) | 307 and 38 at `423158f62` |
| 26.1.2 Fabric | 26.1.2.6 | [52066465914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066465914) | [52066462316](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066462316) | 214 and 28 at `f13d0d561` |

### Fabric 1.20.1 discovery

The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066452337)
timed out in the inventory at `ftb-crate-lookup`. The [first desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066449021)
found no matching recipes either. Both ran `f13d0d561`. XMod
[6402485](https://www.curseforge.com/minecraft/mc-mods/ftb-xmod-compat/files/6402485)
includes the full JEI integration class but declares only the REI
client plugin. Fabric JEI 15.75.0.244 discovers plugins exclusively
through the `jei_mod_plugin` entrypoint.

The [Fabric client discovery hook](../fts/src/fabric/java/com/salts_inventory_update/compat/jei/FtbQuestJei.java)
adds the original plugin for this release only when Quests is present,
the plugin exists, and XMod has no JEI entrypoint. It checks both
provider class and UID before adding anything and leaves unrelated
plugins in order. JEI still invokes subtype, catalyst, category,
manager and runtime registration. The hook does not run on dedicated
servers. The Forge 2.1.3 pair supplies the comparison for the missing
original pages. The restored Fabric pages match the Echo Shard position,
drop-rate labels, task and reward grid and linked quest view. The
[Filter System control](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067721801)
passed 50 checks with JEI and no XMod or Quests, and the
[standalone Jade control](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067724833)
passed 49 without JEI, all at `4adcde36f`.

### The 1.21.11 upstream failure

Both originals at `3296a7f43` timed out finding the crate. SIU also
failed on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063178487)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063185067).
In XMod [7719954](https://www.curseforge.com/minecraft/mc-mods/ftb-xmod-compat/files/7719954)
and [7719953](https://www.curseforge.com/minecraft/mc-mods/ftb-xmod-compat/files/7719953)
the recipe managers test a JEI recipe **type** against the class of a
recipe **category**. Their initial guards therefore reject both reward
types. The [1.21.11 client plugin](../versions/1.21.11/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/NativeWindowsMixinPlugin.java)
matches that instruction sequence and checks the corresponding registered
JEI type. It keeps both branches and the publisher's cache, and leaves
unrecognized guards alone.

The first corrected lookups reached the detail, then stalled on return
on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064272138)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064275102).
The link handler opened the quest twice, once when JEI simulated the
hit and again when it committed the click. The [click hook](../versions/1.21.11/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/FtbQuestClickMixin.java)
claims the simulated hit at the exact open call and leaves the real
click with XMod. The desktops in the table check that the recipe page
stays open through preflight. The failed originals supply no usable
1.21.11 reference for those pages. The working 26.1.2 original provides
a comparison of the plain-icon layout.

## FTB JEI Extras

On NeoForge 1.21.1, [FTB JEI Extras 21.1.7](https://www.curseforge.com/minecraft/mc-mods/ftb-jei-extras/files/6695679)
supplies ExtendedAE's three categories. ExtendedAE 2.2.44 suppresses its
own pages when this plugin is present. Both clients check the actual
[category class](../../functional-tests/src/main/java/org/siu/fixture/FtbRecipe.java)
as well as the identifier. A similarly named page from ExtendedAE alone
would fail the check.

The original [52061628664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061628664)
at `a22b2301f` completed all three pages before failing on an unrelated
Export Card assertion. The SIU desktop [52064767206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064767206)
at `c2f62eaa8` passed 1,284 checks with 191 captures. Compare
`ae2-jei-fixer`, `ae2-jei-cutter` and `ae2-jei-assembler`. The first
retains the success chance and catalyst. The other two retain their
single input and grid respectively. The output hovers identify Flawless
Budding Certus Quartz, Printed Logic Circuit and ME Active Formation
Plane. The SIU browser keeps the category art, output tooltips and page
controls separate from the player's inventory. Back returns to the
source stack. Server checks retain the original stack and empty cursor.
These are recipe views. The plugin's other provider, Genetics
Resequenced, is absent from both audited packs.
