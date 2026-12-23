"""Separately exercise the Titam Library release published after the ATM11 lock."""
from . import arsenal

PROFILES = ("26.1.2",)
BLOCKS, FRAMES, CHECKS = arsenal.BLOCKS, arsenal.FRAMES, arsenal.CHECKS


def stage(version, game):
    return arsenal.stage(version, game, update=True)
