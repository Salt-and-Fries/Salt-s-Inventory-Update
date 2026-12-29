# Native client tools

## Observable

The published 4.4.1 and 5.4.4 screens initialize Normalize results as checked every time. Turning it off and reopening Settings leaves the actual option off but shows a checkmark. Compatibility initializes the checkbox from Observable's own setting during screen initialization. This avoids a synthetic press, overlay reload or second state store.

The hosted `observable` profile uses the registered key, toggles the sampler on and back off, opens Settings, checks for three numeric fields, disables normalization and opens the screens again. Both the underlying setting and checkbox are checked before restoring the option and exiting. The home controls, field alignment, labels and fresh checkmarks match across all four paired reviews. On reopen only the SIU checkbox still reflects the disabled option. Each packaged run at `284ae4584` passed 28 checks with eight captures. The 1.20.1 Fabric original retried a dependency download failure from [52308194716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308194716) at `82d34f80c`. The shared Kotlin staging also passed Fzzy Config regressions [52308217587](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308217587) and [52308223321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308223321).

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52308183260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308183260) | [52308177396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308177396) | [52309579000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309579000) |
| 1.21.1 | NeoForge | [52308172082](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308172082) | [52308166427](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308166427) | [52309341252](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309341252) |
| 1.20.1 | Fabric | [52308742580](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308742580) | [52308189037](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308189037) | [52309584647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309584647) |
| 1.21.1 | Fabric | [52308205810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308205810) | [52308200038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308200038) | [52309346795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309346795) |


This verifies state across screen opens in one session. No profile recording, upload or external link was invoked.

## Toast Control

The publisher installs its own toast manager. The existing Minecraft layer draws above the desktop. Neither the desktop nor a second adapter needs to enqueue or paint a notification. The QA observers normally clear ambient notifications each tick. The two notification profiles let the installed manager handle them. Each sets the system filter for one dispatch, restores the original value in a finally block and checks admission by identity. The blocked frame stays clear. The allowed two-line reminder has the same position, icon and text in-world and over the inventory in all four paired comparisons. Clearing it leaves the current inventory open. Closing returns to the player menu with no carried item.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52319149620](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319149620) | [52319141785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319141785) | [52320478900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320478900) |
| 1.21.1 | NeoForge | [52319163966](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319163966) | [52319156267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319156267) | [52320382837](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320382837) |
| 26.1.2 | NeoForge | [52319122784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319122784) | [52319115721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319115721) | [52320389656](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320389656) |


Original and desktop at `f78294d5e`, 18 checks and six captures per desktop. The table covers Forge 8.0.3, the Modrinth 9.0.1 release and ATM11 10.0.0. The ATM10 9.0.1 file has a distinct hash, tested separately in [52319135507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319135507) and [52319129143](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319129143) with comparison [52320395627](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320395627). This exercise covers the system filter, default display and manager clear path. It does not exercise every notification category or custom key rebinding.

## Utilitarian

The 1.20.1 and 1.21.1 releases (5431696 and 9872885) add the TPS Meter to shared Creative categories. The ATM11 release (9871570) also owns the overflow HUD and player list. Keep those layers native. The paired clients on `38af5f28d` select the category, find the meter, transfer it through Creative to the server hotbar, return to Survival and inspect the gold description. The review checks equal gold glyph counts across both views, including older versions with dimmer font lighting.

For 26.1.2 the server grants 44 health, 12 absorption and 28 armor. The clients check the synchronized values, hold the list key with a health objective, release it, inspect the meter and recover. Paired frames show the same extra health and armor artwork, list hearts and normal HUD after removal. The single-player list checks a real objective with one entry. It does not exercise multiple remote players. Test names use `utilitarian-` so Energy Meter's independent artwork checks remain isolated.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52322134751](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52322134751) | [52322124405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52322124405) | [52323743024](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52323743024) |
| 1.21.1 | NeoForge | [52322159748](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52322159748) | [52322153625](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52322153625) | [52323750665](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52323750665) |
| 26.1.2 | NeoForge | [52322147288](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52322147288) | [52322141350](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52322141350) | [52323757379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52323757379) |

## AllTheLeaks

The default clients without BetterF3 append to the loader's debug text event after vanilla builds its lists. Calling vanilla's getter alone misses the summary. The `leakcycle` observer enables the opt-in summary, sees the mod's own prefix at the end of that event, captures the actual overlay, unregisters and restores the setting. The screen and memory diagnostics remain native.

On `11158be90` a real server-side death interrupts a crafting table lookup. With keepInventory enabled the hosted client clicks Respawn, checks the new live player and the retained stack, opens the same recipe again and closes it. Both desktop runs passed 25 checks and captured seven frames. Paired views show the debug summary, the same death controls and recipe output, with the ingredient cycling normally. SIU also checks for stranded sessions. This is one replacement per client in an integrated world, without a long-running heap or reclamation test.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52324136502](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52324136502) | [52324130012](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52324130012) | [52325473628](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52325473628) |
| 1.21.1 | NeoForge | [52324148485](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52324148485) | [52324142677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52324142677) | [52325015930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52325015930) |

## Gateways to Eternity

The source item generated a Rule Changes line with Alt pressed, yet the SIU capture was blank at the same instant. The desktop's default mouse-focus binding returned control to the camera. Compare the ATM10 pair in [52326909097](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52326909097). Compatibility now reserves either Alt key only while the pointer is over `gateways:gate_pearl`. Other items, mouse bindings and non-Alt bindings retain normal focus behavior.

On `12603cc63` the clients select Overworldian Nights and Endless Blaze from Creative, transfer both to the server hotbar and inspect them in Survival. Shift and wheel advance a wave and an endless modifier without switching slots. Control shows penalties. Alt shows the changed discarding rule. Releasing each key restores the compact state. The paired check counts both the green rule text and its bright enabled value in the captured frames. Each SIU client passed 49 checks with 16 frames. This covers the inventory interaction, not a completed gateway battle.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52327547495](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327547495) | [52327540938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327540938) | [52328980989](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328980989) |
| 1.21.1 | NeoForge | [52327560120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327560120) | [52327553325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327553325) | [52328455158](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328455158) |
| 26.1.2 | NeoForge | [52327572472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327572472) | [52327566040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327566040) | [52328461633](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328461633) |

The separate CurseForge ATM10 file 6926284 has the same version as the Modrinth listing but a different digest. Its original [52327584174](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327584174) and SIU [52327578221](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327578221) passed paired comparison [52328681291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328681291) as well.

### All The Wizard Gear and All The Arcanist Gear

The shared Creative search and Character window handle these items. The releases tested were Wizard 7564320 and 8618227 and Arcanist 5693217 and 6928639, in Forge and NeoForge order. On 1.21.1 two distinct items share the name Allthemodium Spell Book. Both are selected from the real search results by registry ID. The Arcanist volume shows Ars shortcuts and the Wizard volume shows spell slots and mana bonuses. After leaving Creative the server and client retain each identity. Using the Arcanist volume opens the original spell editor and radial menu with their native tab and ring artwork. The Forge sample covers the Wizard volume, Mage Hat and Arcanist Boots.

On both versions the player equips the hat and boots with pointer clicks, then returns each to its original hotbar position. Inventory and Character stay separate, item details include the full armor and spell bonuses, and the server checks occupied and vacated slots and an empty cursor in each state. There is no need for an addon equipment window.

The isolated NeoForge profile needs Patchouli from ATM10 despite Arcanist's legacy optional declaration ([52326936342](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52326936342)). An earlier Forge run ([52328193621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328193621)) pointed at the boots for the Wizard capture. The updated check verifies the precise book under inspection. A shared test import of DataComponents failed on Forge in [52328717601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328717601). After switching the spawner test to complete stack equality, `07476bfcb` passed 62 checks with 16 frames on Forge and 77 with 22 on NeoForge.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52329696940](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329696940) | [52329690984](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329690984) | [52331095465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52331095465) |
| 1.21.1 | NeoForge | [52329709192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329709192) | [52329703567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329703567) | [52330876713](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330876713) |


### Restrictions and ConnectedTexturesMod (CTM)

The ordinary Creative category, search, hotbar handoff and survival item hover work for the Glass Boots. Both upstream items (6009446 and 6009445) show an untranslated gold key on Shift and use “were” in the English header. The original captures and both desktop captures below show the difference. Compatibility now replaces only that exact misspelling and fills the absent equipment hint at language load. This applies only to Restrictions 1.20-6.0.3 and 1.21-7.0.3. Supplied translations take precedence. The player sees the three affected blocks, “Equip in the feet slot.” and the original armor bonus. Shift release returns the short prompt. Block physics are unchanged.

A competing language resource lost to pack order ([52323777802](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52323777802), [52325479220](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52325479220)). The implementation instead updates the plain language table just before it becomes immutable. The first attempt also reached NeoForge's formatted component map ([52327852528](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327852528)). Targeting the first copy in these two releases leaves formatted components alone. Any port should recheck that call site. The successful clients below use `07476bfcb` and `2db7a5247` respectively. The Forge runner stalled during checkout and passed on attempt two.

On Forge the CTM file 5983309 registers configuration data with no screen factory. The client checks this distinction. The NeoForge file 5587515 exposes the standard CTM configuration page. Its two native switches keep their positions. Disable CTM changes from Off to On and back to Off before Escape returns to the same parent. The paired desktop runs passed 33 checks with seven frames and 36 with nine. These checks cover the configuration UI, without a connected texture resource pack comparison.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52329946761](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329946761) | [52329940263](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329940263) | [52334284694](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52334284694) |
| 1.21.1 | NeoForge | [52329159870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329159870) | [52329152340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329152340) | [52330105409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330105409) |


### Akashic Tome

The two `tome` profiles on `8bd59e787` use upstream 1.7-27 and 1.8-30. Both start with a fresh tome and the actual Ars Nouveau guide. The player moves both through the two-by-two grid, takes the result and stows it in the hotbar. The server checks the entire stack and a cleared grid and cursor. In SIU the recipe lives in Character alongside the separate inventory. Using the result invokes the original animated book selector, with a working hover and click on the guide. The Forge version shows Worn Notebook and the Patchouli landing page. The NeoForge version shows Tattered Tome and the Ars index.

After reading, a real attack binding aimed into empty air restores the tome. The player chooses the same entry again, reverts, reopens and cancels. The selected stack, restored contents and server state must agree at equivalent points across both cycles. This accounts for upstream writing morph flags and display names on first use, which made a direct comparison against a never-opened book incorrect ([52332135585](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332135585), [52332129793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332129793) and [52333173401](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52333173401)). The initial NeoForge clients [52332141446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332141446) and [52332148028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332148028) also caught the generic loader being below the pack Curios minimum. The profile now uses ATM10's loader from its lockfile. Both desktops passed 41 checks with eight captures. These checks use one stored guide and leave the native selector in charge of additional books.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52333757173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52333757173) | [52333750199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52333750199) | [52335061757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335061757) |
| 1.21.1 | NeoForge | [52334082441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52334082441) | [52334076783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52334076783) | [52335531195](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335531195) |

### Glass Boots after packaging the loader-specific configuration

At `22124c0c8`, the [Forge descriptor](../versions/1.20.1/forge/src/main/resources/salts_inventory_compat.restrictions.mixins.json) uses the generated reference map. The [NeoForge descriptor](../versions/1.21.1/neoforge/src/main/resources/salts_inventory_compat.restrictions.mixins.json) uses runtime names. Both still apply the same release-gated language hook. Forge [52410296520](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410296520) passed 33 checks with seven captures. NeoForge [52410301499](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410301499) passed 36 checks with nine. The `glass-shift` frames show the green description of the affected blocks, the gold feet hint and the armor line in both versions. The NeoForge CTM controls are visible above Undo, Reset, Cancel and Done. No global resource filter or empty reference map is needed.
