from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main"
class ChannelJoinChecks(unittest.TestCase):
    def test_confirm_only_channel_overlay_and_recheck(self):
        s = (ROOT / "java/org/telegram/ui/ChatActivity.java").read_text()
        m = s.split("final long joiningChannelId = currentChat.id;", 1)[1].split("else if (isNewsChannel() && addToChatsOffer", 1)[0]
        self.assertIn("!currentChat.megagroup", m)
        self.assertIn('getBoolean("yumigram_confirm_channel_join", false)', m)
        self.assertIn("getClientUserId() != joiningUserId", m)
        self.assertIn("currentChat.id != joiningChannelId", m)
        self.assertIn("!ChatObject.isNotInChat(currentChat)", m)
        self.assertIn("setNegativeButton", m)
        self.assertIn("joinChannelAction.run()", m)
    def test_lifecycle(self):
        for path in ["java/org/telegram/ui/YumigramSettingsActivity.java", "java/org/telegram/ui/YumigramSettingsBackup.java", "java/org/telegram/messenger/MessagesController.java"]:
            self.assertIn("yumigram_confirm_channel_join", (ROOT / path).read_text())
