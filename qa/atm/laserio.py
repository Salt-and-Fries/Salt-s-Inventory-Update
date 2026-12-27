"""LaserIO editors, independent item use and the face-specific node."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
PACKAGE = "com.direwolf20.laserio.client.screens."
BLOCKS = {"laser-node": "laserio:laser_node"}
DIALOGS = {"laser-node-settings", "laser-node-apply"}
NODE_FRAMES = {"laser-node-" + step for step in ("east", "north", "installed", "card", "return", "copy", "paste")} | DIALOGS
NODE_FRAMES.update({"laser-node-holder", "laser-node-removed", "laser-node-restored"})
FRAMES = {"laser-card_item-toggle": "laser-card_item",
          **{"laser-filter_count-" + step: "laser-filter_count" for step in ("sample", "raise", "lower")},
          **{"laser-filter_basic-" + step: "laser-filter_basic" for step in ("toggle", "sample", "clear")},
          **{label + "-" + step: label for label in ("laser-filter_tag", "laser-filter_nbt")
             for step in ("selected", "next", "removed", "reopen")}}
FORGE = {"project": 626839, "file": 5074767, "path": "mods/laserio-1.6.8.jar", "size": 1246106,
         "sha512": "11097550ae309f94f5e429aa230b24b12c75ebbe3d87faa90fa379f17e83ab3a"
                   "d9a2769412199ac62d79dad01677d572491824b5a032e7701efa74d8f0caff86"}


def items(mc):
    paths = ["card_item", "card_fluid", "card_energy", "card_redstone"]
    if mc == "1.21.1":
        paths.append("card_chemical")
    paths.extend(("filter_basic", "filter_mod", "filter_count", "filter_tag", "filter_nbt", "card_holder"))
    return {"laser-" + key: "laserio:" + key for key in paths}


def route(mc, label):
    key = label.removeprefix("laser-")
    if key == "node":
        return "laserio:lasernode", PACKAGE + "LaserNodeScreen", 61
    if key == "filter_mod":
        key = "filter_basic"
    editor = "".join(word.title() if word != "nbt" else "NBT" for word in key.split("_"))
    slots = {"card_energy": 37 if mc == "1.20.1" else 36, "card_redstone": 36, "card_holder": 51,
             "filter_nbt": 37, "filter_tag": 37, "filter_basic": 51, "filter_count": 51}.get(key, 53)
    return "laserio:" + key.replace("_", ""), PACKAGE + editor + "Screen", slots


def stage(version, game):
    if version == "1.20.1":
        source, runtime, files = "forge", "47.4.0", [FORGE]
        expected = {"laserio": "1.6.8"}
    else:
        ten = version == "1.21.1"
        source = "atm10" if ten else "atm11"
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        by_project = {entry["project"]: entry for entry in lock["files"]}
        files = [by_project[626839]]
        expected = {"laserio": "1.9.11" if ten else "1.10.2"}
        if ten:
            files.append(by_project[268560])
            expected["mekanism"] = "10.7.19"
    for entry in files:
        pack.download(entry, game)
    return runtime, expected, {"source": source, "files": files}
