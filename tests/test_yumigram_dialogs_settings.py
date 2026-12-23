from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class DialogSettingsChecks(unittest.TestCase):
    def test_uses_existing_global_layout_and_folder_screen(self):
        settings=(ROOT/'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        for snippet in ('Page.DIALOGS','SharedConfig.useThreeLinesLayout','SharedConfig.setUseThreeLinesLayout(!org.telegram.messenger.SharedConfig.useThreeLinesLayout)','new FiltersSetupActivity()'):
            self.assertIn(snippet,settings)
        shared=(ROOT/'java/org/telegram/messenger/SharedConfig.java').read_text().split('public static void setUseThreeLinesLayout',1)[1].split('public static void toggleArchiveHidden',1)[0]
        self.assertIn('NotificationCenter.dialogsNeedReload',shared)
    def test_strings(self):
        for lang in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()}
            self.assertTrue({'YumiDialogsHeader','YumiDialogsThreeLines','YumiDialogsThreeLinesInfo','YumiDialogsFoldersInfo'}<=names)
