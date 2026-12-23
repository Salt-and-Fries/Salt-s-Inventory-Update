"""Add the tested JEI catalog to staged menu and filter profiles."""

from . import pack


def stage(version, game, expected, receipt):
    """Exercise the original JEI handlers in the hosted windows, alongside the physical samples."""
    if version == "1.20.1":
        from . import fabric, forge
        pin = forge.JEI
        path = game / "mods" / pin["filename"]
        fabric.download(pin, path)
        receipt["artifacts"] = forge.artifacts(game, receipt["files"]) + [{
            "coordinate": f"maven.modrinth:{pin['project_id']}:{pin['version_id']}",
            "filename": path.name, "path": str(path), "sha512": pin["sha512"]}]
        expected["jei"] = "15.20.0.127"
        return
    source = {"1.21.1": "atm10", "26.1.2": "atm11"}[version]
    pins = {pin["project"]: pin for pin in pack.read_lock(source)["files"]}
    for project in (238222, 1689768):
        pack.download(pins[project], game)
        receipt.setdefault("files", []).append(pins[project])
    if version == "1.21.1":
        expected.update(jei="19.76.1.484", mezz_config="0.7.5")
    else:
        expected.update(jei="29.54.0.123", mezz_config="0.7.6")
