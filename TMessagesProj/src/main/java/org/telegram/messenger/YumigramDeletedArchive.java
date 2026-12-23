package org.telegram.messenger;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.ArrayList;

/** Local-only bounded archive of cached messages. Each Telegram user has a separate database. */
public final class YumigramDeletedArchive extends SQLiteOpenHelper {
    public static final int LIMIT = 5000;
    public static final class Entry {
        public long dialogId, senderId;
        public int messageId, date;
        public String text;
        public byte[] payload; // Optional cached Telegram message, preserving text formatting.
        public String localFile; // Relative name only; bytes remain in app-private no-backup storage.
    }

    private static File databaseFile(long userId) {
        return new File(ApplicationLoader.applicationContext.getNoBackupFilesDir(), "yumigram_deleted_" + userId + ".db");
    }
    private static File mediaDirectory(long userId) {
        return new File(ApplicationLoader.applicationContext.getNoBackupFilesDir(), "yumigram_deleted_media_" + userId);
    }
    public static File mediaFile(long userId, String name) {
        if (name == null || !name.matches("-?[0-9]+_[0-9]+\\.[a-z0-9]{1,8}")) return null;
        return new File(mediaDirectory(userId), name);
    }
    public static void deleteForUser(long userId) {
        SQLiteDatabase.deleteDatabase(databaseFile(userId));
        File dir = mediaDirectory(userId);
        File[] files = dir.listFiles();
        if (files != null) for (File file : files) file.delete();
        dir.delete();
    }
    /** Copy only already-downloaded, eligible media; never request remote media. */
    public static String copyCachedMedia(long userId, long did, int mid, File source) throws IOException {
        if (source == null || !source.isFile()) return null;
        final long expectedBytes = source.length();
        final long expectedModified = source.lastModified();
        if (expectedBytes <= 0 || expectedBytes > 64L * 1024 * 1024) return null;
        File dir = mediaDirectory(userId);
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        String sourceName = source.getName();
        int dot = sourceName.lastIndexOf('.');
        String extension = dot < 0 ? "bin" : sourceName.substring(dot + 1).toLowerCase(java.util.Locale.ROOT);
        if (!extension.matches("[a-z0-9]{1,8}")) extension = "bin";
        String name = did + "_" + mid + "." + extension;
        File target = mediaFile(userId, name);
        if (target == null) return null;
        if (target.isFile()) return name;
        long used = 0;
        File[] existing = dir.listFiles();
        // If the directory cannot be enumerated, do not silently bypass the quota.
        if (existing == null) return null;
        for (File file : existing) used += file.length();
        if (used + expectedBytes > 1024L * 1024 * 1024) return null;
        File temp = new File(dir, name + ".tmp");
        try {
            try (FileInputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[65536];
                int read;
                long copied = 0;
                while ((read = in.read(buffer)) != -1) {
                    copied += read;
                    if (copied > expectedBytes) return null;
                    out.write(buffer, 0, read);
                }
                // Reject incomplete or concurrently changed files; never retain a
                // growing download as if it were a complete cached attachment.
                if (copied != expectedBytes || source.length() != expectedBytes || source.lastModified() != expectedModified) return null;
            }
            if (!temp.renameTo(target)) return null;
            return name;
        } finally { temp.delete(); }
    }
    private final long userId;
    public YumigramDeletedArchive(long userId) {
        super(ApplicationLoader.applicationContext, databaseFile(userId).getAbsolutePath(), null, 3);
        this.userId = userId;
    }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE deleted (uid INTEGER NOT NULL, mid INTEGER NOT NULL, sender INTEGER NOT NULL, date INTEGER NOT NULL, body TEXT NOT NULL, payload BLOB, photo TEXT, PRIMARY KEY(uid,mid))");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) db.execSQL("ALTER TABLE deleted ADD COLUMN payload BLOB");
        if (oldVersion < 3) db.execSQL("ALTER TABLE deleted ADD COLUMN photo TEXT");
    }

    public void addAll(ArrayList<Entry> entries) {
        if (entries.isEmpty()) return;
        SQLiteDatabase db = getWritableDatabase();
        boolean hasMedia = false;
        for (Entry entry : entries) hasMedia |= entry.localFile != null;
        boolean pruned = false;
        db.beginTransaction();
        try {
            for (Entry entry : entries) {
                ContentValues values = new ContentValues();
                values.put("uid", entry.dialogId);
                values.put("mid", entry.messageId);
                values.put("sender", entry.senderId);
                values.put("date", entry.date);
                values.put("body", entry.text);
                if (entry.payload != null) values.put("payload", entry.payload);
                if (entry.localFile != null) values.put("photo", entry.localFile);
                db.insertWithOnConflict("deleted", null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
            // Delete by indexed rowid range instead of scanning every retained row.
            // The scalar subquery is NULL below the limit, so nothing is removed.
            db.execSQL("DELETE FROM deleted WHERE rowid < (SELECT rowid FROM deleted ORDER BY rowid DESC LIMIT 1 OFFSET " + (LIMIT - 1) + ")");
            try (Cursor c = db.rawQuery("SELECT changes()", null)) {
                pruned = c.moveToFirst() && c.getInt(0) > 0;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // Plain-text deletions need no directory scan unless retention pruned rows.
        // Media writes also reconcile failed/duplicate writes from this batch.
        if (!hasMedia && !pruned) return;
        HashSet<String> referenced = new HashSet<>();
        try (Cursor c = db.rawQuery("SELECT photo FROM deleted WHERE photo IS NOT NULL", null)) {
            while (c.moveToNext()) referenced.add(c.getString(0));
        }
        File[] files = mediaDirectory(userId).listFiles();
        if (files != null) for (File file : files) if (!referenced.contains(file.getName())) file.delete();
    }
    public ArrayList<Entry> load() {
        ArrayList<Entry> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT uid,mid,sender,date,body,payload,photo FROM deleted ORDER BY rowid DESC LIMIT 500", null)) {
            while (c.moveToNext()) {
                Entry e = new Entry();
                e.dialogId = c.getLong(0); e.messageId = c.getInt(1); e.senderId = c.getLong(2);
                e.date = c.getInt(3); e.text = c.getString(4); e.payload = c.getBlob(5); e.localFile = c.getString(6); result.add(e);
            }
        }
        return result;
    }
    /** Indexed, bounded lookup for the portion of a chat currently on screen. */
    public ArrayList<Entry> loadDialog(long dialogId, int minId, int maxId) {
        ArrayList<Entry> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT uid,mid,sender,date,body,payload,photo FROM deleted WHERE uid=? AND mid>=? AND mid<=? ORDER BY mid DESC LIMIT 250",
                new String[] {String.valueOf(dialogId), String.valueOf(minId), String.valueOf(maxId)})) {
            while (c.moveToNext()) {
                Entry e = new Entry();
                e.dialogId = c.getLong(0); e.messageId = c.getInt(1); e.senderId = c.getLong(2);
                e.date = c.getInt(3); e.text = c.getString(4); e.payload = c.getBlob(5); e.localFile = c.getString(6); result.add(e);
            }
        }
        return result;
    }
    /** Returns false if any private media file could not be removed. */
    public boolean clear() {
        getWritableDatabase().delete("deleted", null, null);
        File dir = mediaDirectory(userId);
        File[] files = dir.listFiles();
        if (files == null) return !dir.exists();
        boolean allRemoved = true;
        for (File file : files) if (!file.delete() && file.exists()) allRemoved = false;
        return allRemoved;
    }
}
