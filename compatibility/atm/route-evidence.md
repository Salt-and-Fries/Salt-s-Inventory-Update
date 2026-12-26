# Runtime menus and publisher files

These inventories are separate from [gameplay acceptance](progress.csv). The
pack snapshots record registrations, including ones the player might never
open. The archive inventory records static references, including ones an
optional dependency or disabled feature might own. Neither grants a pass.

## Pack menu snapshots

Each comparison below ran on `ea2569646288cc70dc9ba8bb3a638f0c0ff30246`.
The original and SIU clients loaded the same pack. The report projects each
`report/menu-routes.json` entry onto a row, adding the project that owns its
namespace **in that pack**. This distinguishes Chisel Reborn in ATM10 from
Chisel 3 in ATM11 despite their common `chisel` namespace.

| Pack and menu list | Hosted pair | Original menus / factories | SIU API | Automatic | Vanilla desktop | Native | No factory |
|---|---|---|---|---|---|---|---|
| [ATM10 8.8](atm10-menus.csv) | [51886162330](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886162330) | 1,259 / 1,237 | 1,112 | 108 | 21 | 1 | 21 |
| [ATM11 1.0.0](atm11-menus.csv) | [51886165657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886165657) | 1,038 / 1,024 | 912 | 91 | 21 | 1 | 14 |

Both runs passed the [registration and handshake comparison](../../qa/atm/routes.py).
All original IDs survived. The only changes of registered screen owner were
the same 24 vanilla entries in both packs. The furnace, smoker and blast
furnace also have API entries, so the mutually exclusive counts above put
them in the API column. The vanilla lectern remains native.

The two clients advertised 1,220 and 1,003 menu candidates respectively.
The totals include Compatibility's four additional equipment entries in
ATM10 and one in ATM11. A menu without a registered screen factory can still
use a private opening path, another menu type or an item action. In particular,
do not infer failure or success for Extra Disks storage blocks or the Hostile
Neural Networks fabrication directive from the factory column. The addon
tests use the actual opened type and the directive's inventory tooltip.
Keep the original and desktop factory **owners** distinct from the concrete
screen classes captured after an opening.

## Static inspection

[Publisher inventory](inspection.csv) preserves all 562 downloaded release
identities from [51890882231](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51890882231)
on `c040e952643869cfe17ea711c22a2bd2baaa03f1`. It covers 101 projects,
673 listed target references and 140 pack pins. Match by upstream URL and
digest, since different releases can have the same display version.
The [scanner](../../qa/atm/inspect_ui.py) reads archive entries without
executing publisher code. Each signal counts member paths with a hit.
Counts overlap. A template reference is a vanilla identifier read from a
structure, without a guarantee it survives placement. Nested JARs are
separate audit subjects.

The archive job **failed** on unreadable structure data. Larger structures
that exceeded the first scanner's 8 MiB limit were readable under the bounded
64 MiB limit. Eight archives still contain 1,108 unreadable members.

| Releases | Finding | Consequence |
|---|---|---|
| Botany Pots 8243851 and 8243852 | Each `data/botanypots/structure/8000_pots.nbt` has an invalid gzip checksum. | One template per file remains uninspected. The working pots in the 1.21.1 NeoForge client were placed individually. |
| Oh The Biomes We've Gone 9875252, 9875258, 9839877 and 9839882 | 182 truncated compressed tree templates per release. | Investigate their tree loader separately from menus. |
| Oh The Biomes We've Gone 9871063 and 9871071 | 189 truncated compressed tree templates per release. | The same limitation applies to these two 1.21.11 releases. |

The scanner retains other entries from the same file and reports incomplete
members as failures. These diagnostics describe the distributed bytes. They
do not establish a Minecraft world generation failure.

## Implications for the original audit

- Explorify and Structory include book references in structure data and
  vanilla interactive blocks. Inspect the mangrove hut in Explorify and
  the harvest manor, mansion and vagabond in Structory. Cover reading,
  closing, inventory return and nearby containers when present.
- Structory Towers includes workstations and chests. Confirm the actual
  vanilla opening path in the generated structures.
- Moog's Nether, End, Voyager and Soaring Structures packs and Nullscape
  include displayed advancements. Nullscape also has player-facing commands
  on some releases. Exercise a visible advancement, notifications and chat.
- The Byzantine style pack contributes blueprints. Check selection and preview
  inside MineColonies with the style installed.

These rows remain open pending interaction evidence. Other negative scans
also require review for inherited menus and shared UI before closure.
