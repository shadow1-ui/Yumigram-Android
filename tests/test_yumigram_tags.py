from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class TagShortcutTests(unittest.TestCase):
    def test_separate_per_owner_storage_no_export_or_auto_send(self):
        store=(ROOT/'java/org/telegram/ui/YumigramDraftsStore.java').read_text()
        ui=(ROOT/'java/org/telegram/ui/YumigramDraftsActivity.java').read_text()
        chat=(ROOT/'java/org/telegram/ui/ChatActivity.java').read_text()
        self.assertIn('TAGS_KEY = "yumigram_saved_tags"',store)
        self.assertIn('!KEY.equals(key) && !TAGS_KEY.equals(key)',store)
        self.assertIn('tags ? YumigramDraftsStore.TAGS_KEY : YumigramDraftsStore.KEY',ui)
        shortcut=chat.split('public void openYumigramDrafts()',1)[1].split('RecyclerListView.OnItemLongClickListenerExtended',1)[0]
        self.assertIn('new YumigramDraftsActivity(tags, text ->',shortcut)
        self.assertIn('getClientUserId() != owner',shortcut)
        self.assertIn('dialog_id != chatId',shortcut)
        self.assertIn('replaceWithText(start, end - start, text, true)',shortcut)
        self.assertNotIn('sendMessage',shortcut)
        self.assertNotIn('yumigram_saved_tags',(ROOT/'java/org/telegram/ui/YumigramSettingsBackup.java').read_text())
        self.assertIn('.remove("yumigram_saved_tags")',(ROOT/'java/org/telegram/messenger/MessagesController.java').read_text())
    def test_linked_labels_use_telegram_text_url_spans(self):
        store=(ROOT/'java/org/telegram/ui/YumigramDraftsStore.java').read_text()
        ui=(ROOT/'java/org/telegram/ui/YumigramDraftsActivity.java').read_text()
        media=(ROOT/'java/org/telegram/messenger/MediaDataController.java').read_text()
        self.assertIn('static boolean isWebLink(String value)',store)
        self.assertIn('uri.getUserInfo() == null',store)
        self.assertIn('new URLSpanReplacement(entry.text)',ui)
        self.assertIn('onPick.onPick(linked)',ui)
        self.assertIn('TLRPC.TL_messageEntityTextUrl entity',media)
        self.assertIn('entity.url = spansUrlReplacement[b].getURL()',media)

    def test_access_and_labels(self):
        settings=(ROOT/'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        chat=(ROOT/'java/org/telegram/ui/ChatActivity.java').read_text()
        self.assertIn('new YumigramDraftsActivity(true, null)',settings)
        self.assertIn('lazilyAddSubItem(yumigram_tags',chat)
        for lang in ('values','values-ru'):
            root=ET.parse(ROOT/'res'/lang/'yumigram.xml').getroot()
            names={e.get('name') for e in root.findall('string') if e.text}
            self.assertTrue({'YumiTagsTitle','YumiTagsInfo','YumiTagsPickInfo','YumiTagsEmpty','YumiTagsAdd','YumiTagsActions','YumiTagsEdit','YumiTagsDelete','YumiTagsDeleteConfirm','YumiTagsName','YumiTagsText','YumiTagsLimit'} <= names)
if __name__=='__main__': unittest.main()
