"""Exercise ExperienceLib's custom ingredient independently of its fluid and bucket."""
from . import catalogfiles, fabric, jeitabs

PROFILES = ("1.21.1", "26.1.2")
FRAMES = {"xp-result", "xp-hover", "xp-reset"}
CHECKS = FRAMES | {"xp-tab-selected", "xp-owner-once", "xp-miss", "xp-return", "xp-close", "xp-server"}


def stage(mc, game):
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game)
    expected["experiencelib"] = "1.2.1" if mc == "1.21.1" else "2.1.1-build-29"
    pin, = catalogfiles.inputs(mc, "neoforge", {"experiencelib": "experiencelib"}, {})
    receipt["artifacts"].append(fabric.artifact(pin, game))
    return runtime, expected, receipt
