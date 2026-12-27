"""AE2 replaces the ordinary saw screen and changes its slot list."""
from . import framing

PROFILES = framing.PACKS
BLOCKS = {"fb-encoder": framing.BLOCKS["fb-saw"]}
FRAMES = set(BLOCKS)
STATES = {"fb-pattern", "fb-craft"}
CHECKS = framing.checks(FRAMES) | {label + "-authority" for label in STATES}
CHECKS.update({"fb-encoder-initial", "fb-pattern-arrow", "fb-craft-arrow"})
STATES.update("fb-encode-" + stage for stage in ("scroll", "search", "restore", "load", "encode"))
CHECKS.update("fb-encode-" + stage + "-authority" for stage in
              ("scroll", "search", "select", "pick", "mark", "restore", "deny", "blank", "load", "encode", "take"))
FRAMES.update(STATES)


def stage(version, game):
    return framing.stage(version, game, encoder=True)
