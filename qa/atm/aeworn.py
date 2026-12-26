"""WTLib's own hotkey opens the universal terminal from Curios on AE2 19 and 26."""
from . import ae2, curios, pack

VERSIONS = ("1.21.1", "26.1.2", "26.2", "26.3")
FRAMES = {"ae2-worn-open", "ae2-wt-withdraw", "ae2-wt-deposit", "ae2-worn-offline"}
CHECKS = {name + "-authority" for name in FRAMES} | {"ae2-worn-released", "ae2-worn-replaced"}


def stage(version, game):
    source, pins = ae2.PINS[version]
    runtime, provider, receipt = curios.resolve(version)
    expected = {name: pins[name] for name in ("ae2", "ae2wtlib", "ae2wtlib_api", "guideme")}
    expected["curios"] = provider
    if source == "portable":
        runtime = ae2.PORTABLE_RUNTIME[version]
        receipt["files"].extend(dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                                for project, file, name, size, digest in ae2.EXTRA_FILES[version]
                                if project in (223794, 1173950, 459929))
    else:
        receipt["files"].extend(pin for pin in pack.read_lock(source)["files"]
                                if pin["project"] in (223794, 1173950, 459929))
    for pin in receipt["files"]:
        pack.download(pin, game)
    return runtime, expected, receipt
