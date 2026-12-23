"""Source-level checks; real call and permission flows require Android tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
UI = ROOT / 'TMessagesProj/src/main/java/org/telegram/ui'
RES = ROOT / 'TMessagesProj/src/main/res'


class CallConfirmationChecks(unittest.TestCase):
    def test_setting_and_helper_use_same_disabled_by_default_account_preference(self):
        settings = (UI / 'YumigramSettingsActivity.java').read_text()
        helper = (UI / 'Components/voip/VoIPHelper.java').read_text()
        self.assertIn('getBoolean("yumigram_confirm_call", false)', settings)
        self.assertIn('getBoolean("yumigram_confirm_call", false)', helper)
        self.assertIn('accountInstance != null ? accountInstance : AccountInstance.getInstance(UserConfig.selectedAccount)', helper)
        self.assertIn('item.id == CONFIRM_CALL ? "yumigram_confirm_call"', settings)
        self.assertIn('putBoolean(key, !enabled)', settings)

    def test_group_preference_inherits_legacy_setting_until_set_and_exports_effective_value(self):
        settings = (UI / 'YumigramSettingsActivity.java').read_text()
        helper = (UI / 'Components/voip/VoIPHelper.java').read_text()
        backup = (UI / 'YumigramSettingsBackup.java').read_text()
        self.assertIn('getBoolean("yumigram_confirm_group_call", preferences.getBoolean("yumigram_confirm_call", false))', helper)
        self.assertIn('putBoolean("yumigram_confirm_group_call", !enabled)', settings)
        self.assertIn('!preferences.contains("yumigram_confirm_group_call")', settings)
        self.assertIn('editor.putBoolean("yumigram_confirm_group_call", enabled)', settings)
        self.assertIn('key.equals("yumigram_confirm_group_call") ? preferences.getBoolean("yumigram_confirm_call", false)', backup)

    def test_private_confirmation_is_after_permission_check_and_group_is_separate(self):
        helper = (UI / 'Components/voip/VoIPHelper.java').read_text()
        private = helper.split('public static void startCall(TLRPC.User', 1)[1].split('public static void startCall(TLRPC.Chat', 1)[0]
        self.assertLess(private.index('if (permissions.isEmpty())'), private.index('confirmYumigramCall('))
        self.assertEqual(private.count('confirmYumigramCall('), 2)
        self.assertIn('activity.requestPermissions(', private)
        group = helper.split('public static void startCall(TLRPC.Chat', 2)[2].split('private static void initiateCall', 1)[0]
        self.assertIn('confirmYumigramCall(activity, accountInstance, false, true', group)
        self.assertIn('setNegativeButton(LocaleController.getString(R.string.Cancel), null)', helper)
        self.assertIn('!activity.isFinishing() && !activity.isDestroyed() && account.getUserConfig().getClientUserId() == owner', helper)

    def test_conference_confirmed_before_hanging_up_or_starting(self):
        helper = (UI / 'Components/voip/VoIPHelper.java').read_text()
        wrapper = helper.split('public static void joinConference(Activity activity, int account, TLRPC.InputGroupCall inputGroupCall, boolean videoCall, TLRPC.GroupCall preloadedCall, HashSet<Long> inviteUsers)', 1)[1].split('private static void joinConferenceConfirmed', 1)[0]
        self.assertIn('confirmYumigramCall(activity, accountInstance', wrapper)
        self.assertNotIn('hangUp(', wrapper)
        self.assertNotIn('startService(', wrapper)
        confirmed = helper.split('private static void joinConferenceConfirmed', 1)[1].split('private static void doInitiateCall', 1)[0]
        self.assertIn('joinConferenceConfirmed(activity, account', confirmed)
        self.assertIn('activity.startService(intent)', confirmed)
        self.assertIn('getClientUserId() != owner', confirmed)

    def test_confirmation_strings_exist_in_both_languages(self):
        keys = {'YumiConfirmCall', 'YumiConfirmCallInfo', 'YumiConfirmGroupCall', 'YumiConfirmGroupCallQuestion', 'YumiConfirmVideoCallQuestion', 'YumiConfirmVoiceCallQuestion', 'YumiConfirmGroupCallToggle', 'YumiConfirmGroupCallInfo'}
        for language in ('values', 'values-ru'):
            root = ET.parse(RES / language / 'yumigram.xml').getroot()
            names = {e.get('name') for e in root.findall('string') if e.text}
            self.assertTrue(keys <= names, (language, keys - names))


if __name__ == '__main__':
    unittest.main()
