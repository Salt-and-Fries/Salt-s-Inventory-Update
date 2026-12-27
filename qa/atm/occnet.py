"""Occultism terminal routes, expanded listings and independent reservations."""

from . import occultism, pack
from .occultism import PROFILES

ROOT = "com.klikli_dev.occultism.client.gui.storage."
ROUTES = {"occnet-controller": ("StorageControllerGui", "occultism:storage_controller"),
          "occnet-wormhole": ("StableWormholeGui", "occultism:stable_wormhole"),
          "occnet-remote": ("StorageRemoteGui", "occultism:storage_remote")}
FRAMES = set(ROUTES) | {label + "-withdrawn" for label in ROUTES} | {"occnet-jei", "occnet-filled", "occnet-controller-partial"}
CHECKS = {label + "-" + check for label in ROUTES for check in
          ("route", "inventory", "authority", "cursor", "extracted", "restored", "closed")}
CHECKS.update({"occnet-controller-partial-balance", "occnet-controller-full-cursor", "occnet-controller-full-balance"})
CHECKS.update({"occnet-wormhole-half", "occnet-wormhole-one", "occnet-wormhole-recombined"})
FRAMES.update({"occnet-filtered", "occnet-machines"})
CHECKS.update({"occnet-focus", "occnet-text", "occnet-filter", "occnet-refocus", "occnet-blur", "occnet-restored"})
CHECKS.update({"occnet-jei-target", "occnet-jei-server", "occnet-crafted", "occnet-conserved", "occnet-stale"})
CHECKS.update({"occnet-both-reserved", "occnet-direct-reserved", "occnet-both-restored", "occnet-proxy-reserved",
               "occnet-toggle-released", "occnet-before-quit", "occnet-disconnected", "occnet-reconnected",
               "occnet-reservations-released"})


def coverage(version):
    frames = {"occnet-listed", "occnet-tail"}
    checks = {"occnet-list-scroll", "occnet-tail-server", "occnet-list-store"}
    if version != "1.20.1":
        frames.add("occnet-rows")
    if version in occultism.IN_PACK:
        frames.update({"occnet-order", "occnet-order-return"})
        checks.update({"occnet-order-before", "occnet-order-sent", "occnet-order-once"})
    return frames, checks


def stage(version, game):
    loader, expected, evidence = occultism.stage(version, game)
    if version == "1.21.1":
        lock = pack.read_lock(occultism.IN_PACK[version])
        for project in (238222, 1689768):
            entry, = [pin for pin in lock["files"] if pin["project"] == project]
            pack.download(entry, game)
            evidence["files"].append(entry)
        expected.update(jei="19.76.1.484", mezz_config="0.7.5")
    return loader, expected, evidence
