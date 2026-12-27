"""Tournament stand, all three tackle-box owners and the paired Selling Bin dependency."""
from . import pack

PROFILES = {"1.20.1": "47.4.0", "1.21.1": "21.1.268", "26.1.2": "26.1.2.130",
            "26.2": "26.2.0.90", "26.3": "26.3.0.119"}
BLOCKS = {"fish-box": "starcatcher:tackle_box", "fish-bin": "selling_bin:selling_bin",
          "fish-stand": "starcatcher:tournament_stand"}
ITEMS = {"fish-held": "starcatcher:tackle_box_blue"}
# The upstream registry key really does end in .png on Forge and NeoForge.
BOX = ("starcatcher:tackle_box.png", "com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxScreen", 55)
ROUTES = {"fish-box": BOX, "fish-held": BOX,
          "fish-bin": ("selling_bin:selling_bin_menu", "com.wdiscute.sellingbin.bin.SellingBinScreen", 38),
          "fish-stand": ("starcatcher:stand_menu", "com.wdiscute.starcatcher.tournament.StandScreen", 0)}
SALES = {"fish-sound", "fish-stock", "fish-credit", "fish-sale", "fish-block-credit", "fish-block-sale"}
BOAT_FRAMES = {"fish-boat", "fish-riding", "fish-return"}
JOURNAL_FRAMES = {"fish-duration", "fish-active", "fish-reset"}
FRAMES = set(ROUTES) | {"fish-equipped"} | SALES | BOAT_FRAMES | JOURNAL_FRAMES
CHECKS = {label + "-" + suffix for label in ("fish-box", "fish-bin", "fish-held")
          for suffix in ("menu-type", "session-closed", "layout")}
CHECKS.update({"fish-stand-native", "fish-stand-closed", "fish-held-client-lock",
               "fish-held-server-lock", "fish-held-released", "fish-wing", "fish-folded",
               "fish-rod-authority", "fish-return-authority", "fish-sound-authority", "fish-sale-authority"})
CHECKS.update({"fish-credit-authority", "fish-sale-reserved", "fish-sort-excluded", "fish-sort-sent", "fish-sort-protected",
               "fish-block-authority", "fish-manual", "fish-best", "fish-instant"})
CHECKS.update("fish-boat-" + suffix for suffix in ("bound", "deposit", "ridden", "toggle-rider",
                                                  "reopened", "conserved", "removed"))
CHECKS.update(frame + "-confirmed" for frame in JOURNAL_FRAMES)

# Filenames match each mod's declared version. Use the exact four ATM11 pins.
FILES = {
    "1.20.1": [
        (1357603, 10349601, "starcatcher-5.4-FORGE-1.20.1", 7845344,
         "85ed0f3d41845ba8bd01c3a75d91d8237afb376fa81b238d2455edac0446dd6a"
         "d7705bc360e282c1bb643fb892aedc4d94a22b3fd8dca08cf89849393beac3f1"),
        (1370245, 10232894, "libtooltips-4.0-FORGE-1.20.1", 101723,
         "776961ac74af9353c69ade042e3060783b97531116cdfd69f596645ea6bdbc53"
         "8d9e157ef428618d177012c23ab6dc2f47c78a7ea77a14cc5b0d576f564507cb"),
        (1537163, 9621974, "fancytabsections-6.3-FORGE-1.20.1", 92087,
         "edb712dde35707b8eb976a1def66211df041564364d25882545877560ec42910"
         "213a2eb687a453c0476a4a85357333babd4e0a1a55c01b25050f5800ecf49f65"),
        (1483881, 10143079, "selling_bin-2.0-FORGE-1.20.1", 3655840,
         "f57152b8760cd9336c885b51f6adff48325c84dd83c62bd875ba47af629b8b25"
         "baf1287b301d3f1e863db9a822068841f3166122d2df6d9000a4af4b63f41598"),
    ],
    "1.21.1": [
        (1357603, 10349608, "starcatcher-5.4-NEOFORGE-1.21.1", 6279169,
         "5e7714d37e6c4ac2936bf0bcabb99044e2ffd6e20dbb1b824fcea2fd04c93572"
         "040acd07a93f35ad671e3fb2964be0008701e6dcecadfc2805cc89b42cb0ff2d"),
        (1370245, 10225215, "libtooltips-4.0-NEOFORGE-1.21.1", 99033,
         "efb55fabc2a0a8ecaa3600e1b8057c555b0a0baa2f2e3e2835672ec815cb10f8"
         "ce7a50d6be76c5a4b22b35765af03aad98704eaa4e0cbd035c1e68a021b01c5a"),
        (1537163, 8800690, "fancytabsections-6.2.1-NEOFORGE-1.21.1", 89474,
         "2a1a33794e7677f9bf259e3ef38bfaa895fbaf86491125628f27d0f3964e70fd"
         "c1a10c39829fb0453500f15b328f7a2a3ce4a347d67ceb7ee56ca6f06ef7d6cc"),
        (1483881, 10143110, "selling_bin-2.0-NEOFORGE-1.21.1", 1101262,
         "01c77922d1da33620771586a56996f5e762698276c1cc1dacdd40422c7e29162"
         "72d162a1f148129ce7bd148b6c41a32ef5ef2c2398423b72ca5cb01a8cc93a34"),
    ],
    "26.1.2": [
        (1357603, 10349646, "starcatcher-5.4-NEOFORGE-26.1.2", 6211923,
         "26cd1d62af0be0e9e573b407dbdceb509190f435acac33d27da8046542a71c3a"
         "6155d250e9697607b98c440c83956b15b8e6e9e603dfb7a8bfc918fceddc1a19"),
        (1370245, 10224999, "libtooltips-4.0-NEOFORGE-26.1.2", 98909,
         "b61b1f13a8efe136ebd170213cce598df31ab5b09969d8dc4a74cbab38813ef7"
         "9d2bf4f48628d9e239ec20970abd6ecfe2e7f4643b4e387faf6c04796ae0d0aa"),
        (1537163, 8800661, "fancytabsections-6.2-NEOFORGE-26.1.2", 90120,
         "4cd2633667fb63256690ebd46d467f69601fb112502eea37c7212523a3b3f5c4"
         "06a9b2a811d8ec40aeec39d41bf784d5f14e4b7764d5b1b01c7e183e46d9b2a4"),
        (1483881, 10143132, "selling_bin-2.0-NEOFORGE-26.1.2", 932470,
         "ce774539dd73fc3130ea3d1aa5a0f788d05831f15c8adb8ee8b1524fd9ec084b"
         "b785d2803cde94276c77ad53e2467857ecd21fa325eccbe00aabd7fbc601eb69"),
    ],
    "26.2": [
        (1357603, 10349668, "starcatcher-5.4-NEOFORGE-26.2", 6274817,
         "878ca590536e77f8f6ccc797d11f054f85b4fb778b9fe04fd13f7260fe28e4a0"
         "0a0f3f18655e3eb107e2aead0ae061b1df27f2cf7c95e96101225c8797fdcf1d"),
        (1370245, 10225522, "libtooltips-4.0-NEOFORGE-26.2", 99266,
         "3b193a115efdc98f40db0a893e8007c7ad644775fa9760c4ba407439c0a75a65"
         "c51387b5e65c71d276acd753b4ac688e011359c12a701acb2f95384fd4850556"),
        (1537163, 8804330, "fancytabsections-6.2-NEOFORGE-26.2", 90183,
         "6701e167e5e4fce33372dc7ccc15871f8a0ece2c8006e358850dbc01db2790ef"
         "4ef57e52024024792de054d91bddebaeffa93cceeb5bc8e9f01d5e4196ef1c1a"),
        (1483881, 10143146, "selling_bin-2.0-NEOFORGE-26.2", 1030904,
         "9afc103e6e5b5c2d032d81b00dcc54f55e0b8e53a1ca79d21cca61c7dfbd0c95"
         "b8a1cd059795c6fc55faf1f569ef1cd9aa08876bae3547078aa53ab52e28f9f4"),
    ],
    "26.3": [
        (1357603, 10349676, "starcatcher-5.4-NEOFORGE-26.3", 6326173,
         "27d4188ba996b12830049476aa91678feb3e7d9dfcdc65e25146dc6e8c93205b"
         "bfbe99652175ab548a0e129b811c001aae6eb6bbd67f14b183d63579d96c3131"),
        (1370245, 10225962, "libtooltips-4.0-NEOFORGE-26.3", 99247,
         "c960069d1e0872e6fddc335bacc2c0f237ad0a9ea4e852595df6213a31093650"
         "8aa0149cabdb7608d2e5564fbe25c4f68f00aa38abd89b69bdb2eafc9feab254"),
        (1537163, 9042366, "fancytabsections-6.2-NEOFORGE-26.3", 104520,
         "81ab37389129644538c913c61ad0e2128492599751cedc57ed3d983ba1b69932"
         "9a4a11a1394f2aec8e0db5c9ff40fe2539055ad471162aa4f887f9294630e8eb"),
        (1483881, 10143182, "selling_bin-2.0-NEOFORGE-26.3", 1043150,
         "e7f1581a96ca2d5380d26e09968e8244960b41b169c2185aa03b60f86a5bf9d5"
         "3909e680260e5d5afb843946aefcfd1d31362d20bef8d6b34f24ebc5fc221ae2"),
    ],
}


def route(label, version):
    # Legacy bins reserve a third index for Numismatics even with the optional
    # card mod absent. The publisher installs an inactive cell in that case.
    menu, screen, slots = ROUTES[label]
    return menu, screen, 39 if label == "fish-bin" and version.startswith("1.") else slots


def stage(version, game):
    files, expected = [], {}
    for project, file, name, size, digest in FILES[version]:
        entry = {"project": project, "file": file, "path": "mods/" + name + ".jar", "size": size, "sha512": digest}
        pack.download(entry, game)
        files.append(entry)
        mod, release = name.split("-", 1)
        expected[mod] = release
    return PROFILES[version], expected, {"source": "fishing", "files": files}
