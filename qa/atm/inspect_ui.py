"""Identify UI owners, structure templates and bundled releases on a hosted runner.

Only names, sizes, digests and reference evidence leave the job. Never import
publisher code or extract archive paths. Hits require human inspection. A
clean scan alone cannot rule out an inherited UI or reflective behavior.
"""
from collections import Counter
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


def requests(scope=None):
    """Group aliases and embedded modules by the URL of the file we actually read."""
    pins = []
    for name in (("inspection.csv", "routes.csv") if scope else ("inspection.csv",)):
        with HERE.joinpath(name).open(encoding="utf8") as handle:
            pins.extend(csv.DictReader(handle))
    projects = {p["project"] for p in pins}
    by_file = {p["file"]: p for p in pins}
    sources = {}
    selected = set()
    with CATALOG.open(encoding="utf8") as handle:
        for row in csv.DictReader(handle):
            if scope:
                if row["audit"] != scope:
                    continue
            elif row["project"] not in projects or row["distribution"] != "Project listing":
                continue
            url = row["upstream"]
            key = url.rsplit("/", 1)[1]
            if url.startswith("https://www.curseforge.com/"):
                owner = url.split("/")[-3] if scope else row["project"]
                if by_file[key]["project"] != owner:
                    raise ValueError(f"Incorrect project for {url}")
                pin = by_file[key]
            elif re.fullmatch(r"https://modrinth.com/mod/[\w-]+/version/\w+", url):
                pin = dict(file=key, modrinth=url.split("/")[4], project=row["project"])
            else:
                raise ValueError(f"Unknown source {url}")
            selected.add(pin["project"])
            entry = sources.setdefault(url, dict(pin=pin, targets=[]))
            target = row["minecraft"] + ":" + row["loader"]
            if target not in entry["targets"]:
                entry["targets"].append(target)
    for name in ("atm10", "atm11"):
        for item in pack.read_lock(name)["files"]:
            key = str(item["file"])
            if key not in by_file or (scope and by_file[key]["project"] not in selected):
                continue
            pin = by_file[key]
            if int(pin["curseforge"]) != item["project"] or item["size"] != int(pin["bytes"]):
                raise ValueError(f"Pack file mismatch {key}")
            pin["sha512"] = item["sha512"]
            url = "https://www.curseforge.com/minecraft/mc-mods/" + pin["project"] + "/files/" + key
            sources.setdefault(url, dict(pin=pin, targets=[]))["targets"].append(name)
    if scope:
        with CATALOG.with_name("route-files.csv").open(encoding="utf8") as handle:
            hashes = {row["upstream"]: row["sha512"] for row in csv.DictReader(handle) if row["scope"] == scope}
        for url, entry in sources.items():
            entry["owners"] = True
            entry["expected_hash"] = hashes[url]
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
                raise ValueError("Release differs from the recorded inspection digest")
            return dict(project=pin["project"], targets=entry["targets"], **result)
        except (URLError, HTTPException, OSError, BadZipFile, ValueError, EOFError, zlib.error) as exc:
            if attempt == 2:
                return dict(project=pin["project"], targets=entry["targets"], error=str(exc)[:200])
            time.sleep(2 ** attempt)


CONTAINER = re.compile(r"(?:^|/)(?:AbstractContainerScreen|AbstractContainerMenu|MenuProvider|MenuType|MenuScreens|"
                       r"class_(?:1703|3916|3917|465|3929))$")


def archive_tree(node):
    yield node
    for child in node["bundled"].values():
        yield from archive_tree(child)


def route_record(scope, url, release):
    """Retain candidate owner names and counts after the full job artifact expires."""
    nodes = list(archive_tree(release))
    signals, containers = Counter(), set()
    for node in nodes:
        for group, hits in node["hits"].items():
            signals[group] += len(hits)
        for name, refs in node["references"].items():
            if name.endswith(".class") and any(CONTAINER.search(ref) for ref in refs):
                containers.add(name[:-6].split("/")[-1])
    return dict(scope=scope, project=release["project"], upstream=url, targets=" ".join(release["targets"]),
                sha512=release["sha512"], classes=sum(x["classes"] for x in nodes), bundled=len(nodes) - 1,
                signals=" ".join(f"{name}={n}" for name, n in sorted(signals.items())),
                containers=" ".join(sorted(containers)))


def write_evidence(sources, handle, sha, *, scope=None, records=None):
    # Do not hold an entire loader catalog and its nested class references in
    # memory while waiting for a slow CDN. Only the current batch is retained.
    missing, damaged = [], []
    handle.write('{"sha":' + json.dumps(sha) + ',"releases":{')
    urls = list(sources)
    with ThreadPoolExecutor(max_workers=4) as pool:
        for start in range(0, len(urls), 16):
            batch = urls[start:start + 16]
            results = pool.map(audit, (sources[url] for url in batch))
            for i, (url, result) in enumerate(zip(batch, results, strict=True)):
                if start or i:
                    handle.write(",\n")
                handle.write(json.dumps(url) + ":" + json.dumps(result, separators=(",", ":")))
                if "error" in result:
                    missing.append(url)
                elif scope:
                    records.append(route_record(scope, url, result))
                if count := unreadable(result):
                    damaged.append((result["project"], result["targets"], count))
    handle.write("}}\n")
    return missing, damaged


def main():
    import argparse

    parser = argparse.ArgumentParser()
    options = parser.add_mutually_exclusive_group()
    options.add_argument("--passive", action="store_true")
    options.add_argument("--scope", choices=("native", "shared", "inspect"))
    args = parser.parse_args()
    scope = args.scope.title() if args.scope else None
    sources = requests(scope)
    if args.passive:
        sources = passive_sources(sources)
    folder = Path("build/ci-reports")
    folder.mkdir(parents=True, exist_ok=True)
    records = []
    with (folder / "inspection.json").open("w", encoding="utf8") as handle:
        missing, damaged = write_evidence(sources, handle, os.environ["GITHUB_SHA"], scope=scope, records=records)
    if records:
        with (folder / "route-files.csv").open("w", encoding="utf8", newline="") as handle:
            writer = csv.DictWriter(handle, fieldnames=list(records[0]), lineterminator="\n")
            writer.writeheader()
            writer.writerows(sorted(records, key=lambda record: record["upstream"]))
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf8") as report:
        print(f"Scanned {len(sources)-len(missing)} of {len(sources)} publisher files. "
              "This is static inspection. No gameplay was exercised.", file=report)
        if damaged:
            print("\n|Publisher project|Targets|Unreadable templates|\n|---|---|---|", file=report)
            for project, targets, count in damaged:
                print(f"|{project}|{', '.join(targets)}|{count}|", file=report)
    if missing or damaged:
        raise RuntimeError(f"{len(missing)} unreadable releases and {len(damaged)} with damaged structures. "
                           "See inspection.json for archive and member details.")


if __name__ == "__main__":
    main()
