from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main"
class PremiumTabChecks(unittest.TestCase):
    def test_filters_tabs_not_grid_and_keeps_group(self):
        s = (ROOT / "java/org/telegram/ui/Components/EmojiView.java").read_text()
        method = s.split("public ArrayList<EmojiPack> getEmojipacks()", 1)[1].split("private static class EmojiPackInfo", 1)[0]
        self.assertIn('getBoolean("yumigram_hide_premium_emoji_tabs", false)', method)
        self.assertIn("!pack.forGroup", method)
        self.assertIn("!MessageObject.isFreeEmoji(document)", method)
        self.assertIn("if (containsPremium) continue", method)
        self.assertNotIn("emojipacksProcessed.remove", method)
    def test_lifecycle(self):
        for path in ["java/org/telegram/ui/YumigramSettingsActivity.java", "java/org/telegram/ui/YumigramSettingsBackup.java", "java/org/telegram/messenger/MessagesController.java"]:
            self.assertIn("yumigram_hide_premium_emoji_tabs", (ROOT / path).read_text())
