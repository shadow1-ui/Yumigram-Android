"""Optional JVM test of the real storage implementation; Android UI is separate."""
from pathlib import Path
import os
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
ECJ = os.environ.get('YUMIGRAM_ECJ')
JSON_JAR = os.environ.get('YUMIGRAM_JSON')

@unittest.skipUnless(ECJ and JSON_JAR, 'Set YUMIGRAM_ECJ and YUMIGRAM_JSON to run JVM storage tests')
class DraftJavaTests(unittest.TestCase):
    def test_real_storage_and_invalid_inputs(self):
        with tempfile.TemporaryDirectory() as tmp:
            src = ROOT / 'TMessagesProj/src/main/java/org/telegram/ui/YumigramDraftsStore.java'
            stub = ROOT / 'tests/java/android/content/SharedPreferences.java'
            test = ROOT / 'tests/java/org/telegram/ui/TestDrafts.java'
            subprocess.run(['java', '-jar', ECJ, '-17', '-cp', JSON_JAR, '-d', tmp, str(stub), str(src), str(test)], check=True, capture_output=True, text=True)
            result = subprocess.run(['java', '-cp', os.pathsep.join([tmp, JSON_JAR]), 'org.telegram.ui.TestDrafts'], check=True, capture_output=True, text=True)
            self.assertIn('Draft storage checks passed', result.stdout)
