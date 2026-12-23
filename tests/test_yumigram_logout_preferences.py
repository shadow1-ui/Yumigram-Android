"""Checks account-slot cleanup for Yumigram preferences on logout."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'


class LogoutPreferenceChecks(unittest.TestCase):
    def test_ui_account_keys_are_cleared_at_logout(self):
        files = [JAVA / 'ui/YumigramSettingsActivity.java', JAVA / 'ui/YumigramMessageMenuActivity.java']
        keys = set()
        for p in files:
            keys.update(re.findall(r'"(yumigram_[a-z_]+)"', p.read_text()))
        keys.discard('yumigram_clock_24h')  # global display preference, not an account setting
        source = (JAVA / 'messenger/MessagesController.java').read_text()
        logout = source.split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        removed = set(re.findall(r'\.remove\("(yumigram_[a-z_]+)"\)', logout))
        self.assertEqual(keys - removed, set())
        self.assertNotIn('yumigram_clock_24h', removed)


if __name__ == '__main__':
    unittest.main()
