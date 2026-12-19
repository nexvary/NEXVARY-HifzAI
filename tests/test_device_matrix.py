import unittest
from tools.verify_device_matrix import check_profiles, validate_benchmark


class DeviceMatrixTest(unittest.TestCase):
    def test_profiles_are_distinct_and_totals_observed(self):
        rows=[dict(api=api,display=name,executions=[2,1,1],screenshots=5)
              for api in ('26','35') for name in ('a','b')]
        result=check_profiles(rows)
        self.assertEqual((16,20,False),(result['tests'],result['pngs'],result['visual_acceptance']))
        with self.assertRaises(ValueError): check_profiles(rows[:3]+rows[2:3])
        with self.assertRaises(ValueError): check_profiles(rows[:-1])

    def test_both_storage_densities_and_subset_required(self):
        data = dict(rows=20, samples=5, dense_rows=6236, goal_rows=4, scan_ns=1,
                    snapshot_ns=2, dense_scan_ns=3, dense_snapshot_ns=4, goal_ns=5)
        validate_benchmark(data)
        for key in data:
            with self.assertRaises(ValueError):
                validate_benchmark({k:v for k,v in data.items() if k != key})
            with self.assertRaises(ValueError):
                validate_benchmark(dict(data, **{key: True}))
