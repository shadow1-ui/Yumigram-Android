"""Source and stack models; visual navigation still requires an Android device."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class JumpNavigationChecks(unittest.TestCase):
    def test_setting_defaults_to_existing_behavior_and_cleans_up(self):
        key = 'yumigram_keep_chats_on_jump'
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        chat = (JAVA / 'ui/ChatActivity.java').read_text()
        logout = (JAVA / 'messenger/MessagesController.java').read_text().split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        self.assertIn('getBoolean("' + key + '", false)', settings)
        self.assertIn('getBoolean("' + key + '", false)', chat)
        self.assertIn('.remove("' + key + '")', logout)
        jump = chat.split('private void animateToNextChat()', 1)[1].split('private ArrayList<TLRPC.Chat> nextChannels', 1)[0]
        self.assertEqual(jump.count('presentFragment(chatActivity, !keepOpen)'), 2)
        self.assertEqual(jump.count('replacingChatActivity = !keepOpen'), 2)
        self.assertEqual(jump.count('if (!keepOpen)'), 2)
        for keep in (True, False):
            stack = ['list', 'old chat']
            if not keep: stack.pop()
            stack.append('next chat')
            self.assertEqual(stack[-2], 'old chat' if keep else 'list')

    def test_appearance_link_is_truthful_and_strings_exist(self):
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        self.assertIn('presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC))', settings)
        keys = {'YumiKeepJumpedChats', 'YumiKeepJumpedChatsInfo', 'YumiChatAppearance', 'YumiChatAppearanceInfo'}
        for lang in ('values', 'values-ru'):
            root = ET.parse(RES / lang / 'yumigram.xml').getroot()
            self.assertTrue(keys <= {x.get('name') for x in root.findall('string') if x.text})

if __name__ == '__main__':
    unittest.main()
