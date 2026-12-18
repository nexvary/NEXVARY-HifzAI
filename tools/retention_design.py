"""Offline design checks using aggregate counts only. Never assign people in the app."""
import argparse
import json
import math
from statistics import NormalDist


def planned_per_arm(control, target, loss, power=0.8):
    """Approximate two-sided 5% test of independent proportions, equal arms."""
    if not all(type(v) in (float, int) and math.isfinite(v) for v in (control, target, loss, power)):
        raise ValueError('Finite planning assumptions required')
    if not (0 < control < target < 1 and 0 <= loss < 1 and 0.5 < power < 1):
        raise ValueError('Invalid planning assumptions')
    mean = (control + target) / 2
    normal = NormalDist()
    delta = target - control
    numerator = normal.inv_cdf(.975) * math.sqrt(2 * mean * (1-mean)) + normal.inv_cdf(power) * math.sqrt(
        control * (1-control) + target * (1-target))
    return math.ceil(math.ceil((numerator / delta)**2) / (1-loss))


def arm(counts):
    if type(counts) is not dict or set(counts) != {'assigned', 'observed', 'successes'}:
        raise ValueError('Only arm-level counts allowed')
    n, k, s = (counts[key] for key in ('assigned', 'observed', 'successes'))
    if not all(type(x) is int for x in (n, k, s)) or not (0 <= s <= k <= n and 0 < n <= 10000000):
        raise ValueError('Inconsistent counts')
    return dict(missing=n-k, observed_rate=s/k if k else None, lower=s/n, upper=(s+n-k)/n)


def sensitivity(counts):
    if type(counts) is not dict or set(counts) != {'fixed', 'adaptive'}:
        raise ValueError('Two arms required')
    a, b = arm(counts['adaptive']), arm(counts['fixed'])
    return dict(fixed=b, adaptive=a, possible_difference=[a['lower']-b['upper'], a['upper']-b['lower']])


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    for arg in ('control', 'target', 'loss'):
        parser.add_argument('--'+arg, type=float, required=True)
    parser.add_argument('--counts', help='Optional JSON with aggregate counts only')
    args = parser.parse_args()
    report = dict(planned_per_arm=planned_per_arm(args.control, args.target, args.loss))
    if args.counts:
        report['sensitivity'] = sensitivity(json.loads(args.counts))
    print(json.dumps(report, allow_nan=False))
