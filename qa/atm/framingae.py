"""AE2 replaces the ordinary saw screen and changes its slot list."""
from . import framing

PROFILES = framing.PROFILES
BLOCKS = {"fb-encoder": framing.BLOCKS["fb-saw"]}
FRAMES = set(BLOCKS)
STATES = {"fb-pattern", "fb-craft"}
CHECKS = framing.checks(FRAMES) | {label + "-authority" for label in STATES}
CHECKS.update({"fb-encoder-initial", "fb-pattern-arrow", "fb-craft-arrow"})
FRAMES.update(STATES)


def stage(version, game):
    return framing.stage(version, game, encoder=True)
