"""Measure the original and packaged versions of one full pack on the same hosted runner."""
import argparse
import json
import os
from pathlib import Path
import tempfile

from . import client, performance, reference, routes


def launch(pack):
    profile = pack + "-client"
    base = os.environ["RUNNER_TEMP"]
    root = client.EVIDENCE
    staging = root / f"{pack}-staging.json"
    os.environ["SIU_PACK_PROFILE"] = "1"
    records = []
    for role in ("native", "desktop"):
        # The first game, saves, scripts and options must be gone before staging the second.
        with tempfile.TemporaryDirectory(prefix=role + "-", dir=base) as isolated:
            try:
                os.environ["RUNNER_TEMP"] = isolated
                client.EVIDENCE = root / role
                if role == "native":
                    reference.launch(profile, timing_only=True)
                else:
                    client.launch(profile)
                records.append(json.loads(staging.read_bytes()))
            finally:
                os.environ["RUNNER_TEMP"] = base
                client.EVIDENCE = root
                if staging.is_file():
                    staging.replace(root / role / staging.name)

    (root / "report").mkdir()
    with Path(os.environ["GITHUB_STEP_SUMMARY"]).open("a", encoding="utf8") as out:
        print(f"## {pack.upper()} native timing and SIU gameplay", file=out)
        performance.compare(root, out, paired_staging=records, require_profile=True)
        routes.compare(pack, root, out)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("profile", choices=("timing-atm10", "timing-atm11"))
    launch(parser.parse_args().profile.removeprefix("timing-"))
