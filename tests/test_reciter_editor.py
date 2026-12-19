import unittest
from tools.reciter_editor import append, catalog, fingerprint, replay


class ReciterEditorTest(unittest.TestCase):
    readers = {'example': ('Synthetic', 'EGYPT')}
    profile = dict(reader='example', name='Synthetic', country='EGYPT', era='classical',
                   sourceDigest=fingerprint('fixture'), biography='Example', attribution='Synthetic reference')

    def edit(self, log, **changes):
        return append(log, dict(action='edit', reader='example', actor='editor',
                                profile=dict(self.profile, **changes)), self.readers)

    def decision(self, log, **changes):
        request = dict(action='approve', reader='example', actor='reviewer',
                       revision=log[-1]['revision'], evidenceDigest=fingerprint(len(log)))
        return append(log, dict(request, **changes), self.readers)

    def test_catalog(self):
        self.assertEqual(len(catalog()), 6)

    def test_revisions_invalidate_prior_reviews(self):
        approved = self.decision(self.edit([]))
        updated = self.edit(approved, era='contemporary')
        self.assertEqual(replay(updated, self.readers)['profiles']['example']['state'], 'pending')
        with self.assertRaises(ValueError):
            self.decision(updated, revision=approved[0]['revision'])
        with self.assertRaises(ValueError):
            self.decision(updated, evidenceDigest=approved[-1]['evidenceDigest'])
        withdrawn = self.decision(updated, action='withdraw')
        with self.assertRaises(ValueError):
            self.decision(withdrawn)

    def test_changed_history_and_self_review(self):
        log = self.edit([])
        with self.assertRaises(ValueError):
            self.decision(log, actor='EDITOR')
        approved = self.decision(log)
        approved[0]['actor'] = 'another'
        with self.assertRaises(ValueError):
            replay(approved, self.readers)

    def test_metadata_rejection(self):
        for change in [dict(country='OTHER'), dict(offline=True), dict(attribution=' '),
                       dict(biography='bad\u202e'), dict(era='unknown'), dict(sourceDigest='x')]:
            with self.assertRaises(ValueError):
                self.edit([], **change)
