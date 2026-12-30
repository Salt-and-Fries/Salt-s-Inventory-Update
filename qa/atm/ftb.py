"""Native FTB sidebar providers, with the pack releases where applicable."""
import json
from pathlib import Path
from . import fts, pack, tooltips


PROFILES = {
    "1.20.1": ("47.4.0", {
        "architectury": "9.2.14", "ftblibrary": "2001.2.13", "ftbteams": "2001.3.2",
        "ftbquests": "2001.4.22", "ftbchunks": "2001.3.9", "ftbessentials": "2001.2.4",
        "ftbultimine": "2001.1.8",
    }),
    "1.21.1": ("atm10", {
        "architectury": "13.0.12", "ftblibrary": "2101.1.41", "ftbteams": "2101.1.12",
        "ftbquests": "2101.1.42", "ftbchunks": "2101.1.25", "ftbessentials": "2101.1.10",
        "ftbultimine": "2101.1.16",
    }),
    "1.21.11": ("21.11.44", {
        "architectury": "19.0.1", "ftblibrary": "2111.1.1", "ftbteams": "2111.1.1",
        "ftbquests": "2111.1.5", "ftbchunks": "2111.1.1", "ftbessentials": "2111.1.1",
        "ftbultimine": "2111.1.1",
    }),
    "26.1.2": ("atm11", {
        "ftblibrary": "26.1.2.13", "ftbteams": "26.1.2.5", "ftbquests": "26.1.2.10",
        "ftbchunks": "26.1.2.11", "ftbessentials": "26.1.2.5", "ftbultimine": "26.1.2.7",
    }),
}
ROUTES = {"map", "claims", "teams", "quests", "trash"}
RANKS = {"1.20.1": "2001.1.7", "1.21.1": "2101.1.5", "1.21.11": "2111.1.0", "26.1.2": "26.1.2.5"}
RANK_ACTIONS = ("assign", "decorated", "revoke", "ordinary")
RANK_FRAMES = {"rank-" + action + suffix for action in RANK_ACTIONS for suffix in ("-query", "-feedback")}
ULTIMINE_FRAMES = {"ultimine-hold", "ultimine-wheel", "ultimine-release"}
XMOD = {"1.20.1": "2.1.3", "1.21.1": "21.1.15", "1.21.11": "21.11.0", "26.1.2": "26.1.2.6"}
JEI_PAGES = ("ftb-crate", "ftb-reward")
BARRIER_FRAMES = {"ftb-barrier-gold", "ftb-barrier-emerald", "ftb-barrier-release"}
JADE_LOOKUPS = {"jade-recipes", "jade-uses"}


def configure(version, game):
    """One searchable quest and one guaranteed crate reward in the disposable quest file."""
    root = game / "config/ftbquests/quests"
    suffix = ".json5" if version == "26.1.2" else ".snbt"

    def write(path, contents):
        dest = root / (path + suffix)
        dest.parent.mkdir(parents=True, exist_ok=True)
        # Quoted keys and comma-separated fields are valid in both FTB formats.
        dest.write_text(json.dumps(contents), encoding="utf8")

    def item(identifier, name):
        stack = "minecraft:" + name
        if version != "1.20.1":
            stack = {"id": stack, "count": 1}
        return {"id": identifier, "type": "item", "item": stack}

    # 26.1.2.10 requires six book defaults in addition to the format version.
    # Match ATM11's quests/data.json5 without importing pack-specific reward items.
    if suffix == ".json5":
        write("data", {"version": 13, "default_reward_team": False, "default_consume_items": False,
                       "default_autoclaim_rewards": "disabled",
                       "default_quest_shape": "circle", "default_quest_disable_jei": False,
                       "drop_loot_crates": False})
    write("chapters/expedition", {
        "id": "6156500000000001", "filename": "expedition", "order_index": 0,
        # 2111.1.5's Chapter.readData requires the field even to inherit the book's default.
        **({"default_quest_shape": ""} if version == "1.21.11" else {}),
        "quests": [{"id": "6156500000000002", "x": 0.0, "y": 0.0,
                    "tasks": [item("6156500000000003", "nautilus_shell")],
                    "rewards": [item("6156500000000004", "heart_of_the_sea")]}],
    })
    write("reward_tables/expedition", {
        "id": "6156500000000005", "loot_size": 1, "order_index": 0,
        "loot_crate": {"string_id": "expedition", "color": 4237055,
                       "drops": {"boss": 0, "monster": 0, "passive": 0}},
        "rewards": [item("6156500000000006", "echo_shard")],
    })


def evidence(version, loader):
    frames = {"ftb-native", "ftb-inventory", "ftb-moved", "ftb-return", "ftb-machine",
              "ftb-trash-filled", "ftb-trash-empty"}
    checks = {"ftb-native-controls", "ftb-single-widget", "ftb-matches-native", "ftb-preview-hover",
              "ftb-viewport-anchor", "ftb-cancelled", "ftb-no-layout-change", "ftb-stale-press",
              "ftb-restored-widget", "ftb-machine-captured-session", "ftb-machine-window-size-positive",
              "ftb-machine-only", "ftb-machine-session-closed", "ftb-trash-menu", "ftb-trash-server",
              "ftb-trash-stored", "ftb-trash-fresh", "ftb-trash-deleted", "ftb-trash-reopen",
              "ftb-trash-again-hover", "ftb-trash-again-return", "ftb-trash-again-restored"}
    checks.update({"ftb-named-title", "ftb-named-server", "ftb-trash-directed-sent", "ftb-trash-directed-server"})
    if version == "1.21.1":
        checks.update({"ftb-quests-automatic-return", "ftb-trash-same-session"})
    frames.update(RANK_FRAMES)
    frames.update((*JEI_PAGES, "ftb-reward-detail"))
    checks.update(page + "-" + part for page in JEI_PAGES for part in ("recipe", "server"))
    checks.update({"ftb-reward-open", "ftb-reward-restored"})
    if version == "1.21.11":
        checks.add("ftb-reward-preflight")
    checks.update({"rank-setup", "rank-active", "rank-cleanup"})
    if version in tooltips.PACK_JADE and loader == "neoforge":
        frames.update(BARRIER_FRAMES)
        frames.update(JADE_LOOKUPS)
        frames.add("jade-quest-book")
        checks.update({"tooltips-bound", "jade-quest-item", "jade-quest-owner", "tooltips-clean"})
        checks.update(JADE_LOOKUPS)
        checks.update(name + "-return" for name in JADE_LOOKUPS)
        checks.add("jade-lookup-server")
        checks.update("ftb-barrier-" + part for part in ("place", "first", "update", "changed", "remove", "clear"))
    if version == "26.1.2" and loader == "neoforge":
        checks.update({"rank-assigned-refresh", "rank-revoked-refresh"})
    checks.update({"ftb-named-craft-sent", "ftb-named-craft-retained"})
    checks.update("ftb-named-" + phase + "-server" for phase in ("blocked", "split", "craft"))
    checks.update(owner + "-" + stage for owner in ("ftb-named", "ftb-trash") for stage in (
        "menu-type", "sort-role", "sort-client", "sort-server", "request-sent", "request-client", "request-server"))
    routes = ROUTES
    if version != "1.20.1":
        routes = routes | {"library", "ultimine"}
        frames.add("ftb-edit")
        checks.update(("ftb-edit-mode", "ftb-edit-selection", "ftb-release-outside", "ftb-release-across"))
    else:
        checks.add("ftb-legacy-right-click")
        frames.update(ULTIMINE_FRAMES)
        checks.update({"ultimine-setup", "ultimine-selection", "ultimine-shape", "ultimine-clear", "ultimine-server"})
    if version == "26.1.2":
        checks.add("ftb-ultimine-caption")
    if (version, loader) in {("1.20.1", "forge"), ("26.1.2", "neoforge")}:
        checks.add("ftb-operator-baseline")
        for toggle in ("night", "day", "rain", "clear", "creative", "survival"):
            checks.update({f"ftb-{toggle}-hover", f"ftb-{toggle}-server"})
    for route in routes:
        frames.add(f"ftb-{route}")
        checks.update(f"ftb-{route}-{phase}" for phase in ("hover", "open", "return", "restored"))
    return frames, checks


def pins(version, *, sidebar=False):
    # These releases share the Library and Architectury artifacts with Smart Filter.
    projects = {419699, 404465, 438495}
    if sidebar:
        projects.update((238222, 1689768))
    shared = [f for f in fts.pins(version) if f["project"] in projects]
    releases = json.loads(Path(__file__).with_name("ftb.json").read_bytes())
    return shared + releases[version] + ([releases["ranks"][version], releases["xmod"][version]] if sidebar else [])


def stage(version, game, *, sidebar=False):
    source, expected = PROFILES[version]
    if sidebar:
        expected = dict(expected, ftbranks=RANKS[version], ftbxmodcompat=XMOD[version])
    if source.startswith("atm"):
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        by_path = {pin["path"]: pin for pin in lock["files"]}
        files = []
        for mod, release in expected.items():
            if mod == "ftbxmodcompat":
                files.append(by_path[f"mods/ftb-xmod-compat-neoforge-{release}.jar"])
                continue
            name = (f"architectury-{release}-neoforge" if mod == "architectury"
                    else f"ftb-{mod[3:]}-neoforge-{release}")
            files.append(by_path[f"mods/{name}.jar"])
        if sidebar:
            files.extend(f for f in lock["files"] if f["project"] in (238222, 1689768, 324717))
            expected["jade"] = tooltips.PACK_JADE[version]
    else:
        runtime, files = source, pins(version, sidebar=sidebar)
    if sidebar:
        expected.update({mod: fts.PROFILES[version][1][mod] for mod in ("jei", "mezz_config")})
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": source, "files": files}
