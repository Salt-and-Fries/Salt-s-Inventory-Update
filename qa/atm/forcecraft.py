"""ForceCraft's two menu generations on the four published SIU targets."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2", "26.3")
ROOT = "com.mrbysco.forcecraft.client."
PINS = {
    "1.20.1": ("47.4.0", "4.2.5", 6107740, "forcecraft-1.20.1-4.2.5.jar", 2166862,
               "3c5cfcc7b9e44b85dcff0b583b394b63006818583ec8ee17cfb7fa1068a2a7e2"
               "404531bd29b1e46deea091e75039c3384d7620e83154065e136db1a9bf5113ee"),
    "1.21.1": ("21.1.268", "6.2.9", 10171053, "forcecraft-1.21.1-6.2.9.jar", 2114361,
               "215be246547cc466c60fca45e27c42de05e47a929407148c6a0279432bd3732d"
               "f85d6b59d74e27073b7f1199c362070a5c9566fcab73c1cc160891d27b58b5df"),
    "26.3": ("26.3.0.119", "9.0.1", 9979180, "ForceCraft-26.3-9.0.1.jar", 2257532,
             "b95e4c3030c8e9ea206c8d93596d3e3c24f20ef2016eb7e6312f61c5881aa63d"
             "78c2ec6b9da13e3e49daf4e16bf45b5ce5c298b6ec4230491752a50ab4085cdf"),
}


def blocks(version):
    return {"fc-infuser": "forcecraft:" + ("force_infuser" if version.startswith("26.") else "infuser"),
            "fc-engine": "forcecraft:force_engine", "fc-furnace": "forcecraft:force_furnace"}


def items(version):
    paths = ["force_pack", "force_belt"]
    paths += ["force_rod"] if version.startswith("26.") else ["item_card", "spoils_bag"]
    return {"fc-held-" + name: "forcecraft:" + name for name in paths}


def interactions(version):
    loaded = {label + "-loaded": label for label, item in items(version).items()
              if item in ("forcecraft:force_pack", "forcecraft:force_belt", "forcecraft:item_card")}
    loaded.update({"fc-furnace-active": "fc-furnace", "fc-engine-active": "fc-engine",
                   "fc-smelted": "fc-furnace", "fc-full-loaded": "fc-held-force_pack"})
    if version.startswith("26."):
        loaded.update({"fc-infuser-guide": "fc-infuser", "fc-infuser-guide-entry": "fc-infuser"})
        loaded.update(dict.fromkeys(("fc-book", "fc-placed", "fc-smooth"), "fc-furnace"))
    return loaded


def editors(version):
    modern = version.startswith("26.")
    rename = ROOT + ("screen" if modern else "gui") + ".pack.RenameAndRecolorScreen"
    return {label + action: (item, ROOT + "screen.ChangeEnderPosScreen" if item == "forcecraft:force_rod" else rename)
            for label, item in items(version).items()
            if item in ("forcecraft:force_pack", "forcecraft:force_belt", "forcecraft:force_rod")
            for action in ("-edit", "-cancel")}


def menu(subject):
    return {"forcecraft:force_infuser": "forcecraft:infuser",
            "forcecraft:force_rod": "forcecraft:force"}.get(subject, subject)


def screen(subject, version):
    kind = menu(subject).split(":")[1]
    part = {"spoils_bag": "spoils"}.get(kind, kind.split("_")[-1])
    if version.startswith("26."):
        folder = "screen." + (part + "." if part in ("pack", "belt") else "")
    else:
        folder = "gui." + part + "."
    return ROOT + folder + kind.title().replace("_", "") + "Screen"


def stage(version, game):
    if version == "26.1.2":
        lock = pack.read_lock("atm11")
        runtime, release = lock["neoforge"], "7.0.9"
        # Preserve the shipped ReDarted pack and Minecraft's normal activation policy.
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[454802], pins[1757029]]
    else:
        runtime, release, number, filename, size, digest = PINS[version]
        files = [{"project": 454802, "file": number, "path": "mods/" + filename, "size": size, "sha512": digest}]
    expected = {"forcecraft": release}
    if version == "1.21.1":
        files.append(next(entry for entry in pack.read_lock("atm10")["files"] if entry["project"] == 306770))
        expected["patchouli"] = "1.21.1-93-NEOFORGE"
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"files": files}
