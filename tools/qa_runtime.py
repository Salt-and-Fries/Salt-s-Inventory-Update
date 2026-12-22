"""Platform-specific tools and launcher ownership shared by QA drivers."""
from contextlib import contextmanager
from pathlib import Path
import errno
import os
import shutil
import time

GRADLE = 'gradlew.bat' if os.name == 'nt' else 'gradlew'


def jdk_tools(jdk=None):
    """Resolve the release inspectors' tools from one JDK, even on a clean runner."""
    home = jdk or os.environ.get('JAVA_HOME')
    if home:
        bin_dir = Path(home) / 'bin'
    else:
        path = shutil.which('javac')
        if not path:
            raise FileNotFoundError('Set JAVA_HOME or provide --jdk to compile the inspector')
        bin_dir = Path(path).resolve().parent
    suffix = '.exe' if os.name == 'nt' else ''
    tools = tuple(bin_dir / (name + suffix) for name in ('javac', 'java', 'javap'))
    if not all(tool.is_file() for tool in tools):
        raise FileNotFoundError(f'Expected javac, java and javap under {bin_dir}')
    return tools


@contextmanager
def runtime_lock(root, *, wait=False):
    path = root / 'build/project-everything-regression/runtime.lock'
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open('a+b') as lock:
        if os.name == 'nt':
            import msvcrt
            if not lock.tell():
                lock.write(b'0')
                lock.flush()
            lock.seek(0)
            while True:
                try:
                    msvcrt.locking(lock.fileno(), msvcrt.LK_NBLCK, 1)
                    break
                except OSError as exc:
                    if not wait or exc.errno not in (errno.EACCES, errno.EAGAIN):
                        raise
                    time.sleep(2)
        else:
            import fcntl
            fcntl.flock(lock, fcntl.LOCK_EX if wait else fcntl.LOCK_EX | fcntl.LOCK_NB)
        # Closing the handle releases the OS lock, including on exceptions.
        yield
