"""Static checks and a model of clear/load ordering, not Android UI tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class DeletedControlChecks(unittest.TestCase):
    def test_archive_available_even_if_saving_is_disabled(self):
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        general = settings.split('if (page == Page.GENERAL)', 1)[1].split('return;', 1)[0]
        self.assertIn('asButton(OPEN_ARCHIVE', general)
        self.assertIn('presentFragment(new YumigramDeletedActivity())', settings)

    def test_clear_invalidates_pending_history_and_visible_copies(self):
        chat = (JAVA / 'ui/ChatActivity.java').read_text()
        archive = (JAVA / 'ui/YumigramDeletedActivity.java').read_text()
        self.assertIn('.add(NotificationCenter.yumigramDeletedCleared)', chat)
        handler = chat.split('if (id == NotificationCenter.yumigramDeletedCleared)', 1)[1].split('else if', 1)[0]
        for part in ('yumigramHistoryGeneration++', 'yumigramLoadingOlder = yumigramOlderExhausted = false', 'yumigramOlderBoundary = 0', 'hideYumigramDeleted()'):
            self.assertIn(part, handler)
        self.assertGreaterEqual(chat.count('generation != yumigramHistoryGeneration'), 2)
        self.assertIn('if (didClear) NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.yumigramDeletedCleared)', archive)
        self.assertIn('getUserConfig().getClientUserId() != userId', archive)
        generation, visible = 4, ['old copy']
        pending_generation = generation
        generation += 1; visible.clear()
        if pending_generation == generation:
            visible.append('stale result')
        self.assertEqual(visible, [])

    def test_media_deletion_failures_are_reported_and_retryable(self):
        store = (JAVA / 'messenger/YumigramDeletedArchive.java').read_text()
        ui = (JAVA / 'ui/YumigramDeletedActivity.java').read_text()
        self.assertIn('if (!file.delete() && file.exists()) allRemoved = false', store)
        self.assertIn('if (files == null) return !dir.exists()', store)
        self.assertIn('clearFailed = !didClear || !didRemoveAll', ui)
        self.assertIn('if (loaded && !clearing)', ui)  # retry works even with an empty table
        self.assertIn('R.string.YumiDeletedMediaOnly', ui)

    def test_strings_exist_in_both_languages(self):
        keys = {'YumiDeletedArchiveTitle', 'YumiDeletedArchiveDescription', 'YumiDeletedArchiveEmpty', 'YumiDeletedMediaOnly', 'YumiDeletedClearError'}
        for language in ('values', 'values-ru'):
            root = ET.parse(RES / language / 'yumigram.xml').getroot()
            self.assertTrue(keys <= {e.get('name') for e in root.findall('string') if e.text})

if __name__ == '__main__':
    unittest.main()

class AlbumExclusionChecks(unittest.TestCase):
    def test_all_grouped_messages_are_excluded_before_media_handling(self):
        storage=(ROOT/"TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java").read_text()
        section=storage.split("public void archiveYumigramDeletedMessages(",1)[1].split("private boolean isYumigramArchiveAllowed(",1)[0]
        self.assertLess(section.index("message.grouped_id != 0) continue"),section.index("boolean textOnly"))

class DeletedGestureChecks(unittest.TestCase):
    def test_double_tap_and_forward_recheck_local_only_flag(self):
        chat=(JAVA/"ui/ChatActivity.java").read_text()
        tap=chat.split("public void onDoubleTap(View view, int position, float x, float y)",1)[1].split("// Only offer a direct reply",1)[0]
        self.assertIn("messageObject == null || messageObject.yumigramDeleted",tap)
        forward=chat.split("private boolean canYumigramForwardMessage(",1)[1].split("private class ChatActivityEnterViewDelegate",1)[0]
        self.assertIn("!message.yumigramDeleted",forward)
