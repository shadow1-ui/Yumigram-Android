package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.YumigramDeletedArchive;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;

/** Displays locally cached plain-text copies, never a server-side recovery. */
public class YumigramDeletedActivity extends UniversalFragment {
    private static final int CLEAR = 1, FIRST_ENTRY = 100;
    private ArrayList<YumigramDeletedArchive.Entry> entries = new ArrayList<>();
    private boolean loaded;
    private boolean loadFailed;

    @Override public boolean onFragmentCreate() {
        refresh();
        return super.onFragmentCreate();
    }
    private void refresh() {
        final long userId = getUserConfig().getClientUserId();
        if (userId == 0) return;
        getMessagesStorage().getStorageQueue().postRunnable(() -> {
            ArrayList<YumigramDeletedArchive.Entry> result = new ArrayList<>();
            boolean failed = false;
            try {
                YumigramDeletedArchive archive = new YumigramDeletedArchive(userId);
                try { result = archive.load(); } finally { archive.close(); }
            } catch (Exception e) { FileLog.e(e); failed = true; }
            final ArrayList<YumigramDeletedArchive.Entry> copy = result;
            final boolean didFail = failed;
            AndroidUtilities.runOnUIThread(() -> {
                entries = copy;
                loadFailed = didFail;
                loaded = true;
                if (listView != null) listView.adapter.update(true);
            });
        });
    }
    @Override protected CharSequence getTitle() { return getString(R.string.YumiDeletedOpen); }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asShadow(getString(R.string.YumiDeletedArchiveInfo)));
        if (loaded && loadFailed) items.add(UItem.asShadow(getString(R.string.YumiDeletedLoadError)));
        else if (loaded && entries.isEmpty()) items.add(UItem.asShadow(getString(R.string.YumiDeletedEmpty)));
        if (!entries.isEmpty()) {
            items.add(UItem.asButton(CLEAR, getString(R.string.YumiDeletedClear)));
            items.add(UItem.asShadow(null));
        }
        for (int i = 0; i < entries.size(); i++) {
            YumigramDeletedArchive.Entry e = entries.get(i);
            String title = e.text.replace('\n', ' ').trim();
            if (title.length() > 90) title = title.substring(0, 90) + "…";
            TLRPC.User user = e.senderId > 0 ? getMessagesController().getUser(e.senderId) : null;
            TLRPC.Chat senderChat = e.senderId < 0 ? getMessagesController().getChat(-e.senderId) : null;
            String sender = user != null ? UserObject.getUserName(user) : senderChat != null ? senderChat.title : "id: " + e.senderId;
            String chatName;
            if (e.dialogId < 0) {
                TLRPC.Chat chat = getMessagesController().getChat(-e.dialogId);
                chatName = chat == null ? "id: " + e.dialogId : chat.title;
            } else {
                TLRPC.User chatUser = getMessagesController().getUser(e.dialogId);
                chatName = chatUser == null ? "id: " + e.dialogId : UserObject.getUserName(chatUser);
            }
            String detail = e.dialogId < 0 ? chatName + " · " + sender : chatName;
            items.add(UItem.asButton(FIRST_ENTRY + i, title, detail));
        }
    }
    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == CLEAR) {
            new AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(getString(R.string.YumiDeletedClear))
                .setMessage(getString(R.string.YumiDeletedClearConfirm))
                .setPositiveButton(getString(R.string.Delete), (dialog, which) -> {
                    final long userId = getUserConfig().getClientUserId();
                    getMessagesStorage().getStorageQueue().postRunnable(() -> {
                        try {
                            YumigramDeletedArchive archive = new YumigramDeletedArchive(userId);
                            try { archive.clear(); } finally { archive.close(); }
                        } catch (Exception e) { FileLog.e(e); }
                        AndroidUtilities.runOnUIThread(this::refresh);
                    });
                })
                .setNegativeButton(getString(R.string.Cancel), null).show();
        } else if (item.id >= FIRST_ENTRY && item.id - FIRST_ENTRY < entries.size()) {
            YumigramDeletedArchive.Entry e = entries.get(item.id - FIRST_ENTRY);
            String date = DateFormat.getDateTimeInstance().format(new Date(e.date * 1000L));
            new AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(date)
                .setMessage(e.text)
                .setPositiveButton(getString(R.string.Copy), (dialog, which) -> {
                    AndroidUtilities.addToClipboard(e.text);
                    BulletinFactory.of(this).createCopyBulletin(getString(R.string.TextCopied), getResourceProvider()).show();
                })
                .setNeutralButton(getString(R.string.YumiOpenSourceChat), (dialog, which) -> presentFragment(ChatActivity.of(e.dialogId)))
                .setNegativeButton(getString(R.string.Close), null).show();
        }
    }
    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}
