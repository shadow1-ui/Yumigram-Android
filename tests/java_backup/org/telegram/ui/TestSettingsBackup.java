package org.telegram.ui;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.util.HashMap;
public class TestSettingsBackup {
    static class Pref implements SharedPreferences, SharedPreferences.Editor {
        HashMap<String,Object> data = new HashMap<>();
        public boolean getBoolean(String k, boolean d) { Object v=data.get(k); return v instanceof Boolean ? (Boolean)v : d; }
        public int getInt(String k, int d) { Object v=data.get(k); return v instanceof Integer ? (Integer)v : d; }
        public Editor edit() { return this; }
        public Editor putBoolean(String k, boolean v) { data.put(k,v); return this; }
        public Editor putInt(String k, int v) { data.put(k,v); return this; }
        public Editor remove(String k) { data.remove(k); return this; }
        public void apply() {}
    }
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        Pref p = new Pref();
        p.data.put("yumigram_confirm_call", true);
        JSONObject settings = new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings");
        check(settings.getBoolean("yumigram_confirm_group_call"));
        p.data.put("yumigram_confirm_group_call", false);
        check(!new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings").getBoolean("yumigram_confirm_group_call"));
        p.data.put("yumigram_double_tap", 7);
        p.data.put("yumigram_swipe_forward", true);
        p.data.put("yumigram_confirm_story_open", true);
        check(new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings").getBoolean("yumigram_confirm_story_open"));
        check(new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings").getBoolean("yumigram_swipe_forward"));
        p.data.put("yumigram_ghost_mode", true);
        p.data.put("yumigram_archive_deleted", false);
        p.data.put("yumigram_saved_drafts", "private");
        p.data.put("yumigram_saved_tags", "private");
        YumigramSettingsBackup.reset(p);
        check(!p.data.containsKey("yumigram_confirm_call"));
        check(!p.data.containsKey("yumigram_confirm_group_call"));
        check(!p.data.containsKey("yumigram_double_tap"));
        check(!p.data.containsKey("yumigram_swipe_forward"));
        check(!p.data.containsKey("yumigram_confirm_story_open"));
        check(p.data.get("yumigram_ghost_mode").equals(true));
        check(p.data.get("yumigram_archive_deleted").equals(false));
        check(p.data.get("yumigram_saved_drafts").equals("private"));
        check(p.data.get("yumigram_saved_tags").equals("private"));
        settings = new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings");
        check(settings.getBoolean("yumigram_cancel_download_on_close"));
        check(!settings.getBoolean("yumigram_swipe_forward"));
        check(!settings.getBoolean("yumigram_confirm_story_open"));
        var swipe = YumigramSettingsBackup.validate("{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_swipe_forward\":true}}");
        YumigramSettingsBackup.apply(p, swipe);
        check(p.data.get("yumigram_swipe_forward").equals(true));
        var story = YumigramSettingsBackup.validate("{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_confirm_story_open\":true}}");
        YumigramSettingsBackup.apply(p, story);
        check(p.data.get("yumigram_confirm_story_open").equals(true));
        check(!settings.getBoolean("yumigram_confirm_group_call"));
        p.data.put("yumigram_heart_checks", true);
        check(new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings").getInt("yumigram_check_style") == 1);
        p.data.put("yumigram_check_style", 3);
        check(new JSONObject(YumigramSettingsBackup.exportJson(p)).getJSONObject("settings").getInt("yumigram_check_style") == 3);
        var oldSettings = YumigramSettingsBackup.validate("{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_heart_checks\":false}}");
        YumigramSettingsBackup.apply(p, oldSettings);
        check(p.data.get("yumigram_check_style").equals(0));
        String valid = "{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_show_mutual_contacts\":true,\"yumigram_double_tap\":11,\"yumigram_ghost_mode\":false}}";
        var parsed = YumigramSettingsBackup.validate(valid);
        check(!parsed.containsKey("yumigram_ghost_mode"));
        YumigramSettingsBackup.apply(p, parsed);
        check(p.data.get("yumigram_show_mutual_contacts").equals(true));
        check(p.data.get("yumigram_double_tap").equals(11));
        check(p.data.get("yumigram_ghost_mode").equals(true));
        String[] invalid = {
            "{\"format\":\"yumigram-settings\",\"version\":2,\"settings\":{\"yumigram_double_tap\":1}}",
            "{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_double_tap\":12}}",
            "{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_show_mutual_contacts\":\"true\"}}",
            "{\"format\":\"yumigram-settings\",\"version\":1,\"settings\":{\"yumigram_ghost_mode\":false}}"
        };
        for (String text : invalid) { try { YumigramSettingsBackup.validate(text); throw new AssertionError(); } catch (IllegalArgumentException ok) {} }
        check(p.data.get("yumigram_ghost_mode").equals(true));
        System.out.println("Settings backup and reset checks passed");
    }
}
