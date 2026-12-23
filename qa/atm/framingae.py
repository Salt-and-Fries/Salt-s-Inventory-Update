"""AE2 replaces the ordinary saw screen and changes its slot list."""
from . import framing

PROFILES = framing.PROFILES
BLOCKS = {"fb-encoder": framing.BLOCKS["fb-saw"]}
FRAMES = set(BLOCKS)
CHECKS = framing.checks(FRAMES)


def stage(version, game):
    return framing.stage(version, game, encoder=True)
