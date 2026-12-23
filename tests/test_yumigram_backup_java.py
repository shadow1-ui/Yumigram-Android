"""Optional real Java backup/reset test with small SharedPreferences stub."""
from pathlib import Path
import os, subprocess, tempfile, unittest
ROOT=Path(__file__).resolve().parents[1]
ECJ=os.environ.get('YUMIGRAM_ECJ'); JSON_JAR=os.environ.get('YUMIGRAM_JSON')
@unittest.skipUnless(ECJ and JSON_JAR, 'Set YUMIGRAM_ECJ and YUMIGRAM_JSON to run JVM storage tests')
class BackupJavaTests(unittest.TestCase):
    def test_real_backup_and_reset(self):
        with tempfile.TemporaryDirectory() as tmp:
            paths=[ROOT/'tests/java_backup/android/content/SharedPreferences.java',ROOT/'TMessagesProj/src/main/java/org/telegram/ui/YumigramSettingsBackup.java',ROOT/'tests/java_backup/org/telegram/ui/TestSettingsBackup.java']
            subprocess.run(['java','-jar',ECJ,'-17','-cp',JSON_JAR,'-d',tmp,*map(str,paths)],check=True,capture_output=True,text=True)
            result=subprocess.run(['java','-cp',os.pathsep.join([tmp,JSON_JAR]),'org.telegram.ui.TestSettingsBackup'],check=True,capture_output=True,text=True)
            self.assertIn('Settings backup and reset checks passed',result.stdout)
if __name__=='__main__': unittest.main()
