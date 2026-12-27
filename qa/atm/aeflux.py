"""Applied Flux and EnderDrives against their supported Forge and NeoForge releases."""
from . import ae2, ftb, pack

FLUX = 965012
ENDER = 1226739
PORTABLE = "appflux:fe_1k_portable_cell"
PROVIDER = "ae2:pattern_provider"
ACCESSOR = "appflux:flux_accessor"
BUSES = {f"ae2-part-{kind}_bus": f"ae2:{kind}_bus" for kind in ("import", "export", "storage")}
ITEMS = {"ae2-fe-cell": PORTABLE, **BUSES}
SCREENS = {bus: "appeng.client.gui.implementations." + ("StorageBusScreen" if bus == "ae2:storage_bus" else "IOBusScreen")
           for bus in BUSES.values()}
SCREENS[PORTABLE] = "appeng.client.gui.me.common.MEStorageScreen"
DRIVES = {"ender-item": "enderdrives:ender_disk_1k", "ender-fluid": "enderdrives:ender_fluid_disk_1k"}
END_SCREEN = "com.sts15.enderdrives.screen.EnderDiskFrequencyScreen"
FLUX_SCREEN = "com.glodblock.github.appflux.client.gui.GuiFluxAccessor"
EXTRA = {
    "1.20.1": (
        (965012, 10078815, "AppliedFlux-1.20-1.4.1-forge.jar", 254065,
         "2b9526818f106a8d428649dcd3360b0bf2fa17fec12305b6950c15b5f44481a5"
         "8bd2b28e3a4b6f1bb77fffc0f34662e64f47f38d149d2655a94c6df54829cf40"),
        (1226739, 8607931, "enderdrives-forge-1.20.1-1.5.23.jar", 425491,
         "44d030f9e0b1e80cb2bc6903f0deb15bbfd3ad9ea3a0013a157d907ffc350573"
         "f44d8287688ae45b0719272c3d634dba0201b04fcea0878db82689579fe805b8"),
    ),
    "26.1.2": (
        (965012, 10325816, "AppliedFlux-26.1-1.1.1-neoforge.jar", 464068,
         "83dc1255d37d0b3282d60c689fa1da1eb58600da802250c52f6626879f29a96a"
         "7bb8353cc0da30cc2f879a362a28775bd4c15c5b202e0ea8503366c933b78bb4"),
        (1226739, 8607944, "enderdrives-neoforge-26.1.2-1.5.23.jar", 552042,
         "91f4227f1e820340efbe97a4b587eb4e4573447b0ae8fef78d58f223c9797e66"
         "38df0d3ecb2bc352e78800d2d7f91b137be15843d13af2ab184544f280bae96a"),
    ),
}
VERSIONS = {"1.20.1": "1.20-1.4.1-forge", "1.21.1": "1.21-2.2.1-neoforge", "26.1.2": "26.1-1.1.1-neoforge"}


def disk_actions(*, teams=False):
    frames = dict.fromkeys(DRIVES, END_SCREEN)
    for name in DRIVES:
        for scope in (("", "-personal", "-team") if teams else ("", "-personal")):
            for action in ("-edit", "-reopen"):
                frames[name + scope + action] = END_SCREEN
    if teams:
        frames["ender-item-handoff"] = END_SCREEN
    return frames


def disk_checks(*, teams=False):
    return {label.removesuffix("-reopen") + "-authority" for label in disk_actions(teams=teams)
            if label.endswith(("-reopen", "-handoff"))}


def enable_import(version, game):
    # The publisher only registers an import strategy on opt-in. This
    # isolated scenario also exercises the default export and storage paths.
    setting = "enable_FE_pull" if version == "1.20.1" else "misc.enable"
    file = game / "config" / "appflux-common.toml"
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(f"{setting} = true\n", encoding="utf8")
    return setting


def menu(item, version):
    if item == PORTABLE:
        return "ae2:portable_fe_cell" if version == "1.20.1" else "appflux:portable_fe_cell"
    return "ae2:storagebus" if item == "ae2:storage_bus" else item


def actions(version):
    frames = disk_actions()
    frames.update({label + "-hover": SCREENS[item] for label, item in ITEMS.items()})
    frames.update({label + "-clear": SCREENS[item] for label, item in BUSES.items()})
    frames["ae2-flux-upgraded"] = "appeng.client.gui.implementations.PatternProviderScreen"
    if version != "1.20.1":
        frames.update(dict.fromkeys(("ae2-flux-accessor", "ae2-flux-fast", "ae2-flux-output"), FLUX_SCREEN))
    return frames


def checks(version):
    checks = {"ae2-fe-cell-item-menu", "ae2-fe-cell-key", "ae2-fe-cell-authority",
              "ae2-flux-toolbox", "ae2-flux-upgrade-authority", "ae2-flux-return-authority",
              "ae2-flux-toolbox-closed", *disk_checks()}
    checks.update(label + suffix for label in BUSES for suffix in ("-item-menu", "-full-title", "-authority"))
    if version != "1.20.1":
        checks.update({"ae2-flux-fast-authority", "ae2-flux-output-authority"})
    return checks


def stage(version, game, *, teams=False):
    source, pins = ae2.PINS[version]
    expected = {"ae2": pins["ae2"], "guideme": pins["guideme"], "enderdrives": "1.5.23"}
    projects = (223794, 1173950)
    team_projects = ()
    if teams:
        ftb_projects = {"architectury": 419699, "ftblibrary": 404465, "ftbteams": 404468}
        for key, release in ftb.PROFILES[version][1].items():
            if key in ftb_projects:
                expected[key] = release
                team_projects += (ftb_projects[key],)
    else:
        expected.update(appflux=VERSIONS[version], glodium=pins["glodium"])
        projects += (957920,)
    if source == "forge":
        runtime = "47.4.0"
        selected = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                    for project, file, name, size, digest in ae2.FORGE_FILES if project in projects]
        if teams:
            selected.extend(pin for pin in ftb.pins(version) if pin["project"] in team_projects)
    else:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = {entry["project"]: entry for entry in lock["files"]}
        if source == "atm10":
            projects += (ENDER,) if teams else (FLUX, ENDER)
        selected = [files[key] for key in projects + team_projects]
    selected.extend(dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                    for project, file, name, size, digest in EXTRA.get(version, ()) if not teams or project == ENDER)
    for item in selected:
        pack.download(item, game)
    return runtime, expected, {"source": source, "files": selected}
