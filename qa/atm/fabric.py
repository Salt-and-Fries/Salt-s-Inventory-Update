"""Prepare isolated Fabric ports and record both distribution and runtime archives."""
import hashlib
import json
from pathlib import Path
from urllib.parse import unquote, urlsplit
from urllib.request import Request, urlopen
from zipfile import ZipFile
from . import pack


LOCK = Path(__file__).resolve().parents[2] / "compatibility/coverage-targets.json"
FEATURES = {
    "backpack": ("sophisticated-core", "sophisticated-backpacks"),
    "decoration": ("sophisticated-core", "sophisticated-storage"),
}
# This dependency is listed by project ID without a release in the coverage lock.
CONFIG_PORT = {
    "1.20.1": ("HvR3IdRE", "ForgeConfigAPIPort-v8.0.3-1.20.1-Fabric.jar",
               "15144d6d7b74dfbe2eede6e3b0aa0c841670be1bd6121608bc28f3b1e46846ccd36b506060a081c988da96cf46fce8bf2e55601e3934b9a52d22dc2fa6cbfd32"),
    "1.21.1": ("N5qzq0XV", "ForgeConfigAPIPort-v21.1.6-1.21.1-Fabric.jar",
               "cd9296e78ba969f7aed6e3692aa25eb61c102c79c55ca5f9592576bacaa26feab5d5d48fa30cf07ca852e0f1d42afc4d4558feff69a67b225183d2bc15898cf9"),
}
REFINED = {
    "1.21.1": ("PMoDGaFz", "refinedstorage-fabric-2.0.9.jar",
               "d19c3091c71b1ac5d987d6c6b68b7081ebd145f40c10e25b7054d528f8fc2b3a"
               "873adb5bd34baeca0fc1516d03fdf5d66f635238626c86b87663277a9c361e78"),
    "26.1.2": ("kRu67Bk2", "refinedstorage-fabric-3.2.1.jar",
               "551e089e2af692239c90c852f6754d0fe5f3c5b308f7b232ad37b0893339891e"
               "3b6ad67fb2bcf93ee65681a9792ec7bf332cc86edcdff439d88dd233763dfebe"),
}
PROFILES = tuple(f"{scenario}-{mc}-fabric" for scenario in FEATURES for mc in CONFIG_PORT)
PROFILES += tuple(f"refined-{mc}-fabric" for mc in REFINED)
PROFILES += ("aefabric-1.20.1-fabric", "aenet-1.20.1-fabric", "powah-1.20.1-fabric")

CLOTH_CONFIG = ("9s6osm5g", "2xQdCMyG", "cloth-config-11.1.136-fabric.jar",
     "2da85c071c854223cc30c8e46794391b77e53f28ecdbbde59dc83b3dbbdfc74b"
     "e9e68da9ed464e7f98b4361033899ba4f681ebff1f35edc2c60e599a59796f1c")
POWAH_RELEASES = (
    ("KZO4S4DO", "6beFT60p", "Powah-5.0.11.jar",
     "34463adf1ae235d3e63abd171ead53280d6d1d9ce97a8b12e54f98e9401e7d7c"
     "8f5de3c92a0ef9d54158471cf8ed7f500b4ebe71636e698d8211803d1e47f23a"),
    ("lhGA9TYQ", "WbL7MStR", "architectury-9.2.14-fabric.jar",
     "4cb8f009fd522d68a795d2cf5a657bdbe248b32ba7c33cd968f5ab521e9d60e1"
     "98f8a3f6c50e7d960a2b8f50375116be0db1fd44b5710ea758697d8ea70d15de"),
    CLOTH_CONFIG,
)

# Exact Fabric releases. The coverage lock's AE2 build is 15.4.11. Exercise the
# 15.4.12 publisher update here with the add-ons that actually shipped for it.
AE_BASE = (
    "XxWD5pD3", "hRMIJ07u", "appliedenergistics2-fabric-15.4.12.jar",
     "b37fe52ed322ef444637272bb272d012aa24d11a41cfcd7429f1d72b1c6592ec"
     "df908b324a7bcb7175bc193a9dde305cfb189c300d7290bb239e3069c1f303b7"
)
GLODIUM = (
    "UhW5uCKw", "sIc0jtl4", "Glodium-1.20-1.1-fabric.jar",
     "752beae6da1e204fd78d277dd30b28dd8a70dd54f26c665f6e68c9be34d77e93"
     "53975c3ad64804cbd4045e8d7e41447d5bd89e4f3ddcd16308530cf66e3c4f00"
)
AE_RELEASES = (
    AE_BASE,
    ("JiOqfoFM", "Wmmw6SrO", "ExtendedAE-1.20-1.0.2-fabric.jar",
     "89c415a25d4b59e9df3241cdf03f4283ec86cebf39c8cc425e462e45342ebb0b"
     "b69737015621a801a3925d2b2e3338ea4f6a56c3dc47a08fa1ba78f8fba4123c"),
    GLODIUM,
    ("jjuIRIVr", "NINqmdmJ", "megacells-fabric-2.4.6-1.20.1.jar",
     "1a3b63876be10bc8dc4c5fcbb7f9f782e1f7ce42f070cffd871ace519f9ad945"
     "b5cbc28aeb2d810cc8bb671d6fa5dc1dd0188edcb4d2cd00c32a03779402613b"),
    CLOTH_CONFIG,
)


AE_NETWORK = (
    AE_BASE, GLODIUM, CLOTH_CONFIG,
    ("VQhDBNs8", "ydaPp966", "aeinfinitybooster-fabric-2.1.2-mc1.20.1.jar",
     "164abad190db9ebde0964cea7bc58b9f049df3295ccdfd748bc24275c06ab0f5"
     "ac0b40e0a3f00b9b0f31ff68fd71b75801480cc38814a7619f83bdac1fd5a85a"),
)
ANALYSER = {
    "project_id": "961856", "version_id": "5266839", "curseforge": True,
    "filename": "AE2NetworkAnalyzer-1.20-1.0.1-fabric.jar", "size": 828129,
    "sha512": "19050f2df79efabb7744bc63cd82f6a7612d1b83a40cfd4457ef7aa39894910f"
              "da9745945b6662544cdaca12cd65699f4e553bcbe745203dbb94edb6eefd2cea",
}


def selection(mc, scenario):
    target, = [t for t in json.loads(LOCK.read_bytes())["targets"]
               if t["minecraft"] == mc and t["loader"] == "fabric"]
    if scenario == "refined":
        if mc not in REFINED:
            raise ValueError("No matching Refined Storage Fabric release")
        release, filename, digest = REFINED[mc]
        files = [{"project_id": "KDvYkUg3", "version_id": release, "filename": filename, "sha512": digest}]
    elif scenario in ("aefabric", "aenet", "powah"):
        if mc != "1.20.1":
            if scenario == "powah":
                raise ValueError("Powah Fabric requires Minecraft 1.20.1")
            raise ValueError("AE2 Fabric requires the 1.20.1 port")
        releases = {"aefabric": AE_RELEASES, "aenet": AE_NETWORK, "powah": POWAH_RELEASES}
        files = [{"project_id": project, "version_id": release, "filename": filename, "sha512": digest}
                 for project, release, filename, digest in releases[scenario]]
        if scenario == "aefabric":
            files.append(target["integrations"]["ae2-wireless-terminals"])
        if scenario == "aenet":
            files.append(ANALYSER)
    else:
        files = [target["integrations"][name] for name in FEATURES[scenario]]
        release, filename, digest = CONFIG_PORT[mc]
        files.append({"project_id": "ohNO6lps", "version_id": release, "filename": filename, "sha512": digest})
    provided = {"P7dR8mSH", *(f["project_id"] for f in files)}  # Loom supplies Fabric API.
    for pin in files:
        for dep in pin.get("dependencies", []):
            if dep["dependency_type"] == "required" and dep["project_id"] not in provided:
                raise RuntimeError(f"Missing required Fabric dependency {dep}")
    return target["qa_runtime"], files


def metadata(path):
    with ZipFile(path) as archive:
        manifest = json.loads(archive.read("fabric.mod.json"), strict=False)
    return manifest["id"], manifest["version"]


def download(pin, destination):
    if pin.get("curseforge"):
        pack.download(dict(path=destination.name, file=int(pin["version_id"]), size=pin["size"], sha512=pin["sha512"]),
                      destination.parent)
        return
    url = f"https://cdn.modrinth.com/data/{pin['project_id']}/versions/{pin['version_id']}/{pin['filename']}"
    req = Request(url, headers={"User-Agent": "SIU-Compatibility-QA/1.0"})
    with urlopen(req, timeout=90) as response:
        data = response.read(32 * 1024 * 1024 + 1)
    if len(data) > 32 * 1024 * 1024 or hashlib.sha512(data).hexdigest() != pin["sha512"]:
        raise RuntimeError("Unverified Fabric archive " + pin["filename"])
    with destination.open("xb") as target:
        target.write(data)


def stage(mc, scenario, directory):
    runtime, files = selection(mc, scenario)
    expected = {"fabricloader": runtime["fabric_loader"], "fabric-api": runtime["fabric_api"]}
    inputs = directory / "fabric-inputs"
    inputs.mkdir()
    (directory / "game/mods").mkdir(parents=True)
    artifacts = []
    for pin in files:
        name = pin["filename"]
        if Path(name).name != name or not name.endswith(".jar"):
            raise RuntimeError("Unexpected Fabric archive name")
        path = inputs / name
        download(pin, path)
        mod, version = metadata(path)
        if mod in expected:
            raise RuntimeError("Duplicate Fabric mod " + mod)
        expected[mod] = version
        group = "curseforge" if pin.get("curseforge") else "maven.modrinth"
        artifacts.append({"coordinate": f"{group}:{pin['project_id']}:{pin['version_id']}",
                          "filename": name, "path": str(path), "sha512": pin["sha512"]})
    return {"minecraft": mc, "loader": "fabric", "runtime": runtime,
            "scenario": scenario, "artifacts": artifacts}, expected


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def native_inputs(game, fixture):
    """Place only the pinned upstream Fabric archives in the reference launcher."""
    inputs = json.loads(fixture.read_bytes())["artifacts"]
    for entry in inputs:
        source = Path(entry["path"])
        if source.name != entry["filename"] or source.name.startswith("salts_inventory"):
            raise RuntimeError("Unexpected native Fabric input")
        data = source.read_bytes()
        if hashlib.sha512(data).hexdigest() != entry["sha512"]:
            raise RuntimeError("Changed native Fabric input " + source.name)
        with (game / "mods" / source.name).open("xb") as target:
            target.write(data)


def verify(staged, game, report):
    """Check original 26.x JARs directly and the loader's remapped pre-26.x archives."""
    mods = game / "mods"
    if {p.name for p in mods.glob("*.jar")} != {entry["filename"] for entry in staged}:
        raise RuntimeError("Fabric fixture contains unexpected or missing mods")
    for entry in staged:
        original = mods / entry["filename"]
        if original.is_symlink() or sha256(original) != entry["sha256"] or sha256(Path(entry["file"])) != entry["sha256"]:
            raise RuntimeError("Changed staged Fabric input " + original.name)
        mod, version = metadata(original)
        if report["loadedMods"].get(mod) != version:
            raise RuntimeError("Fabric did not load the expected " + mod)
    sources = {}
    for family, mod in [("core", "salts_inventory_update"), ("compatibility", "salts_inventory_compat")]:
        entry, = [r for r in staged if r["family"] == family]
        source = urlsplit(report[family + "CodeSource"])
        path = Path(unquote(source.path))
        if source.scheme != "file" or source.netloc or path.resolve() != path or path.suffix != ".jar":
            raise RuntimeError(f"Unexpected Fabric code source for {mod}: {path}")
        if report.get("minecraft") == "26.1.2":
            # Published modern JARs already use the runtime namespace.
            if path != mods / entry["filename"] or metadata(path)[0] != mod:
                raise RuntimeError(f"Unexpected unmapped code source for {mod}: {path}")
            sources[family] = {"original": entry["filename"], "originalSha256": entry["sha256"],
                               "loaded": path.name, "loadedSha256": sha256(path)}
            continue
        if path.parent != game / ".fabric/processedMods" or not path.name.startswith(mod + "-"):
            raise RuntimeError(f"Unexpected remap location for {mod}: {path}")
        original = metadata(mods / entry["filename"])
        if original[0] != mod or metadata(path) != original:
            raise RuntimeError("Wrong Fabric code source for " + family)
        sources[family] = {"original": entry["filename"], "originalSha256": entry["sha256"],
                           "remapped": path.name, "remappedSha256": sha256(path)}
    return sources
