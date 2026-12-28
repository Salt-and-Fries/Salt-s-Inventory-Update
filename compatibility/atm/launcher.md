# Startup and multiplayer controls

## Better Compatibility Checker

The server list is a native, pre-world screen. No player container,
inventory copy or server session belongs here. [ServerLobby](../../functional-tests/src/main/java/org/siu/fixture/ServerLobby.java)
opens the vanilla multiplayer list from a title screen and saves two
loopback entries in a disposable installation. Their status replies are
prepopulated using the mod's own server data extension. One carries the
running pack's identity and one a different name and version. The driver
requires the publisher's comparison to accept just the matching row and
hovers each status icon before capture.

The paired captures show the green check and red cross beside the ping area
with the version tooltip on hover. Look at the 1.21.1 and 26.1.2 NeoForge
and 26.3 Fabric pairs for examples. The isolated default identity can read
`CHANGE_ME`. These checks do not contact a real multiplayer server, exercise
ping transport, or validate the published server's configuration.

BCC 21.1.8 referenced `IConfigSpec` before title on Fabric 1.21.1
([52245844175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245844175) and [52245839355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245839355)). The isolated profile supplies Forge Config
API Port on this release. Keep it installed when using this combination.
This is a dependency of that build of BCC, outside SIU.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52244963077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244963077) | [52244958514](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244958514) | [52245983395](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245983395) |
| 1.21.1 | NeoForge | [52245853576](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245853576) | [52245849014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245849014) | [52246644366](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246644366) |
| 1.21.11 | NeoForge | [52245834492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245834492) | [52245829513](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245829513) | [52247019793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247019793) |
| 26.1.2 | NeoForge | [52245814236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245814236) | [52245809471](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245809471) | [52246649038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246649038) |
| 26.2 | NeoForge | [52246604813](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246604813) | [52246600369](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246600369) | [52247340752](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247340752) |
| 26.3 | NeoForge | [52246613536](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246613536) | [52246608948](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246608948) | [52247345304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247345304) |
| 1.20.1 | Fabric | [52244971853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244971853) | [52244967418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244967418) | [52245898764](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245898764) |
| 1.21.1 | Fabric | [52246595769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246595769) | [52246590907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246590907) | [52247349866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247349866) |
| 1.21.11 | Fabric | [52246622236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246622236) | [52246617783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246617783) | [52247354297](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247354297) |
| 26.1.2 | Fabric | [52246631165](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246631165) | [52246626793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246626793) | [52247358535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247358535) |
| 26.2 | Fabric | [52246639575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246639575) | [52246635499](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246635499) | [52247363061](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247363061) |
| 26.3 | Fabric | [52245825424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245825424) | [52245820779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245820779) | [52246653587](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246653587) |

## Auth Me

On all rows above except Forge 1.20.1 the driver also presses the Auth Me
button in the multiplayer list and cancels the method chooser. Some
versions recreate the list. Earlier checks [52244953888](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244953888) and [52244949446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244949446)
expected the same screen object. The updated checks require the saved
names and addresses to survive recreation and restore the two offline
responses. The chooser does not receive credentials. Auth Me can report
invalid credentials while checking a temporary development session.
No live authentication, Realms connection or account swap is claimed.

## Memory Settings

The [hosted scenario](../../qa/atm/memoryprompt.py) gives the publisher's
Cupboard configuration a disposable upper threshold of 1,024 MB. The real
heap stays large enough for Minecraft. The publisher then shows its native
warning at startup. Verify the configured number in the message, locate the
active guide and stop-reminding controls, press Proceed and wait for the
title screen. Join the world and reopen inventory after a resource reload.
The test never opens the external guide or changes the saved reminder
preference. It does not simulate a low-memory OS dialog or an exhausted heap.

Only Fabric 1.20.1 release `1.20.1-6.0` hooks font reload instead of just
startup. In [52246982540](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246982540) its warning displaced inventory after Proceed.
The first registration attempt [52248794060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248794060) also ran under an unrelated
mixin package because the loader plugin serves multiple configurations.
[The final client hook](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/fabric/MemorySettingsReloadMixin.java) has an explicit registration,
checks the exact release, and leaves an active world screen in place if
the warning is requested during the loading overlay. The normal launch
decision stays with Memory Settings. The affected release passed at
`8e44bbbe4` as did the profile without Memory Settings in [52249581217](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249581217).
The NeoForge 1.21.1 reference displays a missing space in the original
warning prose. The controls remain separate and usable.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52245880679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245880679) | [52245875937](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245875937) | [52247367575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247367575) |
| 1.21.1 | NeoForge | [52245862605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245862605) | [52245858057](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245858057) | [52246658066](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246658066) |
| 26.1.2 | NeoForge | [52245871424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245871424) | [52245867020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245867020) | [52246662624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246662624) |
| 26.2 | NeoForge | [52246968330](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246968330) | [52246963623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246963623) | [52248431960](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248431960) |
| 26.3 | NeoForge | [52246978043](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246978043) | [52246973275](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246973275) | [52248437194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248437194) |
| 1.20.1 | Fabric | [52246987199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246987199) | [52249576894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249576894) | [52250536501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250536501) |
| 1.21.1 | Fabric | [52246996603](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246996603) | [52246991874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246991874) | [52248442199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248442199) |
| 26.1.2 | Fabric | [52247005601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247005601) | [52247001111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247001111) | [52248447374](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248447374) |
| 26.2 | Fabric | [52247014800](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247014800) | [52247010230](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247010230) | [52248452380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248452380) |
| 26.3 | Fabric | [52245890178](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245890178) | [52245885474](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245885474) | [52246667266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246667266) |

### Disconnected screen

The second pass covers the ordinary chooser plus a synthetic duplicate
login reason on the actual vanilla disconnected screen. It clicks the
publisher's Re-login control, requires the method chooser again and
cancels back to the two saved rows. The ATM11 capture in [52249388308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249388308)
shows Re-login above Back to Server List, separate from the reason.
Both approaches then return to title, join a disposable world and open
the inventory after resource reload. No external login flow is started.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52249382986](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249382986) | [52249378021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249378021) | [52250100226](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250100226) |
| 1.21.11 | NeoForge | [52250113967](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250113967) | [52250109415](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250109415) | [52250930287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250930287) |
| 26.1.2 | NeoForge | [52249393057](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249393057) | [52249388308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249388308) | [52250104815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250104815) |
| 26.2 | NeoForge | [52250123273](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250123273) | [52250118611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250118611) | [52250935054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250935054) |
| 26.3 | NeoForge | [52250131950](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250131950) | [52250127531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250127531) | [52250939943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250939943) |
| 1.20.1 | Fabric | [52249402784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249402784) | [52249398023](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249398023) | [52250546529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250546529) |
| 1.21.1 | Fabric | [52250140542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250140542) | [52250136431](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250136431) | [52251545224](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251545224) |
| 1.21.11 | Fabric | [52249413386](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249413386) | [52249408494](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249408494) | [52250551357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250551357) |
| 26.1.2 | Fabric | [52250149998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250149998) | [52250145060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250145060) | [52250944240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250944240) |
| 26.2 | Fabric | [52250159622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250159622) | [52250154473](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250154473) | [52251120655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251120655) |
| 26.3 | Fabric | [52250168720](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250168720) | [52250164291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250164291) | [52251125079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251125079) |

## NeoAuth and Unrestricted

The offline profiles at `c19d04bdf` use the same two saved loopback entries and completed status data as the Better Compatibility Checker checks above. They start at the title screen, exercise the account button, cancel to the same saved list, then open vanilla's duplicate login disconnect screen. Pressing the added re-login button opens the original chooser again. Back restores both entries and leaving multiplayer returns to the title. The comparison checks the two-method chooser on Forge and 1.21.1, and Auth Me's three choices on 26.1.2. No online session, credential submission, third-party authentication, or remote server is involved.

NeoAuth 1.0.3 is file 6003074. The two 1.21.1 builds were tested separately because ATM10 supplies 1.0.1 (7069504) while the audit also names 1.0.0 (5906332). The ATM10 build passed 29 checks with 12 frames in [52330280763](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330280763), paired with [52330287291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330287291) in [52331101453](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52331101453). On 26.1.2 the corresponding flow uses Auth Me. Keep these screens in the game's normal pre-world lifecycle.

Unrestricted 1.0.0 (10197855, 9670420 and 9671221) runs alongside the chooser. Forge exposes no client configuration factory. On NeoForge the driver invokes the registered factory, presses the client section, checks for active switches and returns to the same title. The paired captures show four 1.21.1 options and the extra telemetry option on 26.1.2. The stock labels shorten identically on both sides. This checks access and navigation only. It makes no assertions about chat signing, telemetry transport or a live server's trust policy. The packaged Forge run passed 26 checks with 11 frames and each NeoForge run passed 29 with 12.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52330262068](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330262068) | [52330254994](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330254994) | [52331892113](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52331892113) |
| 1.21.1 | NeoForge | [52330293325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330293325) | [52331088810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52331088810) | [52332047011](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332047011) |
| 26.1.2 | NeoForge | [52330274641](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330274641) | [52330267900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330267900) | [52332929652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332929652) |


### No More Craters

In ATM11, No More Craters 1.0.0 (file 8048925) registers a NeoForge configuration factory without any editable sections. The real menu opens to a title and Done. This is visible in the original game as well. Preserve NeoForge's navigation and leave the empty state under the publisher's control.

In `craters-26.1.2` on `c57de9114` with AE2 26.1.16 and GuideME 26.1.17, the player opens the Mods list from a paused world and filters it to No More Craters. The sole entry selects itself. Clicking Config opens the same native screen in both clients. Escape restores the filter and selected entry. Closing the list and pause menu returns the player to the world with an empty cursor and the inventory menu. The desktop passed 20 checks with five captures. This checks the client settings entry only. It does not change or test meteor generation.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 26.1.2 | NeoForge | [52337523494](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337523494) | [52337517243](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337517243) | [52338773724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338773724) |

