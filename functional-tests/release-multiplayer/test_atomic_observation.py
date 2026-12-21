"""Exercise the real recorder with native reader semantics and a failed move."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import time
import unittest


class AtomicPublication(unittest.TestCase):
    def test_reader_preserves_old_snapshot_and_permanent_failure_is_reported(self):
        java = shutil.which('java')
        javac = shutil.which('javac')
        self.assertIsNotNone(java, 'A JDK must be on PATH')
        self.assertIsNotNone(javac, 'A JDK must be on PATH')
        with tempfile.TemporaryDirectory() as folder:
            directory = Path(folder)
            source = directory / 'ObservationCheck.java'
            classes = directory / 'classes'
            classes.mkdir()
            source.write_text('''import java.nio.file.*;
import com.siu_release_remote.AtomicObservation;
public class ObservationCheck {public static void main(String[] args)throws Exception {
    AtomicObservation.write(Path.of(args[0]), "new-observation");
    System.out.println("published-once");
}}''', encoding='utf-8')
            subprocess.run([javac, '--release', '17', '-d', str(classes), str(source),
                            str(Path(__file__).with_name('AtomicObservation.java'))], check=True)
            target = directory / 'reply.json'
            target.write_text('previous-observation')
            command = [java, '-cp', str(classes), 'ObservationCheck', str(target)]
            with target.open('rb') as reader:
                process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
                if os.name == 'nt':
                    # Windows locks the name. The writer must wait for this reader.
                    time.sleep(.25)
                    self.assertIsNone(process.poll())
                else:
                    # POSIX allows replacement and keeps the reader on its own inode.
                    self.assertEqual(0, process.wait(timeout=5))
                self.assertEqual(b'previous-observation', reader.read())
            out, error = process.communicate(timeout=5)
            self.assertEqual(0, process.returncode, error.decode())
            self.assertEqual(['published-once'], out.decode().splitlines())
            self.assertEqual('new-observation', target.read_text())

            if os.name == 'nt':
                target.write_text('unchanged-on-permanent-failure')
                preserved = target
            else:
                # Replacing a non-empty directory with a regular file must fail.
                target.unlink()
                target.mkdir()
                preserved = target / 'held'
                preserved.write_text('unchanged-on-permanent-failure')
            with preserved.open('rb'):
                failed = subprocess.run(command, capture_output=True, timeout=5)
            self.assertNotEqual(0, failed.returncode)
            self.assertRegex(failed.stderr, rb'java\.nio\.file\.(FileSystem|DirectoryNotEmpty|AccessDenied)Exception')
            self.assertEqual('unchanged-on-permanent-failure', preserved.read_text())


if __name__ == '__main__':
    unittest.main()
