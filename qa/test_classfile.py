"""Exercise the companion linkage resolver against real platform classes."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tools"))
from controlify_classfile import ClassIndex


class PlatformLinkageTests(unittest.TestCase):
    def setUp(self):
        self.index = ClassIndex([])
        self.addCleanup(self.index.close)
        self.index.add_java_base()

    def test_enum_switch_resolves_the_exact_inherited_descriptor(self):
        # javac references the concrete enum in a switch, even though Enum owns ordinal().
        enum = "java/lang/Thread$State"
        self.assertTrue(self.index.member(enum, "method", "ordinal", "()I"))
        self.assertFalse(self.index.member(enum, "method", "ordinal", "()J"))
        self.assertFalse(self.index.member("java/lang/Thread", "method", "ordinal", "()I"))

    def test_superclass_constructors_are_not_inherited(self):
        self.assertTrue(self.index.member("java/lang/Object", "method", "<init>", "()V"))
        self.assertFalse(self.index.member("java/lang/Integer", "method", "<init>", "()V"))
