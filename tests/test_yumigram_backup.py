"""Safety/source tests for the settings backup; Android SAF requires device tests."""
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main'
class BackupChecks(unittest.TestCase):
    def test_allowlist_covers_account_ui_without_sensitive_data(self):
        backup=(ROOT/'java/org/telegram/ui/YumigramSettingsBackup.java').read_text()
        allowed=backup.split('private static final String[] BOOLEAN_KEYS = {',1)[1].split('private static boolean defaultBoolean',1)[0]
        ui=(ROOT/'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        menus=(ROOT/'java/org/telegram/ui/YumigramMessageMenuActivity.java').read_text()
        expected=set(re.findall(r'"(yumigram_[a-z_]+)"',ui+'\n'+menus))
        expected-={'yumigram_ghost_mode','yumigram_archive_deleted','yumigram_clock_24h'}
        self.assertEqual(expected-set(re.findall(r'"(yumigram_[a-z_]+)"',allowed)),set())
        for key in ('yumigram_ghost_mode','yumigram_archive_deleted','yumigram_clock_24h'):
            self.assertNotIn('"'+key+'"',allowed)
        for key in ('yumigram_menu_', 'yumigram_swipe_reply', 'yumigram_swipe_voice', 'yumigram_swipe_vibration','yumigram_next_channel','yumigram_reactions_menu','yumigram_reaction_effects'):
            self.assertIn('"'+key+'"',backup.split('private static boolean defaultBoolean',1)[1].split('private static int defaultInteger',1)[0])
    def test_import_is_bounded_validated_confirmed_and_account_bound(self):
        ui=(ROOT/'java/org/telegram/ui/YumigramBackupActivity.java').read_text()
        backup=(ROOT/'java/org/telegram/ui/YumigramSettingsBackup.java').read_text()
        for part in ('ACTION_CREATE_DOCUMENT','ACTION_OPEN_DOCUMENT','MAX_BYTES - bytes.size()', 'YumigramSettingsBackup.validate(','.setPositiveButton(', 'stillSameAccount(activity, account, userId)', 'Utilities.globalQueue.postRunnable'):
            self.assertIn(part,ui)
        for part in ('instanceof Boolean', 'instanceof Integer', 'validInteger(key, (Integer) value)', 'if (values.isEmpty())', 'version\") != 1'):
            self.assertIn(part,backup)
        apply=backup.split('static void apply(',1)[1]
        self.assertIn('for (String key : BOOLEAN_KEYS)',apply)
        self.assertIn('for (String key : INT_KEYS)',apply)
    def test_reset_is_confirmed_account_bound_and_limited_to_exportable_keys(self):
        ui=(ROOT/'java/org/telegram/ui/YumigramBackupActivity.java').read_text()
        backup=(ROOT/'java/org/telegram/ui/YumigramSettingsBackup.java').read_text()
        reset=backup.split('static void reset(',1)[1].split('static void apply(',1)[0]
        self.assertIn('for (String key : BOOLEAN_KEYS) editor.remove(key)',reset)
        self.assertIn('for (String key : INT_KEYS) editor.remove(key)',reset)
        self.assertNotIn('.clear()',reset)
        self.assertIn('YumiBackupResetConfirm',ui)
        self.assertIn('stillSameAccount(activity, account, userId)',ui)
        self.assertIn('YumigramSettingsBackup.reset(getMessagesController().getMainSettings())',ui)

    def test_localized_strings(self):
        needed={'YumiBackupTitle','YumiBackupInfo','YumiBackupExport','YumiBackupImport','YumiBackupConfirm','YumiBackupSaved','YumiBackupRestored','YumiBackupError','YumiBackupReset','YumiBackupResetConfirm','YumiBackupResetDone'}
        for language in ('values','values-ru'):
            names={x.get('name') for x in ET.parse(ROOT/'res'/language/'yumigram.xml').getroot()}
            self.assertTrue(needed<=names)
