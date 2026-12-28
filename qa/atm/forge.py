"""Verify published Forge archives in production and their named copies in development."""
import hashlib
import json
from pathlib import Path
import shutil


PRODUCTION = frozenset(Path(__file__).with_name("forge-production.txt").read_text(encoding="utf8").splitlines())
JEI = {"project_id": "u6dRKJwZ", "version_id": "ruHSy16N", "filename": "jei-1.20.1-forge-15.20.0.127.jar",
       "sha512": "131854c53f9c16376bf6428fc9f99435dbe16d13c9de9c8d7a8cbaa362f3b40e"
                 "50a8d30bf1fffad95bfa568e42d5dcd8febdc9b7a0da5956a96b36f12251e8a5"}
PLACEBO = {"project": 283644, "file": 6274231, "path": "mods/Placebo-1.20.1-8.6.3.jar",
     "size": 282474, "sha512": "c23990465e26336f476c3b05a897bcf0c8660ae7338756b325f6bf81d0dee34b"
                               "609474c62293f394acac818637ab03f92c776d104c8b8e86f3786395f5c4d623"}
MEKANISM = (268560, 6552911, "Mekanism-1.20.1-10.4.16.80.jar", 12558456,
             "a838bb3fa5550ba3589a81005fde2ca04b5d33417ae65a8060bbc46ba948dec2"
             "d16ab0871a55e73e0ca39651b33814eb508b5b85d337e6ed8874b79383f3e6f0")
CLOTH_CONFIG = (348521, 10271108, "cloth-config-11.1.165-forge.jar", 1182234,
     "63b799f6a435851c623caabc9d5209716a81151e7f2f06ff5947dce7e74ffad9"
     "da9cf952c9256c23ec4e15e29dbd7d982cb0c8367b1e8ef319aeee496126ff9d")
ARCHITECTURY = (419699, 5137938, "architectury-9.2.14-forge.jar", 580602,
     "cf67f2050cafa00f0bee42e6d7bef77fdb808ac4f71742f7b4d6d5c1e6ffb495"
     "61a5a252f332d2b78a9767bdb5faa284611790dba303fbdc736ae36d794f61c7")


def artifacts(directory, files):
    # Gradle supplies these originals to the standard packaged Forge remapper.
    return [{"curseforgeFileId": item["file"], "filename": Path(item["path"]).name,
             "path": str(directory / item["path"]), "sha512": item["sha512"]} for item in files]


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def native_inputs(game, fixture):
    """The native observer only remaps upstream mods, without Core or Compatibility."""
    originals = game / "original-mods"
    originals.mkdir()
    staged = []
    for entry in json.loads(fixture.read_bytes())["artifacts"]:
        path = Path(entry["path"])
        name = entry["filename"]
        if path.name != name or name.startswith("salts_inventory") or not name.endswith(".jar"):
            raise RuntimeError("Unexpected native Forge archive")
        target = originals / name
        with path.open("rb") as source, target.open("xb") as copy:
            shutil.copyfileobj(source, copy)
        with target.open("rb") as copy:
            if hashlib.file_digest(copy, "sha512").hexdigest() != entry["sha512"]:
                raise RuntimeError("Changed native Forge original " + name)
        staged.append({"file": str(path), "filename": name, "sha256": sha256(target)})
    return staged


def verify_production(staged, game):
    """Require the exact publisher and shipping jars, bypassing the userdev mapping step."""
    if not staged or len({entry["filename"] for entry in staged}) != len(staged):
        raise RuntimeError("Invalid production Forge artifact list")
    mods = game / "mods"
    names = {entry["filename"] for entry in staged}
    if {path.name for path in mods.glob("*.jar")} != names | {"forge-observer-srg.jar"}:
        raise RuntimeError("Unexpected production Forge mod set")
    for entry in staged:
        name, expected = entry["filename"], entry["sha256"]
        if sha256(Path(entry["file"])) != expected or sha256(mods / name) != expected:
            raise RuntimeError("Changed production Forge archive " + name)
    return {"operation": "production", "artifacts": staged}


def verify(staged, game, output):
    data = json.loads((output / "forge-remap-lineage.json").read_bytes())
    if data["operation"] != "SRG_TO_MCP" or len(data["artifacts"]) != len(staged):
        raise RuntimeError("Incorrect Forge remap operation or artifact count")
    for key in ("installer_tools", "mappings"):
        if sha256(Path(data[key])) != data[key + "_sha256"]:
            raise RuntimeError("Changed Forge remap input " + key)
    for entry in staged:
        name, expected = entry["filename"], entry["sha256"]
        original, mapped = game / "original-mods" / name, game / "mods" / name
        row, = [item for item in data["artifacts"] if Path(item["mapped"]) == mapped]
        if (Path(row["original"]) != original or row["original_sha256"] != expected
                or sha256(Path(entry["file"])) != expected or sha256(original) != expected
                or sha256(mapped) != row["mapped_sha256"]):
            raise RuntimeError("Changed Forge published or remapped artifact " + name)
    return data
