"""Validate four trusted Android UI proof archives locally without extracting arbitrary paths."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import struct
import zipfile

if __package__:
    from .verify_screenshot_proof import PAGES
else:
    from verify_screenshot_proof import PAGES


def require(ok, why):
    if not ok:
        raise ValueError(why)


def validate_benchmark(benchmark):
    sizes = dict(rows=20, samples=5, dense_rows=6236, goal_rows=4)
    require(all(type(benchmark.get(k)) is int and benchmark[k] == v for k, v in sizes.items()),
            'Unexpected benchmark population')
    for field in ('scan_ns', 'snapshot_ns', 'dense_scan_ns', 'dense_snapshot_ns', 'goal_ns'):
        require(type(benchmark.get(field)) is int and benchmark[field] > 0, 'Missing or invalid time')


def profile(archive, source):
    with zipfile.ZipFile(archive) as z:
        require(len(z.namelist()) == len(set(z.namelist())), 'Duplicate zip entry')
        def read(name):
            require(z.getinfo(name).file_size <= 16 * 1024 * 1024, 'Unexpected member size')
            return z.read(name)
        identity = None
        total = 0
        for folder, scale, pages in [('',1,PAGES), ('large-font/',1.5,PAGES),
                                      ('navigation-2x/',2,['navigation','reader'])]:
            meta = json.loads(read(folder+'PROOF_MANIFEST.json'))
            require(meta['source_commit'] == source and float(meta['system_font_scale']) == scale,
                    'Mismatched source or scale')
            current = (str(meta['android_api']),meta['display_size'],meta['apk_sha256'])
            require(identity is None or identity == current, 'Mixed device or APK')
            identity = current
            shots = meta['screenshots']
            expected = {'hifz-'+page+'.png' for page in pages}
            require(len(shots) == len(expected) and {shot['file'] for shot in shots} == expected, 'Page mismatch')
            for shot in shots:
                data = read(folder+shot['file'])
                require(data.startswith(b'\x89PNG\r\n\x1a\n') and hashlib.sha256(data).hexdigest() == shot['sha256']
                        and struct.unpack('>II', data[16:24]) == (shot['width'],shot['height']), 'PNG mismatch')
                total += 1
        counts = []
        for suffix in ('','-large-font','-navigation-2x'):
            log = read('instrumentation'+suffix+'.txt').decode()
            count = re.findall(r'^OK \(([1-9]\d*) tests?\)',log,re.M)
            require(len(count) == 1 and not re.search('FAILURES!!!|shortMsg=|INSTRUMENTATION_FAILED', log),
                    'Unsuccessful instrumentation')
            counts.append(int(count[0]))
        benchmark = json.loads(read('history-benchmark.json'))
        validate_benchmark(benchmark)
        technical = json.loads(read('native-asr-technical.json'))
        require(technical['native_inference_completed'] is True and technical['real_speech_samples'] == 0
                and technical['asr_accuracy_evaluated'] is False, 'Unexpected inference evidence')
        return dict(api=identity[0], display=identity[1], screenshots=total, executions=counts, history=benchmark,
                    archive_sha256=hashlib.sha256(Path(archive).read_bytes()).hexdigest(),
                    worker={k:v for k,v in technical.items() if k.startswith('worker_') or k=='abstained'})


def check_profiles(rows):
    require(len(rows)==4 and sorted(r['api'] for r in rows)==['26','26','35','35']
            and len({(r['api'],r['display']) for r in rows}) == 4, 'Need two different displays per API')
    return dict(profiles=rows, tests=sum(sum(r['executions']) for r in rows),
                pngs=sum(r['screenshots'] for r in rows), visual_acceptance=False)


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('workflow_commit')
    parser.add_argument('archives',nargs=4)
    args=parser.parse_args()
    require(re.fullmatch('[a-f0-9]{40}', args.workflow_commit), 'Expected full source SHA')
    report=check_profiles([profile(path,args.workflow_commit) for path in args.archives])
    print(json.dumps(dict(source=args.workflow_commit,**report),indent=2))
