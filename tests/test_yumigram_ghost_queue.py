"""Source checks and an ordering model; not a runtime or privacy guarantee."""
from pathlib import Path
import unittest

SOURCE = Path(__file__).resolve().parents[1] / 'TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java'

class GhostQueueTests(unittest.TestCase):
    def test_ghost_reads_are_not_scheduled_for_later(self):
        source = SOURCE.read_text()
        body = source.split('public void markDialogAsRead(', 1)[1].split('public void fetchCommunityPendingJoinRequests', 1)[0]
        self.assertIn('createReadTask && (!isYumigramGhostMode() || DialogObject.isEncryptedDialog(dialogId))', body)
        self.assertLess(body.index('processPendingRead('), body.index('createReadTask && (!isYumigramGhostMode()'))
        self.assertLess(body.index('createReadTask && (!isYumigramGhostMode()'), body.index('stageQueue.postRunnable'))
        complete = source.split('private void completeReadTask(', 1)[1].split('private void ', 1)[0]
        self.assertIn('isYumigramGhostMode() && !DialogObject.isEncryptedDialog(task.dialogId)', complete)
    def test_toggle_before_delay_cannot_replay_ghost_read(self):
        queue=[]
        def read(ghost, secret, identifier):
            if not ghost or secret: queue.append((secret,identifier))
        read(False,False,1)
        read(True,False,2)
        read(True,True,3)
        self.assertEqual(queue,[(False,1),(True,3)])

if __name__ == '__main__': unittest.main()
