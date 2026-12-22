"""Keep the Forge runtime's named copies verifiably linked to the published SRG inputs."""
import hashlib
import json
from pathlib import Path


def artifacts(directory, files):
    # Gradle supplies these originals to the standard packaged Forge remapper.
    return [{"curseforgeFileId": item["file"], "filename": Path(item["path"]).name,
             "path": str(directory / item["path"]), "sha512": item["sha512"]} for item in files]


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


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
