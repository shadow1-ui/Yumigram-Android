from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class ContactSettingsChecks(unittest.TestCase):
    def test_profile_tap_is_scoped_and_account_local(self):
        src=(ROOT/'java/org/telegram/ui/ContactsActivity.java').read_text()
        body=src.split('listView.setOnItemClickListener((view, position, x, y) -> {',1)[1].split('if (listView.getAdapter() == searchListViewAdapter)',1)[0]
        for part in ('!returnAsResult','!createSecretChat','!onlyUsers','chatId == 0','channelId == 0','selectedContacts.isEmpty()','listView.getAdapter() == listViewAdapter', 'view instanceof UserCell','getBoolean("yumigram_contact_avatar_profile", false)','avatar.getLeft()', 'avatar.getRight()', 'avatar.getTop()', 'avatar.getBottom()', '!user.deleted','new ProfileActivity(profileArgs)'):
            self.assertIn(part,body)
        self.assertIn('.remove("yumigram_contact_avatar_profile")',(ROOT/'java/org/telegram/messenger/MessagesController.java').read_text())
        self.assertIn('"yumigram_contact_avatar_profile"',(ROOT/'java/org/telegram/ui/YumigramSettingsBackup.java').read_text())
    def test_strings(self):
        for lang in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()}
            self.assertTrue({'YumiContactsHeader','YumiContactAvatarProfile','YumiContactAvatarProfileInfo'} <= names)
