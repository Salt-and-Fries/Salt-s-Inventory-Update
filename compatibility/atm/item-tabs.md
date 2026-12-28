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
