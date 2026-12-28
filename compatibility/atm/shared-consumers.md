# Shared library evidence

Each row ties a published file in [the route inventory](route-files.csv)
to an actual consumer. Except for the documented Balm repacks,
the file's SHA-512 matches the hosted fixture,
and the Minecraft result lists its loaded mod ID and version. For
remapped launches the hash identifies the publisher input. The controls,
screens and server assertions below establish what the player could
actually do. The links give the scope of each result.

## SuperMartijn642's Core Lib

The library supplies `BaseContainer`, `BaseContainerWidget`, custom
slots and button and label widgets. Consumers decide what opens.
[Wireless Chargers and Trash Cans](disposal.md) check the basic and
advanced ranges in both modes. [Simple Magnets and Rechiseled](corelib.md)
exercise filter copying, server updates, removal and the brick selector.
The exact pack-version magnets also check the handheld and placed
filters. The 1.21.1 catalogue files are 1.1.29.1. The [ATM10 pair](corelib.md)
additionally exercises 1.1.29 on NeoForge.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Fabric | [10414147](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414147) | disposal | [51379150479](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379150479) | [52034432079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034432079) |
| 1.20.1 Forge | [10414028](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414028) | corelib | [51948538916](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948538916) | [51948534876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948534876) |
| 1.21.1 Fabric | [10459757](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10459757) | corelib | [51949244480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949244480) | [51949241201](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949241201) |
| 1.21.1 NeoForge | [10459774](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10459774) | disposal | [51349525819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349525819) | [51348035315](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348035315) |
| 1.21.11 Fabric | [10414209](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414209) | disposal | [51379157707](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379157707) | [51377288376](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51377288376) |
| 1.21.11 NeoForge | [10414260](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414260) | disposal | [51379314181](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379314181) | [51346069103](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346069103) |
| 26.1.2 Fabric | [10414212](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414212) | corelib | [52057340145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057340145) | [51950218415](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950218415) |
| 26.1.2 NeoForge | [10414261](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414261) | magnets | [51893333759](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893333759) | [51893336715](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893336715) |
| 26.2 Fabric | [10414214](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414214) | disposal | [51378682891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378682891) | [51378645814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378645814) |
| 26.2 NeoForge | [10414264](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414264) | disposal | [51379323184](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379323184) | [51346075466](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346075466) |
| 26.3 Fabric | [10414216](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414216) | corelib | [51949251624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949251624) | [51949248031](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949248031) |
| 26.3 NeoForge | [10414265](https://www.curseforge.com/minecraft/mc-mods/supermartijn642s-core-lib/files/10414265) | corelib | [51894384896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894384896) | [51950231634](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950231634) |

On Fabric 26.1.2, the hand and block filter controls sit beside the
three range selectors. The chisel preview shows the selected stone
bricks before and after bulk conversion. The [Fabric production launch](villages.md) separately confirms
1.1.29 on 26.1.2 with Formations. It establishes that the dependency
loads in that configuration. Widget evidence comes from the profiles
above.

## YUNG's API

The six archives contain `AutoRegisterCreativeTab` and loader-specific
creative tab modules. None of the audited YUNG's structure add-ons
references that registration type. An unused helper cannot supply a
visible category. The [structure runs](yungs.md) exercise the consumer
routes, including the desert temple lectern with the original book,
page changes and server-confirmed pickup. The public tab helper remains
available to other mods.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Fabric | [lscV1N5k](https://modrinth.com/mod/Ua7DFN59/version/lscV1N5k) | yungs | [52043298617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043298617) | [52044203676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044203676) |
| 1.20.1 Forge | [PJOYAmAs](https://modrinth.com/mod/Ua7DFN59/version/PJOYAmAs) | yungs | [52047912330](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047912330) | [52047908935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047908935) |
| 1.21.1 Fabric | [9rzwORd6](https://modrinth.com/mod/Ua7DFN59/version/9rzwORd6) | yungs | [52043305519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043305519) | [52044207223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044207223) |
| 1.21.1 NeoForge | [8894736](https://www.curseforge.com/minecraft/mc-mods/yungs-api-neoforge/files/8894736) | yungs | [52045505728](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045505728) | [52045502378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045502378) |
| 26.1.2 Fabric | [lmLenYfY](https://modrinth.com/mod/Ua7DFN59/version/lmLenYfY) | yungs | [52042565170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042565170) | [52043486009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043486009) |
| 26.1.2 NeoForge | [jPWeixDa](https://modrinth.com/mod/Ua7DFN59/version/jPWeixDa) | yungs | [52047108304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047108304) | [52047105324](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047105324) |

## EdivadLib

All five DimStorage archives call `FluidUtils` from `ScreenDimTank`.
The [equipment profiles](equipment.md) move a bucket of water into the
tank and check the returned bucket, tank identity and channel state.
In `eq-dimensional_tank-channel-42` the gauge, fluid caption and
settings drawer remain together above the separate player inventory.
The optional probe elements render inside The One Probe's overlay.
These receipts cover the DimStorage menu and leave that separate HUD
integration untested.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Forge | [4717006](https://www.curseforge.com/minecraft/mc-mods/edivadlib/files/4717006) | equipment | [51942050543](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942050543) | [51940180239](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940180239) |
| 1.21.1 NeoForge | [5491721](https://www.curseforge.com/minecraft/mc-mods/edivadlib/files/5491721) | equipment | [51949259718](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949259718) | [51949255719](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949255719) |
| 1.21.11 NeoForge | [7335710](https://www.curseforge.com/minecraft/mc-mods/edivadlib/files/7335710) | equipment | [51940156915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940156915) | [51940153060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940153060) |
| 26.1.2 NeoForge | [7961578](https://www.curseforge.com/minecraft/mc-mods/edivadlib/files/7961578) | equipment | [51949267321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949267321) | [51949263394](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949263394) |
| 26.3 NeoForge | [9221330](https://www.curseforge.com/minecraft/mc-mods/edivadlib/files/9221330) | equipment | [51940809605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940809605) | [51940806453](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940806453) |

## Balm

Balm provides the loader-specific network and menu services behind
[Waystones](waystones.md), [Crafting Tweaks](crafting-tweaks.md),
[Extended Crafting's Crafting Tweaks actions](extended-crafting.md)
and [Inventory Essentials](inventory-essentials.md). Their tests
exercise real menu opens and gameplay packets. The 26.2 and 26.3
Balm editor uses Shogi controls on a separate Waystones settings screen.

Of these twelve releases only Fabric 26.3 includes
`FabricModListButton` and `FabricModListScreen`. On `6797b17a3`,
with Mod Menu absent, both clients opened Pause, clicked Mods,
filtered the list to Waystones, selected the matching row and
backed out through the list and pause menu to gameplay. The
`balm-pause`, `balm-mods`, `balm-search` and `balm-settings`
frames agree on the launcher position, search text, row, category
headings, scrollbar and Done/Cancel controls. The desktop passed
129 checks with 27 frames, paired in [52060247438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060247438). This tests navigation without saving edits.
A separate Mod Menu installation and the title-screen button were
outside this route.

The 1.20.1 runs use Balm 7.3.44 from Modrinth
([Fabric](https://modrinth.com/mod/MBAkmtvl/version/R0jLIYXC),
[Forge](https://modrinth.com/mod/MBAkmtvl/version/dDN38ae7)).
Comparison against the listed CurseForge files found only
`META-INF/MANIFEST.MF` differed. All other entries matched byte for
byte, 552 on Fabric and 548 on Forge.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Fabric | [8969704](https://www.curseforge.com/minecraft/mc-mods/balm/files/8969704) | tweaks | [51938450267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938450267) | [51938446998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938446998) |
| 1.20.1 Forge | [8969708](https://www.curseforge.com/minecraft/mc-mods/balm/files/8969708) | extcraft | [51940829867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940829867) | [51940826480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940826480) |
| 1.21.1 Fabric | [10032227](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032227) | waystones | [51878933064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878933064) | [51880062045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880062045) |
| 1.21.1 NeoForge | [10032224](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032224) | extcraft | [51940816351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940816351) | [51940812680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940812680) |
| 1.21.11 Fabric | [8252754](https://www.curseforge.com/minecraft/mc-mods/balm/files/8252754) | waystones | [52059064589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059064589) | [51880600387](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880600387) |
| 1.21.11 NeoForge | [8252750](https://www.curseforge.com/minecraft/mc-mods/balm/files/8252750) | waystones | [51881216280](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881216280) | [51880596358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880596358) |
| 26.1.2 Fabric | [10032236](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032236) | waystones | [52059067610](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059067610) | [51880592218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880592218) |
| 26.1.2 NeoForge | [10032237](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032237) | extcraft | [51940823169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940823169) | [51940819823](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940819823) |
| 26.2 Fabric | [10032271](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032271) | waystones | [52059070574](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059070574) | [51880608365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880608365) |
| 26.2 NeoForge | [10032275](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032275) | waystones | [52049802735](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049802735) | [52050778182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050778182) |
| 26.3 Fabric | [10032249](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032249) | waystones | [52059279589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059279589) | [52059276818](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059276818) |
| 26.3 NeoForge | [10032253](https://www.curseforge.com/minecraft/mc-mods/balm/files/10032253) | essentials | [51883451617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883451617) | [51884903252](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884903252) |

## Cucumber

All three Extended Crafting releases use Cucumber's
`BaseContainerMenu` and `BaseContainerScreen`. [The paired tests](extended-crafting.md)
open fifteen menu types. The basic table retains the left-side controls,
grid, output arrow and result slot after the player grid separates.
`ec-craft-server` checks the craft in the server menu.

The first tooltip runs at `2cd17c5d9` produced the expected Cucumber
text but the [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057869314),
[ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057875249)
and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057881614)
`ec-data` frames showed the mouse returning to the crosshair.
Compatibility now reserves Alt via `DesktopMouseFocus` over an item
when advanced tooltips and Cucumber's data option are enabled.
On Forge 1.20.1 that also requires an NBT tag.

The table compares originals at `2cd17c5d9` with desktops at
`6797b17a3`. Each desktop passed 299 checks with 34 frames.
The pointer stays on the first diamond through the prompt, Ctrl tag
list and Alt expansion. Forge shows the custom name's NBT and the
two NeoForge versions show the plain diamond's data components.
`ec-alt-camera` checks that disabling data hints leaves camera control
available. The fixture restores both preferences. Paired capture reviews passed
on Forge [52060250899](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060250899), ATM10's version [52060257575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060257575) and ATM11's version
[52060254206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060254206).

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Forge | [7180783](https://www.curseforge.com/minecraft/mc-mods/cucumber/files/7180783) | extcraft | [52057872380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057872380) | [52059264922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059264922) |
| 1.21.1 NeoForge | [8035802](https://www.curseforge.com/minecraft/mc-mods/cucumber/files/8035802) | extcraft | [52057878508](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057878508) | [52059258689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059258689) |
| 26.1.2 NeoForge | [9459215](https://www.curseforge.com/minecraft/mc-mods/cucumber/files/9459215) | extcraft | [52057884866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057884866) | [52059261768](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059261768) |

## Glodium

The library supplies client and server packet handlers. ExtendedAE's
[network mixins](../ae2/versions/26.1.2/neoforge/src/main/java/com/salts_inventory_update/compat/ae2/extended/mixin/NetworkMixin.java)
route the supported packets to the selected SIU menu. The [ExtendedAE
tests](extended-ae.md) distinguish storage and configuration rows and
check `ae2-ex_interface-page-two-server` on all four ports. The
`ae2-ex_interface` frames show both row groups and the page control
above the separated inventory. The Forge original below establishes
the initial interface view. The [later original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937468714)
exercised the changed page before a separate Omni Cell failure.

The [connector fixture](../../functional-tests/src/main/java/org/siu/fixture/AeConnectorFixture.java)
pairs two powered wireless connectors through their server frequency
methods. Every step checks the server frequency and both endpoints.
The preview starts offline, shows the peer, zooms with the wheel,
rotates under a drag and marks the peer's position and dimension.
Removing the peer disables both the preview and the marker button.
The setup uses the pairing operations directly, without a linking-tool
gesture. The mark check reads the live highlight list in the same
dimension and does not measure expiry.

On Fabric 1.20.1 at `ba94ddbb6` the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060799882)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060796742)
retain the same status, power, channel count, position and marker.
The black viewport clips the rotating model in both. The SIU run
passed 563 checks with 75 captures. Here the highlight handler belongs
to ExtendedAE itself. The other three publishers use Glodium's handler.

The Forge [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060793469)
and 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060370627)
both reached `ae2-link-unpair` after the server checked the marker.
They later failed outside that flow, respectively while opening an
[Omni Cell](../../functional-tests/atm-reference/README.md#portable-omni-cells)
and changing the Export Card. Use these as partial comparisons.
The [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063560237)
at `9806d8b2e` passed 982 checks and the [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063140833)
at `3296a7f43` passed 1,023, with 153 captures apiece. Each retains its
original power readout and channel count, preview rotation, direction
marker, side controls and black viewport. Both report the highlighted
position in chat. The separate player inventory stays out of the preview.

On NeoForge 1.21.1, the partial original [52061628664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061628664)
at `a22b2301f` reached the connector's server marker and unpairing
before failing at `ae2-card-export-one`. The SIU run [52064767206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064767206)
at `c2f62eaa8` passed 1,284 checks with 191 frames. The two use
Glodium 2.2 and ExtendedAE 2.2.44. The powered and marked states show
the same channel count, draw, marker text and clipped model during
zoom and rotation. See the [FTB JEI Extras comparison](ftb-sidebar.md#ftb-jei-extras)
for the related recipe screens.

Earlier interface comparisons follow.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Fabric | [sIc0jtl4](https://modrinth.com/mod/UhW5uCKw/version/sIc0jtl4) | aefabric | [52046330658](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046330658) | [52047440623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047440623) |
| 1.20.1 Forge | [eoUaDkZf](https://modrinth.com/mod/UhW5uCKw/version/eoUaDkZf) | aeaddons | [51182809570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51182809570) | [52047449679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047449679) |
| 1.21.1 NeoForge | [pfbmdJ3b](https://modrinth.com/mod/UhW5uCKw/version/pfbmdJ3b) | aeaddons | [52046324099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046324099) | [52047437767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047437767) |
| 26.1.2 NeoForge | [t0p0CUPy](https://modrinth.com/mod/UhW5uCKw/version/t0p0CUPy) | aeaddons | [52047446652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047446652) | [52047443731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047443731) |

## Embedded input, drawing and registration helpers

These targets use the actual nested libraries in their parent releases.
Each row names the consumer path that exercised the library. None of
these libraries adds a standalone storage menu.

* **Kuma API** ships in Balm 10032224 and 10032237 as versions 21.0.8
  and 26.1.2.4. Crafting Tweaks files 8697050 and 9423830 use Kuma in
  `ModKeyMappings` and `CraftingTweaksClient`. The workbench runs
  [51903864447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903864447) and [51903868199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903868199) passed the real mouse balance and keyboard
  rotation bindings and both server checks. They repeated the actions
  with hotkeys enabled and buttons hidden. The
  [input comparisons](crafting-tweaks.md) and Extended Crafting runs
  [51940812680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940812680) and [51940819823](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940819823) cover those same library versions.
* **TRender** 1.0.18 in Not Enough Animations file 10158121 implements
  its custom panel, grid, scrolling list and tabs. In [52230085560](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52230085560) the
  actual screen was `dev.tr7zw.trender.gui.client.AbstractConfigScreen$1`.
  The paired desktop run [52229518468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52229518468) opens the registered settings
  factory, checks the populated editor and returns to the same parent.
  See [52230780530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52230780530) and [draw layers](draw-layers.md) for the comparison.
  TRansition is a separate provider.
* **Resourceful Lib Kotlin** 2.0.2 in Tempad file 6517779 contains
  `GuiGraphicsExtKt`, but the consumer has no binary call to this class.
  Tempad's menus, components, items and blocks use
  `ResourcefulRegistriesExtKt`. The menu path is exercised in [52096219861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096219861)
  through the placed workstation, device and wallet. See
  [Tempad](tempad.md) and [52097519970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097519970). The location editor widgets belong
  to Olympus. This entry covers the Kotlin helpers only.
