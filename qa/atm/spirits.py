"""Occultism spirit menus opened with the owner's empty hand."""

from .occultism import PROFILES, stage

ROOT = "com.klikli_dev.occultism.client.gui.spirit."
SCREENS = {"spirits-foliot": ROOT + "SpiritGui", "spirits-transporter": ROOT + "SpiritTransporterGui"}
FRAMES = set(SCREENS) | {"spirits-timed"}
CHECKS = {label + "-" + action for label in FRAMES for action in ("route", "stock", "authority", "closed")}


FRAMES.add("spirits-filtered")
CHECKS.update({"spirits-filter-rule", "spirits-filter-server", "spirits-filter-return"})


def guides(version):
    expected = {"occult-calling": ROOT + "BookOfCallingGui", "occult-machine": ROOT + "BookOfCallingManagedMachineGui",
                "occult-dictionary": "com.klikli_dev.modonomicon.client.gui.book.node.BookParentNodeScreen",
                "occult-intro": "com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryDoublePageScreen"}
    if version == "1.20.1":
        expected["occult-dictionary"] = "com.klikli_dev.modonomicon.client.gui.book.BookOverviewScreen"
        expected["occult-intro"] = "com.klikli_dev.modonomicon.client.gui.book.BookContentScreen"
    if version.startswith("26."):
        expected["occult-familiar"] = "com.klikli_dev.occultism.client.gui.tablet.FamiliarTabletScreen"
    return expected


def menu(label, version):
    if label == "spirits-foliot":
        return "occultism:spirit", 37
    return "occultism:spirit_transporter", 38 if version.startswith("26.") else 51
