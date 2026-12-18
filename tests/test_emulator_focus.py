import unittest
from tools.emulator_focus import await_launcher


class FocusTest(unittest.TestCase):
    def run_focus(self, windows, virtual='1', sdk='35'):
        self.calls = []
        self.notes = []
        states = iter(windows)
        def bridge(*args):
            self.calls.append(args)
            if args[0] == 'getprop':
                return virtual if args[1].endswith('.qemu') else sdk
            if args[0] == 'dumpsys':
                return '  mCurrentFocus=Window{abc u0 ' + next(states) + '}'
        await_launcher(bridge, self.notes.append, lambda _: None)

    def test_focused_quickstep_anr_recovered_once_before_suite(self):
        self.run_focus(['Application Not Responding: com.android.launcher3'] * 2 +
                       ['com.android.launcher3/.uioverrides.QuickstepLauncher'] * 3)
        self.assertEqual(1, len(self.notes))
        self.assertEqual(1, self.calls.count(('am', 'force-stop', 'com.android.launcher3')))

    def test_unknown_dialog_is_not_dismissed_or_ignored(self):
        with self.assertRaises(RuntimeError):
            self.run_focus(['Application Not Responding: com.nexvary.hifzai'] * 30)
        self.assertFalse(any(call[0] == 'am' for call in self.calls))

    def test_no_input_on_hardware_or_api26(self):
        with self.assertRaises(RuntimeError):
            self.run_focus([], virtual='0')
        self.run_focus([], sdk='26')
        self.assertEqual(1, len(self.calls))
