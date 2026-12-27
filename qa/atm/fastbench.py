"""Exercise the crafting and furnace outputs with the pack's recipe lookup patches."""

from . import forge, pack


PROFILES = {"1.20.1": "forge", "1.21.1": "atm10", "26.1.2": "atm11"}
PANES = ("fastbench-character", "fastbench-crafting", "fastbench-furnace")
FRAMES = {pane + suffix for pane in PANES for suffix in ("", "-restored")} | {"crafting-output", "furnace-output", "fastbench-character-output"}
CHECKS = {pane + "-" + check for pane in PANES for check in (
    "suppressed", "inert", "restored", "pixels", "opens", "closes", "reset",
)} | {"crafting-consumes-four-planks", "furnace-server-result", "fastbench-character-consumed"}
CHECKS.update("fastbench-crafting-" + phase + "-server" for phase in ("blocked", "split", "craft"))


def stage(version, game, *, recipe_patches=False):
    if version == "1.20.1":
        pins = [forge.PLACEBO, {
            "project": 288885, "file": 5101229, "path": "mods/FastWorkbench-1.20.1-8.0.4.jar", "size": 28188,
            "sha512": "c30dccece03fa9fa8de7bf0ec3b4988e7b2b0c214b5ab2142f13bcdced89c4ca"
                      "8509244b9767df0903d55776ae2ada29b483af8dec649339b3f0c687ea18df76"}]
        expected = {"fastbench": "8.0.4", "placebo": "8.6.3"}
        if recipe_patches:
            pins.append({
                "project": 475117, "file": 7527943, "path": "mods/FastSuite-1.20.1-5.1.2.jar", "size": 26600,
                "sha512": "5c41292a26c7a42ba462d92005afef0df80ce62714d3d47034be4a488c4632dc"
                          "bf41d647a7825980008bf3970a14dd3cf181063f511231a8d55c235be0db1729"})
        for pin in pins:
            pack.download(pin, game)
        receipt = {"files": pins}
        if recipe_patches:
            from . import fabric
            furnace = fabric.artifact({
                "project_id": "9X0318ev", "version_id": "EYjcGdw1", "filename": "FastFurnace-1.20.1-8.0.2.jar",
                "sha512": "4f11c4871ba88d10c07a295b84632e97ce417489c091c69873bc749dd1194741"
                          "3e907a55125e1529bd3a7a859dd8b8ba44857693fbbef74154ff14fb8d3d1c2e"}, game)
            receipt["artifacts"] = [*forge.artifacts(game, pins), furnace]
            expected.update(fastfurnace="8.0.2", fastsuite="5.1.2")
        return "47.4.0", expected, receipt
    lock = pack.read_lock(PROFILES[version])
    pins = {entry["project"]: entry for entry in lock["files"]}
    files = [pins[288885], pins[283644]]
    legacy = version == "1.21.1"
    expected = {"fastbench": "9.1.3" if legacy else "10.0.0", "placebo": "9.9.4" if legacy else "10.0.2"}
    if recipe_patches:
        files.extend((pins[299540], pins[475117]))
        expected.update(fastfurnace="9.0.1" if legacy else "10.0.0", fastsuite="6.0.7" if legacy else "7.0.0")
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
