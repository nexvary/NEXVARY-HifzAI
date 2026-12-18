"""Check resolved Maven scope against the reviewed inventory and emit a local CycloneDX copy."""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def inventory(rows, previous):
    grouped = {}
    for row in rows.splitlines():
        scope, coordinate, filename, digest = row.split()
        if not re.fullmatch(r'[0-9a-f]{64}', digest) or '/' in filename:
            raise ValueError('Invalid input record')
        key = (scope, coordinate)
        files = grouped.setdefault(key, {})
        if filename in files:
            raise ValueError('Duplicate resolved artifact')
        files[filename] = digest
    result = dict(previous, components=[])
    for component in previous['components']:
        if 'group' not in component:
            result['components'].append(component)
            continue
        coord = ':'.join(component[k] for k in ('group', 'name', 'version'))
        for prop in component['properties']:
            if prop['name'] != 'hifz:scope':
                continue
            files = grouped.pop((prop['value'], coord), None)
            if not files:
                raise ValueError('Missing dependency ' + coord)
            for name, sha in files.items():
                entry = dict(component, hashes=[{'alg':'SHA-256','content':sha}])
                entry['bom-ref'] = prop['value'] + '/' + coord + '/' + name
                entry['properties'] = [prop, {'name':'hifz:file','value':name}]
                result['components'].append(entry)
    if grouped:
        raise ValueError('Unreviewed Maven dependencies')
    return result


if __name__ == '__main__':
    bom = inventory((ROOT/'build/offline-inputs.txt').read_text(),
                    json.loads((ROOT/'docs/DEBUG_070.cdx.json').read_text()))
    output = ROOT/'build/DEBUG_080.cdx.json'
    output.write_text(json.dumps(bom, indent=2)+'\n')
    if '--candidate' not in sys.argv and output.read_bytes() != (ROOT/'docs/DEBUG_080.cdx.json').read_bytes():
        raise SystemExit('Review the generated inventory before proceeding')
    print(len(bom['components']), 'components including classifiers and host tools')
