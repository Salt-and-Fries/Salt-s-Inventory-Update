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
