"""Opened by actual hand use and the equipped-bag key in both pack releases."""

from .occultism import PROFILES, stage

_STORAGE = "com.klikli_dev.occultism.client.gui.satchel.SatchelScreen"
_RITUAL = "com.klikli_dev.occultism.client.gui.satchel.RitualSatchelScreen"
SCREENS = {**dict.fromkeys(("satchel-storage", "satchel-offhand", "satchel-worn"), _STORAGE),
           **dict.fromkeys(("satchel-t1", "satchel-t2"), _RITUAL),
           "satchel-ender": "net.minecraft.client.gui.screens.inventory.ContainerScreen"}
MENUS = {**dict.fromkeys(("satchel-storage", "satchel-offhand", "satchel-worn"), ("occultism:satchel", None)),
         "satchel-t1": ("occultism:ritual_satchel_t1", 72), "satchel-t2": ("occultism:ritual_satchel_t2", 72),
         "satchel-ender": ("minecraft:generic_9x3", 63)}
TABLETS = dict.fromkeys(("satchel-tablet", "satchel-tablet-offhand"),
                        "com.klikli_dev.occultism.client.gui.tablet.TeleportTabletScreen")
TABLET_CHECKS = {label + "-" + check for label in TABLETS for check in ("route", "authority", "source", "released")}
TABLET_CHECKS.update({"satchel-tablet-reject", "satchel-tablet-separate"})


def menu(label, version):
    if label in TABLETS and version.startswith("26."):
        return "occultism:teleport_tablet", 45
    name, count = MENUS[label]
    return name, count or (153 if version == "1.21.1" else 155)


FRAMES = set(SCREENS)
CHECKS = {label + "-" + check for label in SCREENS for check in ("route", "authority", "released")}
CHECKS.update(label + "-source" for label in SCREENS if label != "satchel-ender")
CHECKS.update({"satchel-t1-reject", "satchel-t2-reject", "satchel-worn-replaced"})
CHECKS.update(f"satchel-{name}-separate" for name in ("storage", "t1", "t2", "ender"))
