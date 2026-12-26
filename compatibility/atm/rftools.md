# RFTools and XNet

The [hosted fixture](../../qa/atm/rftools.py) installs McJtyLib, RFTools Base, Power, Storage, Builder, Utility and XNet together. The two NeoForge pack targets use their pack pins. The [other release pins](../../qa/atm/rftools.json) include separate Fabric builds. These are isolated publisher and SIU clients with integrated servers. A pack version in a row identifies the files under test and does not claim a full pack launch.

## Ownership and layout

The current machine list includes **54** placed variants. There is one Machine Infuser, twelve power stations, three storage systems, eleven builder machines including the four shield tiers, twenty-two utility blocks and five XNet blocks. The normal and advanced XNet connectors share a menu. Their separate openings, as well as Controller, Router and Wireless Router, are required on every row. The [menu definitions](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/McJtyMenus.java) map backing slots to player inventory indices once, so wrapper containers cannot expose a second set of player slots. Direct hand use opens the Crafting Card, Filter Module, Tablet and Redstone Information. Four linked tablet cases use a Scanner, Screen, Creative Screen or Redstone Information card. The opening stack stays locked for the lifetime of its session.

The [layout](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/McJtyWindows.java) follows each machine's native inventory boundary. The Composer, Projector, Screen and Controller have complete vertical columns that continue below the first inventory row. The XNet controller and router extend eighty GUI units left of the nominal menu. The help and style controls follow their owning edge. Storage's recipe grid keeps its separate west rail. A hidden spare card well stays hidden even when row count changes. The remote monitor keeps the 128 or 150 unit live view and the two side controls, without exposing the linked machine's module slots.

## Baselines

Each baseline desktop run recorded 66 frames. It checks opening and closing, host menu identity, API ownership and inventory separation, the timer setting on both sides, the linked sources, shield removal and resource reload. These results predate the additional controller and infuser interactions. The original clients have 65 frames including the post-reload inventory.

| Target | Desktop | Revision | Checks | Earlier original |
| --- | --- | --- | ---: | --- |
| Forge 1.20.1 | [51298693723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298693723) | `53bcb629b` | 631 | [51295576108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295576108) |
| NeoForge 1.21.1, ATM10 | [51298670626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298670626) | `53bcb629b` | 631 | [51302302629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302302629) |
| NeoForge 26.1.2, ATM11 | [51312185386](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312185386) | `777978190` | 630 | See tracking failure below |
| Fabric 26.1.2 | [51295088647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295088647) | `229a81790` | 630 | [51293028302](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293028302) |
| NeoForge 26.2 | [51313277858](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313277858) | `5fe9ac51c` | 630 | See tracking failure below |
| Fabric 26.2 | [51895055552](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895055552) | `f2697061e` | 630 | No matching baseline |
| NeoForge 26.3 | [51315095102](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315095102) | `f2a6c0d23` | 630 | See tracking failure below |
| Fabric 26.3 | [51895059087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895059087) | `f2697061e` | 630 | No matching baseline |

On original NeoForge [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295569033), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295580803) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295587036), the server removed the control furnace and the client restored a ghost block. [Reordered placement](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302296337) also stalled on the second shield. Lazy attachment creation during a chunk flush queued new updates for the same section. [Compatibility initializes the publisher defaults during construction](../rftools/src/neoforge/java/com/salts_inventory_update/compat/rftools/mixin/) before the tile has a level. The SIU runs exercise both registration and removal through normal chunk updates. On 26.3 NeoForge the [stock Crafting Card](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313284014) also rejected the wrapped hotbar. The corrected [26.3 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315095102) locks the physical hotbar slot.

## Controller input and inventory transfer

The [channel probe](../../functional-tests/src/main/java/org/siu/fixture/XNetChannel.java) clicks the first channel in the overhanging strip, creates an energy channel, enters `salt`, disables the channel and enables it again. It reads both the displayed channel list and the server's controller after every step. The other seven channels must stay empty. Forge represents them with null entries and modern releases use empty channel records.

The initial [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895413663) showed the caret in an empty name field. The [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895417345) had the same failure. McJtyLib sends characters to the focused private widget through a loader event that only sees the outer screen. The original [observer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895409849) bypassed the event too. It now checks the field focus and calls the publisher's event receiver. SIU receives characters through the actual desktop and routes them to the focused hosted McJty window. The native key handler already handles key presses using the scan code supplied by that Minecraft version.

The Machine Infuser case picks nine dimensional shards from the player inventory, deposits one with a right click, merges the other eight and reopens the machine. Shift-click must put all nine back into the inventory. Both sides check the input socket, empty machine socket, inventory totals and both cursor locations.

The first desktop pilots [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896634363) and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896627456) at `0587a4405` passed 661 checks with 74 captures each. They exposed a white selected column over the XNet channel number. The publisher's raw gradient retained the blended color but replaced the destination alpha with the tint's low opacity. On replay the desktop background filled in the remaining opacity over the number. During offscreen capture the legacy gradient now preserves destination coverage with the usual source-over blend. Modern extraction already has the expected tint.

The first comparison runs [51896623818](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896623818) and [51897440770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897440770) exposed a separate test error. The reference fixture resolved the shard during mod construction before the item registry was ready. Resolving it at the operation and scheduling after registry setup retained the count and identity assertions. The corrected reference clients at `005ce983d` on [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898401391) and [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898407565) each returned 82 frames. Comparing `rf-controller-name` in the former against [51899754051](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899754051) shows the legible yellow first channel, the same translucent highlight, the enabled checkbox, `salt`, both external buttons, and the full left panel. The right column is vertically centered after the inventory is removed.

## Shape cards and secondary screens

The handheld editor opens through item use, clicks the solid/hollow control and checks the card in the player's hand after close. For the Space Chamber, a formed channel includes an iron block. The readout must receive exactly one matching entry before capture. Sneaking with an Advanced Charged Porter and using a Teleport Probe first exercised their empty target lists. The earlier direct probes at `448f4c5a3` passed [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897443518) and [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897446516).

A separate interaction installs a card in a placed Builder and clicks the small question mark beside its input. The original server closes the Builder, opens a standalone editor and creates a fresh menu on exit. With a detached Builder the close instead targeted the player's inventory. The 2×2 recipe was disturbed and the return created two sessions. The `rf-builder-return` and `rf-builder-return-server` failures reproduced on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898410482), [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898398469), [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898413491) and [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898404471).

The [card handoff](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/McJtyCardOpenMixin.java) leaves the inventory intact. Only the exact owner's visible Builder or Composer at the packet position can start a desktop edit. Updates keep McJtyLib's access and shape restrictions. Each action passes through Core's session validity checks for the original block entity and dimension. Returning to the machine consumes that editor and preserves the publisher's provider, opening data and loader path. A late packet cannot create a second desktop. A genuine native menu still uses the publisher's close. Its fallback remembers the inventory weakly on that specific machine because its menu has already been discarded. Breaking or replacing the machine cannot pass that association to its replacement. Handheld cards send a different packet.

All four handoff pilots at `7bbc4b861` passed with 83 frames. [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899761643) and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899754051) each recorded 699 checks. [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899765255) and [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899758037) each recorded 698. In `rf-builder-return` the original and desktop 1.21.1 captures show the same installed card and controls. The player slots are in a separate window and there is one Builder. The server confirms the edited setting, no duplicate in the inventory and an intact 2×2 input.

### Replacement, Composer and linked destinations

The expanded [editor and receiver checks](../../functional-tests/src/main/java/org/siu/fixture/RfTool.java) exercise the first Composer input separately from its output. They also replace an open Builder with a new machine holding the same edited card at the same position. The still-visible editor toggles the card back and closes. The server must retain the first setting on the replacement, keep the inventory menu active and return no duplicate card. The desktop must stay closed. This checks the stale update as well as the later request to reopen.

The first [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900631113) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900622984) probes tried to bind the Porter before a placed Matter Receiver had ticked. The fixture now places the receiver during the preceding Space Chamber interaction and uses the ordinary sneaking Porter action once registered. The replacement probe also calls the public inventory contract, since the [Builder override](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900626673) is an inaccessible anonymous class.

| Target | Original, 86 frames | Desktop, 87 frames | Desktop checks | Revision |
| --- | --- | --- | ---: | --- |
| NeoForge 1.21.1 | [51901847648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901847648) | [51901839213](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901839213) | 719 | `fe468f338` |
| NeoForge 26.1.2 | See baseline tracking issue | [51901843643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901843643) | 718 | `fe468f338` |
| Fabric 26.1.2 | [51901852078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901852078) | [51902944129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902944129) | 718 | `fe468f338` / `4b09ee5e3` |
| Forge 1.20.1 | [51938074269](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938074269) | [51902939424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902939424) | 719 | `3af9104ce` / `4b09ee5e3` |
| Fabric 26.2 | [51938066215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938066215) | [51938059956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938059956) | 718 | `3af9104ce` |
| NeoForge 26.2 | See baseline tracking issue | [51938054015](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938054015) | 718 | `3af9104ce` |
| Fabric 26.3 | [51940796615](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940796615) | [51938063164](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938063164) | 718 | `1ec465005` / `3af9104ce` |
| NeoForge 26.3 | See baseline tracking issue | [51938056769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938056769) | 718 | `3af9104ce` |

All eight desktop targets now exercise the channel editor, Infuser split and return,
Builder and Composer transitions, replacement rejection, Porter and Probe. In the
Forge Infuser pair the nine shards, empty equipment well and vertical gauge
remain visible after reopening, with help and style beside the detached body.
In Fabric 26.2 both Controller frames show all eight channels, a highlighted
first column, the checked toggle and `salt` in the name field.

The [first Fabric 26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938069287) stopped at
`rf-infuser-split`. The observer passed 1 as the right mouse button, which
is left click under SDL. The observer now uses the game's right-button constant.
The desktop already used that mapping.

At 1.21.1, `rf-composer-return` retains all nine rows, the installed white card, the lower direction controls and the two exterior buttons. The preview is centered above the detached inventory. Those controls and card also remain visible on Forge 1.20.1 and both 26.1.2 desktops. The 26.1.2 NeoForge comparison uses the Fabric reference. The small arrow overlaps the end of `None` in the Fabric original and SIU. This is publisher artwork in a fixed control, with no change in hit area. Forge 1.20.1 uses a dash there. The same 26.1.2 captures show `Salt` selected on the Porter and listed on the Probe. Truncated dimension text in the Probe is present on both clients. The native Probe and Porter remain standalone screens. Selecting a second destination or performing the teleport itself is outside this check.

### ATM10 visual comparison

[Frame review 51902935369](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902935369) at `4b09ee5e3` paired all 86 original captures with the desktop captures at `fe468f338`. The desktop also recorded the final world. The [comparison](../../qa/atm/FrameReview.java) aligns the working regions at 1280 × 900 with scale 2 and counts unequal pixels. These are observations for those regions. A row marked `paired` only confirms the image files are available.

| Working region | States | Unequal pixels per aligned region |
| --- | --- | ---: |
| Machine Infuser | empty, loaded, reopened, returned | 0 / 47,168 |
| Builder | empty, loaded, returned | 812 / 47,168 |
| XNet left list | initial, select, create, name, disable, enable | 642–740 / 148,004 |
| XNet editor | same six | 0–4 / 95,904 |

At `ae9eb8441` the same measurements on [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940009957) matched these four ranges. The [Fabric 26.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940013311) and [26.3 follow-up](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942344534) at `4f1e89d5f` matched all 47,168 pixels in every measured Builder and Infuser body. In the XNet left list 378–432 pixels differed and in the editor 0–2 differed. These are the same 86 original states per release, with an extra world frame on the desktop.

Sheet 005 retains the installed card, the two side controls and the same hollow 5 × 5 × 5 editor preview. Sheet 011 shows the translucent channel column, readable first channel number, enabled checkbox and identical `salt` text. Both XNet halves move 62 pixels right. The editor moves 78 pixels less far up because its inventory is separate. Sheet 020 shows the same nine shards after closing and reopening the Infuser. None of these selected pairs shows a cropped or displaced control. This inspection does not characterize all unequal pixels or alternate scales.

