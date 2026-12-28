"""The nine JEI multiblock categories with Mekanism and Generators present."""
from . import catalogfiles, fabric, forge, jeitabs, mekanism, pack

PROFILES = ("1.20.1", "1.21.1")
PAGES = {"tabs-" + name for name in ("tank", "matrix", "boiler", "evaporation", "sps", "lasers",
                                     "turbine", "fission", "fusion")}
PREVIEW = {"plan-preview", "plan-block", "plan-rotate", "plan-layer", "plan-reset", "plan-home"}
WIDGETS = {"plan-results", "plan-wide", "plan-restored"}
FRAMES = PAGES | WIDGETS | PREVIEW
CHECKS = {"tabs-close", "plan-costs", "plan-return"} | WIDGETS | PREVIEW | {
    page + suffix for page in PAGES for suffix in ("-recipe", "-clearance", "-server")}


def stage(mc, game):
    classic = mc == "1.20.1"
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, () if classic else (268560, 268566))
    if classic:
        # Just Enough Mekanism Multiblocks 4.27 requires Forge 47.4.6 or newer.
        runtime = "47.4.29"
        pins = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=sha)
                for project, file, name, size, sha in (forge.MEKANISM, mekanism.FORGE_GENERATORS)]
        for pin in pins:
            pack.download(pin, game)
        receipt["artifacts"].extend(forge.artifacts(game, pins))
    pin, = catalogfiles.inputs(mc, "forge" if classic else "neoforge",
                               {"just-enough-mekanism-multiblocks": "jei_mekanism_multiblocks"}, {})
    receipt["artifacts"].append(fabric.artifact(pin, game))
    expected["mekanism"] = expected["mekanismgenerators"] = "10.4.16" if classic else "10.7.19"
    expected["jei_mekanism_multiblocks"] = "4.27" if classic else "7.23"
    return runtime, expected, receipt
