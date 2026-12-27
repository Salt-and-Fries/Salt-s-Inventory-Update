"""Open a universal terminal with WTLib's crafting hotkey from Curios or Trinkets."""
from . import ae2, curios, pack

VERSIONS = ("1.20.1", "1.21.1", "26.1.2", "26.2", "26.3")


def frames(version):
    # AE2 15 closes when the radio disappears. Later terminals show a disconnected overlay.
    common = {"ae2-worn-open", "ae2-wt-withdraw", "ae2-wt-deposit"}
    return common if version == "1.20.1" else common | {"ae2-worn-offline"}


def switches(version):
    return {name: view for name, view in ae2.wireless_actions(version).items() if name.startswith("ae2-wut-")}


def checks(version):
    layout = ae2.WUT_LAYOUT if version.startswith("26.") else set()
    if version == "1.21.1":
        layout = {name + "-hit" for name in ae2.WUT_PANELS}
    return ae2.WUT_CHECKS | layout | {name + "-authority" for name in frames(version)} | {
        "ae2-worn-replaced", "ae2-worn-reopened-authority", "ae2-worn-released", "ae2-worn-stock-safe"}


def stage(version, game):
    source, pins = ae2.PINS[version]
    runtime, provider, receipt = curios.resolve(version)
    names = ("ae2", "ae2wtlib", "guideme")
    names += ("architectury", "cloth_config") if source == "forge" else ("ae2wtlib_api",)
    expected = {name: pins[name] for name in names}
    expected["curios"] = provider
    projects = (223794, 1173950, 459929)
    if source == "forge":
        projects += (419699, 348521)
    if source in ("portable", "forge"):
        if source == "portable":
            runtime = ae2.PORTABLE_RUNTIME[version]
        receipt["files"].extend(dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                                for project, file, name, size, digest in ae2.EXTRA_FILES[version]
                                if project in projects)
    else:
        receipt["files"].extend(pin for pin in pack.read_lock(source)["files"]
                                if pin["project"] in projects)
    for pin in receipt["files"]:
        pack.download(pin, game)
    return runtime, expected, receipt
