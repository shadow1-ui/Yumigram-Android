package org.telegram.ui;

import android.content.SharedPreferences;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

/** Explicit whitelist: no chats, credentials, ghost mode or deleted-message archive. */
final class YumigramSettingsBackup {
    static final int MAX_BYTES = 65536;
    private static final String[] BOOLEAN_KEYS = {
        "yumigram_auto_download_gif",
        "yumigram_compact_menu",
        "yumigram_cancel_download_on_close",
        "yumigram_confirm_call",
        "yumigram_confirm_group_call",
        "yumigram_confirm_channel_join",
        "yumigram_confirm_direct_forward",
        "yumigram_confirm_gif",
        "yumigram_confirm_message_links",
        "yumigram_confirm_round",
        "yumigram_confirm_sticker",
        "yumigram_confirm_story_open",
        "yumigram_confirm_voice",
        "yumigram_contact_avatar_profile",
        "yumigram_show_mutual_contacts",
        "yumigram_copy_sender",
        "yumigram_double_back_exit",
        "yumigram_edit_pencil",
        "yumigram_exact_subscribers",
        "yumigram_exact_views",
        "yumigram_expand_profile_bio",
        "yumigram_forward_hide_sender",
        "yumigram_heart_checks",
        "yumigram_hide_attach_camera",
        "yumigram_hide_displayed_previews",
        "yumigram_hide_dialog_stories",
        "yumigram_hide_greeting_sticker",
        "yumigram_hide_premium_emoji_tabs",
        "yumigram_keep_chats_on_jump",
        "yumigram_keep_selection_after_forward",
        "yumigram_keep_sticker_tabs",
        "yumigram_keep_emoji_tabs",
        "yumigram_loop_videos",
        "yumigram_menu_add_contact",
        "yumigram_menu_add_offer",
        "yumigram_menu_add_todo",
        "yumigram_menu_apply_file",
        "yumigram_menu_call_again",
        "yumigram_menu_call_contact",
        "yumigram_menu_cancel_sending",
        "yumigram_menu_copy",
        "yumigram_menu_copy_link",
        "yumigram_menu_copy_phone",
        "yumigram_menu_delete",
        "yumigram_menu_edit",
        "yumigram_menu_edit_schedule",
        "yumigram_menu_edit_todo",
        "yumigram_menu_fact_check",
        "yumigram_menu_favorite_sticker",
        "yumigram_menu_forward",
        "yumigram_menu_gallery",
        "yumigram_menu_gift",
        "yumigram_menu_pin",
        "yumigram_menu_poll_stats",
        "yumigram_menu_rate_call",
        "yumigram_menu_reply",
        "yumigram_menu_report",
        "yumigram_menu_retry",
        "yumigram_menu_save_files",
        "yumigram_menu_save_gif",
        "yumigram_menu_save_stickers",
        "yumigram_menu_send_now",
        "yumigram_menu_share",
        "yumigram_menu_stop_poll",
        "yumigram_menu_translate",
        "yumigram_menu_unfavorite_sticker",
        "yumigram_menu_unpin",
        "yumigram_menu_unvote",
        "yumigram_menu_view_thread",
        "yumigram_menu_view_topic",
        "yumigram_next_channel",
        "yumigram_no_sent_previews",
        "yumigram_pause_video_on_pause",
        "yumigram_reaction_effects",
        "yumigram_reactions_menu",
        "yumigram_round_back_camera",
        "yumigram_show_drafts_emoji_button",
        "yumigram_swipe_forward",
        "yumigram_swipe_reply",
        "yumigram_swipe_vibration",
        "yumigram_swipe_voice",
    };
    private static final String[] INT_KEYS = {
        "yumigram_editor_size", "yumigram_double_tap", "yumigram_avatar_long_press", "yumigram_sticker_size_percent", "yumigram_check_style"
    };
    private static boolean defaultBoolean(String key) {
        return key.equals("yumigram_cancel_download_on_close") || key.equals("yumigram_auto_download_gif") || key.startsWith("yumigram_menu_") || key.equals("yumigram_swipe_reply") || key.equals("yumigram_swipe_voice")
            || key.equals("yumigram_swipe_vibration") || key.equals("yumigram_next_channel")
            || key.equals("yumigram_reactions_menu") || key.equals("yumigram_reaction_effects");
    }
    private static int defaultInteger(String key) {
        return key.equals("yumigram_editor_size") ? 18 : key.equals("yumigram_sticker_size_percent") ? 100 : 0;
    }
    private static boolean validInteger(String key, int value) {
        if (key.equals("yumigram_check_style")) return value >= 0 && value <= 3;
        if (key.equals("yumigram_editor_size")) return value >= 14 && value <= 24;
        if (key.equals("yumigram_double_tap")) return value >= 0 && value <= 11;
        if (key.equals("yumigram_avatar_long_press")) return value >= 0 && value <= 5;
        if (key.equals("yumigram_sticker_size_percent")) return value == 50 || value == 65 || value == 80 || value == 100;
        return false;
    }
    static String exportJson(SharedPreferences preferences) throws Exception {
        JSONObject settings = new JSONObject();
        for (String key : BOOLEAN_KEYS) {
            boolean fallback = key.equals("yumigram_confirm_group_call") ? preferences.getBoolean("yumigram_confirm_call", false) : defaultBoolean(key);
            settings.put(key, preferences.getBoolean(key, fallback));
        }
        for (String key : INT_KEYS) {
            int fallback = key.equals("yumigram_check_style") && preferences.getBoolean("yumigram_heart_checks", false) ? 1 : defaultInteger(key);
            int value = preferences.getInt(key, fallback);
            settings.put(key, validInteger(key, value) ? value : defaultInteger(key));
        }
        JSONObject document = new JSONObject();
        document.put("format", "yumigram-settings");
        document.put("version", 1);
        document.put("settings", settings);
        return document.toString(2);
    }
    static Map<String, Object> validate(String text) throws Exception {
        JSONObject document = new JSONObject(text);
        if (!"yumigram-settings".equals(document.optString("format")) || !(document.opt("version") instanceof Integer) || document.getInt("version") != 1) throw new IllegalArgumentException("format");
        JSONObject settings = document.getJSONObject("settings");
        Map<String, Object> values = new HashMap<>();
        for (String key : BOOLEAN_KEYS) {
            if (!settings.has(key)) continue;
            Object value = settings.get(key);
            if (!(value instanceof Boolean)) throw new IllegalArgumentException("boolean");
            values.put(key, value);
        }
        for (String key : INT_KEYS) {
            if (!settings.has(key)) continue;
            Object value = settings.get(key);
            if (!(value instanceof Integer) || !validInteger(key, (Integer) value)) throw new IllegalArgumentException("integer");
            values.put(key, value);
        }
        if (values.isEmpty()) throw new IllegalArgumentException("empty");
        return values;
    }
    /** Reset only the explicitly exportable account settings, never message or account data. */
    static void reset(SharedPreferences preferences) {
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : BOOLEAN_KEYS) editor.remove(key);
        for (String key : INT_KEYS) editor.remove(key);
        editor.apply();
    }
    static void apply(SharedPreferences preferences, Map<String, Object> values) {
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : BOOLEAN_KEYS) {
            Object value = values.get(key);
            if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
        }
        for (String key : INT_KEYS) {
            Object value = values.get(key);
            if (value instanceof Integer && validInteger(key, (Integer) value)) editor.putInt(key, (Integer) value);
        }
        if (values.containsKey("yumigram_heart_checks") && !values.containsKey("yumigram_check_style")) {
            editor.putInt("yumigram_check_style", Boolean.TRUE.equals(values.get("yumigram_heart_checks")) ? 1 : 0);
        }
        editor.apply();
    }
    private YumigramSettingsBackup() {}
}
