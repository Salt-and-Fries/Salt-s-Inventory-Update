"""Exercise the pre-title warning through the publisher's own startup decision."""
import json

from . import building, catalogfiles, fabric

PROFILES = tuple(mc for mc in building.PROFILES if mc != "1.21.11")
SCREENS = {"memory-warning": "com.memorysettings.MemoryErrorScreen",
           "memory-title": "net.minecraft.client.gui.screens.TitleScreen"}
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"memory-proceed", "front-scale", "front-joined"}


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"memory-settings": "memorysettings", "cupboard": "cupboard"},
                               {}, ("Native", "Shared"))


def configure(game):
    # Use the high-heap warning. An intentionally low heap could open a separate
    # operating-system dialog before Minecraft even starts.
    values = {"minimumClient": 512, "maximumClient": 1024, "minimumServer": 512, "maximumServer": 8500,
              "warningTolerance": 30, "disableWarnings": False, "howtolink": "https://example.invalid/",
              "earlyWarningMinimumMemory": "Below the test minimum"}
    config = {key: {key: value} for key, value in values.items()}
    config["recommendedMemory"] = {"memory values": ["1024:1024", "8192:4096", "16384:6144", "32768:8192"]}
    path = game / "config/memorysettings.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("x", encoding="utf8") as out:
        json.dump(config, out)


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if loader == "forge":
        expected = {"cupboard": "1.20.1-4.4", "memorysettings": "1.20.1-6.0"}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
