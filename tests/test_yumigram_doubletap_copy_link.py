from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main/java/org/telegram/ui"
class CopyLinkDoubleTapChecks(unittest.TestCase):
    def test_guards_and_standard_export(self):
        chat = (ROOT / "ChatActivity.java").read_text()
        self.assertEqual(chat.count('getInt("yumigram_double_tap", 0) == 11'), 2)
        method = chat.split("private boolean canYumigramCopyMessageLink(", 1)[1].split("// Match Telegram", 1)[0]
        for guard in ("!message.yumigramDeleted", "!message.isEphemeral()", "!message.isSponsored()", "ChatObject.isChannel(currentChat)", "message.getDialogId() != mergeDialogId"):
            self.assertIn(guard, method)
        self.assertIn("processSelectedOption(OPTION_COPY_LINK)", chat)
        self.assertIn("value <= 11", (ROOT / "YumigramSettingsBackup.java").read_text())
        self.assertIn("R.string.CopyLink", (ROOT / "YumigramSettingsActivity.java").read_text())
