"""Fast model checks for Yumigram list/archive changes; not Android UI tests."""
import random
import sqlite3
import unittest


class AlgorithmChecks(unittest.TestCase):
    def test_archive_retains_last_n_insertions(self):
        db = sqlite3.connect(':memory:')
        db.execute('CREATE TABLE deleted(uid INTEGER, mid INTEGER, PRIMARY KEY(uid,mid))')
        for i in range(20):
            db.execute('INSERT OR IGNORE INTO deleted VALUES (?,?)', (1, i))
            db.execute('DELETE FROM deleted WHERE rowid < (SELECT rowid FROM deleted ORDER BY rowid DESC LIMIT 1 OFFSET 4)')
            self.assertEqual([row[0] for row in db.execute('SELECT mid FROM deleted ORDER BY rowid')], list(range(max(0, i-4), i+1)))
        db.close()

    def test_reconcile_runs_for_pruning_or_media_writes(self):
        db = sqlite3.connect(':memory:')
        db.execute('CREATE TABLE deleted(uid INTEGER, mid INTEGER, photo TEXT, PRIMARY KEY(uid,mid))')
        def add(mid, photo):
            db.execute('INSERT OR IGNORE INTO deleted VALUES(1,?,?)', (mid, photo))
            db.execute('DELETE FROM deleted WHERE rowid < (SELECT rowid FROM deleted ORDER BY rowid DESC LIMIT 1 OFFSET 2)')
            pruned = db.execute('SELECT changes()').fetchone()[0] > 0
            return bool(photo) or pruned
        self.assertFalse(add(1, None))
        self.assertTrue(add(2, '1_2.mp4'))
        self.assertFalse(add(3, None))
        self.assertTrue(add(4, None))  # retention can orphan a file
        self.assertTrue(add(2, '1_2.mp4'))  # ignored duplicates can orphan a new copy
        db.close()

    def test_media_copy_filename_is_confined_to_private_directory(self):
        import re
        pattern = re.compile(r'-?[0-9]+_[0-9]+\.[a-z0-9]{1,8}\Z')
        for name in ('12_34.jpg', '-123_456.mp4', '3_8.bin'):
            self.assertIsNotNone(pattern.fullmatch(name))
        for name in ('../3_4.jpg', '3_4.jpg/../../x', '3_4.tmp.exe', '3_4.MP4', '3_4.'):
            self.assertIsNone(pattern.fullmatch(name))

    def test_deleted_lookup_is_dialog_scoped_and_bounded(self):
        db = sqlite3.connect(':memory:')
        db.execute('CREATE TABLE deleted(uid INTEGER,mid INTEGER,body TEXT,PRIMARY KEY(uid,mid))')
        db.executemany('INSERT INTO deleted VALUES(?,?,?)', [(1, i, 'a') for i in range(1, 601)] + [(2, 300, 'b')])
        rows = db.execute('SELECT uid,mid FROM deleted WHERE uid=? AND mid>=? AND mid<=? ORDER BY mid DESC LIMIT 250', (1, 100, 400)).fetchall()
        self.assertEqual(len(rows), 250)
        self.assertEqual(rows[0], (1, 400))
        self.assertEqual(rows[-1], (1, 151))
        self.assertTrue(all(uid == 1 for uid, _ in rows))
        db.close()

    def test_older_local_history_pages_without_duplicates(self):
        db = sqlite3.connect(':memory:')
        db.execute('CREATE TABLE deleted(uid INTEGER, mid INTEGER, PRIMARY KEY(uid,mid))')
        db.executemany('INSERT INTO deleted VALUES(1,?)', [(i,) for i in range(1, 626)])
        upper = 10000
        seen = []
        while True:
            page = [row[0] for row in db.execute('SELECT mid FROM deleted WHERE uid=? AND mid>=? AND mid<=? ORDER BY mid DESC LIMIT 250', (1, 0, upper))]
            seen.extend(page)
            if len(page) < 250: break
            upper = min(page) - 1
        self.assertEqual(seen, list(range(625, 0, -1)))
        db.close()

    def test_deleted_schema_upgrade_preserves_existing_text(self):
        db = sqlite3.connect(':memory:')
        db.execute('CREATE TABLE deleted(uid INTEGER,mid INTEGER,sender INTEGER,date INTEGER,body TEXT NOT NULL,PRIMARY KEY(uid,mid))')
        db.execute('INSERT INTO deleted VALUES(1,10,2,100,?)', ('old message',))
        db.execute('ALTER TABLE deleted ADD COLUMN payload BLOB')
        db.execute('ALTER TABLE deleted ADD COLUMN photo TEXT')
        self.assertEqual(db.execute('SELECT body,payload FROM deleted').fetchone(), ('old message', None))
        self.assertEqual(db.execute('SELECT photo FROM deleted').fetchone(), (None,))
        db.execute('INSERT INTO deleted(uid,mid,sender,date,body,payload) VALUES(1,11,2,101,?,?)', ('new', b'example'))
        self.assertEqual(db.execute('SELECT payload FROM deleted WHERE mid=11').fetchone(), (b'example',))
        db.close()

    def test_hide_local_messages_preserves_real_messages_and_date_rows(self):
        rows = [('local', 'A', 10), ('real', 'A', 9), ('date', 'A', 0),
                ('local', 'B', 8), ('date', 'B', 0), ('real', 'C', 7), ('date', 'C', 0)]
        remaining = [row for row in rows if row[0] != 'local']
        nonempty_days = {day for kind, day, _ in remaining if kind != 'date'}
        remaining = [row for row in remaining if row[0] != 'date' or row[1] in nonempty_days]
        self.assertEqual(remaining, [('real', 'A', 9), ('date', 'A', 0), ('real', 'C', 7), ('date', 'C', 0)])

    def test_deleted_notification_order_is_idempotent(self):
        # Either the Telegram deletion or persistence callback can reach the UI first.
        for sequence in [('delete', 'saved'), ('saved', 'delete'), ('saved', 'saved', 'delete')]:
            visible = {10: 'ordinary'}
            for event in sequence:
                if event == 'saved':
                    visible[10] = 'local'
                elif visible.get(10) != 'local':
                    visible.pop(10, None)
            self.assertEqual(visible, {10: 'local'})

    def test_dialog_filter_preserves_order(self):
        rng = random.Random(173)
        for _ in range(3000):
            rows = [(rng.choice([0, 1]), rng.choice([None, *range(20)])) for _ in range(rng.randrange(100))]
            hidden = [rng.randrange(20) for _ in range(rng.randrange(20))]
            expected = [row for row in rows if not (row[0] == 1 and row[1] is not None and row[1] in hidden)]
            result = list(rows)
            write = 0
            for item in rows:
                if item[0] == 1 and item[1] is not None and item[1] in set(hidden):
                    continue
                result[write] = item
                write += 1
            del result[write:]
            self.assertEqual(expected, result)

    def test_viewport_early_exit_result(self):
        rng = random.Random(298)
        def padding(rows, viewport, archive, other, early):
            total = 0
            for height in rows:
                total += height
                if early and total >= viewport + archive:
                    break
            total += other
            if total < viewport:
                return viewport - total + archive
            if total - viewport < archive:
                return archive - (total - viewport)
            return 0
        for _ in range(10000):
            rows = rng.choices([0, 70, 76, 86, 91], k=rng.randrange(1, 200))
            viewport = rng.randrange(-20, 2500)
            archive = rng.choice([0, 71, 77])
            other = len(rows) - 1 + rng.choice([0, 51, 109, 225])
            self.assertEqual(padding(rows, viewport, archive, other, False), padding(rows, viewport, archive, other, True))


if __name__ == '__main__':
    unittest.main()
