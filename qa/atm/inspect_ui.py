"""Inspect ambiguous and apparently UI-free releases on a hosted runner.

Only names, sizes, digests and reference evidence leave the job. Never import
publisher code or extract archive paths. Hits require human inspection. A
clean scan alone cannot rule out an inherited UI or reflective behavior.
"""
from concurrent.futures import ThreadPoolExecutor
import csv
import gzip
import hashlib
from http.client import HTTPException
import io
import json
import os
from pathlib import Path
import re
import sys
import time
import zlib
from urllib.error import URLError
from urllib.parse import quote, urlsplit
from urllib.request import Request, build_opener
from zipfile import BadZipFile, ZipFile

from . import pack

HERE = Path(__file__).parent
CATALOG = HERE.parents[1] / "compatibility/atm/targets.csv"
MAX_DOWNLOAD = 100 << 20
PATTERNS = {
    "menu": rb"world/inventory/|MenuType|MenuProvider|ScreenHandler|ContainerScreen|openMenu|openContainer|"
            rb"class_(?:1703|1717|1735|1746|3916|3917|465)(?!\d)|(?:Menu|Slots?|Container)(?:\$|[;<]|$)",
    "screen": rb"client/gui/|[a-z]Screen\b|ScreenEvent|ScreenRegistry|ScreenFactory|AutoConfig|ConfigScreen|"
              rb"class_(?:310|327|332|437|490|481|HandledScreen|339)(?!\d)",
    "input": rb"KeyMapping|KeyBinding|MouseHandler|KeyboardHandler|mouseClicked|mouseScrolled|keyPressed|"
             rb"registerKey|[kK]eybind|class_(?:304|309|312)(?!\d)",
    "overlay": rb"[Tt]ooltip|[oO]verlay|[hH][uU][dD][A-Z]|GuiGraphics|RenderGui|DrawContext|"
               rb"ItemDecorator|class_(?:329|5684|5632|1836)(?!\d)",
    "shared": rb"CreativeModeTab|CreativeTab|ItemGroup|appendHoverText|[Jj][Ee][Ii][Pp]lugin|RecipeCategory|"
              rb"/(?:jei|rei|emi|jade)/|class_(?:1761|1762|7706)(?!\d)",
    "messages": rb"sendSystemMessage|displayClientMessage|sendMessage|sendFeedback|setActionBar|setOverlayMessage|"
                rb"sendClientMessage|method_(?:7353|7435|43496)(?!\d)",
}
RULES = [(name, re.compile(expr)) for name, expr in PATTERNS.items()]
RESOURCE = re.compile(r"/(?:gui|screen|screens|hud|overlays|tooltip|tooltips|font)/|(?:menu|screen|keybind|overlay)\.", re.I)
TRANSLATION = re.compile(rb'"(?:[^"]{0,160}\.)?(?:container|screen|gui|key|keybind|overlay|tooltip|hud|itemGroup|config|message)\.', re.I)

ASSET = re.compile(r"(?:^|/)assets/")
DATA = re.compile(r"(?:^|/)data/[^/]+/([^/]+)/")
COMMAND = re.compile(rb"(?:^|\brun\s+)\s*\$?/?(?:minecraft:)?(tellraw|title|bossbar|say|tell|msg|dialog|"
                     rb"scoreboard\s+objectives\s+setdisplay)\b", re.M)
BOOK = re.compile(rb"\b(written_book(?:_content)?|writable_book|clickEvent|click_event|show_dialog)\b")
TEMPLATE = re.compile(rb"\bminecraft:(barrel|(?:trapped_|ender_)?chest|(?:[a-z_]+_)?shulker_box|furnace|"
                      rb"blast_furnace|smoker|hopper|dispenser|dropper|brewing_stand|lectern|chiseled_bookshelf|"
                      rb"crafter|crafting_table|cartography_table|stonecutter|smithing_table|grindstone|loom|"
                      rb"(?:damaged_|chipped_)?anvil|enchanting_table|beacon|jukebox|decorated_pot|"
                      rb"command_block|structure_block|[a-z_]+_sign)\b")
MAX_TEMPLATE = 64 << 20


def inspect_data(jar, item, kind, hits, damaged):
    name = item.filename
    if kind in ("dialog", "dialogs", "patchouli_books", "guidebooks"):
        hits.setdefault("pages", {})[name] = kind
    if name.endswith(".mcfunction"):
        match = COMMAND.search(jar.read(item))
        if match:
            hits.setdefault("command", {})[name] = match[1].decode("ascii")
    elif name.endswith(".json"):
        body = jar.read(item)
        if kind in ("advancement", "advancements") and re.search(rb'"display"\s*:', body):
            hits.setdefault("advancement", {})[name] = "display"
        if kind in ("recipe", "recipes"):
            hits.setdefault("recipes", {})[name] = "recipe"
        if BOOK.search(body):
            hits.setdefault("pages", {})[name] = "book or click event"
    elif name.endswith(".nbt") and kind in ("structure", "structures"):
        body = jar.read(item)
        if body.startswith(b"\x1f\x8b"):
            # Preserve the rest of the archive when a publisher template is
            # truncated. A partial result still fails the aggregate audit.
            try:
                with gzip.GzipFile(fileobj=io.BytesIO(body)) as stream:
                    body = stream.read(MAX_TEMPLATE + 1)
            except (gzip.BadGzipFile, EOFError, zlib.error) as exc:
                damaged[name] = str(exc)[:160]
                return
        if len(body) > MAX_TEMPLATE:
            raise ValueError("Structure exceeds inspection budget")
        # Palette strings are leads only. A template may be unused, or a
        # processor may change its blocks when the structure is placed.
        blocks = sorted({m[1].decode("ascii") for m in TEMPLATE.finditer(body)})
        if blocks:
            hits.setdefault("template", {})[name] = ",".join(blocks)
        if BOOK.search(body):
            hits.setdefault("pages", {})[name] = "book or click event"


# A ModContainer or an EquipmentSlot descriptor can produce the same broad hit
# as a real inventory. Preserve the referenced types and the owning class so
# each apparently passive project can be reviewed without guessing from counts.
GAME_TYPE = re.compile(rb"net[/\.]minecraft[/\.](?!forge[/\.])[\w$./]{1,235}")
NAMED_TYPE = re.compile(rb"(?:[\w$]{1,128}/){1,24}[\w$]{0,128}(?:Menu|Screen|Slots?|Container|Widget|Overlay|Hud|Gui)\b")
MAX_EXPANDED = 500 << 20


def references(body):
    return sorted({m[0].decode("ascii").replace(".", "/") for rule in (GAME_TYPE, NAMED_TYPE)
                   for m in rule.finditer(body)})


def inspect(data, *, owners=False, budget=None, depth=0):
    hits = {}
    links, bundled = {}, {}
    counts = dict(classes=0, assets=0)
    nested = []
    damaged = {}
    with ZipFile(io.BytesIO(data)) as jar:
        if budget is None:
            budget = [MAX_EXPANDED]
        budget[0] -= sum(f.file_size for f in jar.infolist())
        if budget[0] < 0 or depth > 5:
            raise ValueError("Uncompressed archive exceeds inspection budget")
        for item in jar.infolist():
            name = item.filename
            if item.is_dir():
                continue
            if name.lower().endswith(".jar"):
                nested.append(name)
                if owners:
                    bundled[name] = inspect(jar.read(item), owners=True, budget=budget, depth=depth + 1)
            elif name.endswith(".class") or name.endswith((".js", ".kts", ".zs", ".mixins.json")):
                body = jar.read(item)
                counts["classes"] += int(name.endswith(".class"))
                if owners:
                    links[name] = references(body)
                for tag, rule in RULES:
                    match = rule.search(body)
                    if match:
                        hits.setdefault(tag, {})[name] = match[0].decode("ascii")
            elif match := DATA.search(name):
                inspect_data(jar, item, match[1], hits, damaged)
            elif "blueprints/" in name and name.endswith(".blueprint"):
                hits.setdefault("blueprint", {})[name] = "preview"
            elif ASSET.search(name):
                counts["assets"] += 1
                if '/patchouli_books/' in name or '/guidebooks/' in name:
                    hits.setdefault('pages', {})[name] = 'resource book'
                if RESOURCE.search(name):
                    hits.setdefault("art", {})[name] = "asset"
                if "/lang/" in name and name.endswith((".json", ".lang")) and TRANSLATION.search(jar.read(item)):
                    hits.setdefault("text", {})[name] = "translation"
    if owners:
        counts.update(references=links, bundled=bundled)
    return dict(**counts, nested=sorted(nested), hits=hits, damaged=damaged,
                size=len(data), sha512=hashlib.sha512(data).hexdigest())


def requests():
    with HERE.joinpath("inspection.csv").open(encoding="utf8") as handle:
        pins = list(csv.DictReader(handle))
    projects = {p["project"] for p in pins}
    by_file = {p["file"]: p for p in pins}
    sources = {}
    with CATALOG.open(encoding="utf8") as handle:
        for row in csv.DictReader(handle):
            if row["project"] not in projects or row["distribution"] != "Project listing":
                continue
            url = row["upstream"]
            key = url.rsplit("/", 1)[1]
            if url.startswith("https://www.curseforge.com/"):
                if by_file[key]["project"] != row["project"]:
                    raise ValueError(f"Incorrect project for {url}")
                pin = by_file[key]
            elif re.fullmatch(r"https://modrinth.com/mod/[\w-]+/version/\w+", url):
                pin = dict(file=key, modrinth=url.split("/")[4], project=row["project"])
            else:
                raise ValueError(f"Unknown source {url}")
            sources.setdefault(url, dict(pin=pin, targets=[]))["targets"].append(row["minecraft"] + ":" + row["loader"])
    for name in ("atm10", "atm11"):
        for item in pack.read_lock(name)["files"]:
            key = str(item["file"])
            if key not in by_file:
                continue
            pin = by_file[key]
            if int(pin["curseforge"]) != item["project"] or item["size"] != int(pin["bytes"]):
                raise ValueError(f"Pack file mismatch {key}")
            pin["sha512"] = item["sha512"]
            url = "https://www.curseforge.com/minecraft/mc-mods/" + pin["project"] + "/files/" + key
            sources.setdefault(url, dict(pin=pin, targets=[]))["targets"].append(name)
    return sources


def fetch(url, bound):
    request = Request(url, headers={"User-Agent": "Salt-and-Fries/SIU-Compatibility-Audit/1.0"})
    with build_opener(pack.CdnRedirect()).open(request, timeout=45) as response:
        data = response.read(bound + 1)
        if len(data) > bound:
            raise ValueError("Release exceeded declared size")
        return data


def download(pin, attempt):
    if "modrinth" in pin:
        info = json.loads(fetch("https://api.modrinth.com/v2/version/" + pin["file"], 2 << 20))
        if info["project_id"] != pin["modrinth"] or info["id"] != pin["file"]:
            raise ValueError("Unexpected Modrinth release identity")
        file, = [f for f in info["files"] if f["primary"]]
        url = file["url"]
        if urlsplit(url).netloc != "cdn.modrinth.com" or not url.startswith("https://"):
            raise ValueError("Unexpected Modrinth host")
        size, digest = file["size"], file["hashes"]["sha512"]
    else:
        fid = int(pin["file"])
        host = ("edge", "mediafilez")[attempt % 2]
        url = f"https://{host}.forgecdn.net/files/{fid // 1000}/{fid % 1000:03d}/{quote(pin['name'], safe='')}"
        size, digest = int(pin["bytes"]), pin.get("sha512")
    if not 0 < size <= MAX_DOWNLOAD:
        raise ValueError("Unsupported file size")
    data = fetch(url, size)
    if len(data) != size or digest and digest != hashlib.sha512(data).hexdigest():
        raise ValueError("Wrong size or digest")
    return data


def passive_sources(sources):
    # Include the installed release as well as each tagged target. A read error
    # or digest mismatch remains a hard failure, even for a no-signal archive.
    with CATALOG.open(encoding="utf8") as handle:
        projects = {row["project"] for row in csv.DictReader(handle) if row["audit"] == "None"}
    with (CATALOG.parent / "inspection.csv").open(encoding="utf8") as handle:
        hashes = {row["upstream"]: row["sha512"] for row in csv.DictReader(handle)}
    chosen = {}
    for url, entry in sources.items():
        if entry["pin"]["project"] in projects:
            chosen[url] = dict(entry, owners=True, expected_hash=hashes[url])
    if {entry["pin"]["project"] for entry in chosen.values()} != projects:
        raise ValueError("Missing publisher archive for a passive project")
    return chosen


def unreadable(result):
    return len(result.get("damaged", {})) + sum(unreadable(child) for child in result.get("bundled", {}).values())


def audit(entry):
    pin = entry["pin"]
    for attempt in range(3):
        try:
            result = inspect(download(pin, attempt), owners=entry.get("owners", False))
            if entry.get("expected_hash", result["sha512"]) != result["sha512"]:
                raise ValueError("Release differs from inspection.csv")
            return dict(project=pin["project"], targets=entry["targets"], **result)
        except (URLError, HTTPException, OSError, BadZipFile, ValueError, EOFError, zlib.error) as exc:
            if attempt == 2:
                return dict(project=pin["project"], targets=entry["targets"], error=str(exc)[:200])
            time.sleep(2 ** attempt)


def main():
    if sys.argv[1:] not in ([], ["--passive"]):
        raise SystemExit("Use inspect_ui [--passive]")
    sources = requests()
    if sys.argv[1:]:
        sources = passive_sources(sources)
    folder = Path("build/ci-reports")
    folder.mkdir(parents=True, exist_ok=True)
    with ThreadPoolExecutor(max_workers=4) as pool:
        results = dict(zip(sources, pool.map(audit, sources.values()), strict=True))
    (folder / "inspection.json").write_text(json.dumps(dict(sha=os.environ["GITHUB_SHA"], releases=results),
                                                         indent=2) + "\n", encoding="utf8")
    missing = [url for url, result in results.items() if "error" in result]
    damaged = [result for result in results.values() if unreadable(result)]
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf8") as report:
        print(f"Scanned {len(results)-len(missing)} of {len(results)} publisher files. "
              "This is static inspection. No gameplay was exercised.", file=report)
        if damaged:
            print("\n|Publisher project|Targets|Unreadable templates|\n|---|---|---|", file=report)
            for result in damaged:
                print(f"|{result['project']}|{', '.join(result['targets'])}|{unreadable(result)}|", file=report)
    if missing or damaged:
        raise RuntimeError(f"{len(missing)} unreadable releases and {len(damaged)} with damaged structures. "
                           "See inspection.json for archive and member details.")


if __name__ == "__main__":
    main()
