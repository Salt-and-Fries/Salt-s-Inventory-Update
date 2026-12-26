"""BiblioCraft Legacy station and item menus in the pack and separate releases."""
import json
from dataclasses import dataclass
from pathlib import Path

from . import pack


MOD = "bibliocraft"
BOOK = "bc-slotted_book"
ITEMS = {BOOK: "bibliocraft:slotted_book"}
COUNTS = {"bookcase": 16, "cookie_jar": 8, "disc_rack": 9, "shelf": 4, "potion_shelf": 12, "tool_rack": 4,
          "label": 3, "fancy_armor_stand": 8, "fancy_crafter": 18, "printing_table": 11, "slotted_book": 1}
BLOCKS = {"bc-" + path: MOD + ":" + ("" if path in {"cookie_jar", "disc_rack", "printing_table"} else "oak_") + path
          for path in COUNTS if path != "slotted_book"}
GRIDS = {"bc-printing_table", "bc-fancy_crafter"}
CURRENT = {
    "1.21.1": ("1.6.6", 8898574, 5468615, "045809410aff17152d89554a11a78adbdcf5e524c23440f5468690948e557436"
               "abce85513e1888c123c080157a3cd8c0e0a3b447e4328280d90ddd096c5af41c"),
    "26.1.2": ("1.7.1", 8898719, 6402692, "374407f9fea98e7b4f6f4bea1c76f4ded5d67f6a1161e1bdf293f2d52207ca04"
               "9e7fc152117f38719e807967e9d929ca4f4a544d55acef689c329068332afcb1"),
}


def wood_blocks(version):
    biome = "regions_unexplored_baobab" if version == "1.21.1" else "biomesoplenty_fir"
    return {"bc-bookcase": MOD + ":undergarden_grongle_bookcase",
            "bc-tool_rack": MOD + ":" + biome + "_tool_rack"}


def routes(version, scenario):
    root = "com.github.minecraftschurlimods" if version == "1.21.1" else "at.minecraftschurli.mods"
    prefix = root + ".bibliocraft.client.screen."
    sources = wood_blocks(version) if scenario == "bibliowood" else BLOCKS | ITEMS
    for label, source in sources.items():
        path = label.removeprefix("bc-")
        screen = "".join(word.title() for word in path.split("_"))
        screen = screen + "Screen" if label in GRIDS or label == BOOK else "BCMenuScreens$" + screen
        yield label, source, MOD + ":" + path, COUNTS[path] + 36, prefix + screen


@dataclass(frozen=True)
class Legacy:
    PROFILES: tuple
    pack_pin: bool
    FRAMES = set(BLOCKS) | set(ITEMS) | {BOOK + "-loaded"}
    FRAMES.update(label + "-loaded" for label in BLOCKS if label not in GRIDS)
    FRAMES.update(label + "-" + action for label in GRIDS for action in ("disable", "enable"))
    FRAMES.update({"bc-mode", "bc-paperback-loaded", "bc-log-loaded", "bc-master-loaded", "bc-preview", "bc-partial",
                   "bc-full", "bc-clone"})
    CHECKS = {label + "-" + action for label in BLOCKS for action in ("route", "session-closed")}
    CHECKS.update(label + "-server" for label in BLOCKS)
    CHECKS.update("bc-" + label + "-server" for label in ("preview", "log", "partial", "full", "clone", "copy"))
    CHECKS.update(label + "-" + action + "-server" for label in GRIDS for action in ("disable", "enable"))
    CHECKS.update(BOOK + "-" + action for action in ("client-lock", "server-lock", "released", "menu-type",
                                                    "layout", "restored", "server-restored"))

    def stage(self, version, game):
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        if self.pack_pin and version == "1.21.1":
            pin = next(row for row in lock["files"] if row["project"] == 1122260)
            release = "1.6.5"
        else:
            release, file, size, digest = CURRENT[version]
            pin = dict(project=1122260, file=file, path=f"mods/bibliocraft-{version}-{release}.jar",
                       size=size, sha512=digest)
        pack.download(pin, game)
        return lock["neoforge"], {MOD: release}, {"files": [pin]}


DEFAULT = Legacy(("1.21.1", "26.1.2"), True)
TYPEWRITER = {"bc-typed-server", "bc-output-server", "bc-use-filled", "bc-retained-server", "bc-balance-server"}


class Latest(Legacy):
    FRAMES = Legacy.FRAMES | {"bc-typewriter", "bc-typed", "bc-reopen"}
    CHECKS = Legacy.CHECKS | TYPEWRITER


LATEST = Latest(("1.21.1",), False)


class Forms:
    PROFILES = DEFAULT.PROFILES
    stage = DEFAULT.stage
    SCREENS = {"bc-" + path: "".join(part.title() for part in path.removeprefix("oak_").split("_")) + "Screen"
               for path in ("big_book", "redstone_book", "typewriter_page", "clipboard", "stockroom_catalog",
                            "oak_fancy_sign", "typewriter")}
    SCREENS.update({"bc-oak_fancy_clock": "ClockScreen", "bc-trigger": "ClockTriggerEditScreen"})
    FRAMES = set(SCREENS) | {"bc-typed", "bc-reopen"}
    CHECKS = {label + "-return" for label in SCREENS} | TYPEWRITER


EDITORS = Forms()


class Woods:
    PROFILES = DEFAULT.PROFILES
    FRAMES = {label + suffix for label in wood_blocks("1.21.1") for suffix in ("", "-loaded")}
    CHECKS = {label + "-" + action for label in wood_blocks("1.21.1")
              for action in ("route", "server", "session-closed")}

    @staticmethod
    def stage(version, game):
        runtime, expected, manifest = DEFAULT.stage(version, game)
        classic = version == "1.21.1"
        lock = pack.read_lock("atm10" if classic else "atm11")
        projects = {379849}
        if classic:
            projects.update({1122764, 1230590, 659110, 940057})
            expected.update(bibliowoods="1.6.2", bibliobiomes="1.6.1", undergarden="0.9.7",
                            regions_unexplored="0.5.9", terrablender="4.1.0.8")
        else:
            expected.update(bibliowoods="1.7.2", bibliobiomes="1.7.0", undergarden="0.9.9",
                            biomesoplenty="26.1.2.0.21", glitchcore="26.1.2.0.2", terrablender="26.1.2.0.3")
        pins = [pin for pin in lock["files"] if pin["project"] in projects]
        if not classic:
            pins.extend(json.loads(Path(__file__).with_name("bibliowood.json").read_bytes()))
        for pin in pins:
            pack.download(pin, game)
        manifest["files"].extend(pins)
        return runtime, expected, manifest


VARIANTS = Woods()
