package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

/** Visibility of standard message actions; permissions still come from Telegram. */
public class YumigramMessageMenuActivity extends UniversalFragment {
    private static final int[] OPTIONS = {ChatActivity.OPTION_COPY, ChatActivity.OPTION_COPY_LINK,
        ChatActivity.OPTION_FORWARD, ChatActivity.OPTION_REPLY, ChatActivity.OPTION_TRANSLATE,
        ChatActivity.OPTION_REPORT_CHAT, ChatActivity.OPTION_DELETE};
    private static final int[] LABELS = {R.string.Copy, R.string.CopyLink, R.string.Forward,
        R.string.Reply, R.string.YumiMenuTranslate, R.string.ReportChat, R.string.Delete};

    static String keyForOption(int option) {
        switch (option) {
            case ChatActivity.OPTION_COPY: return "yumigram_menu_copy";
            case ChatActivity.OPTION_COPY_LINK: return "yumigram_menu_copy_link";
            case ChatActivity.OPTION_FORWARD: return "yumigram_menu_forward";
            case ChatActivity.OPTION_REPLY: return "yumigram_menu_reply";
            case ChatActivity.OPTION_TRANSLATE: return "yumigram_menu_translate";
            case ChatActivity.OPTION_REPORT_CHAT: return "yumigram_menu_report";
            case ChatActivity.OPTION_DELETE: return "yumigram_menu_delete";
            default: return null;
        }
    }
    @Override protected CharSequence getTitle() { return getString(R.string.YumiMenuOptions); }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asShadow(getString(R.string.YumiMenuOptionsInfo)));
        for (int i = 0; i < OPTIONS.length; i++) {
            items.add(UItem.asCheck(OPTIONS[i], getString(LABELS[i]))
                .setChecked(getMessagesController().getMainSettings().getBoolean(keyForOption(OPTIONS[i]), true)));
        }
    }
    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        String key = keyForOption(item.id);
        if (key == null) return;
        boolean shown = getMessagesController().getMainSettings().getBoolean(key, true);
        getMessagesController().getMainSettings().edit().putBoolean(key, !shown).apply();
        listView.adapter.update(true);
    }
    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}
