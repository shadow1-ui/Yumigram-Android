"""Static guards for reply by double tap; device tests remain necessary."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main/java/org/telegram/ui'

class DoubleTapReplyChecks(unittest.TestCase):
    def test_reply_choice_preserves_existing_indices(self):
        settings = (ROOT / 'YumigramSettingsActivity.java').read_text()
        choices = settings.split('} else if (item.id == DOUBLE_TAP)', 1)[1].split(';', 1)[0]
        self.assertTrue(choices.index('YumiDoubleTapSave') < choices.index('R.string.Reply'))
        self.assertIn('== 9 ? R.string.Reply', settings)

    def test_reply_rechecks_eligibility_before_opening_composer(self):
        chat = (ROOT / 'ChatActivity.java').read_text()
        self.assertEqual(chat.count('getInt("yumigram_double_tap", 0) == 9'), 2)
        self.assertIn('return canYumigramReply(((ChatMessageCell) view).getPrimaryMessageObject())', chat)
        self.assertIn('canYumigramReply(messageObject)) {\n                    showFieldPanelForReply(messageObject)', chat)
        guard = chat.split('private boolean canYumigramReply(', 1)[1].split('// Translate ordinary', 1)[0]
        for check in ('message.yumigramDeleted', 'message.isSponsored()', 'message.isEphemeral()', 'message.isExpiredStory()', 'message.getId() <= 0', 'ChatObject.canSendMessages(currentChat)', 'canSendMessageToTopic(message)', 'getMessageType(message) >= 1'):
            self.assertIn(check, guard)

if __name__ == '__main__':
    unittest.main()
