"""Run the original fluid, cutting board and circuit printing recipes through Ars converters."""
from . import ae2, ars, catalogfiles, fabric, jeitabs

PROFILES = tuple(ars.PROFILES)
FRAMES = set()
CHECKS = {"tabs-close"}


def views(mc):
    pages = ("sourcelink",) if mc == "1.20.1" else ("sourcelink", "cutting", "flatten", "elemancy")
    return {"tabs-" + page + suffix for page in pages for suffix in ("", "-tip")}


def checks(mc):
    return {page + suffix for page in views(mc) if not page.endswith("-tip")
            for suffix in ("-recipe", "-clearance", "-server")}


def stage(mc, game):
    classic = mc == "1.20.1"
    projects = {"starbunclemania": "starbunclemania"}
    extra = () if classic else (1023517, 398521, 223794, 1173950, 561470)
    runtime, expected, receipt = ars.library(mc, game, extra=extra)
    _, browser, plugins = jeitabs.browser_inputs(mc, game)
    expected.update(browser)
    receipt["artifacts"].extend(plugins["artifacts"])
    receipt["files"].extend(plugins.get("files", []))
    expected["starbunclemania"] = "1.20.1-1.2.3.0" if classic else "1.5.9"
    if not classic:
        projects["ars-elemancy"] = "ars_elemancy"
        expected.update(ars_elemancy="1.18.3", sauce="0.0.78.121")
        projects["ars-unification"] = "ars_unification"
        pins = ae2.PINS[mc][1]
        expected.update(ars_unification="1.2.23", farmersdelight="1.3.4", not_enough_glyphs="4.6.4",
                        ars_elemental="0.7.12.4", ae2=pins["ae2"], guideme=pins["guideme"])
    inputs = catalogfiles.inputs(mc, "forge" if classic else "neoforge", projects, {})
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in inputs)
    return runtime, expected, receipt
