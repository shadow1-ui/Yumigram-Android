import pathlib
import unittest
ROOT = pathlib.Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main/java/org/telegram'
class MkvSettingTests(unittest.TestCase):
    def test_shared_beta_setting_is_used(self):
        settings = (ROOT / 'ui/YumigramSettingsActivity.java').read_text()
        shared = (ROOT / 'messenger/SharedConfig.java').read_text()
        loader = (ROOT / 'messenger/FileLoader.java').read_text()
        self.assertIn('SharedConfig.toggleStreamMkv()', settings)
        self.assertIn('putBoolean("streamMkv", streamMkv)', shared)
        self.assertIn('SharedConfig.streamMkv && "video/x-matroska"', loader)
        self.assertNotIn('"streamMkv"', (ROOT / 'ui/YumigramSettingsBackup.java').read_text())
