import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
UI = ROOT / 'TMessagesProj/src/main/java/org/telegram/ui'

class DraftFeatureTests(unittest.TestCase):
    def test_account_ownership_and_corrupt_input_are_not_overwritten(self):
        store = (UI / 'YumigramDraftsStore.java').read_text()
        self.assertIn('((Number) storedOwner).longValue() != owner', store)
        self.assertIn('!java.util.Objects.equals(loadedVersion, preferences.getString(key, null))', store)
        self.assertIn('if (array.length() > MAX_ENTRIES)', store)
        self.assertIn('if (!ids.add(entry.id))', store)
        activity = (UI / 'YumigramDraftsActivity.java').read_text()
        self.assertIn('if (failed)', activity)
        self.assertIn('if (save(updated)) dialog.dismiss()', activity)
    def test_picker_supports_safe_template_management(self):
        activity = (UI / 'YumigramDraftsActivity.java').read_text()
        self.assertIn('entries.size() < YumigramDraftsStore.MAX_ENTRIES', activity)
        self.assertIn('UItem.asButton(ADD', activity)
        self.assertIn('R.string.YumiDraftsLimit', activity)
        self.assertIn('R.string.YumiDraftsActions', activity)
        self.assertIn('!entries.get(index).id.equals(id)', activity)
        self.assertIn('confirmDelete(index, id)', activity)
        self.assertIn('java.util.Collections.swap(updated, index, target)', activity)
        self.assertIn('target < 0 || target >= entries.size()', activity)
        self.assertIn('if (save(updated)) dialog.dismiss()', activity)

    def test_snippet_insertion_is_local_and_guarded(self):
        chat = (UI / 'ChatActivity.java').read_text()
        start = chat.index('public void openYumigramDrafts()')
        end = chat.index('RecyclerListView.OnItemLongClickListenerExtended', start)
        snippet = chat[start:end]
        self.assertIn('getClientUserId() != owner', snippet)
        self.assertIn('dialog_id != chatId', snippet)
        self.assertIn('replaceWithText(start, end - start, text, true)', snippet)
        self.assertNotIn('sendMessage', snippet)
        emoji = (UI / 'Components/ChatActivityEnterView.java').read_text()
        self.assertIn('yumigram_show_drafts_emoji_button', emoji)
        self.assertIn('parentFragment.openYumigramDrafts()', emoji)
        backup = (UI / 'YumigramSettingsBackup.java').read_text()
        self.assertNotIn('yumigram_saved_drafts', backup)

if __name__ == '__main__': unittest.main()
