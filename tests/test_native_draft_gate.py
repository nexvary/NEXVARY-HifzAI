"""Use the exact runtime header. No model, real speech or network needed."""
import subprocess
import tempfile
import unittest
from pathlib import Path


class NativeDraftTests(unittest.TestCase):
    def test_missing_invalid_quiet_or_uncertain_abstain(self):
        with tempfile.TemporaryDirectory() as tmp:
            exe = Path(tmp) / 'check'
            include = Path(__file__).resolve().parents[1] / 'app/src/main/cpp'
            subprocess.run(['c++', '-std=c++17', '-I', str(include), '-x', 'c++', '-', '-o', str(exe)],
                           check=True, text=True, input=r'''
#include "draft_gate.h"
#include <cassert>
#include <initializer_list>
int main() {
    DraftGate empty;
    assert(!empty.accepts(0));
    DraftGate clear;
    clear.token(0.9f);
    assert(clear.accepts(0.49f));
    for (float p : {NAN, INFINITY, -0.1f, 0.5f, 1.f})
        assert(!clear.accepts(p));
    for (float p : {NAN, INFINITY, -0.1f, 1.1f, 0.49f}) {
        DraftGate mixed;
        for (int i = 0; i < 20; ++i) mixed.token(1);
        mixed.token(p);
        assert(!mixed.accepts(0));
    }
    clear.token(0.89f);
    assert(!clear.accepts(0));
}
''')
            subprocess.run([str(exe)], check=True)
