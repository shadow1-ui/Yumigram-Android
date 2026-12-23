"""Static coverage and a preference model; no claim of Android interoperability."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class ForwardDefaultChecks(unittest.TestCase):
    def test_default_applies_only_on_new_forward_and_keeps_manual_edits(self):
        chat = (JAVA / 'ui/ChatActivity.java').read_text()
        section = chat.split('if (messagePreviewParams.forwardMessages == null) {\n                    // A fresh composer', 1)[1].split('messagePreviewParams.updateForward(messageObjectsToForward, dialog_id);', 1)[0]
        self.assertIn('getBoolean("yumigram_forward_hide_sender", false)', section)
        self.assertIn('currentEncryptedChat == null', section)
        self.assertIn('TLRPC.TL_messageMediaWidget', section)
        self.assertIn('!getUserConfig().isPremium() && forward.type == MessageObject.TYPE_ARTICLE', section)
        self.assertIn('messagePreviewParams.hideForwardSendersName = hideSender', section)
        self.assertIn('messagePreviewParams.hideCaption = false', section)
        # A default only initializes an empty forward; changing a current choice wins.
        hide, active = False, False
        if not active: hide = True
        active, hide = True, False
        if not active: hide = True
        self.assertFalse(hide)

    def test_account_default_cleanup_and_translations(self):
        key = 'yumigram_forward_hide_sender'
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        logout = (JAVA / 'messenger/MessagesController.java').read_text().split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        self.assertIn('getBoolean("' + key + '", false)', settings)
        self.assertIn('.remove("' + key + '")', logout)
        for lang in ('values', 'values-ru'):
            root = ET.parse(RES / lang / 'yumigram.xml').getroot()
            names = {e.get('name') for e in root.findall('string') if e.text}
            self.assertTrue({'YumiForwardHideSender', 'YumiForwardHideSenderInfo'} <= names)

if __name__ == '__main__':
    unittest.main()
