# Direwolf20 compatibility

## Building Gadgets 2 and Mining Gadgets

The [publisher pins and fixture setup](../../qa/atm/gadgets.py) cover the two pack versions and their Forge predecessors. The 1.20.1 fixture uses Mining Gadgets 1.15.7, file 4864219. The adjacent listing for 1.15.6 in the audit belongs to the same target. Building Gadgets 2 has a real server menu even though the original audit treated this project as a native tool.

| Target | Mining Gadgets | Building Gadgets 2 | Original | Desktop |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | 1.15.7 | 1.0.8 | [51289354465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289354465) | [51289347424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289347424) |
| ATM10, NeoForge 1.21.1 | 1.18.8 | 21.1.1 | [51288839193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288839193) | [51288961142](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288961142) |
| ATM11, NeoForge 26.1.2 | 1.19.3 | 26.1.2.4 | [51288845535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288845535) | [51288968957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288968957) |

The hosted probes used real block interactions and opened the Void Junk filter from the held gadget's settings. The Forge pair used `2d42aa13`. The two NeoForge pairs above used original `a01182da` and desktop `123def0c`.

The two NeoForge runs with the publisher's native menu factory passed again on `75d6669c` ([51292698007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292698007) and [51292705809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292705809)). I compared all fourteen matched frames per target in [51294077603](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294077603) for Forge, [51294070973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294070973) for ATM10 and [51294063422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294063422) for ATM11. The icon, tooltip, left tool well, five-button column, template preview, sample and cleared filter all align with the original states. ATM10's in-panel empty helper says “Modification Table” in both versions, while Forge prints instructions and ATM11 leaves the panel blank. The desktop uses the window bar as the sole exterior title. The filter keeps the sample cells but drops the original redundant item-name strip between the sample cells and inventory.

### Modification Table

The tool well stays attached to the left of the scroll panel. The separate player inventory supplies the tool and the Magnet card. Installing the card, hovering the icon and retrieving it must leave exactly one card in the player's inventory and no duplicate upgrade in the gadget.

The [first ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284258075) exposed an empty panel after installation even though the server checks passed. Forge and NeoForge's older ScrollPanel implementations clip in framebuffer coordinates. During native capture, Core now projects those coordinates and the scrollbar vertices into the target, restoring the panel's blend behavior. [51286379080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286379080) checks the clip transform. The updated Forge and ATM10 captures show the Magnet icon in the upper left with the tool in the external well.

### Void Junk filter

The desktop protects the exact held gadget, presents the 27 sample cells without a duplicate inventory and sends a sample index to the owning server menu. Tests carry three coal, set a sample, return all three to the inventory, clear the sample and check server state. The tests also check that the source slot becomes movable after close. Using a native payload registration preserves the publisher's opening buffer.

### Template Manager

The text field, preview surface and two wells remain together with the original five controls on their right. The probe switches the materials view on and off, names a two-block copy and saves it to a blank template. Both legacy original screens and both legacy desktop captures have an empty preview after this exact operation. This does not demonstrate populated 3D rendering on those two releases. ATM11's matched state shows oak planks above stone in the desktop's transformed picture. The 26.1.2 adapter preserves the publisher's mesh, pan, zoom and rotation. The pre-fix [render failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286906436) only occurred with block data present.

Desktop probes additionally rename the source with no template in the second well. In the original 1.21.1 screen, an absent template UUID repeatedly reset the name field in [51284399253](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284399253). In the original 26.1.2 screen, the handler in [51284385408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284385408) updated a detached stack without committing it. The 1.21.1 correction stabilizes the empty identity while preserving real template changes. The authenticated 26.1.2 rename writes the copy back to the source slot and broadcasts the update. Neither changes the publisher's original screen outside SIU.

### Clipboard and server data

At `edf91c397` the manager tests followed the two-block design through the publisher's clipboard on an isolated hosted display. **Save** creates a named template. **Copy** exports JSON accepted by the publisher's own parser. Move the template to the player's inventory, insert a second blank, then use **Paste**. Return the original gadget to the player as well and use **Load** on a second, empty gadget. Both clients must receive the stone at the origin and oak planks directly above it. The final server check reads the publisher's world data for four distinct item identities, checks the exact two blocks for each and requires an empty cursor.

| Target | Original | Desktop | Passed desktop checks / frames |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51940638738](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940638738) | [51940635294](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940635294) | 89 / 20 |
| NeoForge 1.21.1 | [51940624529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940624529) | [51940620846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940620846) | 89 / 20 |
| NeoForge 26.1.2 | [51940631809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940631809) | [51940628365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940628365) | 89 / 20 |

The 26.1.2 `gadget-template-vacant` captures exposed a stale model. Both clients continued to show the two blocks after removing the template. The publisher retained its last model and submitted it while the slot was empty. The desktop now submits that picture only when its revision matches the template in the current slot. The original dark preview surface remains.

The publisher also compares the two slots against static item identifiers to decide when to replace the editable name. Rendering another manager changed those identifiers even when neither player action touched the first one. Each hosted editor now compares its own previously seen pair and restores the publisher's pair in a `finally` block.

### Camera and editor isolation

The original captures at `4f1e89d5f` use two downward wheel steps, a left drag, a right drag and a middle-button reset. The test moves the pointer between rendered frames and checks both camera coordinates and release state. At `9ab5e2230` the matching desktops passed 107 checks with 25 frames each. Camera state alone missed a rendering defect on the two older releases.

| Target | Original | Initial desktop | Visual result |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51942328862](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942328862) | [51942968805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942968805) | The original shows the two blocks after zooming out. The desktop stays blank. |
| NeoForge 1.21.1 | [51942334920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942334920) | [51942972222](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942972222) | Same mismatch after zoom, rotation and pan. Reset hides the original model too. |
| NeoForge 26.1.2 | [51942341371](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942341371) | [51942975240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942975240) | The models match through all four gestures. Removing the template clears the desktop preview. |

The older renderer sends its preview directly to a GL viewport in full-display coordinates. The desktop renders to a smaller texture. The adapter converts the viewport into that texture's coordinates and restores the texture dimensions after drawing. A separate issue affects even the original view. Its default depth translation puts this single-block-deep shape behind the camera. Only when the entire default shape is behind the near plane does SIU center its inclusive corners and use the newer renderer's bounding sphere to set the starting distance. The publisher still supplies the model, angle and zoom and pan increments.

The `gadget-template-both` frames show **unsaved** in the first editor with a second, empty manager below it. Without separate editor identities the other manager could reset that field on its next render.

The paired editor probes exposed two further problems. Rebuilding the name field on resize discarded the local draft. Hosted managers now restore it during initialization, while changing the actual slot still loads its saved name. On Forge, [the second preview](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943765629) repeatedly requested the new model through a channel that also carries world actions. The server now accepts the publisher's preview request only for a visible, live manager and a matching item identifier and copy revision in its slots. An empty panel resets once, then stops invalidating the shared mesh cache each frame.

At `657a69d3f`, [51945064117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945064117) on Forge 1.20.1, [51945067724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945067724) on NeoForge 1.21.1 and [51945071120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945071120) on NeoForge 26.1.2 passed 123 checks with 30 frames each. Compare `gadget-template-designs`, `gadget-template-scale-3` and `gadget-template-scale-2`. Oak above stone and diamond above gold render in separate editors. The draft and the Mining Gadgets table upgrade survive the scale changes. The server checks each distinct design, its two block states and both positions. The legacy model is visible at reset and responds to every gesture. The original and desktop 26.1.2 models match through rotation, pan and zoom.

The first working legacy frames still showed a 64 by 54 pixel front face on a 1,280 by 900 display. Building Gadgets passed the whole display's aspect ratio to a 136 by 80 viewport. The two legacy adapters now use that panel's actual aspect during capture, leaving standalone screens and the modern renderer unchanged.

The `55eb94099` reruns [51946322479](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946322479) on Forge 1.20.1 and [51946326418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946326418) on NeoForge 1.21.1 each passed 123 checks and saved 30 frames. The block faces in `gadget-template-designs` are now 54 by 54 pixels. The two designs stay separate and the model proportions hold through the larger scale and back.

Remaining interaction checks include long material lists and concurrent editing on separate clients.

## LaserIO

[LaserIO fixtures](../../qa/atm/laserio.py) cover 1.6.8 on Forge, 1.9.11 on ATM10 with Mekanism present, and 1.10.2 on ATM11. Initial unmodified runs [51289340322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289340322), [51288976028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288976028) and [51288832197](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288832197) confirmed the laser node, item, fluid, energy and redstone cards, basic, mod, counting, tag and NBT filters, and the card holder. Only the ATM10 artifact registers the chemical card. Mod and basic filters share their menu and screen.

The desktop keeps the six face tabs and adjacent block indicators above the nine card wells. The overclocker remains at the lower right. The optional card holder attaches on the left and the tag and NBT sample attaches on the right. Nested cards need a return control above the holder. Sample clicks copy the cursor temporarily and preserve real cursor ownership. Editor settings are sent during the live native action since desktop sessions can end without calling the original screen's close handler. The native color dialog can only borrow a node that holds its exact menu instance.

### Card Cloner

A Card Cloner uses a left click on an installed card to copy its settings into the carried tool. Right click applies those settings to a second card of the same type. The publisher mutates the tool in place. LaserIO's old bridge copied the result to the player and then cleared the menu. On Forge 1.20.1 the enclosing payload callback mirrors that menu back to the player, so the empty menu would replace the returned tool. The [LaserIO receiver](../laserio/src/main/java/com/salts_inventory_update/compat/nativewindows/LaserActions.java) now leaves cursor ownership and cleanup to `withNativeCursor` for copy and paste. Opening, switching and closing editors still use the ordinary session transition.

The [fixture](../../functional-tests/src/main/java/org/siu/fixture/LaserFixture.java) sets one item card to Extract, returns from that editor and installs a second unconfigured item card in the adjacent socket on the same north face. The two clicks must store the first card's type in the cloner and then transfer Extract to the second card. Both clients inspect the first card and both sockets after each action. Server checks require an empty source slot while the cloner is on the cursor and exactly one configured cloner in the inventory with both cursors empty after returning it.

On `27a2dec15` the Forge 1.20.1 original [51894634508](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894634508) recorded 25 frames. The Forge desktop [51894624511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894624511) and NeoForge 26.1.2 [51894631214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894631214) each recorded 201 checks and 28 frames. NeoForge 1.21.1 [51894628012](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894628012) recorded 213 checks and 29 frames. All three desktop clients passed the three new server checkpoints. In the Forge pair, the nine wells and six tabs keep their native horizontal positions while the upper panel moves 128 physical pixels up at scale 2. The original pointer covers the second card in the paste frame. The desktop pointer rests over the player window, exposing the second red Extract icon. The copy frame on 1.21.1 shows the untouched green Insert icon on the second card. These checks do not cover attached filters or overclockers.

The original Forge observer omitted JEI, so the first [paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895279640) rejected those captures. The new [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895653754) includes JEI 15.20.0.127 at `f3d3b70b2`. [Review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896313351) at `d46009acc` compares it to the same Forge desktop with the original version checks intact. Across seven node frames the overclocker region matches exactly. Opening, selecting East and North and installing the first card also match the entire socket grid and settings button after alignment. Copy and paste each differ in 1,024 grid pixels, the 32 × 32 area covered by the original cursor. The tooltip on the original return frame covers the label, a row of slots and the settings button, explaining its larger difference. The six tabs have matching labels and positions despite 400 pixels of background differences in the ordinary tab crop.

### Earlier editor coverage

The initial layout suite [51290345921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290345921) passed at `5edae11c`. The three initial desktop pilots reached the final save but lacked two required node assertions. Those runs do not count as acceptance. The subsequent runs below include both node assertions.

| Target | Original | Desktop | Paired frames | JEI drag and click |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | [51293046992](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293046992) | [51298686249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298686249) | [51300820711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300820711) | [51302526757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302526757) |
| ATM10, NeoForge 1.21.1 | [51293035147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293035147) | [51299448368](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299448368) | [51300814320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300814320) | [51300934903](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300934903) |
| ATM11, NeoForge 26.1.2 | [51293042003](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293042003) | [51293835981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293835981) | [51295271625](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295271625) | [51302533305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302533305) |

The pilot pairs on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295265847) and [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295278086) showed blank controls even though the server accepted the underlying clicks. The affected screens wrapped the graphics object and dropped the translation to the native capture area. Compatibility now copies that translation on the hosted pass, including the optional chemical editor. In the new pairs, item, fluid and counting controls are visible and aligned. The attachment for tag and NBT samples is present at the right edge of the original-sized captures. The cropped overview alone cuts off part of it.

The hosted sequence selects East, edits red from 255 to 92, applies it, switches to North, installs an item card, opens the nested editor, changes its extraction setting and returns to the same node. Held-filter checks copy one sample from three coal, return all three to inventory and clear the sample. The additional ATM11 desktop run [51297571208](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297571208) checks the change in the visible card and filter modes.

### Paginated filters, stacked cards and wheel counts

[LaserPages](../../functional-tests/src/main/java/org/siu/fixture/LaserPages.java)
starts each tag and NBT editor with eleven distinct strings. The player
enters a twelfth, selects row ten and turns the page. All three originals
reported `visible=1 selected=9`. That stale index can remove an unrelated
entry or fall outside the list. The desktop records the selected string,
clears it when the page or row changes and derives the hit row at click
time. Remove on the short page does nothing. After scrolling back and
forth, the test removes the intended row and checks the exact eleven
surviving rules on the server and after reopening. A malformed tag like
`forge:ores:copper` stays editable in red. Enter and the add button reject
it before the publisher tries to load its preview. The [identifier and
layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060226603) passed at `52cdb886`.

A holder attached while a node was already open caused the next face
switch to lose the original window, including on [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060198211).
An inferred item source had replaced the stable block key. The node and
card menus now identify the exact accessory stack for exclusion from
inference. The holder retains its own inventory lock. Explicit item
ownership keeps priority, covered by [DesktopItemSourceGroupTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061218048)
at `cdba87cb`. The player splits two redstone cards, returns the one
on the cursor, attempts to pick up the protected holder, changes face,
opens an installed card and returns to the node. Both peers check the
attachment and release. In `laser-holder-card` the stack numeral and all
fifteen wells fit below the separate return arrow.

Three quick wheel notches over a counting filter initially failed on
[Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061214498), [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061211072)
and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061207692). Each edit sends an absolute
amount, but the next read could restore an old value from the publisher's
private count storage. Hosted screens now mirror the outgoing amount in
the original handler on Forge or the count slot on NeoForge. They send
one original packet per edit. Both an independent filter and one inside
an item card must reach 3, 6, 4 in bursts, then 5 and 4 with server replies
between inputs. Each checkpoint verifies the quantity on both sides, an
empty cursor and three actual coal still in inventory.

| Target | Original at `f2a49d9cc` | Desktop at `2a05a9158` | Checks | Original / desktop frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [52060858577](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060858577) | [52062603880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062603880) | 306 | 39 / 47 |
| 1.21.1 NeoForge | [52060852530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060852530) | [52062606993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062606993) | 318 | 40 / 48 |
| 26.1.2 NeoForge | [52060855612](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060855612) | [52062609900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062609900) | 306 | 39 / 47 |

The originals use ordinary edits and avoid removing a stale selection.
Malformed input, repeated wheel bursts and separate server acknowledgments
are desktop probes. Drag distribution across a stacked holder, overclockers
and simultaneous use by separate clients remain outside this check.

The desktop runs at `c010ed57f` also exercise unlock, title drag and
lock before navigation or close. With Reset locked windows on, locking
earlier moved the window before the screenshot. The holder now stays
attached while dragging above the inventory, splitting the cards and
returning them. In the initial layout the node ends 16 physical pixels
above the player inventory at scale 2. Only the deliberate drag covers
part of the lower title. The holder and all player cells remain exposed.
The Tag and NBT opening frames keep the ordinary desktop placement.
Edited and reopened comparisons move the content to the original origin.

| Release | Desktop | Checks | Frames |
| --- | --- | ---: | ---: |
| Forge 1.20.1 | [52065858729](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065858729) | 315 | 47 |
| NeoForge 1.21.1 | [52065861830](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065861830) | 327 | 48 |
| NeoForge 26.1.2 | [52065864674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065864674) | 315 | 47 |

The [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066737153) at `2aba52e02`
matched both editors' row masks and the separate sample wells. The
four-column holder anchor, entire first column and count also agreed.

The first [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067193151) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066733683)
comparisons found small differences even with the same screen origin.
LaserIO 1.6.8 draws both lists at 75% scale. In 1.9.11 only tags use this
path. At GUI scale 2, each texel spans 1.5 physical pixels. For example,
the center of column 566 is exactly 59 texels from the start of the text
at 478. Either adjacent texel can be selected when the desktop renders into
a local buffer. The reviewer requires the same two neighbors on each side
of that boundary in both images, their exact text and background colors,
and unchanged row bounds. Negative checks reject a shifted glyph, an
unexpected color, a non-boundary change and application to other releases.

At `4adcde36f` the [Forge review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067706155) measured 3–22
changed pixels per NBT frame and 3–47 per Tag frame. The
[NeoForge 1.21.1 review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067709201) measured 0 and 3–47 respectively.
Every changed pixel met the boundary rule. Both reports retain the raw
counts. The page numbers, sample bevels, initial search boxes and holder
columns matched exactly.

## Just Dire Things

The [fixture](../../qa/atm/dire.py) uses the pack files for 1.5.7 on ATM10 and 1.6.11 on ATM11. It opens 24 blocks, both canisters, a pocket generator and tool settings. The machine template retains the advanced settings, energy bars and direction controls, with separate inventory except for the original indexed exchange and equipment cells in the Inventory Holder. The sensor's block properties open beside the filter grid. Tool settings retain just the selectable tool cells as a compact choice list below the equipment row. The server protects the actual opening tool, preferring the main hand and then the offhand as in the publisher's screen. A key binding opened with no tool does not claim a source stack.

The [original ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297702705) and [original ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297708612) pilots establish the layouts. [ATM10 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299887524) and [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300941247) cover the Advanced Breaker setting and direction, sending and retrieving the Inventory Holder stack, opening and dismissing sensor properties, and the held-item source locks and release. [ATM10 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303269303) additionally selects a second pickaxe with the Ore Miner upgrade, turns it off, binds G and checks both tools on the server. The [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300553069) cover geometry independently.

The upgraded pickaxe sequence also passed at `fdb19f16` in ATM11 original [51319425880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319425880), ATM10 desktop [51319439330](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319439330) and ATM11 desktop [51319432780](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319432780). In the two `dire-tool-bound` desktop captures the four armor cells, shield and two selectable tools sit below the ability controls. Ore Miner changes to its disabled artwork and the binding and equipment controls remain visible. Server checks distinguish the selected pickaxe from the equipped one, confirm G is bound and verify that the source lock lasts until close. The original held its pointer over Ore Miner during the final frame. The desktop runs did not hold a hover there, so those frames only compare control placement and selection state.

### Live canisters and the Pocket Generator

The original and hosted fixtures use real carried-stack clicks with the source hand locked. In SIU [52118967187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118967187) both canisters updated the held item but kept rendering their initial empty stack. The two affected screen versions now refresh from the synchronized hand only while their exact desktop menu owns the selected slot. The display never writes back. The potion gauge fills to its first mark at 250 mB of Swiftness and the empty glass bottle remains in the input for collection.

On 26.1.2, original [52118977875](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118977875) and desktop [52118974525](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118974525) also exposed double fuel credit. The 1.6.11 handler consumes the coal during insertion. NeoForge's slot retained the original stack and reapplied it when change tracking saw an empty handler. Compatibility reads back the actual handler contents immediately after insertion for the hosted fuel slot on this release. This replaces the stale copy before change tracking can replay the insertion. The server remains responsible for accepting fuel. One coal must produce 1,600 cook ticks, dirt must be rejected and a second coal must bring the total to 3,200.

The standard build on the minimum NeoForge 26.1.2.59-beta failed in [52337890287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337890287) because it lacks the protected cache reset method available in ATM11's 26.1.2.130. Both versions refresh the cached copy on `StackCopySlot.getItem()`. The revised implementation at `98a025bda` passed 351 checks and captured 45 frames on ATM11's loader in [52339515170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52339515170). The fuel readout shows 8 and 1,600 with an empty input, and the subsequent server checks preserve the two-coal total.

At `123a881a9`, both desktop runs [52120875028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120875028) (1.21.1) and [52120883806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120883806) (26.1.2) passed 347 checks with 45 captures. Original [52120879240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120879240) passed with 42 captures. Original [52120887944](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120887944) on 26.1.2 retained its **failed** accounting check after recording all 42 frames. Both its server and its displayed stack measured 3,200 then 6,400. Direct inspection of that failed reference and the matching desktop shows the corrected first readout of 8 fuel units and 1,600 ticks in the same two centered rows. The bottle, quarter-high liquid fill, generator flame, energy well and slot are intact above the separate inventory. The Pocket Generator checks the configured burn rate, remaining counter and actual FE on the server, held item and rendered sample. Each sample must balance independently because those readings span different ticks. This is a running device check and does not measure a complete burn cycle.

### Machine Settings Copier

Sneak and use the copier in air to open the four controls. This is a standalone publisher screen, with no container, inventory or desktop ownership to recreate. The panel keeps the native placement and artwork on each release. In 1.5.7 the panel sits left of center over the world. In 1.6.11 it is centered over the blurred world. With Area and Redstone enabled the top-left and bottom-right icons are lit and the other two dim. Escape and reopen preserve this selection.

`52eab6c3d` passed on 1.21.1 original [52116521118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116521118) and SIU [52116514046](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116514046) and on 26.1.2 original [52116529363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116529363) and SIU [52116525020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116525020). The fixture clicks all four controls off, then enables Area and Redstone, verifies the held item's saved settings, sneaks to copy an Advanced Block Breaker and applies them to another breaker. Both server and client see the copied radius of 2 and redstone mode 1 while the target retains its original offset of −1. Each SIU launch reports 317 checks and 42 captures. These original captures omitted the JEI dependency present on SIU. Paired review requires matching dependency sets.

## Recipe browser samples

LaserIO's filter and card editors and Just Dire Things machines opt in to the original JEI ingredient handlers. SIU projects only the visible part of a target, checks the active owning menu again at release, and supplies a detached ingredient copy. Releasing off-target cancels the sample. A click opens the recipe normally. The tests above use a crafting table from the browser and verify the resulting server sample without granting the player an item. The [hit bounds](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300547062) and [native action context](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300539190) checks also passed. The ATM11 sensor and browser overlap at the right edge in the default capture. Bringing the sensor forward reveals those controls.

These isolated hosted runs do not establish pack-wide acceptance, every ability, or multiplayer contention between two editors.

## Fuel Canister quick transfer

After two single deposits and a rejected dirt sample, focus the canister using its title control if needed. Shift-click the two remaining coal in the player inventory. The canister must display 6,400 cook ticks. Both the server and client must report the same balance, no leftover coal, one untouched dirt, an empty fuel slot and empty cursors. Without focus, shift-click can legitimately move an item to the hotbar.

Both SIU clients passed 351 checks with 45 captures on `25d4b0fed`. On 1.21.1 the original [52122490262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52122490262) and SIU [52197815565](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197815565) have a paired review [52199013899](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199013899). On 26.1.2 the upstream 1.6.11 run [52122498270](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52122498270) still double-credited fuel. SIU [52197819692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197819692) passed the strict accounting check. The failed original is evidence of the upstream problem and cannot count as a clean comparison.
