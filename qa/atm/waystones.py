"""Original pack pins and matching Waystones releases for the isolated launcher checks."""
import json
from pathlib import Path

from . import fabric, kitchen, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
SHOGI = ("shogi-set", "shogi-add", "shogi-reset")
SHOGI_FRAMES = {label + suffix for label in SHOGI for suffix in ("-query", "-feedback")}
EDITOR = {
    "shogi-search": "net.blay09.mods.balm.client.platform.config.screen.BalmConfigScreen",
    "shogi-list": "net.blay09.mods.balm.client.platform.config.screen.list.BalmConfigListEditorScreen",
    **dict.fromkeys(("shogi-suggest", "shogi-parameters", "shogi-reopen"),
                    "net.blay09.mods.waystones.client.config.WarpRequirementRuleEditScreen"),
}
EDITOR_CHECKS = set(EDITOR) | {"shogi-" + step for step in ("config", "rule", "complete", "cancel", "return", "back", "close")}
MOD_LIST = {
    "balm-pause": "net.minecraft.client.gui.screens.PauseScreen",
    **dict.fromkeys(("balm-mods", "balm-search"), "net.blay09.mods.balm.fabric.client.internal.config.FabricModListScreen"),
    "balm-settings": EDITOR["shogi-search"],
}
PACKS = {
    "1.21.1": ("atm10", {"waystones": "21.1.48", "balm": "21.0.68"}),
    "26.1.2": ("atm11", {"waystones": "26.1.2.19", "balm": "26.1.2.16", "shogi": "26.1.2.12"}),
}


def files(mc, loader):
    # Balm has the same publisher and release pins as Cooking for Blockheads.
    balm, = (pin for pin in kitchen.PINS[mc][loader] if pin["filename"].startswith("balm-"))
    return [balm, *PINS[mc][loader]]


def journey_cost(mc):
    # A real paid warp and a short cooldown instead of five minutes on the runner.
    if mc == "1.20.1":
        return ("[xpCost]\nminimumBaseXpCost = 1.0\ninventoryButtonXpCostMultiplier = 1.0\n"
                "[cooldowns]\ninventoryButtonCooldown = 10\n")
    if mc.startswith("26."):
        return ('[rules]\nwarpRequirements = ["is_inventory_button -> $xp_points_cost = 3", '
                '"is_inventory_button -> cooldown_cost(\'inventory_button\', \'10s\')"]\n')
    return ('[teleports]\nwarpRequirements = ["[source_is_inventory_button] add_xp_cost(3)", '
            '"[source_is_inventory_button] add_cooldown(inventory_button, 10)"]\n')


def configure(mc, loader, game):
    # Full packs deliberately leave this off. Only change the disposable fixture.
    legacy = mc == "1.20.1"
    normal = "warpButton" if legacy else "inventoryButton"
    creative = "creativeWarpButton" if legacy else "creativeInventoryButton"
    # 21.1.48 and older treat lowercase "any" as a named destination.
    mode = "ANY" if mc in ("1.20.1", "1.21.1") else "any"
    # FML 12 registers Balm's common schema as LOCAL and uses that type in the filename.
    kind = "local" if (mc, loader) == ("26.3", "neoforge") else "common"
    config = game / f"config/waystones-{kind}.toml"
    config.parent.mkdir(parents=True, exist_ok=True)
    config.write_text(f'[inventoryButton]\ninventoryButton = "{mode}"\n{normal}X = 58\n{normal}Y = 60\n'
                      f'{creative}X = 82\n{creative}Y = 27\n' + journey_cost(mc), encoding="utf-8")
    return mode


def stage(mc, loader, destination):
    if mc in PACKS:
        source, expected = PACKS[mc]
        lock = pack.read_lock(source)
        pins = {f["path"]: f for f in lock["files"]}
        selection = [pins[f"mods/{mod}-neoforge-{mc}-{release}.jar"] for mod, release in expected.items()]
        for item in selection:
            pack.download(item, destination)
        return lock["neoforge"], expected, {"source": source, "files": selection}

    runtime = "47.4.0"
    if loader == "neoforge":
        target, = (t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == mc and t["loader"] == loader)
        runtime = target["qa_runtime"]["neoforge"]
    mods = destination / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    expected, artifacts = {}, []
    for pin in files(mc, loader):
        name = pin["filename"]
        mod, platform, version, release = name.removesuffix(".jar").split("-", 3)
        if (platform, version) != (loader, mc) or mod not in ("balm", "waystones", "shogi"):
            raise ValueError("Unexpected Waystones archive " + name)
        fabric.download(pin, mods / name)
        expected[mod] = release
        source = "curseforge" if pin.get("curseforge") else "maven.modrinth"
        artifacts.append({"coordinate": f"{source}:{pin['project_id']}:{pin['version_id']}",
                          "filename": name, "path": str(mods / name), "sha512": pin["sha512"]})
    return runtime, expected, {"source": "publisher", "artifacts": artifacts}

