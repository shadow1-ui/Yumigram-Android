package org.telegram.messenger;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.util.ArrayList;

/** Local-only bounded text archive. Each Telegram user has a separate database. */
public final class YumigramDeletedArchive extends SQLiteOpenHelper {
    public static final int LIMIT = 5000;
    public static final class Entry {
        public long dialogId, senderId;
        public int messageId, date;
        public String text;
    }

    private static File databaseFile(long userId) {
        return new File(ApplicationLoader.applicationContext.getNoBackupFilesDir(), "yumigram_deleted_" + userId + ".db");
    }
    public static void deleteForUser(long userId) {
        SQLiteDatabase.deleteDatabase(databaseFile(userId));
    }
    public YumigramDeletedArchive(long userId) {
        super(ApplicationLoader.applicationContext, databaseFile(userId).getAbsolutePath(), null, 1);
    }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE deleted (uid INTEGER NOT NULL, mid INTEGER NOT NULL, sender INTEGER NOT NULL, date INTEGER NOT NULL, body TEXT NOT NULL, PRIMARY KEY(uid,mid))");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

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
                db.insertWithOnConflict("deleted", null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
            // Delete by indexed rowid range instead of scanning every retained row.
            // The scalar subquery is NULL below the limit, so nothing is removed.
            db.execSQL("DELETE FROM deleted WHERE rowid < (SELECT rowid FROM deleted ORDER BY rowid DESC LIMIT 1 OFFSET " + (LIMIT - 1) + ")");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
    public ArrayList<Entry> load() {
        ArrayList<Entry> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT uid,mid,sender,date,body FROM deleted ORDER BY rowid DESC LIMIT 500", null)) {
            while (c.moveToNext()) {
                Entry e = new Entry();
                e.dialogId = c.getLong(0); e.messageId = c.getInt(1); e.senderId = c.getLong(2);
                e.date = c.getInt(3); e.text = c.getString(4); result.add(e);
            }
        }
        return result;
    }
    /** Indexed, bounded lookup for the portion of a chat currently on screen. */
    public ArrayList<Entry> loadDialog(long dialogId, int minId, int maxId) {
        ArrayList<Entry> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT uid,mid,sender,date,body FROM deleted WHERE uid=? AND mid>=? AND mid<=? ORDER BY mid DESC LIMIT 250",
                new String[] {String.valueOf(dialogId), String.valueOf(minId), String.valueOf(maxId)})) {
            while (c.moveToNext()) {
                Entry e = new Entry();
                e.dialogId = c.getLong(0); e.messageId = c.getInt(1); e.senderId = c.getLong(2);
                e.date = c.getInt(3); e.text = c.getString(4); result.add(e);
            }
        }
        return result;
    }
    public void clear() { getWritableDatabase().delete("deleted", null, null); }
}
