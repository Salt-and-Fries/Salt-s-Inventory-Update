"""Scripted inventory and temporary selector APIs use different menu types."""
from . import catalogfiles, forge, fts, kubejs, pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
BUTTONS = {"script-buttons", "script-choose-0", "script-choose-1"}
INVENTORY = {"script-stock", "script-tip", "script-transfer", "script-reopen"}
REPORT = {"script-errors", "script-warnings"}
FRAMES = BUTTONS | INVENTORY | REPORT
CHECKS = FRAMES | {"script-close", "script-store", "script-exit", "script-done", "script-report-close"}


def fabric_pins(mc):
    files = catalogfiles.inputs(mc, "fabric", {"kubejs": "kubejs"}, {})
    arch, = [pin for pin in fts.pins(mc + "-fabric") if pin["project"] == 419699]
    files.append(dict(project_id="419699", version_id=str(arch["file"]), filename=arch["path"].removeprefix("mods/"),
                      mod="architectury", curseforge=True, sha512=arch["sha512"], size=arch["size"]))
    files.append(dict(project_id="416294", version_id="6186969", filename="rhino-fabric-2001.2.3-build.10.jar",
                      mod="rhino", curseforge=True, size=1743587,
                      sha512="5f43ca1a3d8b1e287fe177a324e8a3768235b1a07c4f0a05a87d3fe2285e0ec9"
                             "a87a093b714e17a30100fe48f84f4edc32adcaa51d1f9aede1c3d89621a3cb8d"))
    return files


def stage(mc, game):
    expected = {}
    inputs = kubejs.runtime(mc, expected)
    for pin in inputs:
        pack.download(pin, game)
    if mc == "1.20.1":
        return "47.4.0", expected, {"artifacts": forge.artifacts(game, inputs)}
    runtime = pack.read_lock("atm11")["neoforge"] if mc == "26.1.2" else catalogfiles.runtime(mc, "neoforge")
    return runtime, expected, {"files": inputs}


class Cells:
    PROFILES = ("26.1.2",)
    FRAMES = FRAMES
    CHECKS = CHECKS
    stage = staticmethod(stage)


class Groovy:
    PROFILES = ("26.1.2",)
    FRAMES = FRAMES | {"script-typings"}
    CHECKS = CHECKS | {"script-typings", "script-typings-close"}

    @staticmethod
    def stage(mc, game):
        lock = pack.read_lock("atm11")
        inputs = [pin for pin in lock["files"] if pin["project"] in (1637623, 1745965)]
        for pin in inputs:
            pack.download(pin, game)
        return lock["neoforge"], {"kubegroovy": "1.0.4+26.1.2-neoforge",
                                  "betteradvancedtooltips": "2601.1.0-build.11"}, {"files": inputs}


def original(scenario, frames):
    groovy = scenario == "groovymenus"
    namespace, screen = (("kubegroovy", "dev.uncandango.kubegroovy.gui.KubeGroovyScreen") if groovy
                         else ("kubejs", "dev.latvian.mods.kubejs.gui.KubeJSScreen"))
    for label in BUTTONS | INVENTORY:
        frame = frames[label]
        expected = ("minecraft:generic_9x1", 45) if label in BUTTONS else (namespace + ":menu", 63)
        if (frame["menu"], frame["slots"]) != expected:
            raise RuntimeError("Wrong script menu for " + label)
    return {**dict.fromkeys(BUTTONS, "net.minecraft.client.gui.screens.inventory.ContainerScreen"),
            **dict.fromkeys(INVENTORY, screen),
            **dict.fromkeys(REPORT, screen.replace(".gui.", ".client.").replace("Screen", "ErrorScreen")),
            **({"script-typings": "dev.uncandango.kubegroovy.client.GenerateTypingsScreen"} if groovy else {})}
