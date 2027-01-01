"""Run the 1.21.1 mouse suite against a loopback dedicated JVM on GitHub Actions."""
import argparse
import asyncio
import errno
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import signal
import statistics
import subprocess
import sys
import time
from shared import Pair

ROOT = Path(__file__).resolve().parents[2]
REPORT = ROOT / "build/ci-reports"
BRIDGE = ROOT / "build/dedicated-mouse"
HOST = "127.0.0.1"


class Link:
    """Preserve byte order and spacing. Each direction has its own bounded delay queue."""

    def __init__(self, delay):
        self.delay = delay
        self.samples = {"to_server": [], "to_client": []}
        self.connections = 0
        self.failures = []

    async def forward(self, reader, writer, direction):
        queue = asyncio.Queue(128)

        async def receive():
            while True:
                data = await reader.read(65536)
                await queue.put((time.monotonic(), data))
                if not data:
                    return

        async with asyncio.TaskGroup() as group:
            group.create_task(receive())
            while True:
                start, data = await queue.get()
                if not data:
                    if writer.can_write_eof() and not writer.is_closing():
                        try:
                            writer.write_eof()
                        except OSError as error:
                            # Both endpoints can finish before this half-close reaches the peer.
                            if error.errno != errno.ENOTCONN:
                                raise
                    return
                if self.delay:
                    await asyncio.sleep(max(0, start + self.delay / 1000 - time.monotonic()))
                writer.write(data)
                self.samples[direction].append((time.monotonic() - start) * 1000)
                await writer.drain()

    async def relay(self, client_in, client_out):
        self.connections += 1
        server_out = None
        try:
            server_in, server_out = await asyncio.open_connection(HOST, 25587)
            async with asyncio.TaskGroup() as both:
                both.create_task(self.forward(client_in, server_out, "to_server"))
                both.create_task(self.forward(server_in, client_out, "to_client"))
        except* (ConnectionResetError, BrokenPipeError):
            # A game process can close its channel while its peer sends the last disconnect.
            print("Peer closed TCP connection", flush=True)
        except* Exception as exc:
            self.failures.append(repr(exc))
        finally:
            client_out.close()
            if server_out:
                server_out.close()

    def report(self):
        result = dict(connections=self.connections, errors=self.failures, requested_one_way_ms=self.delay)
        for key, times in self.samples.items():
            if times:
                result[key] = dict(batches=len(times), median_ms=round(statistics.median(times), 3),
                                   minimum_ms=round(min(times), 3), max_ms=round(max(times), 3))
        return result


def log_text(role):
    return (BRIDGE / (role + ".log")).read_text(errors="replace")


def save(name, data):
    (REPORT / name).write_text(json.dumps(data, indent=2) + "\n")


async def launch(loader, role, tweaks=False, pair=None):
    server = role == "server"
    options = (["--project-cache-dir", str(BRIDGE / "server-cache"), "-PqaDedicatedServer=true", "-PqaTrace=true",
                "-PqaMouseServer=true", "-PqaUseBuiltCore=true"] if server else ["-PqaWindowControlsOnly=true"])
    if tweaks:
        options.append("-PqaMouseTweaksOnly=true")
    command = ["./gradlew", "--no-daemon", "--max-workers=2", "--no-parallel", "--console=plain",
               "-I", "functional-tests/chest-close-qa.init.gradle", "-PqaMinecraft=1.21.1",
               f"-PcompatibilityQaManifest={BRIDGE / 'core.json'}",
               f"-PqaLoader={loader}", "-PqaFullGameplay=true", "-PqaScenario=core", "-PincludeFunctionalTests=false",
               "-PsaltsSmokeRun=true", f"-PsaltsSmokeProfile=mouse-{role}", f"-PqaRunId=mouse-{role}",
               *options, f":1.21.1:{loader}:runFullGameplayQa"]
    env = dict(os.environ, SIU_MOUSE_DIR=str(BRIDGE), SIU_QA_MOUSE_ACTIONS=str(not server and not tweaks).lower(),
               SIU_QA_WORLD_TIMEOUT_MS="90000", SIU_QA_SUITE_TIMEOUT_MS="300000")
    if pair:
        env.update(SIU_MOUSE_PAIR="server" if server else "a", LP_NUM_THREADS="2")
    with (BRIDGE / f"{role}.log").open("w") as output:
        return await asyncio.create_subprocess_exec(*command, cwd=ROOT, start_new_session=True, env=env,
                                                    stdout=output, stderr=asyncio.subprocess.STDOUT)


async def finish(child):
    if child is not None and child.returncode is None:
        try:
            os.killpg(child.pid, signal.SIGTERM)
        except ProcessLookupError:
            return
        await asyncio.wait_for(child.wait(), 30)


async def run(loader, delay, tweaks, mode=None):
    BRIDGE.mkdir(parents=True)
    REPORT.mkdir(parents=True, exist_ok=True)
    folder = ROOT / "build/gameplay-qa/packaged-native"
    server_dir = folder / f"1.21.1-{loader}-mouse-server"
    client_dir = folder / f"1.21.1-{loader}-mouse-client"
    server = client = None
    link = Link(delay)
    pair = Pair(BRIDGE, REPORT, mode) if mode else None
    try:
        subprocess.run([sys.executable, "tools/prepare-compatibility-qa.py", "--minecraft", "1.21.1",
                        "--loader", loader, "--scenario", "core", "--output", str(BRIDGE / "core.json")],
                       check=True, cwd=ROOT)
        if tweaks:
            subprocess.run([sys.executable, "tools/prepare-mouse-tweaks-qa.py", "--minecraft", "1.21.1",
                            "--loader", loader], check=True, cwd=ROOT)
        server = await launch(loader, "server", pair=pair)
        async with asyncio.timeout(780):
            while not re.search(r"Done \([^)]+\)!", startup := log_text("server")):
                if server.returncode is not None or 'Uncaught exception in thread "main"' in startup:
                    raise RuntimeError("Dedicated server stopped before ready")
                await asyncio.sleep(1)
        artifact = json.loads((server_dir / "staged-artifacts.json").read_text())
        source = Path(artifact["artifact"])
        dist = ROOT / "dist/core"
        dist.mkdir(parents=True, exist_ok=True)
        copied = dist / source.name
        shutil.copy2(source, copied)
        if hashlib.sha256(copied.read_bytes()).hexdigest() != artifact["sha256"]:
            raise RuntimeError("Server artifact changed during startup")
        print(f"Server ready. Starting {loader} client, {delay} ms each way", flush=True)
        async with await asyncio.start_server(link.relay, HOST, 25588):
            client = await launch(loader, "client", tweaks, pair)
            async with asyncio.timeout(900):
                if pair:
                    await pair.play(server, client, artifact)
                while client.returncode is None:
                    if server.returncode is not None:
                        raise RuntimeError("Server exited during gameplay")
                    await asyncio.sleep(1)
        (BRIDGE / "stop").touch()
        await asyncio.wait_for(server.wait(), 120)
        if server.returncode or "DEDICATED_RELEASE_SERVER_STOPPED" not in log_text("server"):
            raise RuntimeError("Server did not shut down cleanly")
        if client.returncode:
            raise RuntimeError("Remote gameplay failed")
        report = json.loads((client_dir / "results.json").read_text())
        passed = {x["name"] for x in report["results"] if x["status"] == "PASS"}
        required = {"dedicated-server-connected", "authenticated-desktop-ready", "mouse-hand-conserved",
                    "cursor-drop-immediate-conserved", "cursor-stow-conservation", "cursor-drop-creative-burst-conserved",
                    "fast-pointer-server-conservation", "pointer-conserved-items", "boundary-server-conservation",
                    "mouse-actions-complete"}
        if tweaks:
            required = {"dedicated-server-connected", "authenticated-desktop-ready", "mouse-tweaks-installed-as-requested",
                        "optional-screen-adapter", "native-lmb-collect-server-conservation", "mt-shift-out-server-conservation",
                        "upstream-wheel-config-respected-server-conservation", "api-virtual-slot-ignored",
                        "craft-output-consumed-once", "mt-final-cleanup"}
        scope = "dedicated-mouse-tweaks" if tweaks else "dedicated-mouse-actions"
        if pair:
            pair.verify(client_dir, loader, link)
        elif (report["scope"] != scope or report["failures"] or required - passed
                or report["loader"] != loader or report["minecraft"] != "1.21.1"):
            raise RuntimeError(f"Missing dedicated mouse evidence {required - passed}")
        client_jar = json.loads((client_dir / "staged-artifacts.json").read_text())
        if tweaks:
            client_jar = next(item for item in client_jar["artifacts"] if item["family"] == "core")
        if artifact["sha256"] != client_jar["sha256"]:
            raise RuntimeError("Client and server jars differ")
        if link.failures or not all(len(t) > 20 and min(t) >= delay - 1 for t in link.samples.values()):
            raise RuntimeError("Insufficient latency evidence")
        print("Dedicated mouse PASS", link.report(), flush=True)
    finally:
        (BRIDGE / "stop").touch()
        if pair:
            await finish(pair.peer)
            pair.collect()
        await finish(client)
        await finish(server)
        save("latency.json", link.report())
        roles = [("server", server_dir), ("client", client_dir)]
        if pair:
            roles.append(("peer", pair.output))
        for role, folder in roles:
            if (folder / "staged-artifacts.json").exists():
                shutil.copyfile(folder / "staged-artifacts.json", REPORT / f"{role}-artifact.json")
            if not (BRIDGE / f"{role}.log").exists():
                continue
            lines = [s[:450] for s in log_text(role).splitlines()
                     if re.search(r"SIU_MOUSE_SERVER|DEDICATED_RELEASE_SERVER_STOPPED|SIU_GAMEPLAY_|Done \(|error:|failed|exception|caused by:|error\]|symbol:|what went wrong|^> |server (?:click|sync carried|mouse-hand)|reason=state-id", s, re.I)
                     and not re.search(r"token|secret|password|authorization|sessionid|--username|--uuid", s, re.I)]
            (REPORT / f"{role}-events.txt").write_text("\n".join(lines) + "\n")
            print("\n".join(lines[-28:]))
        for role, folder in roles[1:]:
            target = REPORT / role if pair else REPORT
            target.mkdir(exist_ok=True)
            if (folder / "results.json").exists():
                shutil.copyfile(folder / "results.json", target / "results.json")
            for image in folder.glob("screenshots/*.png"):
                shutil.copy2(image, target)
        events = []
        for step in range(len(list(BRIDGE.glob("*.request")))):
            entry = json.loads((BRIDGE / f"{step}.request").read_text())
            reply = BRIDGE / f"{step}.reply"
            if reply.exists():
                entry["server"] = json.loads(reply.read_text())
            events.append(entry)
        if not pair:
            save("observations.json", events)
    if not pair and (not events or any(not event.get("server", {}).get("ok") for event in events)):
        raise RuntimeError("Server observation failed")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("loader", choices=["fabric", "neoforge"])
    parser.add_argument("profile", choices=["0", "100", "clean", "delay", "loss"])
    parser.add_argument("extension", nargs="?", default="", choices=["", "tweaks"])
    args = parser.parse_args()
    mode = None if args.profile.isdigit() else args.profile
    delay = 0 if args.profile in ("0", "clean") else 100
    asyncio.run(run(args.loader, delay, args.extension == "tweaks", mode))
