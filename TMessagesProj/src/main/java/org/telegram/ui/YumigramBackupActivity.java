package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

/** Portable Yumigram settings only; not a Telegram account or message backup. */
public class YumigramBackupActivity extends UniversalFragment {
    private static final int EXPORT = 1, IMPORT = 2, RESET = 3;
    private static final int REQUEST_EXPORT = 46101, REQUEST_IMPORT = 46102;
    private int pendingAccount = -1;
    private long pendingUserId;

    @Override protected CharSequence getTitle() { return getString(R.string.YumiBackupTitle); }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asShadow(getString(R.string.YumiBackupInfo)));
        items.add(UItem.asButton(RESET, getString(R.string.YumiBackupReset)));
        items.add(UItem.asButton(EXPORT, getString(R.string.YumiBackupExport)));
        items.add(UItem.asButton(IMPORT, getString(R.string.YumiBackupImport)));
        items.add(UItem.asShadow(null));
    }
    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (getParentActivity() == null || (item.id != EXPORT && item.id != IMPORT && item.id != RESET)) return;
        if (item.id == RESET) {
            final Activity activity = getParentActivity();
            final int account = currentAccount;
            final long userId = getUserConfig().getClientUserId();
            if (!stillSameAccount(activity, account, userId)) return;
            showDialog(new AlertDialog.Builder(activity, getResourceProvider())
                .setTitle(getString(R.string.YumiBackupReset))
                .setMessage(getString(R.string.YumiBackupResetConfirm))
                .setPositiveButton(getString(R.string.YumiBackupReset), (dialog, which) -> {
                    if (!stillSameAccount(activity, account, userId)) return;
                    YumigramSettingsBackup.reset(getMessagesController().getMainSettings());
                    Toast.makeText(activity, getString(R.string.YumiBackupResetDone), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(getString(R.string.Cancel), null).create());
            return;
        }
        pendingAccount = currentAccount;
        pendingUserId = getUserConfig().getClientUserId();
        if (pendingUserId == 0) return;
        Intent intent = new Intent(item.id == EXPORT ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        if (item.id == EXPORT) intent.putExtra(Intent.EXTRA_TITLE, "Yumigram-settings.json");
        try {
            startActivityForResult(intent, item.id == EXPORT ? REQUEST_EXPORT : REQUEST_IMPORT);
        } catch (Exception e) {
            FileLog.e(e);
            Toast.makeText(getParentActivity(), getString(R.string.YumiBackupError), Toast.LENGTH_SHORT).show();
        }
    }
    private boolean stillSameAccount(Activity activity, int account, long userId) {
        return activity != null && getParentActivity() == activity && currentAccount == account
            && userId != 0 && getUserConfig().getClientUserId() == userId;
    }
    @Override public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if ((requestCode != REQUEST_EXPORT && requestCode != REQUEST_IMPORT) || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        final Activity activity = getParentActivity();
        final int account = pendingAccount;
        final long userId = pendingUserId;
        final Uri uri = data.getData();
        if (!stillSameAccount(activity, account, userId)) return;
        if (requestCode == REQUEST_EXPORT) {
            final String json;
            try {
                json = YumigramSettingsBackup.exportJson(getMessagesController().getMainSettings());
            } catch (Exception e) {
                FileLog.e(e);
                Toast.makeText(activity, getString(R.string.YumiBackupError), Toast.LENGTH_SHORT).show();
                return;
            }
            Utilities.globalQueue.postRunnable(() -> {
                boolean success = false;
                try (OutputStream stream = activity.getContentResolver().openOutputStream(uri, "wt")) {
                    if (stream == null) throw new IllegalStateException("No output stream");
                    stream.write(json.getBytes(StandardCharsets.UTF_8));
                    stream.flush();
                    success = true;
                } catch (Exception e) { FileLog.e(e); success = false; }
                final boolean done = success;
                AndroidUtilities.runOnUIThread(() -> {
                    if (stillSameAccount(activity, account, userId)) Toast.makeText(activity, getString(done ? R.string.YumiBackupSaved : R.string.YumiBackupError), Toast.LENGTH_SHORT).show();
                });
            });
        } else {
            Utilities.globalQueue.postRunnable(() -> {
                Map<String, Object> values = null;
                try (InputStream stream = activity.getContentResolver().openInputStream(uri)) {
                    if (stream == null) throw new IllegalStateException("No input stream");
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    int count;
                    while ((count = stream.read(buffer)) != -1) {
                        if (count > YumigramSettingsBackup.MAX_BYTES - bytes.size()) throw new IllegalArgumentException("File too large");
                        bytes.write(buffer, 0, count);
                    }
                    values = YumigramSettingsBackup.validate(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
                } catch (Exception ignored) { /* Do not log untrusted document contents. */ }
                final Map<String, Object> validated = values;
                AndroidUtilities.runOnUIThread(() -> {
                    if (!stillSameAccount(activity, account, userId)) return;
                    if (validated == null) {
                        Toast.makeText(activity, getString(R.string.YumiBackupError), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    new AlertDialog.Builder(activity, getResourceProvider())
                        .setTitle(getString(R.string.YumiBackupImport))
                        .setMessage(getString(R.string.YumiBackupConfirm))
                        .setPositiveButton(getString(R.string.YumiBackupImport), (dialog, which) -> {
                            if (!stillSameAccount(activity, account, userId)) return;
                            YumigramSettingsBackup.apply(getMessagesController().getMainSettings(), validated);
                            Toast.makeText(activity, getString(R.string.YumiBackupRestored), Toast.LENGTH_LONG).show();
                        })
                        .setNegativeButton(getString(R.string.Cancel), null).show();
                });
            });
        }
    }
}
