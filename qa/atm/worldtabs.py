"""Paired JEI modifier and world recipes using stock data or isolated legacy samples."""
from . import catalogfiles, fabric, jeitabs

PROFILES = ("1.21.1", "26.1.2")
FRAMES = {"tabs-spawner", "tabs-spawner-tip"}
CHECKS = {"tabs-close", "tabs-spawner-recipe", "tabs-spawner-clearance", "tabs-spawner-server"}
LEGACY = ("convert", "interact", "immersion", "liquid", "lightning", "transmute", "grind", "entity")


def views(mc):
    return {"tabs-" + name + suffix for name in (LEGACY if mc == "1.21.1" else ("mud",))
            for suffix in ("", "-tip")}


def checks(mc):
    return {page + suffix for page in views(mc) if not page.endswith("-tip")
            for suffix in ("-recipe", "-clearance", "-server")}


def stage(mc, game):
    legacy = mc == "1.21.1"
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, (283644,))
    expected.update(placebo="9.9.4" if legacy else "10.0.2", apothic_spawners="1.4.0" if legacy else "2.0.1",
                    inworldrecipes="1.8.4" if legacy else "2.6.4")
    # Both releases link ChanceResult at startup without declaring BBL Core in their loader metadata.
    expected["bblcore"] = "1.3.22" if legacy else "12.6.12"
    pins = catalogfiles.inputs(mc, "neoforge", {"bbl-core": "bblcore", "apothic-spawners": "apothic_spawners",
                                                "in-world-recipes": "inworldrecipes"}, {})
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in pins)
    return runtime, expected, receipt
