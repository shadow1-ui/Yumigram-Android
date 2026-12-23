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
    def test_general_chat_text_size_opens_builtin_appearance(self):
        settings = (ROOT / 'ui/YumigramSettingsActivity.java').read_text()
        general = settings.split('if (page == Page.GENERAL) {', 1)[1].split('return;', 1)[0]
        self.assertIn('UItem.asButton(OPEN_CHAT_APPEARANCE, getString(R.string.YumiGeneralTextSize))', general)
        self.assertIn('presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC))', settings)
        appearance = (ROOT / 'ui/ThemeActivity.java').read_text()
        basic = appearance.split('} else if (currentType == THEME_TYPE_BASIC) {', 1)[1]
        self.assertIn('textSizeRow = rowCount++', basic)
        self.assertIn('bubbleRadiusRow = rowCount++', basic)
