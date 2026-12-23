"""Source checks for recording confirmations; these do not replace Android tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class RecordingConfirmationChecks(unittest.TestCase):
    def test_settings_are_per_account_off_by_default_and_clear_on_logout(self):
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        composer = (JAVA / 'ui/Components/ChatActivityEnterView.java').read_text()
        logout = (JAVA / 'messenger/MessagesController.java').read_text().split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        for key in ('yumigram_confirm_voice', 'yumigram_confirm_round'):
            self.assertIn('getBoolean("' + key + '", false)', settings)
            self.assertIn('"' + key + '"', composer)
            self.assertIn('.remove("' + key + '")', logout)
        self.assertIn('MessagesController.getMainSettings(currentAccount)', composer)

    def test_release_goes_to_preview_and_excludes_dictation(self):
        text = (JAVA / 'ui/Components/ChatActivityEnterView.java').read_text()
        method = text.split('private boolean prepareYumigramRecordingConfirmation()', 1)[1].split('public boolean sendMessage()', 1)[0]
        self.assertIn('if (yumigramPendingRecordingPreview) return true;', method)
        self.assertLess(method.index('if (yumigramPendingRecordingPreview) return true;'), method.index('yumigramPendingRecordingPreview = true;'))
        self.assertIn('dictHoldMode && !isInVideoMode()', method)
        self.assertIn('delegate.needStartRecordVideo(3,', method)
        self.assertIn('stopRecording(2, false, 0, voiceOnce, 0)', method)
        self.assertNotIn('stopRecording(1,', method)
        self.assertEqual(text.count('if (prepareYumigramRecordingConfirmation())'), 2)
        self.assertIn('yumigramPendingRecordingPreview && (id == NotificationCenter.recordStartError', text)
        self.assertIn('yumigramPendingRecordingPreview = false;', text.split('id == NotificationCenter.audioRecordTooShort', 1)[1][:150])

    def test_dialog_cancel_does_not_send_and_confirmation_is_bound_to_preview(self):
        text = (JAVA / 'ui/Components/ChatActivityEnterView.java').read_text()
        method = text.split('private boolean sendMessageInternal(boolean notify', 1)[1].split('final boolean allowConfirmFinal', 1)[0]
        self.assertIn('!(newVoiceActive && voiceTextMode)', method)
        self.assertIn('setNegativeButton(getString(R.string.Cancel), null)', method)
        for check in ('parentActivity == expectedActivity', 'currentAccount == expectedAccount', 'dialog_id == expectedDialog', 'audioToSend == expectedAudio', 'videoToSendMessageObject == expectedVideo'):
            self.assertIn(check, method)
        self.assertIn('allowConfirm, true)', method)
        self.assertEqual(text.count('false, yumigramConfirmed)'), 2)

    def test_strings_exist_in_both_languages(self):
        expected = {'YumiConfirmVoice', 'YumiConfirmRound', 'YumiConfirmVoiceQuestion', 'YumiConfirmRoundQuestion', 'YumiConfirmRecordingInfo'}
        for language in ('values', 'values-ru'):
            root = ET.parse(RES / language / 'yumigram.xml').getroot()
            names = {node.get('name') for node in root.findall('string') if node.text}
            self.assertTrue(expected <= names)

if __name__ == '__main__':
    unittest.main()
