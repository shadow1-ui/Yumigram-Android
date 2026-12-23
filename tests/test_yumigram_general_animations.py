import pathlib
import unittest
ROOT = pathlib.Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main/java/org/telegram'
class GeneralAnimationsTests(unittest.TestCase):
    def test_global_setting_matches_telegram_transition_implementation(self):
        settings = (ROOT / 'ui/YumigramSettingsActivity.java').read_text()
        layout = (ROOT / 'ui/ActionBar/ActionBarLayout.java').read_text()
        self.assertIn('getGlobalMainSettings().getBoolean("view_animations", true)', settings)
        self.assertIn('putBoolean("view_animations", enabled)', settings)
        self.assertIn('SharedConfig.setAnimationsEnabled(enabled)', settings)
        self.assertIn('getGlobalMainSettings().getBoolean("view_animations", true)', layout)
        self.assertNotIn('"view_animations"', (ROOT / 'ui/YumigramSettingsBackup.java').read_text())
