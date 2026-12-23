from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main"
class ForwardSelectionChecks(unittest.TestCase):
    def test_direct_send_only(self):
        s = (ROOT / "java/org/telegram/ui/ChatActivity.java").read_text()
        m = s.split("public boolean didSelectDialogs(DialogsActivity fragment,", 1)[1].split("public boolean checkRecordLocked", 1)[0]
        _, direct = m.split("private boolean performDirectForward(", 1)
        preview = m.split("} else {\n            if (forwardingMessage != null)", 1)[1].split("private boolean performDirectForward(", 1)[0]
        self.assertIn('getBoolean("yumigram_keep_selection_after_forward", false)', direct)
        self.assertNotIn("yumigram_keep_selection_after_forward", preview)
        self.assertIn("selectedMessagesIds[a].clear()", direct)
        self.assertIn("selectedMessagesIds[a].clear()", preview)
        self.assertIn("sendMessage(fmessages", direct)
    def test_lifecycle(self):
        for path in ["java/org/telegram/ui/YumigramSettingsActivity.java", "java/org/telegram/ui/YumigramSettingsBackup.java", "java/org/telegram/messenger/MessagesController.java"]:
            self.assertIn("yumigram_keep_selection_after_forward", (ROOT / path).read_text())
