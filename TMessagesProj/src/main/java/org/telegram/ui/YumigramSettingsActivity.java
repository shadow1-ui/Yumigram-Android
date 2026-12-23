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
    private static final int GHOST = 1;

    @Override protected CharSequence getTitle() { return getString(R.string.YumiSettings); }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.YumiGhostHeader)));
        items.add(UItem.asCheck(GHOST, getString(R.string.YumiGhostToggle)).setChecked(getMessagesController().isYumigramGhostMode()));
        items.add(UItem.asShadow(getString(R.string.YumiGhostInfo)));
    }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == GHOST) {
            getMessagesController().setYumigramGhostMode(!getMessagesController().isYumigramGhostMode());
            listView.adapter.update(true);
        }
    }

    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}
