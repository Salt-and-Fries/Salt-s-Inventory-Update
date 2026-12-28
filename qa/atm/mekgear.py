"""Paxel repairs, mimicked cover crafting and the add-on module in the publisher's tweaker."""
from . import catalogfiles, fabric, forge, jeitabs, pack

PROFILES = ("1.20.1", "1.21.1")
TABS = {"tabs-paxel", "tabs-repair"}
COVER = {"cover-empty", "cover-stone", "cover-crafted"}
MODULE = {"gravity-modules", "gravity-options", "gravity-fixed", "gravity-restored"}
FRAMES = TABS | {label + "-tip" for label in TABS} | COVER | MODULE
CHECKS = {"tabs-close", "cover-server", "gravity-options", "gravity-close", "gravity-binding", "gravity-menu",
          "gravity-fixed-server", "gravity-restored-server", "gravity-preserved"} | {
    label + suffix for label in TABS for suffix in ("-recipe", "-clearance", "-server")}

# Tools requires this exact version. ATM10 has the previous pair.
MEKANISM = (268560, 10477457, "Mekanism-1.21.1-10.7.20.86.jar", 12206554,
            "713b88099d6bf6cf2c0c6d49a13583b0cb4519b43ccb2d7df448e14029ea3e1e"
            "06731402e3e3cc7b383c8566fbee8b4bfaae2b8cb0c59c458f414f191a8cb143")


def stage(mc, game, pack_build=False):
    classic = mc == "1.20.1"
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, (268560, 268567) if pack_build else ())
    mod = "gravitationalmodulatingunittweaks" if classic else "gmut"
    projects = {"gravitational-modulating-additional-unit": mod, "mekanism-covers": "mekanismcovers"}
    if not pack_build:
        projects["mekanism-tools"] = "mekanismtools"
        project, file, name, size, sha = forge.MEKANISM if classic else MEKANISM
        pin = dict(project=project, file=file, path="mods/" + name, size=size, sha512=sha)
        pack.download(pin, game)
        if classic:
            receipt["artifacts"].extend(forge.artifacts(game, [pin]))
        else:
            receipt["files"].append(pin)
    expected["mekanism"] = expected["mekanismtools"] = (
        "10.4.16" if classic else "10.7.19" if pack_build else "10.7.20")
    expected[mod] = "3.5" if classic else "6.4"
    expected["mekanismcovers"] = "1.3-BETA+1.20" if classic else "1.3-BETA+1.21"
    pins = catalogfiles.inputs(mc, "forge" if classic else "neoforge", projects, {}, ("Native", "Shared"))
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in pins)
    return runtime, expected, receipt


class Pack:
    PROFILES = ("1.21.1",)
    CHECKS = CHECKS
    FRAMES = FRAMES

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, pack_build=True)
