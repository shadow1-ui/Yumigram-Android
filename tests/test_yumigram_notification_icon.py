"""Source-level checks; these do not replace Android or device tests."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'TMessagesProj/src/main/res'
JAVA = ROOT / 'TMessagesProj/src/main/java/org/telegram/messenger'
A = '{http://schemas.android.com/apk/res/android}'


class NotificationIconChecks(unittest.TestCase):
    def test_icon_is_transparent_monochrome_vector_with_cat_details(self):
        root = ET.parse(RES / 'drawable-anydpi/notification.xml').getroot()
        self.assertEqual(root.tag, 'vector')
        self.assertEqual(root.get(A + 'width'), '24dp')
        paths = root.findall('path')
        self.assertEqual(len(paths), 2)
        self.assertEqual(paths[0].get(A + 'fillColor'), '@android:color/transparent')
        self.assertEqual(paths[0].get(A + 'strokeColor'), '@android:color/white')
        self.assertEqual(paths[1].get(A + 'fillColor'), '@android:color/white')

    def test_message_and_migration_notifications_use_cat(self):
        for name, count in [('NotificationsController.java', 3), ('FilesMigrationService.java', 2)]:
            source = (JAVA / name).read_text()
            self.assertEqual(source.count('.setSmallIcon(R.drawable.notification)'), count)

    def test_grouped_message_summary_uses_base_icon_and_keeps_chat_avatars(self):
        source = (JAVA / 'NotificationsController.java').read_text()
        self.assertIn('pushDialogs.size() > 1 && !(lastNotification instanceof StoryNotification)', source)
        self.assertIn('R.drawable.yumi_notification_app_icon', source)
        self.assertIn('builder.setLargeIcon(avatarBitmap)', source)
        self.assertIn('mBuilder.setLargeIcon(largeBitmap)', source)
        self.assertNotIn('.setColor(0xff11acfa)', source)
        self.assertEqual((RES / 'drawable-nodpi/yumi_notification_app_icon.png').read_bytes(), (RES / 'mipmap-xxxhdpi/yumi_cat_launcher.png').read_bytes())

    def test_default_launcher_remains_cat(self):
        manifest = ET.parse(ROOT / 'TMessagesProj/src/main/AndroidManifest.xml').getroot()
        app = manifest.find('application')
        self.assertEqual(app.get(A + 'icon'), '@mipmap/yumi_cat_launcher')
        self.assertEqual(app.get(A + 'roundIcon'), '@mipmap/yumi_cat_launcher')


if __name__ == '__main__':
    unittest.main()
