# Shared library evidence

Each row ties a published file in [the route inventory](route-files.csv)
to an actual consumer. The file's SHA-512 matches the hosted fixture,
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

## Cucumber

All three Extended Crafting releases use Cucumber's
`BaseContainerMenu` and `BaseContainerScreen`. [The paired tests](extended-crafting.md)
open fifteen menu types. The basic table retains the left-side controls,
grid, output arrow and result slot after the player grid separates.
`ec-craft-server` checks the craft in the server menu. These runs
exercise standard settings. The tag and NBT or data component tooltip
options require separate observations.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Forge | [7180783](https://www.curseforge.com/minecraft/mc-mods/cucumber/files/7180783) | extcraft | [51940829867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940829867) | [51940826480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940826480) |
| 1.21.1 NeoForge | [8035802](https://www.curseforge.com/minecraft/mc-mods/cucumber/files/8035802) | extcraft | [51940816351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940816351) | [51940812680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940812680) |
| 26.1.2 NeoForge | [9459215](https://www.curseforge.com/minecraft/mc-mods/cucumber/files/9459215) | extcraft | [51940823169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940823169) | [51940819823](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940819823) |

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
The publisher's world highlight is distinct from these menu checks.

| Target | File | Profile | Original | SIU |
|---|---|---|---|---|
| 1.20.1 Fabric | [sIc0jtl4](https://modrinth.com/mod/UhW5uCKw/version/sIc0jtl4) | aefabric | [52046330658](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046330658) | [52047440623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047440623) |
| 1.20.1 Forge | [eoUaDkZf](https://modrinth.com/mod/UhW5uCKw/version/eoUaDkZf) | aeaddons | [51182809570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51182809570) | [52047449679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047449679) |
| 1.21.1 NeoForge | [pfbmdJ3b](https://modrinth.com/mod/UhW5uCKw/version/pfbmdJ3b) | aeaddons | [52046324099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046324099) | [52047437767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047437767) |
| 26.1.2 NeoForge | [t0p0CUPy](https://modrinth.com/mod/UhW5uCKw/version/t0p0CUPy) | aeaddons | [52047446652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047446652) | [52047443731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047443731) |
