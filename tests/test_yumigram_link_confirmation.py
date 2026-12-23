"""Static checks, not Android runtime tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class LinkConfirmationTests(unittest.TestCase):
    def test_scope_and_defaults(self):
        chat=(ROOT/'java/org/telegram/ui/ChatActivity.java').read_text()
        body=chat.split('private void processExternalUrl(',1)[1].split('public void logSponsoredClicked(',1)[0]
        self.assertLess(body.index('requestUrlAuth'),body.index('confirmYumigramLink'))
        for text in ('cell != null', '"https".equalsIgnoreCase(scheme)', '"http".equalsIgnoreCase(scheme)', 'getBoolean("yumigram_confirm_message_links", false)', '|| confirmYumigramLink', 'false, confirmYumigramLink'):
            # tryTelegraph is expressed as !forceNoIV in the type-1 call
            if text == 'false, confirmYumigramLink': text='!forceNoIV, confirmYumigramLink'
            self.assertIn(text,body)
        settings=(ROOT/'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        self.assertIn('getBoolean("yumigram_confirm_message_links", false)',settings)
        self.assertIn('.remove("yumigram_confirm_message_links")',(ROOT/'java/org/telegram/messenger/MessagesController.java').read_text())
    def test_labels(self):
        for lang in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()}
            self.assertTrue({'YumiConfirmMessageLinks','YumiConfirmMessageLinksInfo'}<=names)
