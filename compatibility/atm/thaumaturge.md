# Thaumaturge

The ATM11 release is Thaumaturge 1.1.0 (file 9428045) on NeoForge 26.1.2. The separate 1.21.1 port is 1.1.1 (9815157). Both profiles include the pack's Curios and Lithostitched. The launchers use disposable worlds and actual release jars. These focused runs do not reproduce an entire pack.

## Research and machines

| Target | Thaumometer original / SIU | Stations original / SIU | Paired review |
| --- | --- | --- | --- |
| 1.21.1 | [51198127358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198127358) / [51199830537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199830537) | [52110434245](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110434245) / [52113127671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113127671) | [52114278802](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52114278802) |
| 26.1.2 | [51199597069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199597069) / [51199836657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199836657) | [52110441335](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110441335) / [52111571241](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111571241) | [52113434153](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113434153) |

The earlier scans exercise interruption, clay, self and chest research. The station originals use `00b425646`. SIU passed 172 checks with 28 captures per version on `7789d87cd` and `32fcdb26c`, respectively. The paired reviewers ran at `b3f65bfe0` and `2d7b8decf`.

* An unresearched Potion Sprayer refuses to open. The fixture then grants research using the publisher command. The Spa, three Smelters, Potion Sprayer, Void Siphon, Arcane Grindstone, Arcane Workbench, Deconstruction Table, Research Table, Thaumatorium and Golem Press use their original menus with the 36 player cells in SIU's separate tray. Dedicated machine sockets do not expose inventory sorting.
* The Spa switches mixing on and off. An oak log produces four planks through the Workbench's actual result slot. Research search narrows the palette to one aspect each time. Combining Aer and Ignis debits one of each and adds one Lux on the server and client. A coal catalyst yields the Alumentum recipe. Queuing and unqueuing leave the catalyst intact.
* The publisher's block actions read the player's active menu. The detached route authenticates each original payload against its live, visible server session, checks the loaded block and exact position, and runs the original handler with that menu active. Recipe replies find the matching live client menu. The Golem Press originally asked for stock during screen construction, before that session could send. Both pilots stalled at the first material check ([52110430680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110430680), [52110437641](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110437641)). The opening query waits for the first visible tick. Changing material and switching back each obtain a fresh server stock array reflected on the screen.
* The Focal Manipulator is a full-screen three-column editor. It keeps its original screen, player menu and canvas. The fixture types `Ember`, exits, checks the actual block's saved draft and reopens the editor. All 191,132 measured pixels match in each of the three states on both versions.

## Pixel review

The 1.21.1 renderer needed alpha blending restored for translucent Research Table and Golem Press layers and the queued Thaumatorium gauges. Compare [52110248413](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110248413) and [52112569207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112569207) with the updated review. Both versions now match exactly in all 46,224 measured gauge pixels with the catalyst present, queued and unqueued. The Workbench's 102 measured Vis caption pixels retain their shapes. A local dark backing raises contrast from 2.75 to 4.64 on 1.21.1 and 2.80 to 4.73 on 26.1.2. The 512 transparent corner pixels now reveal the SIU frame in place of the world.

The reviewer reads the pinned archive's aspect textures, tints and clockwork animation frames. Differences in the press must be explained by complete publisher animation frames. Changing the Research Table's position can sample either adjoining texel at an exact scaling boundary. The original and SIU pixels at these boundaries must both come from the tinted source over the corresponding panel. The largest accepted differences in a combined-aspect frame were 264 pixels on 1.21.1 and 1,619 on 26.1.2. The reviewer rejects shifted, blank and wrong-color controls. Other measured stationary pixels must match.

The stock query exercises selection and availability, not production of a finished golem. The research warning for depleted ink retains the original artwork. Full research progression, multiplayer races and alternate resource packs remain outside these runs.

## Handheld devices

The `thaumgear` profiles exercise the Focus Pouch, Thaumostatic Harness and Hand Mirror. The pouch and harness bind the main hand, lock the exact device while a second copy remains unlocked, persist a Focus in cell 17 or a jar containing 37 units of Potentia, and reopen in the offhand. Both devices return the original sample and release their locks. The Hand Mirror binds by hitting the actual mirror face and sends one diamond to that destination. The observer checks one dropped diamond, an empty cursor and none left in either inventory. SIU passed 102 checks with 12 captures in each of the following runs.

| Target | Revision | Original | SIU |
| --- | --- | --- | --- |
| 1.21.1 | `220427b84` | [52116794874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116794874) | [52116790917](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116790917) |
| 26.1.2 | `9069dc8aa` | [52116020028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116020028) | [52116016183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116016183) |

On the 1.21.1 port, the upstream `HARNESS_JAR` component uses `ItemStack.CODEC` and `ItemStack.STREAM_CODEC`. A populated harness stores a copy. An empty harness omits the component and reads as an empty stack. Userdev's IDE-only `CommonHooks.validateComponent` rejected the mutable stack on both [52115077137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115077137) and [52115073383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115073383). The production profiles above instead install the pinned NeoForge 21.1.268 launcher on GitHub and require both `production=true` and `ide=false` before accepting the interaction. Neither the component type, its wire format nor the validation method changes. Both releases of Applied Thaumaturge inspected here reference other components, with no direct reference to this field.

The paired reviews [52118135866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118135866) and [52118139510](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118139510) at `9dfa47cdc` matched the opaque shells. The jar uses the publisher's interpolated `block/animatedglow` sprite. The test requires the 37-unit silhouette, color and placement in both frames and reports the phase difference. On 1.21.1, 73 and 61 of 84 liquid pixels changed. On 26.1.2, 70 of 86 changed in each of the two occupied frames. No other pixels changed among the 15,132 measured in each harness body.

## Book, focus picker and sidebar

| Target | Original | SIU | Side by side |
| --- | --- | --- | --- |
| 1.21.1 | [52116560380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116560380) | [52117424434](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117424434) | [52118143263](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118143263) |
| 26.1.2 | [52116567799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116567799) | [52117428675](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117428675) | [52118146474](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118146474) |

The original profiles at `52eab6c3d` and desktops at `26316bef8` open the Thaumonomicon by item and shortcut, type “alumentum”, navigate to the entry and use the publisher's right-click return. Escape leaves the book. The native research graph, search, two-page spread and Focal Manipulator remain unobstructed. Holding the focus key over Inventory leaves the wand unchanged. In the world the same key opens the radial and selects a Touch / Fire Focus. Shift removes the Focus and the server observes one Focus throughout. There is one FTB Library configuration control in the inventory both before and after the editor, with no sidebar over the editor. Each SIU run passed 36 checks with 12 frames. The paired reports at `9dfa47cdc` are visual comparisons for these screens. They do not assert pixel equality.

## Constructs and Pech

| Target | Original | SIU | Paired review |
| --- | --- | --- | --- |
| 1.21.1 | [52116028581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116028581) | [52116024493](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116024493) | [52116825147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116825147) |
| 26.1.2 | [52116036677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116036677) | [52116032571](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116032571) | [52116828440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116828440) |

Both clients at `9069dc8aa` deploy the Basic and Advanced Turrets and both the stationary and rail-mounted Arcane Bore using the actual items. A domesticated Pech accepts an Ender Pearl. Arrows, pickaxes and the offer move in and back out. The server checks the exact entity or block at each step and verifies that the Pech leaves its trading state when the window closes. SIU passed 109 checks with 16 captures per target. The advanced turret independently changes the animal, mob, player and friendly filters. The original white lettering now has a dark surface behind it. Both paired reviews at `220427b84` found zero changed pixels across the four boxes, all four text masks (632, 532, 648 and 672 white pixels) and the measured opaque artwork in every state. The measured body covers 6,116 pixels on each turret or bore and 12,772 on the Pech.

The extended runs at `9dfa47cdc` repeated these actions and checked two more outcomes.

| Target | Original | SIU | Review at `32d5229fe` |
| --- | --- | --- | --- |
| 1.21.1 | [52118168544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118168544) | [52118163957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118163957) | [52118806087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118806087) |
| 26.1.2 | [52118175711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118175711) | [52118172066](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118172066) | [52118809990](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118809990) |

* Reopening each turret and bore and moving 16 blocks away released the menu on both peers. The sample count remained one.
* Clicking the Pech dice spent exactly one Ender Pearl. The check tracks the actual server offer stack, so returning a pearl on close cannot count as a trade. The Pech stayed domesticated in all four recordings. Rewards and a possible loss of domestication depend on the publisher's random roll.

Each desktop passed 130 checks with 16 captures. Both reviewers repeated the original artwork and label checks.

## Golemancer's Bell

Using the Bell on a Provider seal opens its panel. Raising the priority to one and returning to Filter retains the setting. Clicking the first filter well copies a gold ingot icon while all three ingots stay on the cursor. After returning those ingots to the player, right-click clears just the filter. The tests verify the real seal and count the player's stacks on the server.

Shift-use in the air opens Golem Logistics. The fixture advertises a barrel with six diamonds and three stone. Typing “diam” narrows the list. Selecting the diamond row and clicking Request queues one diamond for this player. The tests inspect `GolemDispatch.supplyQueue` on 1.21.1 and `GolemHelper.getProvisionRequests` on 26.1.2. The player still has three gold ingots, both cursors are empty and all nine advertised items remain in the barrel pending delivery. This checks order creation on a real storage provider. A golem completing the delivery and other seal variants remain outside this fixture.

The first pair on 1.21.1 ([52118730065](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118730065)) exposed pale filter wells and slider tracks on the desktop. The publisher's immediate draws left their translucent alpha in the captured panel. At matching scroll-track positions, the original pixel was `#606365` and SIU showed `#cdd0d2`. The 26.1.2 original and SIU both showed `#606365`. The 1.21.1 fix preserves the opaque backing of the wells and inner controls. The angled panel tabs and outer redstone button still render over transparent space.

Each desktop passed 46 checks and recorded 12 frames at `123a881a9`. The reviewer at `d15428598` compared seven seal states and three logistics states.

| Target | Original | SIU | Pixel review |
| --- | --- | --- | --- |
| 1.21.1 | [52120896487](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120896487) | [52120892364](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120892364) | [52121970409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121970409) |
| 26.1.2 | [52120904926](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120904926) | [52120900612](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120900612) | [52121974303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121974303) |

Both versions matched all 65,048 measured opaque seal pixels at rest, including the priority slider and the empty and populated wells. Hovering Blacklist put its tooltip below the pointer in the original and above it on the desktop. All 396 tooltip glyph pixels matched after aligning the two labels, as did the 59,504 unobscured panel pixels. The idle capture covers the two areas obscured by those tooltips. Stock and selected rows matched all 158,784 measured pixels in each frame. The logistics masks exclude the native pointer highlight and the blinking search caret.

## Applied Thaumaturge

The [AE2 profile](../../qa/atm/aearcane.py) exercises eleven routes per build. They cover the Arcane Assembler, the Arcane Terminal and Inscriber, both wireless terminals, the Essentia Terminal, the portable cell, three bus filters and the level emitter. Each desktop run passed 202 checks with 34 frames. The two 26.1.2 rows intentionally use different upstream files. ATM11 selects a beta and the release audit selected the stable build.

| NeoForge target and upstream file | Original | SIU | Paired review |
|---|---|---|---|
| 1.21.1 port 1.1.1-BETA, 9979840 | [52197156592](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197156592) | [52199567647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199567647) | [52200337443](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52200337443) |
| 26.1.2 ATM11 1.2.1-BETA, 9979852 | [52197166808](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197166808) | [52199563820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199563820) | [52200341583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52200341583) |
| 26.1.2 release 1.0.0, 9090736 | [52199560040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199560040) | [52199556110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199556110) | [52200345745](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52200345745) |

### Server authority

The publisher checks the current menu both when quoting a recipe and when charging Vis. During detached wireless crafting, the player's ordinary inventory can occupy that field. [ArcaneAuraMixin](../../compatibility/ae2/modern-neoforge/src/main/java/com/salts_inventory_update/compat/ae2/mixin/ArcaneAuraMixin.java) consults the active network menu only inside the publisher's supply method and falls back to the original field. The publisher still owns validity, permissions, grid checks and payment.

With the initial research granted, try the rail recipe below its 10 Vis price, restore sufficient Vis and craft once. The refusal must leave the input intact and give no output. Both stationary and wireless crafting must debit exactly once after accounting for changes from the normal aura tick. Separate cases check substitution, the 17 Aer tooltip, emitter threshold, applying and clearing filters with a Warded Jar and ME cell, and an interrupted scan followed by a completed wireless catalog scan. These observations cover menu actions. They do not measure unattended automation throughput.

### Visual comparison

All three desktop clients used `afedd446e`. The comparison jobs and the [action ownership checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52200100028) ran at `cea94d517`. For both terminals the normal, low and post-craft states retain the title, grid and six crystal wells. The price occupies 59 pixels before crafting. The fixed balance suffix keeps 102 pixels even when generated worlds have different balances. The Assembler title and body have zero differing pixels. Its balance uses the same adaptive contrast as the terminals on the stock palette. The measured contrast ratios for price, available balance and low balance are 6.29, 6.76 and 5.70 on the port and 6.20, 6.66 and 5.62 on 26.1.2. These measurements cover the packaged default artwork.

## Harness animation and resize regression

A repeated production launch after the loader changes exposed a bad color
assumption. At pixel (634, 369), comparison [52210612384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210612384) failed and diagnostic
[52210908119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210908119) measured RGB (150, 183, 188) in the original and (153, 186, 191)
on the desktop. The old check rejected blue above 190. The publisher's
`animatedglow` interpolates between 20 frames at three ticks per transition.

The reference now records 128 small 16 by 10 samples while the offhand
harness is open. The initial 26.1.2 comparison [52211887758](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52211887758) demonstrated
why identical consecutive screenshots were insufficient. The GUI item
atlas can reuse the first rendered item. On that version, change GUI
scale to one and back to two between samples so vanilla regenerates its
atlas. Check the owner, both cursors and the 37-unit jar on every step.
No renderer state or item data is overwritten for the comparison.

| Minecraft | Native samples | Desktop | Review | Distinct samples | Peak blue |
| --- | --- | --- | --- | ---: | ---: |
| 1.21.1 | [52212168408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52212168408) | [52209761561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209761561) | [52212698836](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52212698836) | 58 | 191 |
| 26.1.2 | [52212164552](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52212164552) | [52211304220](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52211304220) | [52212783181](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52212783181) | 58 | 195 |

The references ran at `65f6b7fdf`, the desktops at `9463a83af` and
`f85500d66` respectively, and both reviews at `b0cac1056`. The reviewer
requires one exact full-silhouette RGB match for each occupied view, with
84 pixels on 1.21.1 or 86 on 26.1.2. The maximum channel error was zero for
each client in both the populated and reopened offhand states. No additional
differences occurred among the 15,132 opaque pixels in each body. To repeat,
use fresh `reference-thaumgear` captures with the animation sample strip.
