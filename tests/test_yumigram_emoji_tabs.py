from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main"

class EmojiTabChecks(unittest.TestCase):
    def test_emoji_scroll_override_respects_search(self):
        s = (ROOT / "java/org/telegram/ui/Components/EmojiView.java").read_text()
        method = s.split("private void checkEmojiTabY(View list, int dy)", 1)[1].split("private void checkGifSearchFieldScroll", 1)[0]
        self.assertLess(method.index("delegate.isSearchOpened()"), method.index("yumigram_keep_emoji_tabs"))
        self.assertIn('getBoolean("yumigram_keep_emoji_tabs", false)', method)
        self.assertIn("stopAnimatingTabsY(Type.EMOJIS)", method)
        self.assertIn("emojiTabs.setTranslationY(tabsMinusDy[Type.EMOJIS] = 0)", method)
        self.assertIn("tabsMinusDy[Type.EMOJIS] -= dy", method)

    def test_preference_lifecycle(self):
        for path in ["java/org/telegram/ui/YumigramSettingsActivity.java", "java/org/telegram/ui/YumigramSettingsBackup.java", "java/org/telegram/messenger/MessagesController.java"]:
            self.assertIn("yumigram_keep_emoji_tabs", (ROOT / path).read_text())
        self.assertIn('.remove("yumigram_keep_emoji_tabs")', (ROOT / "java/org/telegram/messenger/MessagesController.java").read_text())
