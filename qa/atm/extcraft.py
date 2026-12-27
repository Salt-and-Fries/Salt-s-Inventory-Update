"""Extended Crafting's fifteen menus, including the eight Crafting Tweaks table providers."""
from . import craftingtweaks, forge, mystical, pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
MOD = "extendedcrafting"
PACKAGE = "com.blakebr0.extendedcrafting.client.screen."
TIERS = ("basic", "advanced", "elite", "ultimate")
MACHINES = ("crafting_core", "compressor", "ender_crafter", "auto_ender_crafter", "flux_alternator",
            "flux_crafter", "auto_flux_crafter")
TABLES = tuple(tier + suffix for suffix in ("_table", "_auto_table") for tier in TIERS)
BLOCKS = {"ec-" + name: MOD + ":" + name for name in TABLES + MACHINES}
SLOTS = {"ec-" + tier + suffix: 36 + size * size + outputs
         for tier, size in zip(TIERS, (3, 5, 7, 9))
         for suffix, outputs in (("_table", 1), ("_auto_table", 2))}
SLOTS.update({"ec-" + name: 46 for name in MACHINES if name.endswith("_crafter")})
SLOTS.update({"ec-crafting_core": 36, "ec-flux_alternator": 36, "ec-compressor": 39})
ACTIONS = {"ec-crystaltine": "ec-elite_table", "ec-material": "ec-compressor", "ec-material-result": "ec-compressor",
           **dict.fromkeys(("ec-hints", "ec-tags", "ec-data"), "ec-basic_table"),
           **dict.fromkeys(("ec-powered", "ec-processing", "ec-powered-result"), "ec-ultimate_auto_table")}
FRAMES = set(BLOCKS) | set(ACTIONS)
CHECKS = {name + "-" + suffix for name in BLOCKS
          for suffix in ("menu-type", "slot-count", "api-definition", "captured-session", "session-closed", "inventory")}

CHECKS.update({"ec-pause", "ec-crystaltine-server", "ec-powered-server", "ec-material-server"})
CHECKS.update({"ec-craft", "ec-running", "ec-limit", "ec-memory-save", "ec-memory-select", "ec-memory-clear"})
CHECKS.update({"ec-hints-visible", "ec-tags-visible", "ec-data-visible", "ec-alt-camera"})
CHECKS.update(f"ec-{name}-{action}-server" for name in TABLES for action in ("balance", "rotate", "clear"))

STANDALONE = {
    "1.20.1": {"project": 268387, "file": 6880322, "path": "mods/ExtendedCrafting-1.20.1-6.0.10.jar",
               "size": 657943, "sha512": "850d2be87962541567f06a59f28839287418012d6d993afda22dbafa9cc04c29"
                                        "3bce25f1071102db292fa2ebd42f3cfc1e4f97256e8018305c4ef2cdd9f7427c"},
    "1.21.1": {"project": 268387, "file": 8796905, "path": "mods/ExtendedCrafting-1.21.1-7.0.9.jar",
               "size": 670886, "sha512": "643a123df03d9a6cd597dce657b41914618093db8cf854b23c7d890434f41081"
                                        "380a2a675bde82943303d8114cb902e25f80d4eed267e15d74822e24ad15d196"},
}


def screen(block):
    return PACKAGE + block.split(":")[1].title().replace("_", "") + "Screen"


def stage(version, game):
    if version == "1.20.1":
        runtime, library, release = "47.4.0", "7.0.16", "6.0.10"
        files = [next(p for p in mystical.FORGE if p["project"] == 272335), STANDALONE[version]]
    else:
        ten = version == "1.21.1"
        lock = pack.read_lock("atm10" if ten else "atm11")
        runtime = lock["neoforge"]
        pins = {entry["project"]: entry for entry in lock["files"]}
        library, release = ("8.0.16", "7.0.9") if ten else ("9.0.8", "8.0.3")
        files = [pins[272335], STANDALONE[version] if ten else pins[268387]]
    for entry in files:
        pack.download(entry, game)
    tweak_runtime, expected, tweaks = craftingtweaks.stage(version, game)
    if runtime != tweak_runtime:
        raise ValueError("Extended Crafting and Crafting Tweaks require different runtimes")
    expected.update({"cucumber": library, MOD: release})
    receipt = {"files": files + tweaks.get("files", [])}
    if "artifacts" in tweaks:
        receipt["artifacts"] = forge.artifacts(game, files) + tweaks["artifacts"]
    return runtime, expected, receipt
