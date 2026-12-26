"""Independent release sets for two unrelated mods that both register chisel."""
import json
from dataclasses import dataclass
from pathlib import Path

from . import fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
AUTO = {"carving-auto": "chisel:auto_chisel"}


@dataclass(frozen=True)
class Tool:
    name: str
    item: str
    menu: str
    screen: str

    @property
    def prefixes(self):
        return ("carving-", "carving-compact-") if self.name == "reborn" else ("carving-",)

    @property
    def ITEMS(self):
        return {prefix + "tool": self.item for prefix in self.prefixes}

    @property
    def FRAMES(self):
        return {prefix + frame for prefix in self.prefixes for frame in ("tool", "loaded", "selected")}

    @property
    def CHECKS(self):
        checks = {name + "-" + action for name in self.ITEMS
                  for action in ("captured-session", "menu-type", "server-lock", "client-lock", "released")}
        checks.update(prefix + "server" for prefix in self.prefixes)
        if self.name == "reborn":
            checks.update(("carving-compact-layout", "carving-compact-variant-count"))
        return checks

    @property
    def PROFILES(self):
        return tuple(PINS[self.name])

    def stage(self, version, game):
        loader = "forge" if version == "1.20.1" else "neoforge"
        runtime = "47.4.0"
        if version in ("1.21.1", "26.1.2"):
            # CTM on 1.21.1 requires NeoForge 21.1.264 or later.
            runtime = pack.read_lock("atm10" if version == "1.21.1" else "atm11")["neoforge"]
        elif loader == "neoforge":
            target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == version and t["loader"] == loader]
            runtime = target["qa_runtime"]["neoforge"]
        pins = PINS[self.name][version][loader]
        for pin in pins.values():
            pack.download(pin, game)
        expected = {mod: pin["release"] for mod, pin in pins.items()}
        return runtime, expected, {"files": list(pins.values())}


REBORN = Tool("reborn", "chisel:chisel", "chisel:chisel_screen_handler", "com.periut.chisel.gui.ChiselScreen")
TEAM = Tool("teamchisel", "chisel:chisel_iron", "chisel:chisel", "io.github.chiselteam.chisel.client.gui.ChiselScreen")
