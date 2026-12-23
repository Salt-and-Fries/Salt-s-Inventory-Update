# Force fields and BBL Routers

## Fieldnet coverage

The hosted clients load the pinned dependencies in `qa/atm/fieldnet.py`. The original client excludes SIU. Captures use real block interactions at 1280 by 900 at GUI scale two. The 1.21.1 Routers release is tested as a standalone port alongside the ATM10 force-field version. It does not ship in ATM10.

| Minecraft and loader | MFFS | Routers | Original | SIU | Desktop evidence |
|---|---|---|---|---|---|
| 1.20.1 Forge | 5.1.29 | — | [51319806643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319806643) | [51325708986](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325708986) | `8514666f`, 73 checks, 9 frames |
| 1.21.1 NeoForge | 5.4.44 | 1.2.0 | [51323812736](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323812736) | [51328837666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328837666) | `0f99732d`, 111 checks, 14 frames |
| 1.21.11 NeoForge | 5.7.1 | 1.3.0 | [51323818786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323818786) | [51328073491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328073491) | `981e56b4`, 106 checks, 14 frames |
| 26.1.2 NeoForge | 5.8.39 | 2.14.4 | [51323825007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323825007) | [51326924998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326924998) | `19d0163a`, 144 checks, 19 frames |

The original Forge release uses the hosted development mappings. These isolated clients do not establish a full pack or dedicated-server result.

## Modular Force Field System

The Coercion Deriver, Fortron Capacitor, Projector, Biometric Identifier and Interdiction Matrix retain the station artwork, slot tints and status controls. Compare the ordinary and active Deriver frames. The native player slots are excluded and the indicators remain aligned with their hit targets. On 1.21.11, [51323220052](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323220052) crashed in `ElectricTileEntity.dischargeItemIntoSelf` on an empty battery. Only that release gets the empty-stack check present in 5.8.39. The enabled-state check remains active on every release.

## BBL Routers

The older exporter and importer can also represent two pages of one router. In [51326933012](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326933012) the queued publisher action closed an unrelated active menu before replacing the original page. The adapter now checks the source page, resolves the combined block from the server menu and invokes its own open method within the session transition. The retest checks exporter to importer and back.

The later controllers require BBL Core filter slots even though the mod metadata omits that dependency. The original failures [51319813355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319813355) and [51319568526](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319568526) triggered explicit dependency pins. Include BBL Core 1.11.19 on 1.21.11 and 12.6.12 on 26.1.2. SIU preserves upgrade sockets, the item-filter page, back navigation and the combined mode switch. The 1.21.11 fallback label applies only if a translation is unavailable. The 26.1.2 manager comparison includes a live node, warning, side labels and pan and zoom controls.

The hosted probes cover insertion and page ownership. They do not exhaust the older fluid and chemical filter types, alternate scales, every network topology or competing edits by two players.
