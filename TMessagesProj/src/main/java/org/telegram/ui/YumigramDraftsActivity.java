package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.URLSpanReplacement;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

/** Local reusable text snippets. Picking inserts text, never sends it. */
public class YumigramDraftsActivity extends UniversalFragment {
    public interface OnPick { void onPick(CharSequence text); }
    private static final int ADD = 1, FIRST = 100;
    private final OnPick onPick;
    private final boolean tags;
    private YumigramDraftsStore store;
    private ArrayList<YumigramDraftsStore.Entry> entries = new ArrayList<>();
    private boolean failed;
    private long owner;
    public YumigramDraftsActivity() { this(false, null); }
    public YumigramDraftsActivity(OnPick onPick) { this(false, onPick); }
    public YumigramDraftsActivity(boolean tags, OnPick onPick) { this.tags = tags; this.onPick = onPick; }
    private String label(int draft, int tag) { return getString(tags ? tag : draft); }
    @Override public boolean onFragmentCreate() {
        owner = getUserConfig().getClientUserId();
        try {
            store = new YumigramDraftsStore(getMessagesController().getMainSettings(), owner, tags ? YumigramDraftsStore.TAGS_KEY : YumigramDraftsStore.KEY);
            entries = store.load();
        } catch (Exception ignored) { failed = true; }
        return super.onFragmentCreate();
    }
    @Override protected CharSequence getTitle() { return label(R.string.YumiDraftsTitle, R.string.YumiTagsTitle); }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asShadow(onPick == null ? label(R.string.YumiDraftsInfo, R.string.YumiTagsInfo) : label(R.string.YumiDraftsPickInfo, R.string.YumiTagsPickInfo)));
        if (tags && onPick != null) items.add(UItem.asShadow(getString(R.string.YumiTagsLinkHint)));
        if (failed) { items.add(UItem.asShadow(getString(R.string.YumiDraftsError))); return; }
        if (entries.isEmpty()) items.add(UItem.asShadow(label(R.string.YumiDraftsEmpty, R.string.YumiTagsEmpty)));
        if (entries.size() < YumigramDraftsStore.MAX_ENTRIES) items.add(UItem.asButton(ADD, label(R.string.YumiDraftsAdd, R.string.YumiTagsAdd)));
        else items.add(UItem.asShadow(label(R.string.YumiDraftsLimit, R.string.YumiTagsLimit)));
        for (int i = 0; i < entries.size(); i++) items.add(UItem.asButton(FIRST + i, entries.get(i).title));
    }
    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (!validOwner() || failed) return;
        if (item.id == ADD) edit(-1);
        else if (item.id >= FIRST && item.id - FIRST < entries.size()) {
            int index = item.id - FIRST;
            if (onPick != null) { onPick.onPick(entries.get(index).text); finishFragment(); }
            else edit(index);
        }
    }
    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        if (failed || !validOwner() || item.id < FIRST || item.id - FIRST >= entries.size()) return false;
        final int index = item.id - FIRST;
        final String id = entries.get(index).id;
        ArrayList<CharSequence> labels = new ArrayList<>();
        ArrayList<Integer> actions = new ArrayList<>();
        labels.add(label(R.string.YumiDraftsEdit, R.string.YumiTagsEdit)); actions.add(0);
        if (tags && onPick != null && YumigramDraftsStore.isWebLink(entries.get(index).text)) {
            labels.add(getString(R.string.YumiTagsInsertLinkedLabel)); actions.add(4);
        }
        if (index > 0) { labels.add(getString(R.string.YumiShortcutMoveUp)); actions.add(1); }
        if (index + 1 < entries.size()) { labels.add(getString(R.string.YumiShortcutMoveDown)); actions.add(2); }
        labels.add(label(R.string.YumiDraftsDelete, R.string.YumiTagsDelete)); actions.add(3);
        showDialog(new AlertDialog.Builder(getParentActivity(), getResourceProvider())
            .setTitle(label(R.string.YumiDraftsActions, R.string.YumiTagsActions))
            .setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
                if (!validOwner() || index >= entries.size() || !entries.get(index).id.equals(id)) return;
                int action = actions.get(which);
                if (action == 0) edit(index);
                else if (action == 3) confirmDelete(index, id);
                else if (action == 4) {
                    YumigramDraftsStore.Entry entry = entries.get(index);
                    if (onPick == null || !tags || !YumigramDraftsStore.isWebLink(entry.text)) return;
                    SpannableString linked = new SpannableString(entry.title);
                    linked.setSpan(new URLSpanReplacement(entry.text), 0, linked.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    onPick.onPick(linked);
                    finishFragment();
                } else {
                    int target = index + (action == 1 ? -1 : 1);
                    if (target < 0 || target >= entries.size()) return;
                    ArrayList<YumigramDraftsStore.Entry> updated = new ArrayList<>(entries);
                    java.util.Collections.swap(updated, index, target);
                    save(updated);
                }
            }).setNegativeButton(getString(R.string.Cancel), null).create());
        return true;
    }
    private void confirmDelete(int index, String id) {
        showDialog(new AlertDialog.Builder(getParentActivity(), getResourceProvider())
            .setTitle(label(R.string.YumiDraftsDelete, R.string.YumiTagsDelete))
            .setMessage(label(R.string.YumiDraftsDeleteConfirm, R.string.YumiTagsDeleteConfirm))
            .setPositiveButton(getString(R.string.Delete), (d, w) -> {
                if (!validOwner() || index >= entries.size() || !entries.get(index).id.equals(id)) return;
                ArrayList<YumigramDraftsStore.Entry> updated = new ArrayList<>(entries);
                updated.remove(index);
                save(updated);
            }).setNegativeButton(getString(R.string.Cancel), null).create());
    }
    private boolean validOwner() { return owner != 0 && owner == getUserConfig().getClientUserId() && getParentActivity() != null; }
    private boolean save(ArrayList<YumigramDraftsStore.Entry> updated) {
        if (!validOwner()) return false;
        try { store.save(updated); entries = updated; listView.adapter.update(true); return true; }
        catch (Exception ignored) { Toast.makeText(getParentActivity(), getString(R.string.YumiDraftsError), Toast.LENGTH_LONG).show(); return false; }
    }
    private void edit(int index) {
        Context context = getParentActivity();
        if (context == null) return;
        YumigramDraftsStore.Entry existing = index < 0 ? null : entries.get(index);
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        layout.setPadding(pad, 0, pad, 0);
        EditText title = new EditText(context), text = new EditText(context);
        title.setSingleLine(true);
        title.setHint(label(R.string.YumiDraftsName, R.string.YumiTagsName));
        text.setHint(label(R.string.YumiDraftsText, R.string.YumiTagsText));
        text.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        if (tags) text.setSingleLine(true); else { text.setMinLines(3); text.setMaxLines(8); }
        title.setFilters(new InputFilter[]{new InputFilter.LengthFilter(YumigramDraftsStore.MAX_TITLE)});
        text.setFilters(new InputFilter[]{new InputFilter.LengthFilter(YumigramDraftsStore.MAX_TEXT)});
        title.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        text.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        if (existing != null) { title.setText(existing.title); text.setText(existing.text); }
        layout.addView(title); layout.addView(text);
        AlertDialog dialog = new AlertDialog.Builder(context, getResourceProvider())
            .setTitle(existing == null ? label(R.string.YumiDraftsAdd, R.string.YumiTagsAdd) : label(R.string.YumiDraftsEdit, R.string.YumiTagsEdit))
            .setView(layout).setPositiveButton(getString(R.string.Save), null)
            .setNegativeButton(getString(R.string.Cancel), null).create();
        if (showDialog(dialog) == null) return;
        View saveButton = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        if (saveButton == null) { dialog.dismiss(); return; }
        saveButton.setOnClickListener(v -> {
            if (!validOwner()) { dialog.dismiss(); return; }
            String name = title.getText().toString().trim(), value = text.getText().toString();
            if (name.isEmpty()) { title.setError(getString(R.string.YumiDraftsRequired)); return; }
            if (value.trim().isEmpty()) { text.setError(getString(R.string.YumiDraftsRequired)); return; }
            if (index >= entries.size()) return;
            ArrayList<YumigramDraftsStore.Entry> updated = new ArrayList<>(entries);
            YumigramDraftsStore.Entry entry = existing == null ? YumigramDraftsStore.Entry.create(name, value) : new YumigramDraftsStore.Entry(existing.id, name, value);
            if (existing == null) updated.add(entry); else updated.set(index, entry);
            if (save(updated)) dialog.dismiss();
        });
    }
}
