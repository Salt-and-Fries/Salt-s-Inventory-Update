"""Connected Pipez extraction arms with and without type tabs."""
from . import pack

BLOCKS = {"pipe-item": "pipez:item_pipe", "pipe-universal": "pipez:universal_pipe"}
JEI = {"1.20.1", "1.21.1"}
JEI_FRAMES = {"pipe-jei-editor", "pipe-jei-applied", "pipe-jei-saved"}
FRAMES = {*BLOCKS, "pipe-filter", "pipe-return", "pipe-edit", "pipe-typed", "pipe-saved", "pipe-quick",
          "pipe-tab-0", "pipe-tab-1", "pipe-sample-11", "pipe-sample-12", "pipe-wheel",
          "pipe-inspect", "pipe-editor-shift", "pipe-editor-copy", "pipe-discard", "pipe-removed",
          "pipe-route-edit", "pipe-route", "pipe-route-saved", "pipe-controls", "pipe-universal-reopen"}
CHECKS = {label + "-" + check for label in BLOCKS
          for check in ("menu-type", "api-definition", "captured-session", "session-closed")}
CHECKS.update({"pipe-tab-1", "pipe-tab-0", "pipe-filter-replaced", "pipe-return-replaced",
               "pipe-edit-replaced", "pipe-saved-replaced", "pipe-server", "pipe-quick-authority",
               "pipe-direct-sent", "pipe-direct-unchanged", "pipe-other-unchanged", "pipe-preserved",
               "pipe-mode-signal-server", "pipe-mode-distribution-server", "pipe-mode-filter-server",
               "pipe-quick-replaced", "pipe-sample-11-replaced", "pipe-sample-12-replaced",
               "pipe-inspect-replaced", "pipe-discard-replaced", "pipe-cancel-preserved",
               "pipe-route-edit-replaced", "pipe-route-saved-replaced", "pipe-route-server", "pipe-universal-restored"})
EXTRA = {
    "1.20.1": ("47.4.0", "1.20.1-1.2.5", 4916633, "pipez-1.20.1-1.2.5.jar", 423184,
        "0381180b27519d1be5eff9c9f16bf0bebce2b745f967f0c1c13d8de2a9e71075"
        "4a2f8fe56a48776398865a43142a66f680aa10039f5289210c059b6158f8d052"),
    "1.21.11": ("21.11.42", "1.21.11-1.2.31", 8351633, "pipez-neoforge-1.21.11-1.2.31.jar", 456004,
        "1f142c790aa2378c5f9f65edf4b3e9a4f0636af2dd92a778e540e76cb8905e49"
        "83e4893ebc107b9bbe9eba21eebd4fed0b151145fca37801801dd0518678fc56"),
    "26.2": ("26.2.0.90", "1.2.32+26.2", 8630085, "pipez-neoforge-1.2.32+26.2.jar", 450569,
        "105705d969340cf58e5f3fcd12d885aab5aac7bf29329f0dc13f75ff3ddbd710"
        "927eab56839ceb1c3fccd487f4ad7f56806cd1cd5035f0ae86f64bd69ca40a24"),
    "26.3": ("26.3.0.100", "1.2.33+26.3", 9027386, "pipez-neoforge-1.2.33+26.3.jar", 450321,
        "1512f0dfd62e758b74314d492ad6469dec0fe12e0af09f7aaebc893aedefb48e"
        "bf16f2fd88ea601554bf2e6d328f69d8418e40de930293d11d954e8f59d70b17"),
}
PROFILES = ("1.21.1", "26.1.2", *EXTRA)


def stage(version, game):
    if version in EXTRA:
        runtime, release, file, name, size, sha = EXTRA[version]
        pin = {"project": 443900, "file": file, "path": "mods/" + name, "size": size, "sha512": sha}
    else:
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        runtime = lock["neoforge"]
        release = "1.21.1-1.2.31" if version == "1.21.1" else "1.2.31+26.1.2"
        pin = next(f for f in lock["files"] if f["project"] == 443900)
    pack.download(pin, game)
    return runtime, {"pipez": release}, {"files": [pin]}
