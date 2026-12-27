"""The Wand Desk requires a separate world with Forbidden & Arcanus preview enabled."""

from . import fa

PROFILES = {mc: release for mc, release in fa.PROFILES.items() if mc.startswith("26.")}
BLOCKS = {"fa-research": fa.MOD + ":research_desk", "fa-wand": fa.MOD + ":wand_desk"}
FRAMES = {"fa-wand", "fa-edit_wand", "fa-edit_spells", "fa-parts", "fa-crafted", "fa-finished"}
CHECKS = {"fa-wand-" + s for s in ("menu-type", "layout", "captured-session", "session-closed")}
CHECKS.add("fa-research-no-menu")
CHECKS.update(name + "-server" for name in FRAMES - set(BLOCKS))


def stage(version, game):
    runtime, expected, receipt = fa.stage(version, game)
    receipt["features"] = ["forbidden_arcanus:preview"]
    return runtime, expected, receipt
