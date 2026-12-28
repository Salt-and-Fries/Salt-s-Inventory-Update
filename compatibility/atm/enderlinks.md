# Enderthing and Ender Storage

## Coverage

[Profile pins](../../qa/atm/enderlinks.py) use ATM10’s Ender Storage and CodeChickenLib files on NeoForge 1.21.1 and ATM11’s Enderthing file on NeoForge 26.1.2. The other files are separate publisher releases. The two mods have independent registration and do not share inventories.

| Target | Enderthing | Ender Storage | Original | SIU |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | 1.4.6 | 2.11.0.188 | [51870463785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870463785) | [51875385760](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875385760) |
| NeoForge 1.21.1 | 1.5.3 | 2.13.0.191 | [51870453204](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870453204) | [51872954444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872954444) |
| NeoForge 1.21.11 | 1.9.1 | 2.14.0.194 | [51870467233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870467233) | [51873587149](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873587149) |
| NeoForge 26.1.2 | 1.10.3 | — | [51869763934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869763934) | [51872950900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872950900) |
| NeoForge 26.2 | 1.11.2 | — | [51870316038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870316038) | [51873590843](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873590843) |
| NeoForge 26.3 | 1.12.0 | — | [51870319410](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870319410) | [51875258828](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875258828) |

The original captures use `6f6ffd7c1` on the 1.x versions, `1097dd487` on 26.1.2 and `d58f5a07b` on 26.2 and 26.3. These are focused integrated-server profiles with each publisher's real items and opening paths. Forge uses development mappings.

The desktop profiles at `e3dbdd894` passed 88 checks on 1.21.1 and 59 on 26.1.2. At `bda33abab`, 1.21.11 passed 88 and 26.2 passed 59. At `ac468a98b`, 26.3 passed 59 with the four passcode prompts visible, including the preview of key 314. At `a28671be6` the Forge 1.20.1 desktop passed 88 checks. Its owned pouch keeps all 27 wells, with the same owner moved from the right edge to the end of the title before the compact desktop controls. At GUI scale 2 the 1.21.1 private pouch shows the owner in the caption, clear of its controls. On 1.21.11 the same passcode and sample occupy the original positions, with all four prompts readable. The 26.2 pack retains the first-cell seven-emerald stack and all 27 wells above the separate Inventory.

## Menus and state

* **Assign Passcode** stays on the original screen. Its 36 locked slots sample player items. The preview, manual text input and Set button target the server's current passcode menu. The hosted fixture clicks seven emeralds, types 314 and clicks Set. It verifies the new key and the unchanged sample count. From 1.21.11 onward the publisher supplies RGB to four ARGB labels. The native screen displays an empty panel around the input field. A client mixin restores their opacity. The screenshot check samples the four label rows separately, away from the input border, preview and Set button.
* **Global and private Enderthing inventories** share `enderthing:key`. The native opening data identifies the pack's protected inventory slot. Compatibility uses the publisher's locked slot to protect that same item on both sides of a detached session. A block opening supplies no such slot. The fixture deposits the emeralds through the pack and reads the same key through a chest. The original profile seeds a key chest. The desktop profile sneak-uses a configured Ender Key on a vanilla Ender Chest, lifts and replaces the stack, then applies an Ender Lock to the block. It checks the contents again through the converted chest.
* **Ender Chest and Pouch** share `enderstorage:ender_item_storage`. The opening data carries the original frequency and size. The owner name, when present, appears in the window caption. The original screen draws it at the far end of the same row as the title. The fixture deposits through a chest and reads through the matching pouch. A second pouch on the same colors with a player owner must open a separate empty inventory. CodeChickenLib retraces the server player's aim to identify the clicked part. [The initial attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869760055) sent the correct block hit with the player looking elsewhere. Aiming at the chest before use fixed the original interaction.
* Both storage windows keep the native slot grid and use the publisher's quick move. Inventory is an optional window. [An early probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870481069) assumed it was already visible. [The next run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871830019) opened it and Shift-clicked before focusing storage. The seven emeralds correctly went to the player’s hotbar. The fixture now opens Inventory as needed and selects the intended destination using Focus. The desktop probe checks the menu type, a unique hit target for every storage cell, exclusion of all 36 player cells from the storage window and server-side stack counts after transfer.

[The Forge 1.20.1 desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873583504) opened the supplier's original Ender Storage screens outside the desktop. CodeChickenLib 4.4 sends its own menu-opening packet. The Forge adapter now routes that specific call through a desktop session and decodes the original data with the publisher's own `MCDataInput` factory. [NeoForge 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873594234) removed the old GUI position accessors, so the fixture uses the same menu-origin fields as its label measurements.

## Physical lids and bound keys

The first expanded originals at `5fa1b9f64` passed on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028450297)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028459367).
Both showed the same eleven diamonds for a private pack and a matching
owner-bound lock, an empty channel for a different owner, and the original
seven emeralds on returning to the global key. On 1.21.1 the Ender Storage
chest and pouch each showed the original stack for the public frequency
and an empty grid with an owner label for the retuned one.

The corresponding SIU runs
([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028445996),
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028454783))
exposed two separate problems.

* A key used on an ordinary Ender Chest opens an Enderthing menu. The
  periodic viewer recount could lose that menu because the player has a
  detached session. The public `DesktopEnderChestMenu` query lets the menu
  identify the exact physical chest it owns. Only visible sessions count.
  The publisher's own viewer handles lid transitions on hide and resume.
  The separate Key Chest keeps its own opener predicate.
* The handheld interaction permits the original menu to remain usable after
  a pack is replaced. The detached server menu now also checks the item and
  components at the captured source slot. A different key invalidates the
  session. This leaves placed containers independent of the selected hand.

The initial implementation failed at mod loading on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029589109)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029592548).
The constructor hook matched zero targets. The corrected binding records
the publisher's viewer when its common five-argument constructor returns.
Its fourth argument is a Forge item handler on 1.20.1, a NeoForge item
handler on 1.21.1 and a vanilla Container in the four other releases.

Retaining the desktop exposed another difference on `8affcfad6`.
On 1.21.1 [52030603509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030603509) and 26.1.2 [52030606545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030606545), returning to a
key opened on a vanilla Ender Chest lost the session. The vanilla block
constructs a provider during use, so looking up a provider on the block
state when the desktop returns cannot establish ownership. Instead, a
live bound menu can identify the same physical chest after the server
has validated its source, world and reach. A blocked lid rejects the
resume. Forge [52030609755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030609755) had the opposite symptom. A hidden Key
Chest counted as a viewer during periodic recounts. Those queries now
exclude hidden sessions on Forge too.

The next runs on 1.21.1 [52033320001](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033320001) and 26.1.2 [52033323825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033323825)
restored the ordinary chest and the key on it, then stopped at the
converted Key Chest. This block also opens on use without a provider on
its state. A converted chest passes its own tile directly to the menu.
The query now accepts the server-side `LidBlockEntity` type and checks
exact identity against that object. The desktop exercises obstruction
separately on a vanilla chest and a converted one.

At `593073be2`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034422371)
passed 259 checks with 14 frames and
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034425550)
passed 213 with ten frames. The two chest types resumed with their original
menu IDs and one viewer, then refused to reopen under stone. The two
private key cases and global inventory match the original counts. On
26.1.2 the passcode instructions missing from the original dark panel
are visible in SIU, including the current key and the entered value.
The 1.21.1 owner's name moved from the original right-hand label to the
caption. It appears only on the empty private chest and private pouch.

## Two upstream differences on Forge

The [original 1.20.1 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032915494)
**failed** at the final `link-key-active-recount`. Enderthing file 4582536
opens the vanilla lid, but lacks the `EnderChestOpenersCounterMixin` in
the NeoForge releases. The viewer count dropped to zero with the key
menu still open. The original assertion remains strict.

Before the failure the original captured all four Ender Storage frames.
The public chest showed seven emeralds with no owner. After the block
changed frequency its private channel was empty and labelled Dev.
The public pouch showed the correct seven emeralds but inherited the
private owner label. The owned pouch was empty and also labelled Dev.
SIU reproduced the misleading public caption in [52030609755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030609755).

Ender Storage 2.11 stores an item channel under a string key and keeps
the mutable frequency object supplied by the tile. Processing a later
tile packet overwrites that object's owner UUID and display name.
The Forge-only binding calls the publisher's `Frequency.copy()` when
creating a new cached item channel. The manager, inventory, existing
channels and packet format are unchanged. Newer releases use immutable
records. The regression checks both UUID and owner name on client and
server, including the menu kept open across the frequency change.

The [first snapshot attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034418946)
failed during mod loading. Forge could not resolve the synthetic
`Args$1` class generated for `@ModifyArgs`. The binding now wraps the
single storage allocation with the existing MixinExtras runtime.

The [Forge rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035317078)
at `33d03808f` passed 268 checks with 14 captures. The nine-cell public
chest and its pouch now both show seven emeralds with no owner caption.
The two empty private views both show Dev. These four images agree with
the client and server UUID checks. The desktop also passed the final
Enderthing recount that failed in the original.

## Remaining release checks

At `de5dc22a9` the [26.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035694289)
and [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035700888)
showed the emerald sample and Set button without the passcode instructions.
The [26.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035691120)
and [26.3 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035697586)
restored both prompts and the current key. Each passed 213 checks with ten
frames. The player's bound lock opens the private diamonds, and the other
UUID opens an empty inventory in both clients.

On 1.21.11 [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035684352)
passed 259 checks with 14 frames, including a 54-cell chest and pouch.
The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035687614)
stopped opening the public Ender Storage chest. Its server retraces the
player's view to distinguish lid controls. The original fixture sent a hit
computed independently of that view. The revised fixture waits for the
crosshair, checks the publisher's actual server ray and sends the client
hit to the block.

At `94b9437d7`, both the
[original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037147905)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037144523)
passed the two server retraces and subsequent openings. The desktop passed
261 checks with 14 frames. Both clients put seven emeralds in the upper
left slot of the public chest and pouch. The two empty private views
identify the player on the original right-hand label and in SIU's caption.

The earlier table covers the default Ender Storage capacity. The separate
owner check uses two UUIDs in one integrated server. Simultaneous access
from two clients, distributed Forge mappings and full-pack play require
separate evidence.

## CodeChickenLib 1.21.11

The Ender Storage route above supplies the third audited CodeChickenLib
target. The original [52037147905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037147905) and desktop [52037144523](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037144523) resolve
`CodeChickenLib-1.21.11-4.7.0.536.jar` (10493569). The paired review
[52038075740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038075740) covers the public and private views through their real chest
and pouch. The [Draconic controls](draconic.md) use different releases on
Forge 1.20.1 and NeoForge 1.21.1.
