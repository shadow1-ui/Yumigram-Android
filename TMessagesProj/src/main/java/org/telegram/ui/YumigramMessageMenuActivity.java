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
    private static final int[] OPTIONS = {
        ChatActivity.OPTION_COPY, ChatActivity.OPTION_COPY_LINK, ChatActivity.OPTION_FORWARD,
        ChatActivity.OPTION_REPLY, ChatActivity.OPTION_TRANSLATE, ChatActivity.OPTION_EDIT,
        ChatActivity.OPTION_PIN, ChatActivity.OPTION_UNPIN, ChatActivity.OPTION_SAVE_TO_GALLERY,
        ChatActivity.OPTION_SAVE_TO_DOWNLOADS_OR_MUSIC, ChatActivity.OPTION_SHARE,
        ChatActivity.OPTION_ADD_TO_GIFS, ChatActivity.OPTION_ADD_TO_STICKERS_OR_MASKS,
        ChatActivity.OPTION_ADD_STICKER_TO_FAVORITES, ChatActivity.OPTION_DELETE_STICKER_FROM_FAVORITES,
        ChatActivity.OPTION_VIEW_REPLIES_OR_THREAD, ChatActivity.OPTION_VIEW_IN_TOPIC,
        ChatActivity.OPTION_REPORT_CHAT, ChatActivity.OPTION_DELETE,
        ChatActivity.OPTION_RETRY, ChatActivity.OPTION_CANCEL_SENDING,
        ChatActivity.OPTION_UNVOTE, ChatActivity.OPTION_STOP_POLL_OR_QUIZ, ChatActivity.OPTION_VIEW_STATISTICS,
        ChatActivity.OPTION_ADD_CONTACT, ChatActivity.OPTION_COPY_PHONE_NUMBER, ChatActivity.OPTION_CALL, ChatActivity.OPTION_CALL_AGAIN, ChatActivity.OPTION_RATE_CALL,
        ChatActivity.OPTION_APPLY_LOCALIZATION_OR_THEME, ChatActivity.OPTION_SEND_NOW, ChatActivity.OPTION_EDIT_SCHEDULE_TIME,
        ChatActivity.OPTION_EDIT_TODO, ChatActivity.OPTION_ADD_TO_TODO, ChatActivity.OPTION_FACT_CHECK,
        ChatActivity.OPTION_GIFT, ChatActivity.OPTION_SUGGESTION_ADD_OFFER
    };
    private static final int[] LABELS = {
        R.string.Copy, R.string.CopyLink, R.string.Forward,
        R.string.Reply, R.string.YumiMenuTranslate, R.string.Edit,
        R.string.PinMessage, R.string.UnpinMessage, R.string.SaveToGallery,
        R.string.YumiMenuSaveFiles, R.string.ShareFile,
        R.string.SaveToGIFs, R.string.YumiMenuSaveStickers,
        R.string.AddToFavorites, R.string.DeleteFromFavorites,
        R.string.YumiMenuViewThread, R.string.ViewInTopic,
        R.string.ReportChat, R.string.Delete,
        R.string.Retry, R.string.CancelSending,
        R.string.Unvote, R.string.YumiMenuStopPoll, R.string.PollV2MenuViewStats,
        R.string.AddContactTitle, R.string.YumiMenuCopyPhone, R.string.Call, R.string.CallAgain, R.string.CallMessageReportProblem,
        R.string.YumiMenuApplyFile, R.string.MessageScheduleSend, R.string.MessageScheduleEditTime,
        R.string.EditToDo, R.string.AddTasks, R.string.YumiMenuFactCheck,
        R.string.YumiMenuSendGift, R.string.EditOfferAdd
    };

    static String keyForOption(int option) {
        switch (option) {
            case ChatActivity.OPTION_COPY: return "yumigram_menu_copy";
            case ChatActivity.OPTION_COPY_LINK: return "yumigram_menu_copy_link";
            case ChatActivity.OPTION_FORWARD: return "yumigram_menu_forward";
            case ChatActivity.OPTION_REPLY: return "yumigram_menu_reply";
            case ChatActivity.OPTION_TRANSLATE: return "yumigram_menu_translate";
            case ChatActivity.OPTION_EDIT: return "yumigram_menu_edit";
            case ChatActivity.OPTION_PIN: return "yumigram_menu_pin";
            case ChatActivity.OPTION_UNPIN: return "yumigram_menu_unpin";
            case ChatActivity.OPTION_SAVE_TO_GALLERY:
            case ChatActivity.OPTION_SAVE_TO_GALLERY2: return "yumigram_menu_gallery";
            case ChatActivity.OPTION_SAVE_TO_DOWNLOADS_OR_MUSIC: return "yumigram_menu_save_files";
            case ChatActivity.OPTION_SHARE: return "yumigram_menu_share";
            case ChatActivity.OPTION_ADD_TO_GIFS: return "yumigram_menu_save_gif";
            case ChatActivity.OPTION_ADD_TO_STICKERS_OR_MASKS: return "yumigram_menu_save_stickers";
            case ChatActivity.OPTION_ADD_STICKER_TO_FAVORITES: return "yumigram_menu_favorite_sticker";
            case ChatActivity.OPTION_DELETE_STICKER_FROM_FAVORITES: return "yumigram_menu_unfavorite_sticker";
            case ChatActivity.OPTION_VIEW_REPLIES_OR_THREAD: return "yumigram_menu_view_thread";
            case ChatActivity.OPTION_VIEW_IN_TOPIC: return "yumigram_menu_view_topic";
            case ChatActivity.OPTION_REPORT_CHAT: return "yumigram_menu_report";
            case ChatActivity.OPTION_DELETE: return "yumigram_menu_delete";
            case ChatActivity.OPTION_RETRY: return "yumigram_menu_retry";
            case ChatActivity.OPTION_CANCEL_SENDING: return "yumigram_menu_cancel_sending";
            case ChatActivity.OPTION_UNVOTE: return "yumigram_menu_unvote";
            case ChatActivity.OPTION_STOP_POLL_OR_QUIZ: return "yumigram_menu_stop_poll";
            case ChatActivity.OPTION_VIEW_STATISTICS: return "yumigram_menu_poll_stats";
            case ChatActivity.OPTION_ADD_CONTACT: return "yumigram_menu_add_contact";
            case ChatActivity.OPTION_COPY_PHONE_NUMBER: return "yumigram_menu_copy_phone";
            case ChatActivity.OPTION_CALL: return "yumigram_menu_call_contact";
            case ChatActivity.OPTION_CALL_AGAIN: return "yumigram_menu_call_again";
            case ChatActivity.OPTION_RATE_CALL: return "yumigram_menu_rate_call";
            case ChatActivity.OPTION_APPLY_LOCALIZATION_OR_THEME: return "yumigram_menu_apply_file";
            case ChatActivity.OPTION_SEND_NOW: return "yumigram_menu_send_now";
            case ChatActivity.OPTION_EDIT_SCHEDULE_TIME: return "yumigram_menu_edit_schedule";
            case ChatActivity.OPTION_EDIT_TODO: return "yumigram_menu_edit_todo";
            case ChatActivity.OPTION_ADD_TO_TODO: return "yumigram_menu_add_todo";
            case ChatActivity.OPTION_FACT_CHECK: return "yumigram_menu_fact_check";
            case ChatActivity.OPTION_GIFT: return "yumigram_menu_gift";
            case ChatActivity.OPTION_SUGGESTION_ADD_OFFER: return "yumigram_menu_add_offer";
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
