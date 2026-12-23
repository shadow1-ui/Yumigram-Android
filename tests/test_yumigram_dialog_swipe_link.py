from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main/java/org/telegram'
class DialogSwipeSettingsTests(unittest.TestCase):
    def test_builtin_chat_swipe_link(self):
        settings = (ROOT / 'ui/YumigramSettingsActivity.java').read_text()
        section = settings.split('if (page == Page.DIALOGS) {', 1)[1].split('return;', 1)[0]
        self.assertIn('UItem.asButton(OPEN_CHAT_APPEARANCE, getString(R.string.YumiDialogsSwipeSettings))', section)
        self.assertIn('presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC))', settings)
        self.assertIn('swipeGestureRow = rowCount++', (ROOT / 'ui/ThemeActivity.java').read_text())
        self.assertIn('SharedConfig.updateChatListSwipeSetting(newVal)', (ROOT / 'ui/Components/SwipeGestureSettingsView.java').read_text())
