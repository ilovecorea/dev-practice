import os
import tempfile
import unittest
from decimal import Decimal

from recon.core import compare, read_amounts


class ReadAmountsTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)

    def write(self, text):
        path = os.path.join(self.tmp.name, "t.csv")
        with open(path, "w", encoding="utf-8") as f:
            f.write(text)
        return path

    def test_reads_decimal(self):
        path = self.write("tx_id,amount\nT001, 15000.10\n")
        self.assertEqual(read_amounts(path), {"T001": Decimal("15000.10")})

    def test_duplicate_key(self):
        path = self.write("tx_id,amount\nT001,1\nT001,2\n")
        with self.assertRaises(ValueError):
            read_amounts(path)


class CompareTest(unittest.TestCase):
    def test_compare(self):
        a = {"T1": Decimal("100"), "T2": Decimal("200"), "T3": Decimal("1")}
        b = {"T1": Decimal("100.00"), "T2": Decimal("20"), "T4": Decimal("1")}
        self.assertEqual(compare(a, b), (["T3"], ["T4"], ["T2"]))

    def test_same(self):
        a = {"T1": Decimal("1")}
        self.assertEqual(compare(a, dict(a)), ([], [], []))


if __name__ == "__main__":
    unittest.main()
