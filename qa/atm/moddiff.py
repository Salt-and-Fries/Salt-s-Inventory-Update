"""Exercise the Crash Assistant chat surface without triggering the external reporter."""
from . import catalogfiles, fabric


PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
FRAMES = {"mod-diff-query", "mod-diff-feedback"}
CHECKS = FRAMES | {"mod-diff-open", "mod-diff-submit", "mod-diff-close"}


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"crash-assistant": "crash_assistant"}, {}, ("Native",))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    file, = inputs(mc, loader)
    version = "1.11.14" if mc in ("26.2", "26.3") else "1.11.12"
    return catalogfiles.runtime(mc, loader), {"crash_assistant": version}, {"artifacts": [fabric.artifact(file, game)]}
