"""Original and desktop jewelcrafting with the exact pack data registries."""

from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
BLOCKS = {"jewelry-station": "irons_jewelry:jewelcrafting_station"}
STATION = "io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationScreen"
GUIDE = "io.redspace.ironsjewelry.item.book.GuideBookScreen"
WORK = {"jewelry-station", "jewelry-gemset", "jewelry-band", "jewelry-preview", "jewelry-crafted"}
WORK.update({"jewelry-learned", "jewelry-last", "jewelry-change", "jewelry-amulet", "jewelry-completed"})
READ = {"jewelry-guide", "jewelry-page"}
FRAMES = READ | WORK
CHECKS = {"jewelry-station-" + phase for phase in ("menu-type", "api-definition", "captured-session", "session-closed")}
CHECKS.update(("jewelry-native", "jewelry-return", "jewelry-switched", "jewelry-balance"))
CHECKS.update(("jewelry-wheel", "jewelry-top", "jewelry-bottom", "jewelry-ingredients-returned", "jewelry-amulet-server"))


def stage(version, game):
    source = PROFILES[version]
    lock = pack.read_lock(source)
    projects = [1101111, 309927, 1492763, 388172]
    expected = {"irons_lib": version + "-2.5.0"}
    if version == "1.21.1":
        projects.append(1145462)
        expected.update(irons_jewelry=version + "-2.0.2", curios="9.6.1+1.21.1", geckolib="4.9.6",
                        atlas_api=version + "-1.2.0")
    else:
        expected.update(irons_jewelry=version + "-2.0.2.1", curios="15.0.1+26.1.2", geckolib="5.5.3")
    files = []
    for project in projects:
        pin, = (entry for entry in lock["files"] if entry["project"] == project)
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": source, "files": files}
