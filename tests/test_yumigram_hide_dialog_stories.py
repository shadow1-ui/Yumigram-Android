from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class HideStoriesTests(unittest.TestCase):
    def test_setting_hides_only_the_strip_and_refreshes(self):
        source=(ROOT/'java/org/telegram/ui/DialogsActivity.java').read_text()
        visibility=source.split('public void updateStoriesVisibility(boolean animated)',1)[1].split('hasOnlySlefStories = onlySelfStories;',1)[0]
        self.assertIn('getBoolean("yumigram_hide_dialog_stories", false)',visibility)
        self.assertIn('onlySelfStories = false;',visibility)
        self.assertIn('final boolean newVisibility = !hideStories && computedVisibility;',visibility)
        self.assertIn('updateStoriesVisibility(false);', source.split('public void onResume()',1)[1].split('public void onPause()',1)[0])
        self.assertNotIn('markStory',visibility)
    def test_preference_and_translations(self):
        for path in ('java/org/telegram/ui/YumigramSettingsActivity.java','java/org/telegram/ui/YumigramSettingsBackup.java','java/org/telegram/messenger/MessagesController.java'):
            self.assertIn('yumigram_hide_dialog_stories',(ROOT/path).read_text())
        for lang in ('values','values-ru'):
            root=ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()
            self.assertTrue({'YumiHideDialogStories','YumiHideDialogStoriesInfo'} <= {e.get('name') for e in root.findall('string') if e.text})
if __name__=='__main__': unittest.main()
