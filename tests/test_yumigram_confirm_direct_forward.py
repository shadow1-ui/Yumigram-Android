from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main"
class ForwardConfirmationChecks(unittest.TestCase):
    def test_cancellation_and_paid_checks(self):
        s = (ROOT / "java/org/telegram/ui/ChatActivity.java").read_text()
        m = s.split("public boolean didSelectDialogs(DialogsActivity fragment,", 1)[1].split("public boolean checkRecordLocked", 1)[0]
        self.assertIn('getBoolean("yumigram_confirm_direct_forward", false)', m)
        self.assertIn("getClientUserId() == expectedUserId", m)
        self.assertIn("fragment.getParentActivity() == activity", m)
        self.assertIn("chooser must keep its delegate", m)
        self.assertIn("ensurePaidMessagesMultiConfirmationTopicKeys", m)
        self.assertIn("setNegativeButton(getString(R.string.Cancel), null)", m)
        self.assertIn("performDirectForward(fragment, targets, copies", m)
    def test_lifecycle(self):
        for path in ["java/org/telegram/ui/YumigramSettingsActivity.java", "java/org/telegram/ui/YumigramSettingsBackup.java", "java/org/telegram/messenger/MessagesController.java"]:
            self.assertIn("yumigram_confirm_direct_forward", (ROOT / path).read_text())
