"""Pushes must run only the sample-config debug build, never a release."""
from pathlib import Path
import unittest
class CITriggerTests(unittest.TestCase):
    def test_push_compile_only(self):
        s=(Path(__file__).resolve().parents[1]/'.github/workflows/yumigram-android.yml').read_text()
        self.assertIn('push:\n    branches: [main]',s)
        self.assertIn("COMPILE_ONLY: ${{ github.event_name == 'push' && 'true' || inputs.compile_only }}",s)
        self.assertEqual(s.count("if: ${{ github.event_name == 'workflow_dispatch' && !inputs.compile_only }}"),2)
        self.assertIn("if: ${{ github.event_name == 'push' || inputs.compile_only }}",s)

    def test_push_builds_cancel_when_superseded(self):
        s=(Path(__file__).resolve().parents[1]/'.github/workflows/yumigram-android.yml').read_text()
        self.assertIn("github.event_name == 'push' && 'main-compile' || github.run_id", s)
        self.assertIn("cancel-in-progress: true", s)
