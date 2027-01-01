"""One additional Minecraft client and an optional host TCP loss experiment."""
import asyncio
import hashlib
import json
import os
import re
import subprocess
from pathlib import Path

STEPS = ("open", "claim", "return", "lift", "merge", "remainder", "take", "drag", "split", "one", "stow",
         "leave", "rejoin", "close")


class Pair:
    def __init__(self, bridge, report, mode):
        self.bridge, self.report, self.mode = bridge, report, mode
        self.output = bridge / "peer-report"
        self.peer = None
        self.shaping = False
        self.drops = 0

    @staticmethod
    def tc(*args):
        return subprocess.run(["sudo", "-n", "tc", *args], text=True, stdout=subprocess.PIPE, check=True).stdout

    def start_loss(self):
        if os.environ.get("GITHUB_ACTIONS") != "true":
            raise RuntimeError("Traffic control is for disposable hosted runners only")
        # Leave all other loopback traffic in the unshaped default band. Never
        # replace an existing queue. Only the server-facing TCP leg sees loss.
        self.tc("qdisc", "add", "dev", "lo", "root", "handle", "7:", "prio", "bands", "3",
                "priomap", *(["0"] * 16))
        self.shaping = True
        self.tc("qdisc", "add", "dev", "lo", "parent", "7:3", "handle", "73:", "netem", "loss", "5%")
        for priority, port in enumerate(("sport", "dport"), 1):
            self.tc("filter", "add", "dev", "lo", "parent", "7:", "protocol", "ip", "prio", str(priority),
                    "u32", "match", "ip", "protocol", "6", "0xff", "match", "ip", port, "25587", "0xffff",
                    "flowid", "7:3")

    def stop_loss(self):
        if self.shaping:
            try:
                stats = self.tc("-s", "qdisc", "show", "dev", "lo")
                (self.report / "queues.txt").write_text(stats)
                match = re.search(r"qdisc netem 73:.*?dropped (\d+)", stats, re.S)
                if match:
                    self.drops = int(match[1])
            finally:
                self.tc("qdisc", "del", "dev", "lo", "root", "handle", "7:")
                self.shaping = False

    async def play(self, server, client, artifact):
        recipe = self.bridge / "peer.json"
        while not recipe.exists():
            if client.returncode is not None or server.returncode is not None:
                raise RuntimeError("Launch stopped before the second client was staged")
            await asyncio.sleep(0.5)
        peer = self.bridge / "peer"
        launch = json.loads(recipe.read_text())
        recipe.unlink()
        jar = peer / "mods" / Path(artifact["artifact"]).name
        digest = hashlib.sha256(jar.read_bytes()).hexdigest()
        if digest != artifact["sha256"]:
            raise RuntimeError("Second client has the wrong Core archive")
        self.output.mkdir()
        (self.output / "staged-artifacts.json").write_text(json.dumps(dict(artifact=str(jar), sha256=digest)))
        env = dict(os.environ, **launch["environment"])
        env.update(SIU_MOUSE_PAIR="b", SIU_QA_OUTPUT=str(self.output))
        with (self.bridge / "peer.log").open("w") as log:
            self.peer = await asyncio.create_subprocess_exec(*launch["command"], cwd=peer, env=env,
                                                             start_new_session=True, stdout=log, stderr=subprocess.STDOUT)
        try:
            ready = self.bridge / "network-ready"
            while self.peer.returncode is None or client.returncode is None:
                if server.returncode is not None or client.returncode or self.peer.returncode:
                    raise RuntimeError("Shared container gameplay failed")
                if not ready.exists() and (self.bridge / "joined").exists():
                    # Exclude world login and disconnect from the packet loss counters.
                    if self.mode == "loss":
                        self.start_loss()
                    ready.touch()
                if self.shaping and (self.bridge / "barrel-close.ledger").exists():
                    self.stop_loss()
                await asyncio.sleep(0.05)
        finally:
            self.stop_loss()
        if self.peer.returncode:
            raise RuntimeError("Second client failed")

    def collect(self):
        evidence = {"mode": self.mode, "loss_percent": 5 if self.mode == "loss" else 0,
                    "packets_dropped": self.drops, "phases": {}}
        for container in ("chest", "barrel"):
            for step in STEPS:
                label = container + "-" + step
                record = self.bridge / (label + ".ledger")
                if record.exists():
                    phase = json.loads(record.read_text())
                    starts = [int((self.bridge / f"{label}.{role}.input").read_text()) for role in "ab"]
                    phase["start_gap_ms"] = abs(starts[1] - starts[0])
                    evidence["phases"][label] = phase
        (self.report / "shared.json").write_text(json.dumps(evidence, indent=2))

    def verify(self, client_dir, loader, link):
        if link.connections != 2 or self.mode == "loss" and self.drops == 0:
            raise RuntimeError("Missing two-player connection or packet loss evidence")
        # An uncontested withdrawal has the same end state. Require both actual
        # click receipts between the two matching server observations.
        log = (self.bridge / "server.log").read_text(errors="replace")
        for block in ("chest", "barrel"):
            for before, after, slot in (("open", "claim", 0), ("lift", "merge", 14)):
                prefix = f"SIU_MOUSE_SERVER shared {block}-"
                receipts = log.split(prefix + before + " verified")[-1].split(prefix + after + " verified")[0]
                players = re.findall(rf"server click session id=\d+ player=(\S+) session=\d+ slot={slot} button=0 input=PICKUP",
                                     receipts)
                if len(players) != 2 or len(set(players)) != 2:
                    raise RuntimeError(f"Expected one {block} {after} click per player, got {players}")
        for role, path in (("a", client_dir), ("b", self.output)):
            result = json.loads((path / "results.json").read_text())
            passed = {r["name"] for r in result["results"] if r["status"] == "PASS"}
            required = {"dedicated-server-connected", "authenticated-desktop-ready"}
            for block in ("chest", "barrel"):
                required.add(block + "-claim-saw-stack")
                required.add(block + "-merge-saw-stack")
                for step in STEPS:
                    required.add(f"{block}-{step}-replicated")
                    if not (self.bridge / f"{block}-{step}.ledger").is_file():
                        raise RuntimeError(f"Missing {block}-{step} ledger")
            if (result["scope"] != "shared-mouse-" + role or result["loader"] != loader or result["failures"]
                    or result["minecraft"] != "1.21.1" or required - passed or ".jar" not in result["coreCodeSource"]
                    or "salts_inventory_compat" in result["loadedMods"] or "salts_inventory_controlify" in result["loadedMods"]):
                raise RuntimeError(f"Invalid player {role} evidence. Missing {required - passed}")
        print(f"Two players verified shared chest and barrel, {self.drops} TCP packets dropped", flush=True)
