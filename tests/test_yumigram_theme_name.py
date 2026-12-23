from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main'
class SakuraThemeNameTests(unittest.TestCase):
    def test_display_name_preserves_existing_theme_key(self):
        theme = (ROOT / 'java/org/telegram/ui/ActionBar/Theme.java').read_text()
        names = theme.split('public String getName()', 1)[1].split('public void setCurrentAccentId', 1)[0]
        self.assertIn('"Dark Blue".equals(name)', names)
        self.assertIn('getString(R.string.YumiThemeBlackSakura)', names)
        self.assertIn('themeInfo.name = "Dark Blue";', theme)
        self.assertIn('themeInfo.assetName = "darkblue.attheme";', theme)
        self.assertIn('themesDict.put("Dark Blue", currentNightTheme = themeInfo);', theme)
    def test_localized_name(self):
        for lang, expected in [('values', 'Black Sakura'), ('values-ru', 'Чёрная сакура')]:
            strings = {e.get('name'): e.text for e in ET.parse(ROOT / 'res' / lang / 'yumigram.xml').getroot().findall('string')}
            self.assertEqual(strings['YumiThemeBlackSakura'], expected)
