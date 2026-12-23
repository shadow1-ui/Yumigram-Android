"""Source checks only; visual appearance requires Android runtime verification."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main'
class HeartCheckTests(unittest.TestCase):
    def test_default_off_account_scoped_and_logout_cleared(self):
        settings = (ROOT / 'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        cell = (ROOT / 'java/org/telegram/ui/Cells/ChatMessageCell.java').read_text()
        controller = (ROOT / 'java/org/telegram/messenger/MessagesController.java').read_text()
        self.assertIn('getBoolean("yumigram_heart_checks", false)', settings)
        self.assertIn('yumigramSettings.getBoolean("yumigram_heart_checks", false)', cell)
        self.assertIn('yumigramSettings.getInt("yumigram_check_style"', cell)
        self.assertIn('.remove("yumigram_heart_checks")', controller)
        self.assertIn('.remove("yumigram_check_style")', controller)
    def test_status_semantics_and_non_check_states_are_retained(self):
        cell = (ROOT / 'java/org/telegram/ui/Cells/ChatMessageCell.java').read_text()
        status = (ROOT / 'java/org/telegram/ui/Cells/ChatMessageTransitionParams.java').read_text()
        self.assertIn('!cell.currentMessageObject.isUnread()', status)
        part = cell.split('private void drawStatusDrawable(',1)[1].split('if (drawError)',1)[0]
        self.assertIn('if (drawCheck2) drawYumigramStatusMark', part)
        self.assertIn('if (drawCheck1) drawYumigramStatusMark', part)
        self.assertIn('if (drawClock)', part)
        self.assertIn('moveCheck ? progress : 1f', part)
        self.assertIn('currentMessageObject.yumigramDeleted', part)
    def test_localized_labels(self):
        for lang in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()}
            self.assertTrue({'YumiCheckStyle','YumiCheckStyleInfo','YumiCheckHeart','YumiCheckStar','YumiCheckSakura'} <= names)
