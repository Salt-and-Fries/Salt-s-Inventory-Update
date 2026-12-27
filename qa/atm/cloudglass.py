"""Camera tint, inventory above the tint and exit, including the release without the layer."""
from . import inspect_ui, landmarks, pack

PROFILES = ("1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
FRAMES = {"cloud-red", "cloud-red-gear", "cloud-blue", "cloud-blue-gear", "cloud-clear"}
CHECKS = FRAMES | {"cloud-red-close", "cloud-blue-close"}


def stage(version, game):
    # Share the audited releases and hashes with the route scan.
    release, = [entry for entry in inspect_ui.requests("Inspect").values()
                if entry["pin"]["project"] == "cloud-glass" and version + ":neoforge" in entry["targets"]]
    pin = release["pin"]
    file = dict(project=int(pin["curseforge"]), file=int(pin["file"]), path="mods/" + pin["name"],
                size=int(pin["bytes"]), sha512=release["expected_hash"])
    pack.download(file, game)
    mod_version = pin["name"].removesuffix(".jar").rsplit("-", 1)[1]
    return landmarks.PROFILES[version], {"cloudglass": mod_version}, {"source": "curseforge", "files": [file]}
