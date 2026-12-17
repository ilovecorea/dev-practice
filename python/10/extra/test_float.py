import unittest

from recon.core import compare


class FloatTest(unittest.TestCase):
    def test_float_amount(self):
        a = {"T1": 0.1 + 0.2}
        b = {"T1": 0.3}
        self.assertEqual(compare(a, b), ([], [], []))
