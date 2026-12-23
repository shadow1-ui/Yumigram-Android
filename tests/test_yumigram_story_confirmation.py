"""Structural checks; actual story view receipts require device/network testing."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main'

class StoryConfirmTests(unittest.TestCase):
    def test_default_off_and_confirmation_before_open(self):
        story = (ROOT / 'java/org/telegram/ui/Stories/StoryViewer.java').read_text()
        body = story.split('public void open(int account, Context context, TL_stories.StoryItem storyItem, ArrayList<Long> peerIds', 1)[1].split('private void openConfirmed(', 1)[0]
        self.assertIn('getBoolean("yumigram_confirm_story_open", false)', body)
        self.assertIn('if (yumigramStoryConfirmation != null) return;', body)
        self.assertIn('storyItem != null && storyItem.justUploaded', body)
        self.assertIn('if (yumigramStoryConfirmation != null) yumigramStoryConfirmation.dismiss();', body)
        self.assertIn('showViewsAfterOpening = false;', body)
        self.assertIn('dayStoryId = 0;', body)
        self.assertIn('setNegativeButton(LocaleController.getString(R.string.Cancel), null)', body)
        self.assertIn('setPositiveButton(LocaleController.getString(R.string.ViewStory)', body)
        for guard in ('!isContextSafe(context)', 'isShowing', 'UserConfig.selectedAccount != selectedAccount', 'getClientUserId() != owner', 'LaunchActivity.getLastFragment() != expectedFragment'):
            self.assertIn(guard, body)
        self.assertIn('if (!accepted[0]) cancelYumigramStoryOpen()', body)
        self.assertIn('doOnAnimationReadyRunnables.clear()', body)
        self.assertIn('callback.run()', body)
        self.assertIn('new ArrayList<>(peerIds)', body)
    def test_preference_backup_logout_and_localization(self):
        settings = (ROOT / 'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        backup = (ROOT / 'java/org/telegram/ui/YumigramSettingsBackup.java').read_text()
        controller = (ROOT / 'java/org/telegram/messenger/MessagesController.java').read_text()
        self.assertIn('UItem.asCheck(CONFIRM_STORY', settings)
        self.assertIn('"yumigram_confirm_story_open",', backup)
        self.assertIn('.remove("yumigram_confirm_story_open")', controller)
        for lang in ('values', 'values-ru'):
            names = {e.get('name') for e in ET.parse(ROOT / 'res' / lang / 'yumigram.xml').getroot().findall('string')}
            self.assertTrue({'YumiConfirmStory', 'YumiConfirmStoryInfo', 'YumiConfirmStoryQuestion'} <= names)
