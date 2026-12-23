"""Source checks for menu mappings; not a substitute for Android UI testing."""
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'TMessagesProj/src/main/res'
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram/ui'


class MessageMenuChecks(unittest.TestCase):
    def test_switches_have_unique_valid_options_and_localized_labels(self):
        menu = (JAVA / 'YumigramMessageMenuActivity.java').read_text()
        chat = (JAVA / 'ChatActivity.java').read_text()
        options = re.search(r'int\[\] OPTIONS = \{(.*?)\};', menu, re.S).group(1)
        labels = re.search(r'int\[\] LABELS = \{(.*?)\};', menu, re.S).group(1)
        options = re.findall(r'ChatActivity\.(OPTION_\w+)', options)
        labels = re.findall(r'R\.string\.(\w+)', labels)
        self.assertEqual(len(options), len(labels))
        self.assertEqual(len(options), len(set(options)))
        numbers = dict(re.findall(r'int (OPTION_\w+)\s*=\s*(\d+);', chat))
        self.assertEqual(len({numbers[o] for o in options}), len(options))
        for option in options:
            self.assertIn('case ChatActivity.' + option + ':', menu)
        for lang in ('values', 'values-ru'):
            strings = {}
            for p in (RES / lang).glob('*.xml'):
                for element in ET.parse(p).getroot().findall('string'):
                    strings[element.get('name')] = element.text
            for label in labels:
                # Telegram may fall back to the default language for older strings.
                if lang == 'values' or label.startswith('YumiMenu'):
                    self.assertTrue(strings.get(label), (lang, label))

    def test_call_quality_action_is_configurable_and_backed_up(self):
        menu = (JAVA / 'YumigramMessageMenuActivity.java').read_text()
        backup = (JAVA / 'YumigramSettingsBackup.java').read_text()
        self.assertIn('ChatActivity.OPTION_RATE_CALL', menu)
        self.assertIn('R.string.CallMessageReportProblem', menu)
        self.assertIn('case ChatActivity.OPTION_RATE_CALL: return "yumigram_menu_rate_call";', menu)
        self.assertIn('"yumigram_menu_rate_call"', backup)

    def test_optional_gift_and_offer_actions_do_not_hide_critical_controls(self):
        menu = (JAVA / 'YumigramMessageMenuActivity.java').read_text()
        backup = (JAVA / 'YumigramSettingsBackup.java').read_text()
        for option, key in (('OPTION_GIFT', 'yumigram_menu_gift'), ('OPTION_SUGGESTION_ADD_OFFER', 'yumigram_menu_add_offer')):
            self.assertIn('case ChatActivity.' + option + ': return "' + key + '";', menu)
            self.assertIn('"' + key + '"', backup)
        # These actions remain available for privacy, safety and accessibility.
        for option in ('OPTION_STOP_LIVE_LOCATION', 'OPTION_GIFT_ONCHAIN_OFFER_DECLINE', 'OPTION_OPEN_PROFILE'):
            self.assertNotIn('case ChatActivity.' + option + ':', menu)

    def test_gallery_variants_share_a_preference_and_filter_removes_only_items(self):
        menu = (JAVA / 'YumigramMessageMenuActivity.java').read_text()
        self.assertRegex(menu, r'case ChatActivity\.OPTION_SAVE_TO_GALLERY:\s*case ChatActivity\.OPTION_SAVE_TO_GALLERY2: return "yumigram_menu_gallery";')
        chat = (JAVA / 'ChatActivity.java').read_text()
        self.assertIn('keyForOption(options.get(i))', chat)
        self.assertIn('getBoolean(key, true)', chat)
        self.assertIn('if (!suggestEdit && !message.isSponsored())', chat)


if __name__ == '__main__':
    unittest.main()
