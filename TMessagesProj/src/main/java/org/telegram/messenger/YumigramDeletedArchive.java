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

/** Local-only bounded text archive. Each Telegram user has a separate database. */
public final class YumigramDeletedArchive extends SQLiteOpenHelper {
    public static final int LIMIT = 5000;
    public static final class Entry {
        public long dialogId, senderId;
        public int messageId, date;
        public String text;
        public byte[] payload; // Optional cached Telegram message, preserving text formatting.
        public String photo; // Relative name only; bytes remain in app-private no-backup storage.
    }

    private static File databaseFile(long userId) {
        return new File(ApplicationLoader.applicationContext.getNoBackupFilesDir(), "yumigram_deleted_" + userId + ".db");
    }
    private static File photoDirectory(long userId) {
        return new File(ApplicationLoader.applicationContext.getNoBackupFilesDir(), "yumigram_deleted_media_" + userId);
    }
    public static File photoFile(long userId, String name) {
        if (name == null || !name.matches("-?[0-9]+_[0-9]+\\.jpg")) return null;
        return new File(photoDirectory(userId), name);
    }
    public static void deleteForUser(long userId) {
        SQLiteDatabase.deleteDatabase(databaseFile(userId));
        File dir = photoDirectory(userId);
        File[] files = dir.listFiles();
        if (files != null) for (File file : files) file.delete();
        dir.delete();
    }
    /** Copy only already-downloaded non-expiring photos; never request remote media. */
    public static String copyCachedPhoto(long userId, long did, int mid, File source) throws IOException {
        if (source == null || !source.isFile() || source.length() <= 0 || source.length() > 16L * 1024 * 1024) return null;
        File dir = photoDirectory(userId);
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        String name = did + "_" + mid + ".jpg";
        File target = photoFile(userId, name);
        if (target == null) return null;
        if (target.isFile()) return name;
        long used = 0;
        File[] existing = dir.listFiles();
        if (existing != null) for (File file : existing) used += file.length();
        if (used + source.length() > 512L * 1024 * 1024) return null;
        File temp = new File(dir, name + ".tmp");
        try {
            try (FileInputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[65536];
                int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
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
                if (entry.photo != null) values.put("photo", entry.photo);
                db.insertWithOnConflict("deleted", null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
            // Delete by indexed rowid range instead of scanning every retained row.
            // The scalar subquery is NULL below the limit, so nothing is removed.
            db.execSQL("DELETE FROM deleted WHERE rowid < (SELECT rowid FROM deleted ORDER BY rowid DESC LIMIT 1 OFFSET " + (LIMIT - 1) + ")");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // Reconcile files after retention pruning and interrupted writes.
        HashSet<String> referenced = new HashSet<>();
        try (Cursor c = db.rawQuery("SELECT photo FROM deleted WHERE photo IS NOT NULL", null)) {
            while (c.moveToNext()) referenced.add(c.getString(0));
        }
        File[] files = photoDirectory(userId).listFiles();
        if (files != null) for (File file : files) if (!referenced.contains(file.getName())) file.delete();
    }
    public ArrayList<Entry> load() {
        ArrayList<Entry> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT uid,mid,sender,date,body,payload,photo FROM deleted ORDER BY rowid DESC LIMIT 500", null)) {
            while (c.moveToNext()) {
                Entry e = new Entry();
                e.dialogId = c.getLong(0); e.messageId = c.getInt(1); e.senderId = c.getLong(2);
                e.date = c.getInt(3); e.text = c.getString(4); e.payload = c.getBlob(5); e.photo = c.getString(6); result.add(e);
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
                e.date = c.getInt(3); e.text = c.getString(4); e.payload = c.getBlob(5); e.photo = c.getString(6); result.add(e);
            }
        }
        return result;
    }
    public void clear() {
        getWritableDatabase().delete("deleted", null, null);
        File[] files = photoDirectory(userId).listFiles();
        if (files != null) for (File file : files) file.delete();
    }
}
