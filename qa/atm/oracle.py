"""Open Oracle Index and navigate a search result from its own bundled book."""
import hashlib
import io
import os
from urllib.error import HTTPError
from urllib.request import urlopen
from zipfile import ZipFile

from . import catalogfiles, fabric

PROFILES = ("1.21.1", "26.1.2")
SCREENS = dict.fromkeys(("oracle-guide", "oracle-article"), "rearth.oracle.ui.OracleScreen")
SCREENS.update(dict.fromkeys(("oracle-search", "oracle-results", "oracle-back"), "rearth.oracle.ui.SearchScreen"))
SCREENS["oracle-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"oracle-dismiss", "oracle-exit", "oracle-return"}


def runtime_jar(path, sha512):
    try:
        connection = urlopen("https://repo.maven.apache.org" + path, timeout=120)
    except HTTPError as error:
        if error.code != 429:
            raise
        connection = urlopen("https://maven-central.storage-download.googleapis.com" + path, timeout=120)
    with connection as response:
        archive = response.read(128 * 1024 * 1024)
    if hashlib.sha512(archive).hexdigest() != sha512:
        raise RuntimeError("Unexpected native runtime archive " + path)
    return ZipFile(io.BytesIO(archive))


def configure(directory):
    # Both loader builds bundle Windows natives only. Match the embedded Java
    # versions on the Linux runner without replacing the publisher's files.
    natives = directory / "oracle-libs"
    natives.mkdir()
    with runtime_jar(
        "/maven2/com/microsoft/onnxruntime/onnxruntime/1.20.0/onnxruntime-1.20.0.jar",
        "611fc496b9022ae200a2795ec764a6ec4972f50e76d5ffc6121f6c3c9bb6a3e4"
        "1bbd525815d0da9e04924ad24ee5f83f8f15deccbc466d0eccc6b5e1b319e619",
    ) as jar:
        for name in ("libonnxruntime.so", "libonnxruntime4j_jni.so"):
            (natives / name).write_bytes(jar.read("ai/onnxruntime/native/linux-x64/" + name))
    with runtime_jar(
        "/maven2/ai/djl/huggingface/tokenizers/0.31.1/tokenizers-0.31.1.jar",
        "9f522d765ce548abd06f0573ca3d85c77c54323f48e9327511793861fbd198c0"
        "47f4a539b3d2be3156ae9f4b607e55fbbe351d34e3ba7872e697fa438ebf4bea",
    ) as jar:
        (natives / "libtokenizers.so").write_bytes(jar.read("native/lib/linux-x86_64/cpu/libtokenizers.so"))
    os.environ["JAVA_TOOL_OPTIONS"] = (os.environ.get("JAVA_TOOL_OPTIONS", "")
                                        + f" -Donnxruntime.native.path={natives}").strip()
    os.environ["RUST_LIBRARY_PATH"] = str(natives / "libtokenizers.so")
    print("Oracle Index fixture uses ONNX Runtime 1.20.0 and DJL tokenizers 0.31.1 Linux libraries")


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"oracle-index": "oracle_index", "architectury-api": "architectury"},
                               {}, ("Native", "Shared"))


def stage(mc, game):
    files = inputs(mc, "neoforge")
    expected = {"oracle_index": "1.4.1", "architectury": "13.0.12"} if mc == "1.21.1" else {
        "oracle_index": "2.0.1", "architectury": "20.2.20"}
    return catalogfiles.runtime(mc, "neoforge"), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
