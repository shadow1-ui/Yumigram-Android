import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main/java/org/telegram'

class MutualContactsTests(unittest.TestCase):
    def test_label_is_opt_in_scoped_and_preserves_status(self):
        adapter = (ROOT / 'ui/Adapters/ContactsAdapter.java').read_text()
        cell = (ROOT / 'ui/Cells/UserCell.java').read_text()
        settings = (ROOT / 'ui/YumigramSettingsActivity.java').read_text()
        backup = (ROOT / 'ui/YumigramSettingsBackup.java').read_text()
        self.assertIn('fragment instanceof ContactsActivity &&', adapter)
        self.assertIn('getBoolean("yumigram_show_mutual_contacts", false)', adapter)
        self.assertIn('currentUser.mutual_contact && !currentUser.self && !currentUser.bot', cell)
        self.assertIn('statusTextView.getText()', cell)
        self.assertIn('yumigram_show_mutual_contacts', settings)
        self.assertIn('"yumigram_show_mutual_contacts"', backup)
        self.assertIn('.remove("yumigram_show_mutual_contacts")', (ROOT / 'messenger/MessagesController.java').read_text())
