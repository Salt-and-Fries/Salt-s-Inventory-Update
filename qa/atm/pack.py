"""Reconstruct one locked, unmodified ATM client pack on a GitHub-hosted runner."""
import argparse
from concurrent.futures import ThreadPoolExecutor, as_completed
import hashlib
from http.client import HTTPException
import json
import os
from pathlib import Path
import re
import shutil
import stat
import tempfile
import time
from urllib.error import HTTPError, URLError
from urllib.parse import quote, urlsplit
from urllib.request import HTTPRedirectHandler, Request, build_opener
from zipfile import ZipFile


LOCKS = {"atm10": "pack10.json", "atm11": "pack11.json"}
DIRECTORIES = {"mods": ".jar", "resourcepacks": ".zip", "shaderpacks": ".zip"}
MIB = 1024 * 1024


class StageError(Exception):
    """A failure safe to include in a public staging report."""


def parts(path):
    names = path.split("/")
    if (any(name in ("", ".", "..") for name in names)
            or re.search(r"[:\\\x00-\x1f]", path)):
        raise StageError("Unsafe relative path")
    return names


def validate_lock(lock):
    export = lock["export"]
    if len(parts(export["path"])) != 1 or not export["path"].endswith(".zip"):
        raise StageError("Invalid export path")
    ids = set()
    paths = set()
    projects = set()
    for pin in [export, *lock["files"]]:
        path, file_id = pin["path"], pin["file"]
        if (not isinstance(file_id, int) or file_id <= 0 or file_id in ids
                or path.casefold() in paths or not 0 < pin["size"] <= 512 * MIB
                or not re.fullmatch("[0-9a-f]{128}", pin["sha512"])):
            raise StageError("Invalid or duplicate file pin")
        ids.add(file_id)
        paths.add(path.casefold())
        if pin is export:
            continue
        names = parts(path)
        if (len(names) != 2 or names[0] not in DIRECTORIES
                or not names[1].endswith(DIRECTORIES[names[0]])
                or pin["project"] <= 0 or pin["project"] in projects):
            raise StageError("Invalid or duplicate project pin")
        projects.add(pin["project"])


def read_lock(pack):
    lock = json.loads(Path(__file__).with_name(LOCKS[pack]).read_bytes())
    validate_lock(lock)
    return lock


def retain_siu(mc, mods, subjects, destination):
    """Retain only the two verified SIU jars, never a pack dependency or test driver."""
    hashes = []
    destination.mkdir(parents=True)
    for family, artifact in (("core", "salts_inventory_update"), ("compatibility", "salts_inventory_compat")):
        candidates = [entry for entry in subjects if entry["family"] == family]
        if len(candidates) != 1:
            raise StageError(f"Expected one staged SIU {family} jar")
        subject, = candidates
        name = subject["filename"]
        if not re.fullmatch(re.escape(f"{artifact}-{mc}-NeoForge-") + r"[0-9][a-zA-Z0-9.+_-]*\.jar", name):
            raise StageError(f"Unexpected SIU {family} artifact")
        source = mods / name
        if source.is_symlink() or not source.is_file():
            raise StageError(f"Missing regular SIU {family} jar")
        copy = destination / name
        shutil.copyfile(source, copy)
        with copy.open("rb") as stream:
            digest = hashlib.file_digest(stream, "sha256").hexdigest()
        if digest != subject["sha256"]:
            raise StageError(f"Changed SIU {family} artifact")
        hashes.append(f"{digest}  {name}\n")
    (destination / "SHA256SUMS").write_text("".join(hashes), encoding="ascii", newline="\n")


class CdnRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        url = urlsplit(newurl)
        if url.scheme != "https" or not (url.hostname or "").endswith(".forgecdn.net"):
            raise StageError("Unexpected CDN redirect")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def download(pin, root):
    """Stream into the private temporary tree. Never accept a partial file."""
    target = root / pin["path"]
    target.parent.mkdir(parents=True, exist_ok=True)
    fid = pin["file"]
    location = f"files/{fid // 1000}/{fid % 1000:03d}/{quote(target.name, safe='')}"
    opener = build_opener(CdnRedirect())
    for attempt in range(4):
        host = "edge" if attempt % 2 == 0 else "mediafilez"
        request = Request(f"https://{host}.forgecdn.net/{location}",
                          headers={"User-Agent": "SIU-Compatibility-QA/1.0"})
        delay = 2 ** (attempt + 1)
        digest = hashlib.sha512()
        written = 0
        try:
            with opener.open(request, timeout=90) as response, target.open("xb") as out:
                while data := response.read(MIB):
                    written += len(data)
                    if written > pin["size"]:
                        raise StageError(f"File {fid} exceeded its pinned size")
                    digest.update(data)
                    out.write(data)
            if written == pin["size"]:
                if digest.hexdigest() != pin["sha512"]:
                    raise StageError(f"File {fid} SHA-512 mismatch")
                return written
            reason = "truncated response"
        except HTTPError as exc:
            with exc:
                reason = f"HTTP {exc.code}"
                if exc.code not in (408, 429, 500, 502, 503, 504):
                    raise StageError(f"File {fid} unavailable ({reason})") from exc
                retry = exc.headers.get("Retry-After", "")
                if retry.isdigit():
                    delay = max(delay, int(retry))
        except (TimeoutError, ConnectionError, URLError, HTTPException) as exc:
            reason = type(exc).__name__
        target.unlink(missing_ok=True)
        if attempt == 3 or delay > 60:
            raise StageError(f"File {fid} download failed ({reason})")
        time.sleep(delay)


def validate_manifest(manifest, lock):
    expected = {
        "manifestType": "minecraftModpack", "manifestVersion": 1, "overrides": "overrides",
        "name": lock["name"], "version": lock["version"],
        "minecraft": {
            "version": lock["minecraft"], "recommendedRam": lock["recommendedRam"],
            "modLoaders": [{"id": "neoforge-" + lock["neoforge"], "primary": True}],
        },
    }
    if any(manifest.get(key) != value for key, value in expected.items()):
        raise StageError("Export identity or loader differs from lock")
    files = manifest["files"]
    pins = {(f["project"], f["file"]) for f in lock["files"]}
    if (len(files) != len(pins) or any(f.get("required") is not True for f in files)
            or {(f["projectID"], f["fileID"]) for f in files} != pins):
        raise StageError("Manifest file selection differs from lock")


def stage_client_config(export, game, name):
    """Share the pinned pack download across the clients in one focused fixture."""
    if len(parts(name)) != 1 or not name.endswith(".toml"):
        raise StageError("Unexpected client config name")
    root = game.parent / "config-inputs"
    archive = root / export["path"]
    if not archive.exists():
        download(export, root)
    else:
        with archive.open("rb") as source:
            if hashlib.file_digest(source, "sha512").hexdigest() != export["sha512"]:
                raise StageError("Existing client export has changed")
    target = game / "config" / name
    target.parent.mkdir(parents=True, exist_ok=True)
    with ZipFile(archive) as contents:
        member = contents.getinfo("overrides/config/" + name)
        if member.file_size > MIB:
            raise StageError("Oversized client config")
        with target.open("xb") as output:
            output.write(contents.read(member))
    return "config/" + name


def unpack(export, game, lock):
    """Keep the entire overrides tree, including its own mods, byte for byte."""
    with ZipFile(export) as archive:
        entries = archive.infolist()
        if len(entries) > 12000 or sum(i.file_size for i in entries) > 512 * MIB:
            raise StageError("Oversized export")
        reserved = {"overrides/" + pin["path"].casefold() for pin in lock["files"]}
        files = []
        for entry in entries:
            path = entry.orig_filename.removesuffix("/")
            kind = stat.S_IFDIR if entry.is_dir() else stat.S_IFREG
            if (entry.file_size > 64 * MIB or stat.S_IFMT(entry.external_attr >> 16) not in (0, kind)
                    or path.casefold() in reserved):
                raise StageError("Oversized, special or duplicate export entry")
            reserved.add(path.casefold())
            if path == "manifest.json" and not entry.is_dir():
                continue
            names = parts(path)
            if names[0] != "overrides" or (len(names) == 1 and not entry.is_dir()):
                raise StageError("Unexpected export entry")
            files.append((entry, game.joinpath(*names[1:])))
        validate_manifest(json.loads(archive.read("manifest.json")), lock)
        if sum(not entry.is_dir() for entry, _ in files) != lock["overrides"]:
            raise StageError("Override count differs from lock")
        for entry, dest in files:
            if entry.is_dir():
                dest.mkdir(parents=True, exist_ok=True)
            else:
                dest.parent.mkdir(parents=True, exist_ok=True)
                with archive.open(entry) as source, dest.open("xb") as out:
                    shutil.copyfileobj(source, out, MIB)


def verify_modlist(game, expected):
    """Cross-check all JARs against the pack author's Crash Assistant inventory."""
    modlist = json.loads((game / "config/crash_assistant/modlist.json").read_bytes())
    jars = {p.name: p for p in (game / "mods").glob("*.jar")}
    if set(jars) != {name for name in modlist if name.endswith(".jar")}:
        raise StageError("JAR list differs from the exported mod list")
    candidates = {module: [] for module in expected}
    for name, path in jars.items():
        info = modlist[name]
        with path.open("rb") as stream:
            if hashlib.file_digest(stream, "sha1").hexdigest() != info["modrinthHash"]:
                raise StageError("JAR content differs from the exported mod list")
        if info.get("modId") in candidates:
            candidates[info["modId"]].append(info["version"])
    for module, versions in candidates.items():
        versions.sort()
        if expected[module] not in versions:
            raise StageError("Expected module version missing from export")
    return candidates


def stage(lock, game):
    if game.exists() or game.is_symlink():
        raise StageError("Game directory must be new")
    game.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=game.parent) as temp:
        root = Path(temp)
        tree = root / "game"
        export = lock["export"]
        verified = download(export, root)
        unpack(root / export["path"], tree, lock)
        with ThreadPoolExecutor(max_workers=4) as pool:
            tasks = [pool.submit(download, pin, tree) for pin in lock["files"]]
            try:
                for index, task in enumerate(as_completed(tasks), 1):
                    verified += task.result()
                    if index % 50 == 0:
                        print(f"Verified {index}/{len(tasks)} manifest downloads", flush=True)
            finally:
                for task in tasks:
                    task.cancel()
        candidates = verify_modlist(tree, lock["expectedModules"])
        counts = {folder: len(list((tree / folder).glob("*" + suffix)))
                  for folder, suffix in DIRECTORIES.items()}
        tree.rename(game)
    return {"counts": counts, "verifiedBytes": verified, "moduleCandidates": candidates,
            "overrideFiles": lock["overrides"], "observedModules": None}


def hosted_paths(game, report):
    if (os.environ.get("GITHUB_ACTIONS") != "true"
            or os.environ.get("RUNNER_ENVIRONMENT") != "github-hosted"
            or os.environ.get("RUNNER_OS") != "Linux" or not os.environ.get("RUNNER_TEMP")):
        raise StageError("Staging requires GitHub-hosted Linux")
    root = Path(os.environ["RUNNER_TEMP"]).resolve(strict=True)
    for path in (game, report):
        if (not path.is_absolute() or path.resolve() != path or not path.is_relative_to(root)
                or path.exists() or path.is_symlink()):
            raise StageError("Outputs must be new absolute paths under RUNNER_TEMP")
    if report.is_relative_to(game) or game.is_relative_to(report):
        raise StageError("Keep staging reports separate from game files")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("pack", choices=LOCKS)
    parser.add_argument("--game-dir", type=Path, required=True)
    parser.add_argument("--report", type=Path, required=True)
    args = parser.parse_args()
    try:
        hosted_paths(args.game_dir, args.report)
    except StageError as exc:
        parser.error(str(exc))
    args.report.parent.mkdir(parents=True, exist_ok=True)
    result = {"pack": args.pack, "sha": os.environ["GITHUB_SHA"], "status": "failed"}
    try:
        lock = read_lock(args.pack)
        result.update({key: lock[key] for key in (
            "version", "minecraft", "neoforge", "recommendedRam", "expectedModules", "export")})
        result["manifestFiles"] = len(lock["files"])
        result.update(stage(lock, args.game_dir))
        result["status"] = "staged"
    except Exception as exc:
        # Never include request headers, exception URLs or runner paths in artifacts.
        result["error"] = str(exc) if isinstance(exc, StageError) else type(exc).__name__
    with args.report.open("x", encoding="utf-8") as out:
        json.dump(result, out, indent=2)
        out.write("\n")
    print(json.dumps(result))
    return int(result["status"] != "staged")


def check_scripts(scenario, loaded):
    scripts = ({"kubejs": "2101.7.2-build.381", "kubejstweaks": "1.0.7", "ponderjs": "1.21.1-2.4.0"}
               if scenario == "atm10" else {"kubegroovy": "1.0.4+26.1.2-neoforge"})
    for mod, version in scripts.items():
        if loaded.get(mod) != version:
            raise RuntimeError(f"Expected {scenario} {mod} {version}, observed {loaded.get(mod)}")


def check_overlay_mods(loaded):
    # NeoForge chooses one of each bundled renderer from several carrier JARs.
    for mod, version in (("fabric_renderer_api_v1", "3.4.1+9125b6dc19"),
                         ("flywheel", "1.0.6"), ("ftbquestslangsplitter", "1.0.7")):
        if loaded.get(mod) != version:
            raise RuntimeError(f"Expected ATM10 {mod} {version}, observed {loaded.get(mod)}")


if __name__ == "__main__":
    raise SystemExit(main())
