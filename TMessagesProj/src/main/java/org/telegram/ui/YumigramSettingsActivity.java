package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

/** Settings that belong to this client; the switch is stored per Telegram account. */
public class YumigramSettingsActivity extends UniversalFragment {
    private static final int GHOST = 1, ARCHIVE = 2, OPEN_ARCHIVE = 3, EDITOR_SIZE = 4;

    @Override protected CharSequence getTitle() { return getString(R.string.YumiSettings); }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.YumiGhostHeader)));
        items.add(UItem.asCheck(GHOST, getString(R.string.YumiGhostToggle)).setChecked(getMessagesController().isYumigramGhostMode()));
        items.add(UItem.asShadow(getString(R.string.YumiGhostInfo)));
        items.add(UItem.asHeader(getString(R.string.YumiDeletedHeader)));
        items.add(UItem.asCheck(ARCHIVE, getString(R.string.YumiDeletedToggle)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_archive_deleted", false)));
        items.add(UItem.asButton(OPEN_ARCHIVE, getString(R.string.YumiDeletedOpen)));
        items.add(UItem.asShadow(getString(R.string.YumiDeletedInfo)));
        items.add(UItem.asHeader(getString(R.string.YumiMessagesHeader)));
        items.add(UItem.asButton(EDITOR_SIZE, getString(R.string.YumiEditorSize), String.valueOf(getMessagesController().getMainSettings().getInt("yumigram_editor_size", 18))));
        items.add(UItem.asShadow(getString(R.string.YumiEditorSizeInfo)));
    }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == GHOST) {
            getMessagesController().setYumigramGhostMode(!getMessagesController().isYumigramGhostMode());
            listView.adapter.update(true);
        } else if (item.id == ARCHIVE) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_archive_deleted", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_archive_deleted", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == OPEN_ARCHIVE) {
            presentFragment(new YumigramDeletedActivity());
        } else if (item.id == EDITOR_SIZE) {
            CharSequence[] choices = new CharSequence[11];
            for (int i = 0; i < choices.length; i++) choices[i] = String.valueOf(14 + i);
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(getString(R.string.YumiEditorSize))
                .setItems(choices, (dialog, index) -> {
                    getMessagesController().getMainSettings().edit().putInt("yumigram_editor_size", 14 + index).apply();
                    listView.adapter.update(true);
                }).show();
        }
    }

    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}
