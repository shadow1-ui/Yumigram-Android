from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class StickerTabsChecks(unittest.TestCase):
    def test_only_sticker_scroll_and_default_off(self):
        text=(ROOT/'java/org/telegram/ui/Components/EmojiView.java').read_text()
        method=text.split('public void onScrolled(RecyclerView recyclerView, int dx, int dy)',1)[1].split('private void checkSearchFieldScroll()',1)[0]
        self.assertIn('type == Type.STICKERS',method)
        self.assertIn('getMainSettings(currentAccount).getBoolean("yumigram_keep_sticker_tabs", false)',method)
        self.assertIn('showBottomTab(true, true)',method)
        self.assertIn('checkBottomTabScroll(dy)',method)
        method=text.split('private void showBottomTab(boolean show, boolean animated)',1)[1].split('private void checkTabsY(',1)[0]
        self.assertIn('delegate.isSearchOpened()',method)
        self.assertIn('show = false;',method)
        self.assertIn('.remove("yumigram_keep_sticker_tabs")',(ROOT/'java/org/telegram/messenger/MessagesController.java').read_text())
