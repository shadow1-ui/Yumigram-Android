"""Source-level checks only. Android text-selection UI requires runtime testing."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class SelectTextChecks(unittest.TestCase):
    def test_entry_and_safety(self):
        s=(ROOT/'java/org/telegram/ui/ChatActivity.java').read_text()
        self.assertEqual(s.count('getInt("yumigram_double_tap", 0) == 10'),2)
        body=s.split('private boolean canYumigramSelectText(',1)[1].split('private boolean canYumigramReply(',1)[0]
        for check in ('canSaveSelectedMessage(message)', 'message == cell.getPrimaryMessageObject()', '!cell.hasCaptionLayout()', 'message.richLayout == null', '!message.yumigramDeleted', '!message.textLayoutBlocks.isEmpty()', '!textSelectionHelper.isInSelectionMode()'):
            self.assertIn(check,body)
        body=s.split('void selectYumigramText(',1)[1].split('public void setChatActivity(',1)[0]
        for check in ('clear();','select(cell, 0, cell.getMessageObject().messageText.length())','updateTextPosition(cell.getTextX(), cell.getTextY())','runOnUIThread(showActionsRunnable)'):
            self.assertIn(check,body)
        self.assertNotIn('addToClipboard',body)
    def test_labels(self):
        for lang in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()}
            self.assertIn('YumiDoubleTapSelectText',names)
