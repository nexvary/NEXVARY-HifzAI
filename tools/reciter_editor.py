"""Offline editorial history. No network, Android publication or rights grants."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import unicodedata as ud

if __package__:
    from .verify_recording_register import check, unique, ROOT, digest
else:
    from verify_recording_register import check, unique, ROOT, digest


def fingerprint(obj):
    data = json.dumps(obj, sort_keys=True, ensure_ascii=False, separators=(',', ':'), allow_nan=False)
    return hashlib.sha256(data.encode()).hexdigest()


def catalog():
    source = ROOT/'app/src/main/java/com/nexvary/hifzai/learning/ReciterCatalog.kt'
    rows = re.findall(r'ReciterProfile\("([a-z0-9-]+)", "([^"]+)", ReciterCountry\.(\w+)\)', source.read_text())
    check(rows and len(rows) == len(set(r[0] for r in rows)), 'Unknown or duplicate readers')
    return {key: (name, country) for key, name, country in rows}


def validate_profile(profile, readers):
    check(type(profile) is dict and set(profile) == {
        'reader', 'name', 'country', 'era', 'biography', 'sourceDigest', 'attribution'
    }, 'Unexpected profile fields')
    check(type(profile['reader']) is str and readers.get(profile['reader']) ==
          (profile['name'], profile['country']), 'Unknown identity')
    check(profile['era'] in ('classical', 'contemporary') and digest(profile['sourceDigest']),
          'Missing era or source evidence')
    for field, limit in [('biography', 1500), ('attribution', 240)]:
        value = profile[field]
        check(type(value) is str and value.strip() == value and 1 <= len(value) <= limit and
              all(ud.category(ch)[0] != 'C' for ch in value), 'Invalid editorial text')


def replay(events, readers):
    check(type(events) is list and len(events) <= 5000, 'Unexpected log')
    previous = None
    profiles, approvals = {}, set()
    for event in events:
        check(type(event) is dict and type(event.get('actor')) is str and
              re.fullmatch('[a-zA-Z0-9_-]{3,64}', event['actor']), 'Invalid actor code')
        action = event.get('action')
        check(action in ('edit', 'approve', 'withdraw'), 'Unknown action')
        required = {'actor', 'action', 'previous', 'reader', 'revision'}
        if action == 'edit':
            required.add('profile')
        else:
            required.add('evidenceDigest')
        check(set(event) == required and event['previous'] == previous, 'History mismatch')
        key = event['reader']
        check(type(key) is str and key in readers, 'Missing reader')
        actor = event['actor'].casefold()
        if action == 'edit':
            profile = event['profile']
            validate_profile(profile, readers)
            check(profile['reader'] == key and event['revision'] == fingerprint(profile), 'Wrong revision')
            profiles[key] = dict(revision=event['revision'], author=actor, state='pending')
        else:
            current = profiles.get(key)
            check(current and current['revision'] == event['revision'], 'Stale revision')
            check(digest(event['evidenceDigest']) and event['evidenceDigest'] not in approvals and
                  event['evidenceDigest'] != event['revision'], 'Missing or repeated evidence')
            approvals.add(event['evidenceDigest'])
            if action == 'approve':
                check(current['state'] == 'pending' and actor != current['author'], 'Separate review required')
                current['state'] = 'review_recorded'
            else:
                check(current['state'] != 'withdrawn', 'Already withdrawn')
                current['state'] = 'withdrawn'
        previous = fingerprint(event)
    return dict(head=previous, profiles=profiles)


def append(history, change, readers):
    state = replay(history, readers)
    check(type(change) is dict and 'previous' not in change, 'Unexpected previous entry')
    entry = dict(change, previous=state['head'])
    if change.get('action') == 'edit':
        check('revision' not in change, 'Revision is derived')
        entry['revision'] = fingerprint(change.get('profile'))
    updated = history + [entry]
    replay(updated, readers)
    return updated


def read(path):
    return json.loads(path.read_text(encoding='utf-8'), object_pairs_hook=unique)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('history', type=Path)
    parser.add_argument('--append', type=Path)
    parser.add_argument('--output', type=Path)
    args = parser.parse_args()
    log, readers = read(args.history), catalog()
    if bool(args.append) != bool(args.output):
        parser.error('Use --append and --output together')
    if args.append:
        log = append(log, read(args.append), readers)
        with args.output.open('x', encoding='utf-8') as stream:
            json.dump(log, stream, ensure_ascii=False, indent=2)
    print(json.dumps(replay(log, readers), sort_keys=True))
