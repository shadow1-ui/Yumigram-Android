from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class DoubleBackTests(unittest.TestCase):
    def test_only_root_after_existing_back_handlers_and_actual_invocation(self):
        source=(ROOT/'java/org/telegram/ui/DialogsActivity.java').read_text()
        back=source.split('public boolean onBackPressed(boolean invoked)',1)[1].split('public void onBecomeFullyHidden()',1)[0]
        self.assertLess(back.index('filterOptions != null'),back.index('yumigram_double_back_exit'))
        self.assertLess(back.index('animatorSearchVisible.getValue()'),back.index('yumigram_double_back_exit'))
        for token in ('isMainDialogList()', 'folderId == 0', 'communityId == 0', 'getFragmentStack().size() == 1', 'getBoolean("yumigram_double_back_exit", false)', 'now - yumigramLastExitBack <= 2000', 'if (invoked)', 'return super.onBackPressed(invoked)'):
            self.assertIn(token,back)
        self.assertIn('yumigramLastExitBack = 0;',source.split('public void onBecomeFullyHidden()',1)[1][:100])
        self.assertIn('yumigramLastExitBack = 0;',source.split('public void onPause()',1)[1][:100])
    def test_account_setting_backup_logout_and_translations(self):
        for name in ('java/org/telegram/ui/YumigramSettingsActivity.java','java/org/telegram/ui/YumigramSettingsBackup.java','java/org/telegram/messenger/MessagesController.java'):
            self.assertIn('yumigram_double_back_exit',(ROOT/name).read_text())
        for lang in ('values','values-ru'):
            root=ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()
            self.assertTrue({'YumiDoubleBackExit','YumiDoubleBackExitInfo','YumiPressBackAgain'} <= {e.get('name') for e in root.findall('string') if e.text})
if __name__=='__main__': unittest.main()
