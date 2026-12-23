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

class DeletedPrivacyRegressionChecks(unittest.TestCase):
    def test_storage_guards_run_before_entries_are_created(self):
        storage = (JAVA / 'messenger/MessagesStorage.java').read_text()
        archive = storage.split('public void archiveYumigramDeletedMessages(', 1)[1].split('private boolean isYumigramArchiveAllowed(', 1)[0]
        before_entry = archive.split('YumigramDeletedArchive.Entry e =', 1)[0]
        for guard in ('DialogObject.isEncryptedDialog(did)', 'if (!allowed) continue',
                      'message.noforwards', 'message.ttl_period != 0', 'message.ttl != 0',
                      'message.grouped_id != 0', 'message.media.ttl_seconds == 0',
                      'COALESCE(d.ttl_period,0) = 0', 'COALESCE(m.ttl,0) = 0'):
            self.assertIn(guard, before_entry)
        allowed = storage.split('private boolean isYumigramArchiveAllowed(', 1)[1].split('private TLRPC.Chat loadYumigramCachedChat(', 1)[0]
        self.assertIn('chat == null || chat.noforwards', allowed)
        self.assertIn('full != null && !getMessagesController().isUserNoForwards(full)', allowed)

    def test_media_copy_rejects_unstable_sources_and_unreadable_quota(self):
        store = (JAVA / 'messenger/YumigramDeletedArchive.java').read_text()
        copy = store.split('public static String copyCachedMedia(', 1)[1].split('private final long userId;', 1)[0]
        self.assertIn('if (existing == null) return null;', copy)
        self.assertIn('if (used + expectedBytes > 1024L * 1024 * 1024) return null;', copy)
        self.assertIn('if (copied > expectedBytes) return null;', copy)
        self.assertIn('copied != expectedBytes || source.length() != expectedBytes || source.lastModified() != expectedModified', copy)
        self.assertLess(copy.index('copied != expectedBytes'), copy.index('temp.renameTo(target)'))
        self.assertIn('finally { temp.delete(); }', copy)

    def test_missing_media_is_not_requested_and_caption_fallback_is_plain_text(self):
        storage = (JAVA / 'messenger/MessagesStorage.java').read_text()
        archive = storage.split('public void archiveYumigramDeletedMessages(', 1)[1].split('private boolean isYumigramArchiveAllowed(', 1)[0]
        self.assertNotIn('.loadFile(', archive)
        self.assertIn('candidate.isFile()', archive)
        self.assertIn('if (e.localFile == null)', archive)
        self.assertIn('if (TextUtils.isEmpty(e.text)) continue;', archive)
        self.assertIn('e.payload = null;', archive)
        store = (JAVA / 'messenger/YumigramDeletedArchive.java').read_text()
        self.assertIn('!source.isFile()', store)
        self.assertIn('getNoBackupFilesDir()', store)

if __name__ == '__main__':
    unittest.main()
