"""Transfer Labels uses a dedicated Titanium menu for the selected block face."""
from . import pack


PROFILES = ("1.21.1", "26.1.2")
SCREEN = "com.buuz135.transfer_labels.screen.LabelAddonScreen"
MENU = "transfer_labels:label_addon_container"
BLOCKS = {f"tl-{kind}-{mode}": "minecraft:barrel" if kind == "itemstack" else "minecraft:stone"
          for kind in ("itemstack", "fluidstack") for mode in ("insert", "extract")}
FRAMES = {name + suffix: name for name in BLOCKS for suffix in ("-configured", "-reopened")}
BETA = {"project": 1184406, "file": 9816236, "path": "mods/transfer_labels-0.2.0.jar", "size": 159914,
        "sha512": "1ffbdabf62ceb96377016486fdf2618610b3e59ca3de5c18a050f025f0dc35b57"
                  "c700d145fae96234c0f6c314295dc3664581f0ad89736fbbeced96f0f7fb62e"}


def stage(version, game):
    ten = version == "1.21.1"
    source = "atm10" if ten else "atm11"
    lock = pack.read_lock(source)
    files = {pin["project"]: pin for pin in lock["files"]}
    pins = [files[287342], files[1184406] if ten else BETA]
    for pin in pins:
        pack.download(pin, game)
    mods = {"titanium": "4.0.57" if ten else "4.0.19", "transfer_labels": "0.1.9" if ten else "0.2.0"}
    return lock["neoforge"], mods, {"files": pins, "source": source}
