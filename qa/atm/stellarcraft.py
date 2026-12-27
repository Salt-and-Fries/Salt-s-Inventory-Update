"""Stellaris vehicle cargo uses the same exact builds as the station suite."""
from .stellaris import PREFIX, PROFILES, stage

FRAMES = {"st-rocket", "st-rover", "st-lander"}


def checks(labels):
    return {label + suffix for label in labels for suffix in ("-route", "-transferred", "-removed")}


CHECKS = checks(FRAMES)


def vehicles(version):
    counts = (47, 47, 66) if version == "26.1.2" else (50, 49, 51)
    pages = {"st-" + vehicle: ("stellaris:" + vehicle + "_menu", PREFIX[version] + vehicle.title() + "Screen", slots)
             for vehicle, slots in zip(("rocket", "rover", "lander"), counts)}
    if version == "26.1.2":
        for name in ("st-rocket", "st-rover"):
            menu, screen, _ = pages[name]
            pages[name + "-cargo"] = (menu, screen, 65)
    return pages
