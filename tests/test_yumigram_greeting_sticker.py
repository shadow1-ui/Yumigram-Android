"""Static checks only; UI needs Android runtime testing."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class GreetingTests(unittest.TestCase):
    def test_setting_and_scope(self):
        chat=(ROOT/'java/org/telegram/ui/ChatActivity.java').read_text().split('private void createEmptyView(boolean recreate)',1)[1].split('private void updateGreetingLock()',1)[0]
        self.assertEqual(chat.count('setYumigramHideGreetingSticker('),2)
        self.assertEqual(chat.count('getBoolean("yumigram_hide_greeting_sticker", false)'),2)
        view=(ROOT/'java/org/telegram/ui/Components/ChatGreetingsView.java').read_text()
        layout=view.split('private void updateLayout()',1)[1].split('public void setSticker(',1)[0]
        self.assertIn('if (!yumigramHideGreetingSticker)',layout)
        self.assertIn('addView(titleView',layout)
        self.assertIn('addView(premiumTextView',layout)
        self.assertIn('.remove("yumigram_hide_greeting_sticker")',(ROOT/'java/org/telegram/messenger/MessagesController.java').read_text())
    def test_strings(self):
        for lang in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()}
            self.assertTrue({'YumiHideGreetingSticker','YumiHideGreetingStickerInfo'}<=names)
