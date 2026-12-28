"""Publisher loot, journals and editable village signs, using the pack files where present."""
import hashlib
import json
from pathlib import Path
import zipfile

from . import fabric, landmarks, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
TRIALS = {"1.20.1", "1.21.1", "26.1.2"}
FRAMES = {"witch-sign", "beach-diary", "mushroom-diary"}
CHECKS = {"witch-sign-native", "witch-sign-saved", "beach-cache-store", "beach-diary-saved", "mushroom-diary-saved"}

# Cristel, Towns and Towers, Formations, Villages and Pillages, then release-specific extras.
# 1.20.1 hosted worlds use the publisher's 1.20 build. The newer 1.0.4
# files (6789355 and 6789339) need 1.20.2 SavedData.Factory in dev mode.
FABRIC = {
    "1.20.1": ("4861834", "4923828", "4862075", "10467070", "10181905", "lscV1N5k", "pfVTUz1L"),
    "1.21.1": ("8241768", "8657120", "5550394", "10467072", "7445278", "9608862", "9rzwORd6", "aVsikHca"),
    "1.21.11": ("8242172", "7806247", "7359600", "10467109"),
    "26.1.2": ("8921444", "7886369", "8374810", "10467113", "9166853", "lmLenYfY", "LxlVkvKv"),
    "26.2": ("8921491", "7886369", "8374817", "10467117"),
    "26.3": ("8921504", "9341836", "8888143", "10467128"),
}
PORTS = {
    "1.20.1": ("5869180", "4923828", "4862060", "10467322", "10181898", "PJOYAmAs", "h4m8J7w8", "6047153"),
    "1.21.11": ("8242201", "7806247", "7359604", "10467239"),
    "26.2": ("8921487", "7886369", "8858613", "10467262", "8616173"),
    "26.3": ("8921501", "9341836", "8888173", "10467292"),
}


def sites(version, fabric_port):
    result = {"beach-cache": "chest", "witch-house": "barrel", "basalt-cache": "barrel"}
    if version in TRIALS:
        result.update({"trial-trap": "dispenser", "desert-oasis": "chest"})
    if not fabric_port and (version in TRIALS or version == "26.2"):
        result["crawl-treasure"] = "chest"
    return result


def templates(version):
    return ("6792379", "5550420") if version == "1.20.1" else ("8897484", "8858626")


def pins(version, fabric_port, production=False):
    from . import corelib

    releases = (FABRIC if fabric_port else PORTS)[version]
    if production and version == "1.20.1":
        releases = (*releases[:2], "6789355" if fabric_port else "6789339", *releases[3:])
    # Formations references Core Lib from its development-only template editor mixins.
    loader = "fabric" if fabric_port else "forge" if version == "1.20.1" else "neoforge"
    library, = [pin for pin in corelib.PINS[version][loader] if pin["project_id"] == "rOUBggPv"]
    return [PINS[key] for key in (*releases, *templates(version))] + [library]


class Data:
    """Separate template control for releases whose development editor prevents normal play."""
    PROFILES = {key: landmarks.PROFILES[key] for key in ("1.20.1", "1.21.11")}
    FRAMES = FRAMES
    CHECKS = CHECKS
    RESOURCES = {
        "6792379": ("data/formationsoverworld/structures/mushroom_hut1.nbt",),
        "5550420": ("data/formationsnether/structures/basalt_hut1.nbt",
                    "data/formationsnether/loot_tables/basalt_hut.json"),
        "8897484": ("data/formationsoverworld/structure/mushroom_hut1.nbt",),
        "8858626": ("data/formationsnether/structure/basalt_hut1.nbt",
                    "data/formationsnether/loot_table/basalt_hut.json"),
    }

    @staticmethod
    def pins(version, fabric_port):
        releases = (FABRIC if fabric_port else PORTS)[version]
        return [PINS[key] for key in releases if PINS[key]["project_id"] != "915115"]

    @staticmethod
    def extract(version, game):
        # The same read-only, unmodified resources are added to either disposable
        # observer. Never stage a partial Formations jar or patch the publisher.
        resources = []
        for key in templates(version):
            source = fabric.artifact(PINS[key], game / "data-inputs")
            with zipfile.ZipFile(source["path"]) as archive:
                for name in Data.RESOURCES[key]:
                    data = archive.read(name)
                    target = game / "village-data" / name
                    target.parent.mkdir(parents=True, exist_ok=True)
                    with target.open("xb") as output:
                        output.write(data)
                    resources.append({"file": key, "archiveSha512": source["sha512"], "path": name,
                                      "sha512": hashlib.sha512(data).hexdigest()})
        return resources

    @staticmethod
    def stage(version, game):
        files = [fabric.artifact(pin, game) for pin in Data.pins(version, False)]
        resources = Data.extract(version, game)
        # Forge reports 0.0NONE for Towns and Towers even with the original archive.
        # The lineage verifier also checks the exact upstream file.
        if version == "1.20.1":
            expected = {"t_and_t": "0.0NONE", "villagesandpillages": "2.0.1", "cristellib": "1.1.6",
                        "dungeoncrawl": "2.3.15", "hellish_trials": "1.0.7.1",
                        "yungsapi": "1.20-Forge-4.0.6", "yungsextras": "1.20-Forge-4.0.3"}
        else:
            expected = {"t_and_t": "1.13.9", "villagesandpillages": "2.0.1", "cristellib": "3.1.7"}
        return Data.PROFILES[version], expected, {"source": "template-only", "artifacts": files, "resources": resources}

    @staticmethod
    def verify(mods):
        if {"formations", "formationsoverworld", "formationsnether"}.intersection(mods):
            raise RuntimeError("Template-only control unexpectedly loaded Formations")


class Production:
    PROFILES = ("1.20.1",)
    FRAMES = FRAMES
    CHECKS = CHECKS

    @staticmethod
    def stage(version, game):
        profile, expected, evidence = stage(version, game, production=True)
        # File 4923828 uses ${file.jarVersion}. Forge 47.4.0 reports 0.0NONE
        # in production even though the archive declares Implementation-Version 1.10.2.
        with zipfile.ZipFile(game / "mods" / PINS["4923828"]["filename"]) as archive:
            manifest = archive.read("META-INF/MANIFEST.MF").splitlines()
            if b"Implementation-Version: 1.10.2" not in manifest:
                raise RuntimeError("Incorrect Towns and Towers release manifest")
        expected["t_and_t"] = "0.0NONE"
        return profile, expected, evidence


def stage(version, game, *, production=False):
    if version in PORTS:
        # Towns and Towers 1.12 declares Implementation-Version 1.10.2 in the Forge manifest.
        towns = {"1.20.1": "1.10.2", "1.21.11": "1.13.9", "26.2": "1.13.11", "26.3": "1.13.13"}
        legacy = version == "1.20.1"
        expected = {"t_and_t": towns[version], "villagesandpillages": "2.0.1", "supermartijn642corelib": "1.1.29",
                    "cristellib": {"1.20.1": "1.1.6", "1.21.11": "3.1.7"}.get(version, "3.1.13"),
                    "formations": {"1.20.1": "1.0.2", "26.2": "1.0.4+a"}.get(version, "1.0.4"),
                    "formationsoverworld": "1.0.5" if legacy else "1.0.5+c",
                    "formationsnether": "1.0.5" if legacy else "1.0.5+b"}
        if legacy:
            if production:
                expected["formations"] = "1.0.4"
            expected.update(dungeoncrawl="2.3.15", hellish_trials="1.0.7.1",
                            yungsapi="1.20-Forge-4.0.6", yungsextras="1.20-Forge-4.0.3")
        if version == "26.2":
            expected["dungeoncrawl"] = "2.3.17"
        return PROFILES[version], expected, {"source": "publisher", "artifacts": [
            fabric.artifact(pin, game) for pin in pins(version, False, production)]}
    classic = version == "1.21.1"
    source = "atm10" if classic else "atm11"
    lock = pack.read_lock(source)
    files = {entry["project"]: entry for entry in lock["files"]}
    selected = [files[project] for project in (324973, 419699, 454372, 626761, 856996, 915531, 1414295)]
    if classic:
        selected.extend(files[project] for project in (915115, 915324, 918840, 1015100, 1015146))
    else:
        # The same two Formations data files publish support for both releases.
        selected.extend(pin for pin in pack.read_lock("atm10")["files"] if pin["project"] in (915324, 918840))
    for pin in selected:
        pack.download(pin, game)
    extra = [] if classic else [fabric.artifact(PINS[key], game) for key in ("8374812", "jPWeixDa", "nxaj9k0R")]
    expected = {"dungeoncrawl": "2.3.17", "architectury": "13.0.12" if classic else "20.2.19",
                "t_and_t": "1.13.11", "cristellib": "3.1.7" if classic else "3.1.13", "supermartijn642corelib": "1.1.29",
                "villagesandpillages": "2.0.0" if classic else "2.0.1", "hellish_trials": "1.0.5" if classic else "1.0.7",
                "formations": "1.0.4", "formationsoverworld": "1.0.5+c", "formationsnether": "1.0.5+b",
                "yungsapi": "1.21.1-NeoForge-5.1.9" if classic else "26.1.2-NeoForge-6.1.3",
                "yungsextras": "1.21.1-NeoForge-5.1.1" if classic else "26.1.2-NeoForge-6.1.0"}
    return lock["neoforge"], expected, {"source": source, "files": selected, "extra": extra}
