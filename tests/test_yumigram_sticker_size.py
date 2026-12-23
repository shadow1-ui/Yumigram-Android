"""Geometry and source checks, not Android rendering tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class StickerSizeChecks(unittest.TestCase):
    def test_regular_stickers_only_and_bounded_scaling(self):
        cell = (JAVA / 'ui/Cells/ChatMessageCell.java').read_text()
        section = cell.split('if (!messageObject.isAnimatedEmoji() && !messageObject.isAnimatedAnimatedEmoji() && !messageObject.isDice())', 1)[1].split('String filter;', 1)[0]
        self.assertIn('getInt("yumigram_sticker_size_percent", 100)', section)
        self.assertIn('Math.max(50, Math.min(100, percent))', section)
        self.assertIn('maxWidth * percent / 100f', section)
        self.assertIn('maxHeight * percent / 100f', section)
        for percent in (-5, 50, 65, 80, 100, 500):
            scale = max(50, min(100, percent)) / 100
            width, height = 180 * scale, 120 * scale
            self.assertAlmostEqual(width / height, 1.5)
            self.assertGreaterEqual(width, 90)
            self.assertLessEqual(width, 180)

    def test_setting_cleanup_and_localization(self):
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        logout = (JAVA / 'messenger/MessagesController.java').read_text().split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        self.assertIn('getInt("yumigram_sticker_size_percent", 100)', settings)
        self.assertIn('final int[] sizes = {50, 65, 80, 100}', settings)
        self.assertIn('.remove("yumigram_sticker_size_percent")', logout)
        for lang in ('values', 'values-ru'):
            names = {e.get('name') for e in ET.parse(RES / lang / 'yumigram.xml').getroot().findall('string') if e.text}
            self.assertTrue({'YumiStickerSize', 'YumiStickerSizeInfo'} <= names)

if __name__ == '__main__':
    unittest.main()
