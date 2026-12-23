"""Stellaris vehicle cargo uses the same exact builds as the station suite."""
from .stellaris import PREFIX, PROFILES, stage

FRAMES = {"st-rocket", "st-rover", "st-lander"}
CHECKS = {label + suffix for label in FRAMES for suffix in ("-route", "-transferred", "-removed")}


def vehicles(version):
    counts = (47, 47, 66) if version == "26.1.2" else (50, 49, 51)
    return {"st-" + vehicle: ("stellaris:" + vehicle + "_menu", PREFIX[version] + vehicle.title() + "Screen", slots)
            for vehicle, slots in zip(("rocket", "rover", "lander"), counts)}
