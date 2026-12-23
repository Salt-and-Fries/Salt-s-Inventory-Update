"""One real Occultism storage controller reused through all three opening routes."""

from .occultism import PROFILES, stage

ROOT = "com.klikli_dev.occultism.client.gui.storage."
ROUTES = {"occnet-controller": ("StorageControllerGui", "occultism:storage_controller"),
          "occnet-wormhole": ("StableWormholeGui", "occultism:stable_wormhole"),
          "occnet-remote": ("StorageRemoteGui", "occultism:storage_remote")}
FRAMES = set(ROUTES) | {label + "-withdrawn" for label in ROUTES}
CHECKS = {label + "-" + check for label in ROUTES for check in
          ("route", "inventory", "authority", "cursor", "extracted", "restored", "closed")}
