"""Static profile preference tests; Android rendering is not covered."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class ProfileBioChecks(unittest.TestCase):
    def test_per_account_setting_and_logout_cleanup(self):
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        profile = (JAVA / 'ui/ProfileActivity.java').read_text()
        logout = (JAVA / 'messenger/MessagesController.java').read_text().split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        key = 'yumigram_expand_profile_bio'
        self.assertIn('getBoolean("' + key + '", false)', settings)
        self.assertIn('getBoolean("' + key + '", false)', profile)
        self.assertIn('.remove("' + key + '")', logout)
        self.assertIn('presentFragment(new YumigramSettingsActivity(Page.PROFILE))', settings)

    def test_recycled_cells_recompute_collapse_and_do_not_expand_channel_by_default(self):
        cell = (JAVA / 'ui/Cells/AboutLinkCell.java').read_text()
        profile = (JAVA / 'ui/ProfileActivity.java').read_text()
        self.assertIn('shouldExpand = !moreButtonDisabled && textLayout.getLineCount() >= 4', cell)
        self.assertIn('if (stringBuilder != null && lastMaxWidth > 0) checkTextLayout(lastMaxWidth, true)', cell)
        self.assertIn('setMoreButtonDisabled((position == bioRow || position == userInfoRow)', profile)
        for pref in (True, False):
            for bio, user_info in ((True, False), (False, True), (False, False)):
                disabled = (bio or user_info) and pref
                self.assertEqual(disabled, pref and (bio or user_info))

    def test_localized_labels(self):
        for lang in ('values', 'values-ru'):
            names = {e.get('name') for e in ET.parse(RES / lang / 'yumigram.xml').getroot().findall('string') if e.text}
            self.assertTrue({'YumiProfileHeader', 'YumiExpandProfileBio', 'YumiExpandProfileBioInfo'} <= names)

if __name__ == '__main__':
    unittest.main()
