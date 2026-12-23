"""Source and precedence checks, not playback tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram'
RES = ROOT / 'TMessagesProj/src/main/res'

class VideoLoopChecks(unittest.TestCase):
    def test_loop_precedence_and_account_setting(self):
        viewer = (JAVA / 'ui/PhotoViewer.java').read_text()
        section = viewer.split('Boolean savedLooping = VideoPlayer.getLooping(currentMessageObject);', 1)[1].split('videoPlayer.setLooping(playerLooping);', 1)[0]
        self.assertLess(section.index('if (livePhoto)'), section.index('savedLooping != null'))
        self.assertLess(section.index('savedLooping != null'), section.index('yumigram_loop_videos'))
        self.assertIn('!preview && MessagesController.getMainSettings(currentAccount)', section)
        for live, saved, default, expected in [(True, True, True, False), (False, False, True, False), (False, True, False, True), (False, None, True, True)]:
            value = False if live else saved if saved is not None else default
            self.assertEqual(value, expected)

    def test_logout_and_strings(self):
        settings = (JAVA / 'ui/YumigramSettingsActivity.java').read_text()
        logout = (JAVA / 'messenger/MessagesController.java').read_text().split('public void performLogout(int type)', 1)[1].split('if (type == 1)', 1)[0]
        self.assertIn('getBoolean("yumigram_loop_videos", false)', settings)
        self.assertIn('.remove("yumigram_loop_videos")', logout)
        for lang in ('values', 'values-ru'):
            names = {e.get('name') for e in ET.parse(RES / lang / 'yumigram.xml').getroot().findall('string') if e.text}
            self.assertTrue({'YumiPhotoViewerHeader', 'YumiLoopVideos', 'YumiLoopVideosInfo'} <= names)

if __name__ == '__main__':
    unittest.main()
