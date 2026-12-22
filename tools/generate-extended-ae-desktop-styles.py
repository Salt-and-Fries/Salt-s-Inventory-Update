"""Author desktop geometry shared by both ExtendedAE ports on Minecraft 1.20.1."""
from argparse import ArgumentParser
import json
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "compatibility/ae2/versions/1.20.1/common/src/main/resources/assets"
DEST = ASSETS / "ae2/screens/desktop"
PUBLISHER = ROOT / "build/extended-ae-window-design/publishers/ExtendedAE-1.20-1.4.22-forge.jar"

# Height after removing the inventory and retaining the upgrade panel.
# The I/O Port and Mod Export Bus panels extend past the native inventory cut.
HEIGHTS = {
    "ex_pattern_provider": 156, "ex_interface": 164, "oversize_interface": 164,
    "wireless_connector": 164, "wireless_hub": 164, "ingredient_buffer": 105,
    "ex_drive": 112, "ex_molecular_assembler": 110, "ex_inscriber": 100,
    "caner": 83, "ex_io_port": 104, "circuit_cutter": 83, "ex_export_bus": 164,
    "ex_import_bus": 164, "active_formation_plane": 164, "mod_export_bus": 86,
    "mod_storage_bus": 55, "precise_export_bus": 164, "precise_storage_bus": 169,
    "tag_export_bus": 120, "tag_storage_bus": 120, "threshold_export_bus": 164,
    "threshold_level_emitter": 97, "renamer": 58, "pattern_modifier": 121,
    "ex_emc_interface": 164, "ex_emc_import_bus": 164, "ex_emc_export_bus": 164,
    "assembler_matrix": 112,
}


def profile(name, width, height, cut, resize="fixed", position=None):
    desktop = {"width": width, "height": height, "resize": resize, "showTitle": True,
               "preserveAeLayout": True, "inventoryCut": cut}
    if position:
        desktop["titlePosition"] = position
    return {"includes": ["../" + name + ".json"], "desktop": desktop}


def profiles(pattern):
    position = {"left": 8, "top": -4}
    for name, height in HEIGHTS.items():
        doc = profile(name, 195 if name == "assembler_matrix" else 176, height,
                      0 if name == "renamer" else 87, position=position if name != "pattern_modifier" else None)
        if name == "ex_pattern_provider":
            # The translated ME title spans the priority wrench on the first
            # row. The gap above the pattern grid fits this entire native tab.
            doc["widgets"] = {"openPriority": {"left": 152, "top": 16, "width": 20, "height": 20}}
        if name == "pattern_modifier":
            # This screen has no dialog_title in either publisher's document.
            doc["text"] = {"dialog_title": {"text": {"translate": "gui.siu.extendedae.pattern_modifier"},
                                            "position": position}}
            doc["slots"] = {}
            for semantic, slot in pattern["slots"].items():
                if semantic in ("PLAYER_INVENTORY", "PLAYER_HOTBAR"):
                    continue
                placed = slot.copy()
                if "top" in placed:
                    placed["top"] += 16
                doc["slots"][semantic] = placed
        yield name, doc
    for name in ("ex_pattern_access_terminal", "u_ex_pat"):
        yield name, profile(name, 209, 129, 91, position={"left": 21, "top": 8})
    yield "ex_crafting_terminal", profile("ex_crafting_terminal", 195, 158, 91, "grid")
    yield "set_precise_bus_amount", profile("set_precise_bus_amount", 176, 107, 0)


def main():
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("--publisher", type=Path, default=PUBLISHER)
    args = parser.parse_args()
    with ZipFile(args.publisher) as jar:
        pattern = json.loads(jar.read("assets/ae2/screens/pattern_modifier.json"))
    for name, doc in profiles(pattern):
        (DEST / (name + ".json")).write_text(json.dumps(doc, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
