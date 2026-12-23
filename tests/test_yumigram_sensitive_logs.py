"""Checks targeted credential redactions; not an exhaustive privacy audit."""
from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]/'TMessagesProj/src/main/java/org/telegram'
class SensitiveLogTests(unittest.TestCase):
    def test_known_sensitive_values_are_not_logged(self):
        files={
            'messenger/AuthTokensHelper.java': ['new String(token.future_auth_token'],
            'ui/LoginActivity.java': ['new String(loginTokens.get(i).future_auth_token'],
            'messenger/GcmPushListenerService.java': ['"Refreshed FCM token: " + token','"FCM received data: " + data'],
            'ui/LaunchActivity.java': ['"cant import contact token. token=" + contactToken'],
            'messenger/CaptchaController.java': ['token.substring(0, Math.min(24, token.length()))'],
            'messenger/FileLoadOperation.java': ['" secret = " + location.secret','" access_hash = " + location.access_hash', '" peer_access_hash="'],
        }
        for name, forbidden in files.items():
            text=(ROOT/name).read_text()
            for value in forbidden: self.assertNotIn(value, text, name)
        billing=(ROOT/'messenger/BillingController.java').read_text()
        for line in billing.splitlines():
            if 'FileLog.' in line: self.assertNotIn('getPurchaseToken()', line)
        self.assertIn('.setPurchaseToken(purchase.getPurchaseToken())', billing)
