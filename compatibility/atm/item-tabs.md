# Item tabs and Jonn's Trophies

The `itemtabs` and `reference-itemtabs` profiles load the same
[release files](route-files.csv) into separate worlds. The latter
starts without SIU. Both navigate the real Creative categories,
find the published stack, search by its displayed name, hover, pick up
one and put it in an empty hotbar slot. The server must receive the
same components and the cursor must clear. Each publisher in the
fixture must have no menu type in its namespace. A standalone editor
can still exist, so the trophy continues into a survival interaction.

## Category and search behavior

| Project | Observed Creative route |
|---|---|
| Pam's HarvestCraft 2 Crops, Trees, Food Core, Food Extended | Four separate categories. Search finds Amaranth Seed, Roasted Acorn, Caramel Apple and Apple Fritter. Apple Jelly Toast was an ambiguous match for Pineapple Jelly Toast in the combined pack. |
| Xtones Reworked | Its own category and Xtone Tile, with the publisher label below the name. |
| Chroma Carvings | Colored Blocks begins with White Wool. Scroll to Black Carved Pumpkin, then search for that exact variant. |
| Shiny | The publisher adds its bucket to Tools & Utilities, including a distinct Bucket of Shiny Tropical Fish search result. |
| Jonn's Trophies | Operator Utilities accepts third-party entries. The result is Shiny Allay Trophy with Shiny installed or Allay Trophy without it. |

The native page arrows and integrated hotbar become SIU's category
navigation and detached hotbar. The paired search frames retain the
item, category owner line and extra publisher details such as the
trophy's scale. The initial Chroma probes assumed it owned the first
slot. The reference [52096087849](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096087849) and desktop
[52096084242](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096084242) showed the longer vanilla list. The shared probe
now advances through the actual rows before accepting an entry.

Operator Utilities has two gates. The player needs permission and the
client must enable the operator items tab. On `0b2618063` SIU used only
the first gate. See [52095063688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095063688) and [52095050156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095050156).
All six releases now use both for Creative tab rebuilding. The test
checks command block membership before and after enabling the setting
while retaining the same operator identity. It then restores the prior
setting. A tab with a publisher contribution can legitimately remain
visible even while the command block is absent.

## Editor state

The editor is the publisher's own screen. The older generations modify
the live client block during preview. Their Cancel button closes the
screen without undoing those edits. The server still held the saved
values. Compare [52096091175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096091175) and [52096084242](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096084242).

On 1.20.1 and 1.21.1, Compatibility captures the live scale and height
when editing starts, commits only on the publisher's save path, and
restores the preview on other exits. The 1.21.1 capture also includes
the three axes and optional pose fields. An authoritative block update
refreshes the rollback point. The test sends a new scale of 0.4 from
the server, edits again, then presses Escape and checks both sides.
This exercises a real server update, without a second connected client.
Pose-specific entities were not part of this fixture.

On 1.21.1, the reference logs report scale/offset 0.6 and 276° on
each axis after Apply. Reopening after Cancel showed 0.5 and 84°
on that client. SIU displayed the saved 0.6 and 276° and the server
confirmed both. On 26.1.2, the bottom row offers Reset and Apply.
Both clients restored the initial 0.5 and 0° after Reset, Apply and
reopen. That release keeps its own close behavior.

## Hosted evidence

The Forge pair used `2eb2fc68f`. The 1.21.1 reference used `58866cb61`, its desktop used `419d2dd80`,
and the 26.x pairs used `d91918527`. Counts are for SIU. The Food
Extended Modrinth file `8Jv3MDxv` matches ATM10 file 6221521 by SHA-512.
The Trophies file `JTmc4qdX` matches ATM11 file 9734886 by the same
criterion. These are targeted mod sets, separate from whole-pack runs.

| Target | Original | SIU | Checks / frames |
|---|---|---|---|
| 1.20.1 Forge | [52099052966](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099052966) | [52099048824](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099048824) | 109 / 33 |
| 1.21.1 NeoForge | [52097812973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097812973) | [52098301370](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098301370) | 120 / 36 |
| 26.1.2 NeoForge | [52096101491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096101491) | [52096097919](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096097919) | 44 / 13 |
| 26.2 NeoForge | [52096108316](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096108316) | [52096105001](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096105001) | 61 / 16 |

The Forge pair covers all but Chroma Carvings. The 1.21.1 pair covers
every project in the table. The 26.1.2 pair
covers Trophies and the 26.2 pair covers the four HarvestCraft projects.

Forge's editor shows the live Allay through two pairs of plus and
minus controls and offers Cancel and OK. Its saved size and height
were 0.6. The original reopened at the preview value of 0.5. SIU
restored 0.6 and still accepted the newer 0.4 server scale during
the next edit. Two earlier reference validations reached the end
of gameplay but disagreed with the requested file metadata. The
named Forge remap reports Food Extended as `0.0NONE` in
[52096094685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096094685). The fixture checks the original manifest
for version 1.0.1 before accepting that runtime value. Xtones file
5907303 appends `-F` to its filename but declares 1.0.4 in
`META-INF/mods.toml`, as seen in [52097803595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097803595).

## GeOre

The mod supplies a creative category and searchable items. Both clients
show the same coal, copper, diamond, emerald and gold families in order.
Searching for `budding diamond geore` leaves one turquoise block with
the GeOre attribution. Check the selected hotbar stack on the server,
then return to survival and reload resources. The smaller SIU search
box scrolls to the caret and the hotbar stays on the HUD. No GeOre
container needs a separate adapter. The 26.2 profile in this batch is
for BBL Core, outside GeOre's release coverage.

Forge identified the installed file as 2.5.0 in [52276295173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276295173) and
[52276300852](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276300852). Unlike some development remaps, it retains the published
manifest version. Both new launches require the exact release.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52277953676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277953676) | [52277948231](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277948231) | [52279059273](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279059273) |
| 1.21.1 | NeoForge | [52276312355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276312355) | [52276306533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276306533) | [52277149365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277149365) |
| 1.21.11 | NeoForge | [52276324009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276324009) | [52276318182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276318182) | [52277154810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277154810) |
| 26.1.2 | NeoForge | [52276335092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276335092) | [52276329581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276329581) | [52277381696](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277381696) |
| 26.3 | NeoForge | [52276358245](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276358245) | [52276351622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52276351622) | [52277160056](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277160056) |

## Minerals and camouflage

The `minerals` and `reference-minerals` runs exercise the same categories, item searches,
tooltips and server-confirmed Creative transfers as the item tab profiles. The shared
route rejects a new menu in any of these namespaces. It compares SIU's item order
with the live tab and the reference grid with its first page. The 1.20.1 and
1.21.1 pairs use `3308bbdcb`, and the 26.1.2 pair uses `c0e8db358`.
The packaged checks passed 55, 66 and 67 assertions respectively.

- AllTheOres and Allthemodium contribute the copper ore hammer and Allthemodium ingot.
  The 1.21.1 AllTheOres JEI hook filters disabled fluids in the ingredient manager.
  It adds no desktop controls. These Creative runs do not test a custom fluid configuration.
- XyCraft World and Override share search terms with gem storage and matte bricks.
  Search by display text, require one exact matching registry entry on the visible
  page and follow the same cell from tooltip through pickup. The newer Override
  registers its blocks on World's Decorations tab. The first item there belongs to
  World, so the test opens the actual shared tab and scrolls to the brick.
- Camol contributes the Shape Retaining Camo Block to Functional Blocks on 1.21.1
  and Tools & Utilities on 26.1.2. Its green crafting and collision notes remain
  visible with the category label. No 1.20.1 release is included here.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52283540587](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52283540587) | [52283534573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52283534573) | [52284850217](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52284850217) |
| 1.21.1 | NeoForge | [52283529305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52283529305) | [52283523320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52283523320) | [52284760941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52284760941) |
| 26.1.2 | NeoForge | [52284755771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52284755771) | [52284750531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52284750531) | [52285584187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52285584187) |

### Allthemodium and Jade

The NeoForge runs at `907c16c84` repeat all five transfers with each pack's
Jade release. They check the real crosshair hit, pad icon and server block
state, then compare the rendered red text before and after the server sets
`spawned`. The overlay names the Mining Dimension and explains the gesture.
Only the generated pad adds the no-drop warning. Both clients leave the
player menu and cursor alone. These tests do not teleport the player.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52286150741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52286150741) | [52286145512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52286145512) | [52287045623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52287045623) |
| 26.1.2 | NeoForge | [52286140304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52286140304) | [52286135179](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52286135179) | [52287050568](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52287050568) |

### Potions Master and the Cucumber addons

The `essences` profiles use the pinned Forge releases at `ff75e8238`
and NeoForge releases at `dcc71a4d3`. The 26.3 profile contains only Potions
Master. Each earlier profile includes Mystical Agriculture, Mystical
Agradditions, Tiered Crystals, Iron Jetpacks and Cucumber. No additional
container menu was registered by these four item contributors.

The native and desktop clients open the actual category, compare visible
entries against the publisher's order, type the query, hover the result
and move it to the hotbar. SIU checks the blue category line and verifies
the server received that variant. In the 1.21.1 search captures both clients
show Insanium Essence under Mystical Agradditions and Activated Charcoal
under Potions Master. The cursor rests over different cells on the initial
category page, so use the search frames for tooltip comparisons.

* Potions Master still ships the Charcoal Powder translation on NeoForge.
  The item is registered on Forge only. The NeoForge runs instead request
  Activated Charcoal and verify its registry ID.
* Tiered Crystals uses Inferium Infusion Crystal on Forge and Inferium
  Crystal on NeoForge. Both resolve to `matc:inferium_crystal`.
* The Basic Coil verifies the Iron Jetpacks category here. The wearable
  jetpack has separate input, state and HUD checks.
* The Mystical Agriculture runs [52083036423](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083036423) and [52083063847](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083063847) also cover
  the parent machine integration with the pack versions of Agradditions.
  Item transfers alone do not verify recipe balance or in-world effects.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52287409674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52287409674) | [52287404677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52287404677) | [52288611426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288611426) |
| 1.21.1 | NeoForge | [52288376971](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288376971) | [52288372122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288372122) | [52289754936](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289754936) |
| 26.1.2 | NeoForge | [52288386899](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288386899) | [52288381954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288381954) | [52289759693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289759693) |
| 26.3 | NeoForge | [52288367129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288367129) | [52288361661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288361661) | [52289764520](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289764520) |


## Iron Jetpacks

The 1.21.1 original has a blue Iron Jetpacks line under the Creative
Jetpack title. In [52288330545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288330545) SIU lost that line even though equipment and
server controls worked. Copying a stack can change item components such
as rarity. At `4662aea11`, a Creative hit keeps the original variant
privately for tab membership. The tooltip renderer, attachments and player
actions get an isolated copy. They cannot change the catalog entry.
The 1.21.1 result now shows its category and the copied jetpack's magenta
rarity title. The original search title is white. The 1.20.1 Forge
reference has no category line for this variant. Its test requires the
fuel and engine rows at the original offsets and checks for zero blue
owner pixels there (448 gray fuel pixels and 416 red engine pixels in
[52291489197](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291489197)). This exception does not apply to NeoForge or Fabric.

The separate Fabric 0.4.7 port depends on
[Auto Config 3.4.0](https://www.curseforge.com/minecraft/mc-mods/auto-config-updated-api/files/3668220)
as well as Cloth Config and Architectury. It builds `IronJetpacks.ITEM_GROUP`
but omits its registry entry. Original run [52289734736](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289734736) and desktop run
[52289729413](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289729413) both found no displayed category. Only for this release,
[Compatibility on Fabric](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/SaltsInventoryCompatibilityFabric.java)
publishes the provided instance before search indexing, unless already
registered. This preserves its icon, order, and generated variants.
The Fabric reference below requires an empty native search and uses a
server-granted jetpack to test equipment. SIU must obtain it via the
restored Creative tab and search. Both show the port's own negative
energy sentinel on this infinite item. Run [52290896618](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290896618) covers startup
and Creative transfers without the optional port.

Each desktop run passed 42 checks with 13 captures. Each pair has 12
interaction frames. After the Creative pickup, return to survival and use
the actual chest slot. Toggle engine and hover with the mod keys, check the
server's item, open Character, turn both settings off and return the same
jetpack to the hotbar. The world HUD in the ATM11 target shows fuel and
throttle with both indicators red at idle and green during hover. The first
equip frame can catch the native HUD sliding in. Flight physics, progression
and energy use by non-creative tiers are outside this comparison.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52288355655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288355655) | [52291489197](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291489197) | [52292639476](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292639476) |
| 1.21.1 | NeoForge | [52288335593](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288335593) | [52290209465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290209465) | [52291271810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291271810) |
| 26.1.2 | NeoForge | [52288345922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288345922) | [52290219355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290219355) | [52291277117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291277117) |
| 1.20.1 | Fabric | [52290891303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290891303) | [52290885748](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290885748) | [52291748320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291748320) |


The shared Creative change also passed catalog isolation, nested hover and
category tests ([52290194638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290194638), [52290189284](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290189284), [52290199609](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290199609)), tooltip integration
on 1.21.1, 26.1.2 and 26.3 ([52290224242](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290224242), [52290229447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290229447), [52290234346](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290234346)), and
the 1.21.11 and 26.2 Fabric catalog scenarios ([52290239122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290239122), [52290244136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290244136)).

## Simply Light and early Luminax

The Fabric 1.20.1 release includes Simply Light only. Its original and
desktop clients check the Dynamic Edge Light (bottom) in the publisher
tab, search and the server hotbar. Both Forge and NeoForge also have
Luminax. The black block shares a name with its dim variant. Select the
exact block ID in each grid. Modrinth 4GevHoQn and ATM10 file 6924618
have the same SHA-512. Neither older Luminax release has the 26.1.2
wand. The 1.20.1 Simply Light releases do not ship the edge editor.

In 1.21.1 the editor is a real server response to crouch-use with an
empty hand. A ray through the block center misses the north strip.
[EdgeEditor](../../functional-tests/src/main/java/org/siu/fixture/EdgeEditor.java)
uses the actual outline. The native editor stays open beside the world
with its facing readout, four switches and Exit button. The paired
`edge-change` and `edge-reopen` views show only North and East enabled.
Exit, verify the server mask, reopen, toggle East back off and dismiss
with Escape. Both clients retain their normal player menu throughout.
The 1.20.1 runs use `dc599dd0f`. The corrected 1.21.1 runs use `4e53645f3`.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52291992608](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291992608) | [52291986926](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291986926) | [52293807010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52293807010) |
| 1.21.1 | NeoForge | [52292982931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292982931) | [52292977867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292977867) | [52293812062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52293812062) |
| 1.20.1 | Fabric | [52291980980](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291980980) | [52291974531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52291974531) | [52292988706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292988706) |


## Crystalix and Luminax wands

[GlassWands](../../functional-tests/src/main/java/org/siu/fixture/GlassWands.java)
exercises the publisher's controls with no desktop over the world.
Select the precise wand ID. The glass block's own tooltip also matches
a search for the wand. The desktop runs passed 41, 38 and 61 checks in
the table's order.

* Forge 1.20.1 (`e5daf9d10`) uses four property keys. Originally C
  both cycled Light and opened Character ([52292967219](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292967219)). Compatibility
  reserves only a matching desktop toggle in the world with a wand in
  either hand. It follows the live bindings. Core still leaves the
  native clicks available and prevents Creative's deferred Character
  action on release. The paired frames show the same action-bar changes
  in Survival and Creative, with extra transient mode chat on the desktop
  run. The probe checks the synchronized item and opens Character after
  switching to an empty hand. Shared checks include [52294905206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294905206),
  [52294910546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294910546) and [52294915263](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294915263).
* NeoForge 1.21.1 (`4e53645f3`) and 26.1.2 (`16eaf75a0`) keep their
  native wheels. Compare the Color wedge, its middle-button tooltip,
  the square selector, hue strip, swatch and hex field. The same click
  lands at different colors across versions. Each matches its original
  on reopen. The 26.1.2 pair also switches to Luminax, cycles Glow and
  edits its color with both wands present. Files 9251112 and 8087216
  embed SathLib 1.1.0 and 1.0.2 respectively. The loader resolves
  1.1.0. Both consumers retain their own stack state.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52294900103](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294900103) | [52294894199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294894199) | [52296132107](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52296132107) |
| 1.21.1 | NeoForge | [52292961844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292961844) | [52292956333](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52292956333) | [52295573772](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52295573772) |
| 26.1.2 | NeoForge | [52293801893](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52293801893) | [52293796335](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52293796335) | [52294625775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294625775) |

