# Runtime menus and publisher files

These inventories are separate from [gameplay acceptance](progress.csv). The
pack snapshots record registrations, including ones the player might never
open. The archive inventory records static references, including ones an
optional dependency or disabled feature might own. Neither grants a pass.

## Pack menu snapshots

The ATM10 snapshot ran at `34c944929` and ATM11 at `ccc5c748f`.
The original and SIU clients loaded the same pack. The report projects each
`report/menu-routes.json` entry onto a row, adding the project that owns its
namespace **in that pack**. This distinguishes Chisel Reborn in ATM10 from
Chisel 3 in ATM11 despite their common `chisel` namespace.

| Pack and menu list | Hosted pair | Original menus / factories | SIU API | Automatic | Vanilla desktop | Native | No factory |
|---|---|---|---|---|---|---|---|
| [ATM10 8.8](atm10-menus.csv) | [52384872137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384872137) | 1,259 / 1,237 | 1,127 | 93 | 21 | 1 | 21 |
| [ATM11 1.0.0](atm11-menus.csv) | [52388697509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388697509) | 1,038 / 1,024 | 944 | 59 | 21 | 1 | 14 |

The later runs after the recipe fixes, ATM10 [52393529172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52393529172) and ATM11 [52394036110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52394036110),
returned the same counts in each of the five SIU routing columns. The rows
above still identify the precise captures used for the CSV files.

Since the [earlier ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886162330),
15 automatic candidates acquired explicit API support. Examples include the
Botany Pots menus, the Soldering Table and XyCraft's tank. On ATM11,
32 candidates gained explicit handlers since the [earlier comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886165657).
These include Thaumaturge stations, More Red controls and the training dummy.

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

## Shared, native and uncertain archive ownership

The three runs below used `2d7df3f28`. Each job read the publisher files
and their bundled JARs without loading mod classes. The source index
[route-files.csv](route-files.csv) keeps one line per URL in each scope.
A file can serve several targets and ten entries recur across scopes. The
1,820 records represent 1,810 distinct upstream URLs. Each listed target
is associated with its upstream file. An embedded-only target uses its
carrier, and companion listings use their own publisher IDs.

| Audit | Target rows | Files including pack releases | Nested archives | Classes including nested | GitHub |
| --- | ---: | ---: | ---: | ---: | --- |
| Native | 736 | 719 | 572 | 261,695 | [51936214415](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936214415) |
| Shared | 892 | 895 | 439 | 203,255 | [51936217633](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936217633) |
| Inspect | 204 | 206 | 72 | 25,141 | [51936221307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936221307) |

A hit is a lead. For instance, FastSuite's test menus are not evidence
of a player opening a new FastSuite inventory. The reader counts matching
members per signal and records class names referencing menu types, menu
providers, menu registries or container screens. It includes mapped and
intermediary names. An empty owner list cannot rule out an inherited menu,
reflection, a data pack, or a change to a host's input. Check these against
the owning mod, scripts and actual gameplay. The [progress ledger](progress.csv)
tracks acceptance independently from this index.

To refresh an archive report, dispatch the `packaged` profile
`inspect-routes-native`, `inspect-routes-shared` or `inspect-routes-inspect`.
The runner writes individual evidence to `inspection.json` and compares
downloaded SHA-512 values to the stored receipts. Investigate any mismatch
against the publisher and the original pack before replacing a pin.

## Implications for the original audit

- [Publisher structure checks](landmarks.md) cover Explorify, Structory,
  Structory Towers and Illager Warship. The book, loot and merchant cases
  have separate release evidence in the progress ledger.
- Moog's Nether, End, Voyager and Soaring Structures packs and Nullscape
  include displayed advancements. Nullscape also has player-facing commands
  on some releases. Exercise a visible advancement, notifications and chat.
- The Byzantine style pack contributes blueprints. Check selection and preview
  inside MineColonies with the style installed.

The initial scan identified work to investigate. See [the resulting decisions](progress.csv)
for inherited menus, shared UI, passive entries and interactions tested after the scan.
