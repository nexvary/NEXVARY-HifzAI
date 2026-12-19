"""Package gate. Verify local evidence references and file identity, never infer legal approval."""
import datetime as dt
import hashlib
import json
from pathlib import Path
import re
from urllib.parse import urlsplit

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'app/src/main/assets'
FIELDS = set('id reader chapter verse riwayah source sha256 bytes licenseDigest rightsApproval referenceApproval referenceReviewer rightsReviewer playback offline bundled distributionDigest expires revoked timingVerified'.split())


def check(ok, reason):
    if not ok:
        raise ValueError(reason)


def unique(pairs):
    result = {}
    for k, v in pairs:
        check(k not in result, 'Duplicate JSON key')
        result[k] = v
    return result


def digest(value):
    return isinstance(value, str) and re.fullmatch('[0-9a-f]{64}', value) and len(set(value)) > 1


def verify(register, files, addresses, readers, today):
    check(set(register) == {'schema','recordings'} and type(register['schema']) is int and
          register['schema'] == 1, 'Unexpected schema')
    rows = register['recordings']
    check(isinstance(rows, list) and len(rows) <= 10000, 'Invalid register size')
    ids, used, fingerprints, expected = set(), set(), set(), set()
    for item in rows:
        check(set(item) == FIELDS, 'Unexpected fields')
        key = item['id']
        check(re.fullmatch('[a-zA-Z0-9_-]{1,100}', key) and key not in ids, 'Invalid or repeated ID')
        ids.add(key)
        address = item['chapter'], item['verse']
        check(all(type(x) is int for x in address) and address in addresses, 'Unknown verse')
        pair = (item['reader'], address)
        check(item['reader'] in readers and item['riwayah'] == 'hafs-an-asim' and pair not in used,
              'Unknown or ambiguous reader, address or narration')
        used.add(pair)
        uri = urlsplit(item['source'])
        check(uri.scheme == 'https' and uri.hostname and uri.username is None and not uri.query
              and not uri.fragment and not re.search(r'[\s\\]', item['source']), 'Invalid source')
        check(type(item['bytes']) is int and 0 < item['bytes'] <= 100000000, 'Invalid file length')
        check(all(digest(item[k]) for k in ['sha256', 'licenseDigest', 'rightsApproval', 'referenceApproval'])
              and item['sha256'] not in fingerprints, 'Missing evidence or reused recording')
        fingerprints.add(item['sha256'])
        check(all(re.fullmatch('[A-Za-z0-9_-]{3,80}', item[k]) for k in ('rightsReviewer','referenceReviewer'))
              and item['rightsReviewer'].casefold() != item['referenceReviewer'].casefold()
              and item['rightsApproval'] != item['referenceApproval'], 'Separate approvals required')
        check(item['playback'] is True and item['offline'] is True and item['revoked'] is False
              and type(item['timingVerified']) is bool and type(item['bundled']) is bool
              and dt.date.fromisoformat(item['expires']) >= today, 'Rights unavailable')
        if item['bundled']:
            check(digest(item['distributionDigest']), 'Distribution evidence required')
            file = key + '.audio'
            expected.add(file)
            check(file in files and files[file].stat().st_size == item['bytes'] and
                  hashlib.sha256(files[file].read_bytes()).hexdigest() == item['sha256'], 'Audio mismatch')
        else:
            check(item['distributionDigest'] is None, 'Import only')
    check(set(files) == expected, 'Unregistered packaged recording')
    return len(rows)


def verify_project():
    register = json.loads((ASSETS/'recitation-register.json').read_text(), object_pairs_hook=unique)
    sources = (ROOT/'app/src/main/java/com/nexvary/hifzai/learning/ReciterCatalog.kt').read_text()
    readers = set(re.findall(r'ReciterProfile\("([a-z0-9-]+)"', sources))
    addresses = {(int(c),int(v)) for c,v in re.findall(r'^(\d+)\|(\d+)\|',
                 (ASSETS/'quran/uthmani-v1.1.txt').read_text(), re.M)}
    check(len(addresses) == 6236 and readers, 'Missing reference set')
    folder = ASSETS/'recitations'
    files = {p.relative_to(folder).as_posix():p for p in folder.rglob('*') if p.is_file()}
    for p in ASSETS.rglob('*'):
        if p.suffix.lower() in {'.wav','.mp3','.aac','.m4a','.flac','.ogg','.opus','.audio'}:
            check(folder in p.parents and not p.is_symlink(), 'Unexpected audio outside register')
    return verify(register, files, addresses, readers, dt.date.today())


if __name__ == '__main__':
    print('Recording register verified', verify_project())
