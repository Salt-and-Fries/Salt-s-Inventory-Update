# Jade and Better Advanced Tooltips

## What the player sees

Jade keeps its own world overlay, settings, pin screen and recipe key
bindings. Ordinary inventory slots and standard Creative category
hovers keep their usual item renderer. SIU's Creative search results
need the catalog context. A plain item hover loses the matching tab
names and, on some versions, puts the owner below the item identifier.

The two issues are visible in the 26.3 Fabric comparison at
`18965a062`. Compare `tooltips-jade-advanced` in the original
[52064525987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064525987)
and the earlier SIU desktop [52064521669](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064521669).
That desktop passed its old checks because the component count filled
the sampled dark row. The earlier Forge desktop [52063526188](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063526188)
failed the dark row check. Both desktop implementations were missing
Building Blocks and Natural Blocks. The new checks require each tab in
its own blue row, check the advanced identifier at its native offset,
and look for an extra owner line. The [label tests](../shared/src/test/java/com/salts_inventory_update/compat/nativewindows/CreativeTooltipLabelsTest.java)
also cover the case where a mod's tab already identifies the owner.

## Catalog drawing

[AdvancedTooltips](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/AdvancedTooltips.java)
registers once when either provider is present.
[CreativeTooltipLines](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/CreativeTooltipLines.java)
uses the hit's stack, active tab and query. Matching tabs are inserted
after the item title, honoring Better Advanced Tooltips' live visibility
setting. Tag labels are queried for a `#` search. A Witchery group can
supply its own banner and membership before the generic handler runs.
The [loader-specific renderers](../jade/src) keep Jade's rules.

- 1.20.1 scopes Jade's owner suppression flag to the search tooltip
  query and restores the prior value on every exit. 1.21.1 uses Jade's
  tooltip context for this purpose.
- On later versions the owner can appear after the matching tab names
  when more detail follows. Fabric obtains the component from Jade.
  NeoForge uses its stack-aware tooltip callback, scoped to the current
  catalog draw. A tab beginning with the owner name prevents duplication.
- With Better Advanced Tooltips, compare `tooltips-search` against
  `tooltips-hidden` before checking the advanced rows. The hidden state
  should keep the item title and suppress the tab names. The category
  control toggles Jade's name independently. The desktop also checks a
  copied stack cannot mutate the live result and an empty pixel outside
  the results cannot claim an item.

## World and recipe controls

The [shared probe](../../functional-tests/src/main/java/org/siu/fixture/JadeProbe.java)
places a chest containing 17 diamonds and three gold ingots. Compare
`jade-chest`, `jade-off`, `jade-on` and `jade-expanded` on both clients.
The binding toggles the overlay while the same chest remains under the
crosshair. Hold and release Shift, open the native settings and exit.
On 1.21.11 and later the probe also enters `/jadec pin` in chat,
observes the pin screen and verifies unpinning. The integrated server
checks the chest contents, active menu and cursor before removal.
`jade-clear` requires the overlay to disappear. These checks do not
exercise every settings page or every third-party tooltip provider.

In the two pack-version NeoForge `ftb` profiles, an observer looks at an
[actual quest barrier](../../functional-tests/src/main/java/org/siu/fixture/JadeBarrier.java).
The server assigns an incomplete quest, updates the disguise from gold
to emerald and sends the block update used by the publisher's config
handler. Compare both Jade icons and the cleared state. This exercises
the observer's view. A separate, ordinary gold block
tests the bound recipe and uses actions. Both check the item and focus
direction in JEI, return to the world, and verify the target and menu
on the server. These are isolated publisher configurations using pack
versions. The checks do not assume a barrier is listed in pack JEI.

The same pair searches for `quest book` and hovers `ftbquests:book`.
Compare `jade-quest-book` in both originals and desktops. The tab is
FTB Suite. On 1.21.1 it is the only blue line, while 26.1.2 correctly
adds the italic FTB Quests owner before the right-click instruction.
The [initial 26.1.2 check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066441713)
mistook the distinct labels for duplicates. The corrected check requires
the extra owner line on 26.1.2 and rejects any additional blue lines.

## Verified comparisons

Each row identifies hosted original and SIU clients. `jade` uses the
standalone release. `tooltips` adds Better Advanced Tooltips. Quest
barriers and recipe bindings use the separate `ftb` profile.

| Client pair | Profile | Original | SIU | Notes |
|---|---|---|---|---|
| Forge 1.20.1 | jade | [52067240654](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067240654) | [52065429396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065429396) | 49 desktop checks at `c24179873`. The search labels, dark identifier and native Keypad 1 caption match. |
| Fabric 1.20.1 | jade | [52067199023](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067199023) | [52067196100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067196100) | 49 checks at `423158f62`. The overlay toggle retains Keypad 1. The search shows the two blue tabs with no extra owner line. |
| Fabric 1.21.1 | jade | [52067234300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067234300) | [52065436050](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065436050) | 49 desktop checks at `c24179873`. Both show the two tabs, ID and six components without repeating the category owner. |
| NeoForge 1.21.1 | jade | [52067231320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067231320) | [52067228002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067228002) | 49 checks at `423158f62`. File 8591319 shows the same ID and count as the original. The pack's newer Jade 10124526 is exercised separately. |
| NeoForge 1.21.1 | ftb | [52066438190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066438190) | [52066434825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066434825) | 276 checks at `f13d0d561`. The Jade icon tracks the gold and emerald disguises. Recipes and uses show packing and unpacking gold. |
| NeoForge 1.21.11 | jade | [52067237496](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067237496) | [52065444965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065444965) | 55 desktop checks at `c24179873`. The pin stays above the chest and the advanced owner matches the original. |
| Fabric 1.21.11 | jade | [52067205254](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067205254) | [52067202031](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067202031) | 55 checks at `423158f62`. One italic owner precedes the ID and component count. The native chest and settings views match. |
| Fabric 26.1.2 | jade | [52067225042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067225042) | [52067221794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067221794) | 55 checks at `423158f62`. Both show the two tabs and owner ahead of the ID, and retain the native config controls. |
| NeoForge 26.1.2 | ftb | [52066445180](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066445180) | [52067177405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067177405) | 307 checks at `423158f62`. The barrier label stays in place as the icon changes. The two gold lookups match the original full-screen JEI views. |
| NeoForge 26.1.2 | tooltips | [52064533440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064533440) | [52065439111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065439111) | 57 checks at `c24179873`. The original and desktop hide both tab names on request and show a single Minecraft owner before the advanced identifier. |
| NeoForge 26.2 | jade | [52067211780](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067211780) | [52067208470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067208470) | 55 checks at `423158f62`. The advanced owner precedes the ID. Both chest counts and native config controls agree. |
| Fabric 26.2 | jade | [52067218525](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067218525) | [52067215045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067215045) | 55 checks at `423158f62`. The icon, counts and catalog label order agree with the original. |
| Fabric 26.3 | jade | [52064525987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064525987) | [52065432781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065432781) | Corrected tab and owner order in the 55-check desktop at `c24179873`. The chest overlay, pin and config match the original. |
