import unittest
from tools.verify_device_matrix import check_profiles


class DeviceMatrixTest(unittest.TestCase):
    def test_profiles_are_distinct_and_totals_observed(self):
        rows=[dict(api=api,display=name,executions=[2,1,1],screenshots=5)
              for api in ('26','35') for name in ('a','b')]
        result=check_profiles(rows)
        self.assertEqual((16,20,False),(result['tests'],result['pngs'],result['visual_acceptance']))
        with self.assertRaises(ValueError): check_profiles(rows[:3]+rows[2:3])
        with self.assertRaises(ValueError): check_profiles(rows[:-1])
