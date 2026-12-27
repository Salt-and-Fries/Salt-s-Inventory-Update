"""Opt into Ender IO's NIARD feature only in this disposable world."""
from . import enderio

PROFILES = enderio.PROFILES
BLOCKS = {"eio-niard": "enderio:niard"}
FRAMES = {"eio-niard-" + action for action in ("show", "smaller", "larger", "hide")}
CHECKS = {"eio-niard-menu-type"} | {frame + suffix for frame in FRAMES for suffix in ("-hit", "-server")}


def stage(version, game):
    runtime, expected, receipt = enderio.stage(version, game)
    return runtime, expected, {**receipt, "blocks": BLOCKS, "features": ["enderio:niard"]}
