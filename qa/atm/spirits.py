"""Occultism spirit menus opened with the owner's empty hand."""

from .occultism import PROFILES, stage

ROOT = "com.klikli_dev.occultism.client.gui.spirit."
SCREENS = {"spirits-foliot": ROOT + "SpiritGui", "spirits-transporter": ROOT + "SpiritTransporterGui"}
FRAMES = set(SCREENS)
CHECKS = {label + "-" + action for label in SCREENS for action in ("route", "stock", "authority", "closed")}


def menu(label, version):
    if label == "spirits-foliot":
        return "occultism:spirit", 37
    return "occultism:spirit_transporter", 38 if version.startswith("26.") else 51
