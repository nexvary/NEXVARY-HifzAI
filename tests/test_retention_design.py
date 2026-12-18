import unittest
from tools.retention_design import planned_per_arm, sensitivity, arm


class DesignTest(unittest.TestCase):
    def test_smaller_effect_and_loss_require_more(self):
        self.assertEqual(388, planned_per_arm(.5, .6, 0))
        self.assertGreater(planned_per_arm(.5, .55, 0), 388)
        self.assertGreater(planned_per_arm(.5, .6, .2), 388)
        for bad in [True, float('nan'), 1, -.1]:
            with self.assertRaises(ValueError):
                planned_per_arm(.5, .6, bad)

    def test_missing_is_not_failure(self):
        empty = dict(assigned=10, observed=0, successes=0)
        self.assertIsNone(arm(empty)['observed_rate'])
        self.assertEqual([-1,1], sensitivity(dict(fixed=empty, adaptive=empty))['possible_difference'])
        control = dict(assigned=10, observed=10, successes=5)
        result = sensitivity(dict(fixed=control, adaptive=dict(assigned=10, observed=8, successes=6)))
        self.assertEqual(.75, result['adaptive']['observed_rate'])
        self.assertAlmostEqual(.1, result['possible_difference'][0])
        self.assertAlmostEqual(.3, result['possible_difference'][1])

    def test_reject_individual_fields_and_invalid_populations(self):
        for extra in [dict(name='synthetic'), dict(successes=2), dict(assigned=0), dict(observed=True)]:
            data = dict(assigned=1, observed=1, successes=1)
            data.update(extra)
            with self.assertRaises(ValueError):
                arm(data)
