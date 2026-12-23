from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main"
class GifDownloadChecks(unittest.TestCase):
    def test_scoped_and_default_enabled(self):
        s = (ROOT / "java/org/telegram/messenger/DownloadController.java").read_text()
        self.assertEqual(s.count('getBoolean("yumigram_auto_download_gif", true)'), 4)
        self.assertEqual(s.count("MessageObject.isGifMessage(msg) && !getMessagesController()"), 2)
        self.assertIn("MessageObject.isGifMessage(message) && !getMessagesController()", s)
        self.assertIn("MessageObject.isGifDocument(media.document) && !getMessagesController()", s)
        self.assertIn("preset.mask[index]", s)
    def test_lifecycle_and_backup_default(self):
        for path in ["java/org/telegram/ui/YumigramSettingsActivity.java", "java/org/telegram/ui/YumigramSettingsBackup.java", "java/org/telegram/messenger/MessagesController.java"]:
            self.assertIn("yumigram_auto_download_gif", (ROOT / path).read_text())
        backup = (ROOT / "java/org/telegram/ui/YumigramSettingsBackup.java").read_text().split("private static boolean defaultBoolean",1)[1].split("private static int defaultInteger",1)[0]
        self.assertIn('key.equals("yumigram_auto_download_gif")', backup)
