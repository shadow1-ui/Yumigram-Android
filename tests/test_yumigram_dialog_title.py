from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main'
class DialogTitleTests(unittest.TestCase):
    def test_main_dialog_title_uses_app_brand_and_keeps_status(self):
        source = (ROOT / 'java/org/telegram/ui/DialogsActivity.java').read_text()
        block = source.split('statusDrawable = new AnimatedEmojiDrawable.SwapAnimatedEmojiDrawable(null, dp(26));', 1)[1].split('updateStatus(', 1)[0]
        self.assertIn('actionBar.setTitle(context.getString(R.string.yumigram_app_name), statusDrawable);', block)
        self.assertNotIn('telegram_logo_2', block)
        self.assertIn('actionBar.setTitle(getString(R.string.ArchivedChats));', source)
        self.assertIn('actionBar.setTitle(getString(R.string.ForwardTo));', source)
