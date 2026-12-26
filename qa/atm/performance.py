"""Compare rendered frames on matched hosted full-pack clients."""
import json
from math import ceil, isfinite
from statistics import median


def summary(directory, *, require_profile=False):
    data = json.loads((directory / "pack-frames.json").read_bytes())
    if set(data) != {"world", "inventory"}:
        raise ValueError("Expected both pack frame samples")
    result = {}
    for phase in ("world", "inventory"):
        sample = data[phase]
        intervals = sample["frameIntervalsNs"]
        if (not isinstance(intervals, list) or not 1 <= len(intervals) <= 32768
                or any(type(n) is not int or n <= 0 for n in intervals)
                or sum(intervals) != sample["elapsedNs"] or sum(intervals) < 10_000_000_000):
            raise ValueError(f"Incomplete frame sample for {phase}")
        settings = {k: sample[k] for k in ("width", "height", "guiScale", "heapLimitBytes")}
        if any(type(n) not in (int, float) or not isfinite(n) or n <= 0 for n in settings.values()):
            raise ValueError(f"Invalid frame settings for {phase}")
        if phase == "inventory" and result["world"]["settings"] != settings:
            raise ValueError("Settings changed during frame sampling")
        heap = [sample["heapStartBytes"], sample["heapEndBytes"]]
        if (any(type(n) is not int or not 0 < n <= settings["heapLimitBytes"] for n in heap)
                or type(sample["gcMs"]) is not int or sample["gcMs"] < 0):
            raise ValueError(f"Invalid heap or GC sample for {phase}")
        result[phase] = {
            "settings": settings, "frames": len(intervals),
            "seconds": sum(intervals) / 1e9,
            "medianMs": median(intervals) / 1e6,
            "p95Ms": sorted(intervals)[ceil(.95 * len(intervals)) - 1] / 1e6,
            "heapStartMiB": heap[0] / 2**20, "heapEndMiB": heap[1] / 2**20,
            "gcMs": sample["gcMs"],
        }
        if require_profile:
            profile = sample.get("profile", {})
            cpu, allocated = profile.get("renderCpuNs"), profile.get("renderAllocatedBytes")
            stacks = profile.get("samples", {})
            if (sum(intervals) < 20_000_000_000 or type(cpu) is not int or cpu <= 0
                    or type(allocated) is not int or allocated <= 0
                    or not any(k.startswith("render/") and v.get("samples", 0) > 0 for k, v in stacks.items())):
                raise ValueError(f"Incomplete render profile for {phase}")
            result[phase].update(renderCpuMsPerFrame=cpu / len(intervals) / 1e6,
                                 renderKiBPerFrame=allocated / len(intervals) / 1024, samples=stacks)
    return result


def compare(root, out, *, paired_staging=None, require_profile=False):
    paths = (root / "native", root / "desktop")
    if paired_staging is not None:
        first, second = paired_staging
        if first.get("status") != "staged" or first != second:
            raise ValueError("Measurements require identical staged packs and revisions")
    elif not any((path / "pack-frames.json").exists() for path in paths):
        # Retained pairs predating frame sampling can still be reviewed for artwork.
        print("Historical captures without frame samples.", file=out)
        return
    native, desktop = (summary(path, require_profile=require_profile) for path in paths)
    if native["world"]["settings"] != desktop["world"]["settings"]:
        raise ValueError("Mismatched resolution, UI scale or heap limit")
    result = {"native": native, "desktop": desktop}
    (root / "report" / "performance.json").write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    environment = ("Same runner, fresh installations, native first" if paired_staging is not None
                   else "Independent machines")
    print(f"\nHosted software rendering. {environment}. Short samples limit precision. "
          "Heap endpoints include uncollected objects.\n", file=out)
    print("|Client|Scene|Frames|Seconds|Median ms|p95 ms|Heap start MiB|Heap end MiB|GC ms|", file=out)
    print("|---|---|---:|---:|---:|---:|---:|---:|---:|", file=out)
    for label, samples in result.items():
        for scene, row in samples.items():
            print(f"|{label}|{scene}|{row['frames']}|{row['seconds']:.2f}|{row['medianMs']:.2f}|"
                  f"{row['p95Ms']:.2f}|{row['heapStartMiB']:.0f}|{row['heapEndMiB']:.0f}|{row['gcMs']}|", file=out)
    if require_profile:
        print("\nRender thread only. JFR sample counts in performance.json.\n", file=out)
        print("|Client|Scene|CPU ms per frame|Allocated KiB per frame|", file=out)
        print("|---|---|---:|---:|", file=out)
        for label, scenes in result.items():
            for scene, row in scenes.items():
                print(f"|{label}|{scene}|{row['renderCpuMsPerFrame']:.2f}|{row['renderKiBPerFrame']:.2f}|", file=out)
