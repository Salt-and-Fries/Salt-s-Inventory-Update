"""One native launcher at a time in a checkout, across focused and release runs."""
from contextlib import contextmanager
import os

GRADLE = 'gradlew.bat' if os.name == 'nt' else 'gradlew'


@contextmanager
def runtime_lock(root):
    path = root / 'build/project-everything-regression/runtime.lock'
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open('a+b') as lock:
        if os.name == 'nt':
            import msvcrt
            if not lock.tell():
                lock.write(b'0')
                lock.flush()
            lock.seek(0)
            msvcrt.locking(lock.fileno(), msvcrt.LK_NBLCK, 1)
        else:
            import fcntl
            fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        # Closing the handle releases the OS lock, including on exceptions.
        yield
