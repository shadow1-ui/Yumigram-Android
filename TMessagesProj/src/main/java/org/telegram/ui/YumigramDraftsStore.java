package org.telegram.ui;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

/** Local reusable text snippets, isolated by account owner. Never sends or exports them. */
final class YumigramDraftsStore {
    static final String KEY = "yumigram_saved_drafts";
    static final int MAX_ENTRIES = 50, MAX_TITLE = 80, MAX_TEXT = 4096;
    private final SharedPreferences preferences;
    private final long owner;
    private String loadedVersion;
    private boolean loaded;
    YumigramDraftsStore(SharedPreferences preferences, long owner) {
        if (owner <= 0) throw new IllegalArgumentException();
        this.preferences = preferences;
        this.owner = owner;
    }
    static final class Entry {
        final String id, title, text;
        Entry(String id, String title, String text) { this.id = id; this.title = title; this.text = text; }
        static Entry create(String title, String text) { return new Entry(UUID.randomUUID().toString(), title, text); }
    }
    ArrayList<Entry> load() throws Exception {
        String raw = preferences.getString(KEY, null);
        ArrayList<Entry> entries = new ArrayList<>();
        if (raw == null) { loadedVersion = null; loaded = true; return entries; }
        if (raw.length() > 400000) throw new IllegalArgumentException();
        JSONObject root = new JSONObject(raw);
        Object storedOwner = root.opt("owner");
        if (!(storedOwner instanceof Integer || storedOwner instanceof Long) || ((Number) storedOwner).longValue() != owner) throw new IllegalStateException();
        JSONArray array = root.getJSONArray("items");
        if (array.length() > MAX_ENTRIES) throw new IllegalArgumentException();
        HashSet<String> ids = new HashSet<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.getJSONObject(i);
            if (!(object.opt("id") instanceof String) || !(object.opt("title") instanceof String) || !(object.opt("text") instanceof String)) throw new IllegalArgumentException();
            Entry entry = new Entry(object.getString("id"), object.getString("title"), object.getString("text"));
            validate(entry);
            if (!ids.add(entry.id)) throw new IllegalArgumentException();
            entries.add(entry);
        }
        loadedVersion = raw;
        loaded = true;
        return entries;
    }
    void save(ArrayList<Entry> entries) throws Exception {
        if (!loaded || !java.util.Objects.equals(loadedVersion, preferences.getString(KEY, null))) throw new IllegalStateException();
        if (entries.size() > MAX_ENTRIES) throw new IllegalArgumentException();
        JSONArray array = new JSONArray();
        HashSet<String> ids = new HashSet<>();
        for (Entry entry : entries) {
            validate(entry);
            if (!ids.add(entry.id)) throw new IllegalArgumentException();
            array.put(new JSONObject().put("id", entry.id).put("title", entry.title).put("text", entry.text));
        }
        JSONObject root = new JSONObject().put("owner", owner).put("items", array);
        if (root.toString().length() > 400000) throw new IllegalArgumentException();
        String next = root.toString();
        preferences.edit().putString(KEY, next).apply();
        loadedVersion = next;
    }
    private static void validate(Entry entry) {
        if (entry.id == null || entry.id.isEmpty() || entry.id.length() > 100 || entry.title == null || entry.title.trim().isEmpty() || entry.title.length() > MAX_TITLE || entry.text == null || entry.text.trim().isEmpty() || entry.text.length() > MAX_TEXT) throw new IllegalArgumentException();
    }
}
