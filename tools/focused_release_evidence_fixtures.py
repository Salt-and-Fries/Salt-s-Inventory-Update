"""Select the evidence source once for the entire release validator process."""
import sys
import unittest


class ReleaseFixtureCase(unittest.TestCase):
    # Discovery in a fresh checkout uses reviewed, portable inputs. Release
    # qualification explicitly requires every reader to use mounted evidence.
    full_archive = False

    @classmethod
    def main(cls):
        if '--archive' in sys.argv:
            sys.argv.remove('--archive')
            cls.full_archive = True
        unittest.main(verbosity=2)
