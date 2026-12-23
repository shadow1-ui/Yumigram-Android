import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
UI = ROOT / 'TMessagesProj/src/main/java/org/telegram/ui'
MESSENGER = ROOT / 'TMessagesProj/src/main/java/org/telegram/messenger'

class SwipeForwardTests(unittest.TestCase):
    def test_opt_in_picker_not_send(self):
        chat = (UI / 'ChatActivity.java').read_text()
        self.assertIn('getBoolean("yumigram_swipe_forward", false)', chat)
        self.assertIn('yumigramSlidingForward ? Theme.key_drawable_shareIcon', chat)
        start = chat.index('else if (yumigramSlidingForward) {', chat.index('private void processTouchEvent(MotionEvent e)'))
        end = chat.index('} else if (', start)
        action = chat[start:end]
        self.assertIn('yumigramSlidingForward && (!(view instanceof ChatMessageCell) || ((ChatMessageCell) view).isWidgetPress()', chat)
        self.assertIn('yumigramSlidingForward && !startedTrackingSlidingView && slidingView instanceof ChatMessageCell && ((ChatMessageCell) slidingView).isWidgetPress()', chat)
        for guard in ('e.getAction() == MotionEvent.ACTION_UP', '!isSecretChat()', '!isInScheduleMode()', '!actionBar.isActionModeShowed()', '!isReport()', 'message.getGroupId() == 0', 'canYumigramForwardMessage(message)'):
            self.assertIn(guard, action)
        self.assertIn('processSelectedOption(OPTION_FORWARD)', action)
        self.assertNotIn('sendMessage(', action)
        self.assertNotIn('sendMessageToPeer(', action)
    def test_forward_eligibility_keeps_telegram_protections(self):
        chat = (UI / 'ChatActivity.java').read_text()
        message = (MESSENGER / 'MessageObject.java').read_text()
        eligibility = chat.split('private boolean canYumigramForwardMessage(', 1)[1].split('private class ChatActivityEnterViewDelegate', 1)[0]
        for guard in ('!message.yumigramDeleted', 'message.getId() > 0', '!message.isSending()', '!message.isEditing()', '!message.isEphemeralAndNotWelcome()', '!message.isExpiredStory()', 'message.canForwardMessage()', '!isPeerNoForwards()', '!message.isSponsored()', 'chatMode != MODE_SCHEDULED'):
            self.assertIn(guard, eligibility)
        upstream = message.split('public boolean canForwardMessage()', 1)[1].split('public boolean canEditMedia()', 1)[0]
        self.assertIn('!messageOwner.noforwards', upstream)
        self.assertIn('!(messageOwner instanceof TLRPC.TL_message_secret)', upstream)

    def test_setting_backup_logout_and_locales(self):
        settings = (UI / 'YumigramSettingsActivity.java').read_text()
        backup = (UI / 'YumigramSettingsBackup.java').read_text()
        logout = (MESSENGER / 'MessagesController.java').read_text()
        self.assertIn('UItem.asCheck(SWIPE_FORWARD', settings)
        self.assertIn('"yumigram_swipe_forward",', backup)
        self.assertIn('.remove("yumigram_swipe_forward")', logout)
        for lang in ('values', 'values-ru'):
            strings = (ROOT / 'TMessagesProj/src/main/res' / lang / 'strings.xml').read_text()
            self.assertIn('name="YumiSwipeForward"', strings)
            self.assertIn('name="YumiSwipeForwardInfo"', strings)

if __name__ == '__main__':
    unittest.main()
