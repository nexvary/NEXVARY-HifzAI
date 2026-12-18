import datetime as dt
import hashlib
import json
from pathlib import Path
import tempfile
import unittest
from tools.verify_recording_register import verify, verify_project, unique
from tools.verify_android_inputs import inventory, ROOT


class RecordingRegisterTest(unittest.TestCase):
    def setUp(self):
        self.data = b'not a recording'
        sha = lambda value: hashlib.sha256(value).hexdigest()
        self.row = dict(id='tone',reader='synthetic',chapter=1,verse=7,riwayah='hafs-an-asim',
            source='https://example.invalid/fixture',sha256=sha(self.data),bytes=len(self.data),
            licenseDigest=sha(b'fixture'),rightsApproval=sha(b'a'),referenceApproval=sha(b'b'),
            rightsReviewer='mock-a',referenceReviewer='mock-b',playback=True,offline=True,bundled=False,
            distributionDigest=None,expires='2027-01-02',revoked=False,timingVerified=False)

    def check_rows(self, rows, files=None):
        return verify(dict(schema=1,recordings=rows),files or {},{(1,7)}, {'synthetic'}, dt.date(2027,1,1))

    def test_project_gate(self):
        self.assertGreaterEqual(verify_project(),0)

    def test_import_only_and_separation_of_review(self):
        self.assertEqual(1,self.check_rows([self.row]))
        for change in [dict(verse=8),dict(offline=False),dict(revoked=True),dict(playback=1),
                       dict(expires='2026-12-31'),dict(referenceReviewer='Mock-A'),dict(licenseDigest=''),
                       dict(source='http://example.invalid'),dict(riwayah='unknown'),dict(bundled=True)]:
            with self.assertRaises(ValueError): self.check_rows([dict(self.row,**change)])
        with self.assertRaises(ValueError): self.check_rows([self.row,self.row])
        with self.assertRaises(ValueError): json.loads('{"id":1,"id":2}',object_pairs_hook=unique)

    def test_distribution_requires_review_and_exact_bytes(self):
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/'tone.audio'
            path.write_bytes(self.data)
            files={path.name:path}
            with self.assertRaises(ValueError): self.check_rows([self.row],files)
            row=dict(self.row,bundled=True,distributionDigest=hashlib.sha256(b'dist').hexdigest())
            self.assertEqual(1,self.check_rows([row],files))
            path.write_bytes(b'x'*len(self.data))
            with self.assertRaises(ValueError): self.check_rows([row],files)

    def test_lock_classifiers_and_missing_inputs(self):
        base=json.loads((ROOT/'docs/DEBUG_070.cdx.json').read_text())
        rows=(ROOT/'docs/ANDROID_INPUTS_080.lock').read_text()
        self.assertEqual(inventory(rows,base),json.loads((ROOT/'docs/DEBUG_080.cdx.json').read_text()))
        with self.assertRaises(ValueError): inventory(rows.split('\n',1)[1],base)
        with self.assertRaises(ValueError): inventory(rows+rows,base)
