"""Open each published satchel by hand and the storage bag from the belt."""

from .occultism import PROFILES, stage

_STORAGE = "com.klikli_dev.occultism.client.gui.satchel.SatchelScreen"
_RITUAL = "com.klikli_dev.occultism.client.gui.satchel.RitualSatchelScreen"
STORAGE = dict.fromkeys(("satchel-storage", "satchel-offhand", "satchel-worn"), _STORAGE)
SCREENS = {**STORAGE,
           **dict.fromkeys(("satchel-t1", "satchel-t2"), _RITUAL),
           "satchel-ender": "net.minecraft.client.gui.screens.inventory.ContainerScreen"}
MENUS = {**dict.fromkeys(("satchel-storage", "satchel-offhand", "satchel-worn"), ("occultism:satchel", None)),
         "satchel-t1": ("occultism:ritual_satchel_t1", 72), "satchel-t2": ("occultism:ritual_satchel_t2", 72),
         "satchel-ender": ("minecraft:generic_9x3", 63)}
TABLETS = dict.fromkeys(("satchel-tablet", "satchel-tablet-offhand"),
                        "com.klikli_dev.occultism.client.gui.tablet.TeleportTabletScreen")


def menu(label, version):
    if label in TABLETS and version.startswith("26."):
        return "occultism:teleport_tablet", 45
    name, count = MENUS[label]
    return name, count or (155 if version.startswith("26.") else 153)


FRAMES = CHECKS = ()


def screens(version):
    if version == "1.20.1":
        return dict.fromkeys(STORAGE, "com.klikli_dev.occultism.client.gui.storage.SatchelScreen")
    return {**SCREENS, **TABLETS} if version.startswith("26.") else SCREENS


def coverage(version):
    names = screens(version)
    checks = {label + "-" + check for label in names for check in ("route", "authority", "released")}
    checks.update(label + "-source" for label in names if label != "satchel-ender")
    checks.update(label + "-separate" for label in names if label not in
                  ("satchel-offhand", "satchel-worn", "satchel-tablet-offhand"))
    checks.add("satchel-worn-replaced")
    checks.update(label + "-reject" for label in ("satchel-t1", "satchel-t2", "satchel-tablet") if label in names)
    return set(names), checks
