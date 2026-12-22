"""FTB sidebar providers in the two client exports, with their required dependencies."""
from . import pack


PROFILES = {
    "1.21.1": ("atm10", {
        "architectury": "13.0.12", "ftblibrary": "2101.1.41", "ftbteams": "2101.1.12",
        "ftbquests": "2101.1.42", "ftbchunks": "2101.1.25", "ftbessentials": "2101.1.10",
        "ftbultimine": "2101.1.16",
    }),
    "26.1.2": ("atm11", {
        "ftblibrary": "26.1.2.13", "ftbteams": "26.1.2.5", "ftbquests": "26.1.2.10",
        "ftbchunks": "26.1.2.11", "ftbessentials": "26.1.2.5", "ftbultimine": "26.1.2.7",
    }),
}
FRAMES = {"ftb-native", "ftb-inventory", "ftb-moved", "ftb-edit", "ftb-map", "ftb-return", "ftb-machine"}
CHECKS = {"ftb-native-controls", "ftb-single-widget", "ftb-matches-native", "ftb-map-hover",
          "ftb-viewport-anchor", "ftb-edit-mode", "ftb-edit-selection", "ftb-cancelled",
          "ftb-no-layout-change", "ftb-release-outside", "ftb-map-open", "ftb-map-return",
          "ftb-restored-widget", "ftb-machine-captured-session", "ftb-machine-window-size-positive",
          "ftb-machine-only", "ftb-machine-session-closed"}


def stage(version, game):
    source, expected = PROFILES[version]
    lock = pack.read_lock(source)
    pins = {pin["path"]: pin for pin in lock["files"]}
    files = []
    for mod, release in expected.items():
        name = (f"architectury-{release}-neoforge" if mod == "architectury"
                else f"ftb-{mod[3:]}-neoforge-{release}")
        pin = pins[f"mods/{name}.jar"]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": source, "files": files}
