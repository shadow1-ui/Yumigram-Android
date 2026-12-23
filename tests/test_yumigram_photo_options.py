from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main'

class PhotoViewerOptions(unittest.TestCase):
    def test_next_tap_uses_existing_shared_preference(self):
        ui = (ROOT / 'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        viewer = (ROOT / 'java/org/telegram/ui/PhotoViewer.java').read_text()
        self.assertIn('SharedConfig.toggleNextMediaTap()', ui)
        self.assertIn('SharedConfig.nextMediaTap', ui)
        self.assertIn('if (SharedConfig.nextMediaTap &&', viewer)

    def test_close_preserves_explicit_downloads_and_default(self):
        ui = (ROOT / 'java/org/telegram/ui/YumigramSettingsActivity.java').read_text()
        viewer = (ROOT / 'java/org/telegram/ui/PhotoViewer.java').read_text()
        backup = (ROOT / 'java/org/telegram/ui/YumigramSettingsBackup.java').read_text()
        logout = (ROOT / 'java/org/telegram/messenger/MessagesController.java').read_text()
        close = viewer.split('private void onPhotoClosed(', 1)[1].split('isVisible = false;', 1)[0]
        self.assertIn('!currentMessageObject.putInDownloadsStore', close)
        self.assertIn('getBoolean("yumigram_cancel_download_on_close", true)', close)
        self.assertIn('getBoolean("yumigram_cancel_download_on_close", true)', ui)
        self.assertIn('key.equals("yumigram_cancel_download_on_close")', backup)
        self.assertIn('.remove("yumigram_cancel_download_on_close")', logout)

    def test_pause_early_does_not_override_background_safety_or_pip(self):
        viewer = (ROOT / 'java/org/telegram/ui/PhotoViewer.java').read_text()
        pause = viewer.split('public void onPause()', 1)[1].split('private boolean allowLoopingOnPause()', 1)[0]
        stop = viewer.split('public void onStop()', 1)[1].split('public boolean isVisible()', 1)[0]
        self.assertIn('getBoolean("yumigram_pause_video_on_pause", false)', pause)
        self.assertIn('parentActivity != null', pause)
        self.assertIn('!AndroidUtilities.isInPictureInPictureMode(parentActivity)', pause)
        self.assertIn('!AndroidUtilities.isInMultiwindow', pause)
        self.assertIn('pauseVideoOrWeb()', pause)
        self.assertIn('pauseVideoOrWeb()', stop)
        for path in ('java/org/telegram/ui/YumigramSettingsBackup.java', 'java/org/telegram/messenger/MessagesController.java'):
            self.assertIn('yumigram_pause_video_on_pause', (ROOT / path).read_text())

    def test_translations(self):
        names = {'YumiNextMediaTapInfo', 'YumiCancelDownloadOnClose', 'YumiCancelDownloadOnCloseInfo', 'YumiPauseVideoOnPause', 'YumiPauseVideoOnPauseInfo'}
        for lang in ('values', 'values-ru'):
            root = ET.parse(ROOT / 'res' / lang / 'yumigram.xml').getroot()
            self.assertTrue(names <= {item.get('name') for item in root.findall('string') if item.text})

if __name__ == '__main__': unittest.main()
