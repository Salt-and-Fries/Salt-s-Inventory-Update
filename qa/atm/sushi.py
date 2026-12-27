"""Sushi Go Crafting shares Titanium's addon menu on all three target releases."""
from . import drawers, pack

PROJECT = 452500
MOD = "sushigocrafting"
PROFILES = ("1.20.1", "1.21.1", "26.1.2")
BLOCKS = {"sushi-" + name: MOD + ":" + name for name in ("cooler_box", "fermentation_barrel", "rice_cooker", "roller")}
FRAMES = {f"sushi-roller-food-{index}": "sushi-roller" for index in range(6)}
for machine, stages in {
        "cooler_box": ("reject", "combined", "stored"),
        "fermentation_barrel": ("filled", "drain-denied", "brewing", "fermented", "stored", "topped",
                                "overflow-denied", "unchanged"),
        "rice_cooker": ("filled", "cooking", "cooked", "stored"),
        "roller": ("onigiri", "increase", "decrease", "weighted", "reopened", "crafted"),
}.items():
    FRAMES.update({f"sushi-{machine}-{stage}": f"sushi-{machine}" for stage in stages})


def frames(version):
    if version != "26.1.2":
        return FRAMES
    return FRAMES | {"sushi-fermentation_barrel-combined": "sushi-fermentation_barrel"} | {
        owner + "-reloaded": owner for owner in BLOCKS if owner != "sushi-cooler_box"}


def unpaid_frames(version):
    # 4.0.19 returns a stack snapshot. Unmodified Sushi leaves its consumed
    # count in the snapshot, so record the persisted discrepancy explicitly.
    names = frames(version)
    return {name + "-unpaid" if name.endswith(("-fermented", "-cooked", "-crafted", "-reloaded",
                                                "barrel-combined")) else name: owner
            for name, owner in names.items()}


def reference_frames(version):
    if version != "26.1.2":
        return FRAMES
    names = unpaid_frames(version)
    return names | {name + "-rejected": owner for name, owner in names.items()
                    if name.endswith(("-filled", "-topped"))}


FORGE = {"project": PROJECT, "file": 5638169, "path": "mods/sushigocrafting-1.20.1-0.5.3.jar", "size": 707425,
         "sha512": "74e84e64630d3005240ac8c4914970b6088e13833014a6a5d003ee2e4e4e212f"
                   "7b73378981ab1a44dd069c74e56709d5e25200f783969804d93a9899cee056de"}
BETA = {"project": PROJECT, "file": 9342143, "path": "mods/sushigocrafting-26.1.2-0.6.7.jar", "size": 746024,
        "sha512": "33c17fd13551d904b1e3a9cd04d600faacaa26f0b04f7adfe645cb1621a2564c"
                  "ea0ad6490989a5dcd30e780d2959bfe79652d53baae370eccbd3239aaff68771"}


def stage(version, game):
    if version == "1.20.1":
        files = [drawers.FORGE_TITANIUM, FORGE]
        runtime = "47.4.0"
        expected = {"titanium": "3.8.37", MOD: "0.5.3"}
    else:
        ten = version == "1.21.1"
        lock = pack.read_lock("atm10" if ten else "atm11")
        pins = {pin["project"]: pin for pin in lock["files"]}
        files = [pins[287342], pins[PROJECT] if ten else BETA]
        runtime = lock["neoforge"]
        expected = {"titanium": "4.0.57" if ten else "4.0.19", MOD: "0.6.7"}
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"files": files}


class Unpaid:
    """Same hosted screens, with the server-side accounting correction explicitly disabled."""

    PROFILES = ("26.1.2",)
    stage = staticmethod(stage)
