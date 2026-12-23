package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

/** Settings that belong to this client; the switch is stored per Telegram account. */
public class YumigramSettingsActivity extends UniversalFragment {
    private static final int GHOST = 1, ARCHIVE = 2, OPEN_ARCHIVE = 3, EDITOR_SIZE = 4, STORY_STEALTH = 5, LARGE_EMOJI = 6, PAUSE_MUSIC = 7, HIDE_CAMERA = 8, ROUND_BACK = 9, EXACT_VIEWS = 10, DOUBLE_TAP = 11, NO_LINK_PREVIEWS = 12, CONFIRM_STICKER = 13, CONFIRM_GIF = 14, PERFORMANCE = 15, COPY_SENDER = 16, EXACT_SUBSCRIBERS = 17, SWIPE_REPLY = 18, SWIPE_VOICE = 19, SWIPE_VIBRATION = 20, SYSTEM_EMOJI = 21, EDIT_PENCIL = 22, NEXT_CHANNEL = 23, HIDE_RECEIVED_PREVIEWS = 24, MENU_OPTIONS = 25, REACTIONS_MENU = 26, REACTION_EFFECTS = 27, COMPACT_MENU = 28, HOME_MESSAGES = 29, HOME_GHOST = 30, HOME_GENERAL = 31, OPEN_LANGUAGE = 32, CLOCK_24 = 33, AVATAR_ACTION = 34, CONFIRM_CALL = 35, CONFIRM_VOICE = 36, CONFIRM_ROUND = 37, KEEP_JUMPED_CHATS = 38, OPEN_CHAT_APPEARANCE = 39, FORWARD_HIDE_SENDER = 40, HOME_PROFILE = 41, EXPAND_PROFILE_BIO = 42, HOME_PHOTO_VIEWER = 43, LOOP_VIDEOS = 44, STICKER_SIZE = 45, HEART_CHECKS = 46, CONFIRM_LINKS = 47, HIDE_GREETING_STICKER = 48, HOME_BACKUP = 49, KEEP_STICKER_TABS = 50, HOME_DIALOGS = 51, DIALOGS_THREE_LINES = 52, DIALOGS_FOLDERS = 53, HOME_CONTACTS = 54, CONTACT_AVATAR_PROFILE = 55, KEEP_EMOJI_TABS = 56, HIDE_PREMIUM_EMOJI_TABS = 57, CONFIRM_CHANNEL_JOIN = 58, KEEP_FORWARD_SELECTION = 59, AUTO_DOWNLOAD_GIF = 60, CONFIRM_DIRECT_FORWARD = 61, SAVED_DRAFTS = 62, DRAFTS_EMOJI_BUTTON = 63, PHOTO_NEXT_TAP = 64, PHOTO_CANCEL_CLOSE = 65, PHOTO_PAUSE_EARLY = 66, CONFIRM_GROUP_CALL = 67, DIALOGS_DOUBLE_BACK = 68, DIALOGS_HIDE_STORIES = 69, SAVED_TAGS = 70, CONTACTS_MUTUAL = 71, GENERAL_ANIMATIONS = 72, PHOTO_MKV = 73, SWIPE_FORWARD = 74, CONFIRM_STORY = 75;

    private enum Page { HOME, GENERAL, DIALOGS, MESSAGES, GHOST, PROFILE, CONTACTS, PHOTO_VIEWER }
    private final Page page;

    public YumigramSettingsActivity() { this(Page.HOME); }
    private YumigramSettingsActivity(Page page) { this.page = page; }

    @Override protected CharSequence getTitle() {
        switch (page) {
            case DIALOGS: return getString(R.string.YumiDialogsHeader);
            case MESSAGES: return getString(R.string.YumiMessagesHeader);
            case GHOST: return getString(R.string.YumiGhostHeader);
            case GENERAL: return getString(R.string.General);
            case PROFILE: return getString(R.string.YumiProfileHeader);
            case CONTACTS: return getString(R.string.YumiContactsHeader);
            case PHOTO_VIEWER: return getString(R.string.YumiPhotoViewerHeader);
            default: return getString(R.string.YumiSettings);
        }
    }

    @Override public View createView(Context context) {
        View view = super.createView(context);
        listView.setSections(AndroidUtilities.dp(12), AndroidUtilities.dp(14), true);
        return view;
    }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (page == Page.HOME) {
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_GENERAL, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_data, getString(R.string.General)));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_DIALOGS, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_chat, getString(R.string.YumiDialogsHeader)));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_MESSAGES, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_chat, getString(R.string.YumiMessagesHeader)));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_PROFILE, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_account, getString(R.string.YumiProfileHeader)));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_CONTACTS, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_account, getString(R.string.YumiContactsHeader)));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_PHOTO_VIEWER, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_data, getString(R.string.YumiPhotoViewerHeader)));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_BACKUP, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_data, getString(R.string.YumiBackupTitle)));
            items.add(UItem.asShadow(null));
            items.add(SettingsActivity.SettingCell.Factory.of(HOME_GHOST, 0xFF5D364A, 0xFF3D2632, R.drawable.yumi_settings_cat, getString(R.string.YumiGhostHeader)));
            items.add(UItem.asShadow(null));
            items.add(SettingsActivity.SettingCell.Factory.of(PERFORMANCE, 0xFF5D364A, 0xFF3D2632, R.drawable.settings_power, getString(R.string.PowerUsage)));
            items.add(UItem.asShadow(getString(R.string.YumiPerformanceInfo)));
            return;
        }
        if (page == Page.CONTACTS) {
            items.add(UItem.asCheck(CONTACTS_MUTUAL, getString(R.string.YumiMutualContacts)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_show_mutual_contacts", false)));
            items.add(UItem.asShadow(getString(R.string.YumiMutualContactsInfo)));
            items.add(UItem.asCheck(CONTACT_AVATAR_PROFILE, getString(R.string.YumiContactAvatarProfile)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_contact_avatar_profile", false)));
            items.add(UItem.asShadow(getString(R.string.YumiContactAvatarProfileInfo)));
            return;
        }
        if (page == Page.DIALOGS) {
            items.add(UItem.asCheck(DIALOGS_THREE_LINES, getString(R.string.YumiDialogsThreeLines)).setChecked(org.telegram.messenger.SharedConfig.useThreeLinesLayout));
            items.add(UItem.asShadow(getString(R.string.YumiDialogsThreeLinesInfo)));
            items.add(UItem.asCheck(DIALOGS_HIDE_STORIES, getString(R.string.YumiHideDialogStories)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_hide_dialog_stories", false)));
            items.add(UItem.asShadow(getString(R.string.YumiHideDialogStoriesInfo)));
            items.add(UItem.asCheck(DIALOGS_DOUBLE_BACK, getString(R.string.YumiDoubleBackExit)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_double_back_exit", false)));
            items.add(UItem.asShadow(getString(R.string.YumiDoubleBackExitInfo)));
            items.add(UItem.asButton(OPEN_CHAT_APPEARANCE, getString(R.string.YumiDialogsSwipeSettings)));
            items.add(UItem.asShadow(getString(R.string.YumiDialogsSwipeSettingsInfo)));
            items.add(UItem.asButton(DIALOGS_FOLDERS, getString(R.string.Filters)));
            items.add(UItem.asShadow(getString(R.string.YumiDialogsFoldersInfo)));
            return;
        }
        if (page == Page.PHOTO_VIEWER) {
            items.add(UItem.asCheck(PHOTO_MKV, getString(R.string.YumiStreamMkv)).setChecked(org.telegram.messenger.SharedConfig.streamMkv));
            items.add(UItem.asShadow(getString(R.string.YumiStreamMkvInfo)));
            items.add(UItem.asCheck(PHOTO_NEXT_TAP, getString(R.string.NextMediaTap)).setChecked(org.telegram.messenger.SharedConfig.nextMediaTap));
            items.add(UItem.asShadow(getString(R.string.YumiNextMediaTapInfo)));
            items.add(UItem.asCheck(PHOTO_CANCEL_CLOSE, getString(R.string.YumiCancelDownloadOnClose)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_cancel_download_on_close", true)));
            items.add(UItem.asShadow(getString(R.string.YumiCancelDownloadOnCloseInfo)));
            items.add(UItem.asCheck(PHOTO_PAUSE_EARLY, getString(R.string.YumiPauseVideoOnPause)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_pause_video_on_pause", false)));
            items.add(UItem.asShadow(getString(R.string.YumiPauseVideoOnPauseInfo)));
            items.add(UItem.asCheck(LOOP_VIDEOS, getString(R.string.YumiLoopVideos)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_loop_videos", false)));
            items.add(UItem.asShadow(getString(R.string.YumiLoopVideosInfo)));
            return;
        }
        if (page == Page.PROFILE) {
            items.add(UItem.asCheck(EXPAND_PROFILE_BIO, getString(R.string.YumiExpandProfileBio)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_expand_profile_bio", false)));
            items.add(UItem.asShadow(getString(R.string.YumiExpandProfileBioInfo)));
            return;
        }
        if (page == Page.GHOST) {
        items.add(UItem.asHeader(getString(R.string.YumiGhostHeader)));
        items.add(UItem.asCheck(GHOST, getString(R.string.YumiGhostToggle)).setChecked(getMessagesController().isYumigramGhostMode()));
        items.add(UItem.asButton(STORY_STEALTH, getString(R.string.StealthModeButton)));
        items.add(UItem.asShadow(getString(R.string.YumiGhostInfo)));
        return;
        }
        if (page == Page.GENERAL) {
            items.add(UItem.asCheck(GENERAL_ANIMATIONS, getString(R.string.EnableAnimations)).setChecked(org.telegram.messenger.MessagesController.getGlobalMainSettings().getBoolean("view_animations", true)));
            items.add(UItem.asShadow(getString(R.string.YumiAnimationsInfo)));
            items.add(UItem.asCheck(CLOCK_24, getString(R.string.Yumi24HourTime)).setChecked(org.telegram.messenger.LocaleController.is24HourFormat));
            items.add(UItem.asShadow(null));
            items.add(UItem.asButton(OPEN_LANGUAGE, getString(R.string.Language)));
            items.add(UItem.asShadow(getString(R.string.YumiLanguageTranslationInfo)));
            items.add(UItem.asButton(OPEN_CHAT_APPEARANCE, getString(R.string.YumiGeneralTextSize)));
            items.add(UItem.asShadow(getString(R.string.YumiGeneralTextSizeInfo)));
            items.add(UItem.asCheck(ARCHIVE, getString(R.string.YumiDeletedToggle)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_archive_deleted", true)));
            items.add(UItem.asShadow(getString(R.string.YumiDeletedInfo)));
            items.add(UItem.asButton(OPEN_ARCHIVE, getString(R.string.YumiDeletedArchiveTitle)));
            items.add(UItem.asShadow(null));
            return;
        }
        items.add(UItem.asButton(SAVED_TAGS, getString(R.string.YumiTagsTitle)));
        items.add(UItem.asShadow(getString(R.string.YumiTagsInfo)));
        items.add(UItem.asButton(SAVED_DRAFTS, getString(R.string.YumiDraftsTitle)));
        items.add(UItem.asShadow(getString(R.string.YumiDraftsInfo)));
        items.add(UItem.asCheck(DRAFTS_EMOJI_BUTTON, getString(R.string.YumiDraftsEmojiButton)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_show_drafts_emoji_button", false)));
        items.add(UItem.asShadow(getString(R.string.YumiDraftsEmojiButtonInfo)));
        items.add(UItem.asHeader(getString(R.string.YumiMessagesHeader)));
        items.add(UItem.asButton(OPEN_CHAT_APPEARANCE, getString(R.string.YumiChatAppearance)));
        items.add(UItem.asShadow(getString(R.string.YumiChatAppearanceInfo)));
        int checkStyle = getMessagesController().getMainSettings().getInt("yumigram_check_style", getMessagesController().getMainSettings().getBoolean("yumigram_heart_checks", false) ? 1 : 0);
        int[] checkStyleLabels = {R.string.Default, R.string.YumiCheckHeart, R.string.YumiCheckStar, R.string.YumiCheckSakura};
        items.add(UItem.asButton(HEART_CHECKS, getString(R.string.YumiCheckStyle), getString(checkStyleLabels[checkStyle >= 0 && checkStyle < checkStyleLabels.length ? checkStyle : 0])));
        items.add(UItem.asShadow(getString(R.string.YumiCheckStyleInfo)));
        items.add(UItem.asButton(EDITOR_SIZE, getString(R.string.YumiEditorSize), String.valueOf(getMessagesController().getMainSettings().getInt("yumigram_editor_size", 18))));
        items.add(UItem.asShadow(getString(R.string.YumiEditorSizeInfo)));
        items.add(UItem.asCheck(EDIT_PENCIL, getString(R.string.YumiEditPencil)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_edit_pencil", false)));
        items.add(UItem.asShadow(getString(R.string.YumiEditPencilInfo)));
        items.add(UItem.asCheck(NEXT_CHANNEL, getString(R.string.YumiNextChannel)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_next_channel", true)));
        items.add(UItem.asCheck(KEEP_JUMPED_CHATS, getString(R.string.YumiKeepJumpedChats)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_keep_chats_on_jump", false)));
        items.add(UItem.asShadow(getString(R.string.YumiKeepJumpedChatsInfo)));
        final int avatarAction = getMessagesController().getMainSettings().getInt("yumigram_avatar_long_press", 0);
        final int[] avatarActionLabels = {R.string.Default, R.string.OpenProfile, R.string.YumiAvatarOpenChat, R.string.Mention, R.string.AvatarPreviewSearchMessages, R.string.None};
        items.add(UItem.asButton(AVATAR_ACTION, getString(R.string.YumiAvatarLongPress), getString(avatarActionLabels[Math.max(0, Math.min(avatarAction, avatarActionLabels.length - 1))])));
        items.add(UItem.asCheck(EXACT_SUBSCRIBERS, getString(R.string.YumiExactSubscribers)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_exact_subscribers", false)));
        items.add(UItem.asCheck(EXACT_VIEWS, getString(R.string.YumiExactViews)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_exact_views", false)));
        items.add(UItem.asCheck(COPY_SENDER, getString(R.string.YumiCopySender)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_copy_sender", false)));
        items.add(UItem.asShadow(getString(R.string.YumiCopySenderInfo)));
        items.add(UItem.asCheck(HIDE_RECEIVED_PREVIEWS, getString(R.string.YumiHideDisplayedPreviews)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_hide_displayed_previews", false)));
        items.add(UItem.asShadow(getString(R.string.YumiHideDisplayedPreviewsInfo)));
        items.add(UItem.asCheck(NO_LINK_PREVIEWS, getString(R.string.YumiNoLinkPreviews)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_no_sent_previews", false)));
        items.add(UItem.asShadow(getString(R.string.YumiNoLinkPreviewsInfo)));
        items.add(UItem.asCheck(CONFIRM_LINKS, getString(R.string.YumiConfirmMessageLinks)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_message_links", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmMessageLinksInfo)));
        items.add(UItem.asCheck(CONFIRM_DIRECT_FORWARD, getString(R.string.YumiConfirmDirectForward)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_direct_forward", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmDirectForwardInfo)));
        items.add(UItem.asCheck(KEEP_FORWARD_SELECTION, getString(R.string.YumiKeepForwardSelection)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_keep_selection_after_forward", false)));
        items.add(UItem.asShadow(getString(R.string.YumiKeepForwardSelectionInfo)));
        items.add(UItem.asCheck(FORWARD_HIDE_SENDER, getString(R.string.YumiForwardHideSender)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_forward_hide_sender", false)));
        items.add(UItem.asShadow(getString(R.string.YumiForwardHideSenderInfo)));
        items.add(UItem.asHeader(getString(R.string.YumiMenuHeader)));
        items.add(UItem.asButton(MENU_OPTIONS, getString(R.string.YumiMenuOptions)));
        items.add(UItem.asCheck(COMPACT_MENU, getString(R.string.YumiCompactMenu)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_compact_menu", false)));
        items.add(UItem.asCheck(REACTIONS_MENU, getString(R.string.YumiReactionsMenu)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_reactions_menu", true)));
        items.add(UItem.asCheck(REACTION_EFFECTS, getString(R.string.YumiReactionEffects)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_reaction_effects", true)));
        items.add(UItem.asHeader(getString(R.string.YumiGesturesHeader)));
        items.add(UItem.asButton(DOUBLE_TAP, getString(R.string.YumiDoubleTap), getString(getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 1 ? R.string.YumiDoubleTapCopy : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 2 ? R.string.YumiDoubleTapEdit : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 3 ? R.string.YumiDoubleTapDelete : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 4 ? R.string.YumiDoubleTapSelect : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 5 ? R.string.YumiDoubleTapNone : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 6 ? R.string.YumiDoubleTapForward : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 7 ? R.string.YumiDoubleTapTranslate : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 8 ? R.string.YumiDoubleTapSave : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 9 ? R.string.Reply : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 10 ? R.string.YumiDoubleTapSelectText : getMessagesController().getMainSettings().getInt("yumigram_double_tap", 0) == 11 ? R.string.CopyLink : R.string.YumiDoubleTapReaction)));
        items.add(UItem.asCheck(SWIPE_REPLY, getString(R.string.YumiSwipeReply)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_swipe_reply", true)));
        items.add(UItem.asCheck(SWIPE_FORWARD, getString(R.string.YumiSwipeForward)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_swipe_forward", false)));
        items.add(UItem.asShadow(getString(R.string.YumiSwipeForwardInfo)));
        items.add(UItem.asCheck(SWIPE_VOICE, getString(R.string.YumiSwipeVoice)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_swipe_voice", true)));
        items.add(UItem.asCheck(SWIPE_VIBRATION, getString(R.string.YumiSwipeVibration)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_swipe_vibration", true)));
        items.add(UItem.asHeader(getString(R.string.YumiConfirmationsHeader)));
        items.add(UItem.asCheck(CONFIRM_STICKER, getString(R.string.YumiConfirmSticker)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_sticker", false)));
        items.add(UItem.asCheck(CONFIRM_GIF, getString(R.string.YumiConfirmGif)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_gif", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmInfo)));
        items.add(UItem.asCheck(CONFIRM_VOICE, getString(R.string.YumiConfirmVoice)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_voice", false)));
        items.add(UItem.asCheck(CONFIRM_ROUND, getString(R.string.YumiConfirmRound)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_round", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmRecordingInfo)));
        items.add(UItem.asCheck(CONFIRM_STORY, getString(R.string.YumiConfirmStory)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_story_open", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmStoryInfo)));
        items.add(UItem.asCheck(CONFIRM_CHANNEL_JOIN, getString(R.string.YumiConfirmChannelJoin)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_channel_join", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmChannelJoinInfo)));
        items.add(UItem.asCheck(CONFIRM_CALL, getString(R.string.YumiConfirmCall)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_call", false)));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmCallInfo)));
        items.add(UItem.asCheck(CONFIRM_GROUP_CALL, getString(R.string.YumiConfirmGroupCallToggle)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_confirm_group_call", getMessagesController().getMainSettings().getBoolean("yumigram_confirm_call", false))));
        items.add(UItem.asShadow(getString(R.string.YumiConfirmGroupCallInfo)));
        items.add(UItem.asHeader(getString(R.string.YumiEmojiHeader)));
        items.add(UItem.asCheck(HIDE_GREETING_STICKER, getString(R.string.YumiHideGreetingSticker)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_hide_greeting_sticker", false)));
        items.add(UItem.asShadow(getString(R.string.YumiHideGreetingStickerInfo)));
        items.add(UItem.asCheck(AUTO_DOWNLOAD_GIF, getString(R.string.YumiAutoDownloadGif)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_auto_download_gif", true)));
        items.add(UItem.asShadow(getString(R.string.YumiAutoDownloadGifInfo)));
        items.add(UItem.asCheck(HIDE_PREMIUM_EMOJI_TABS, getString(R.string.YumiHidePremiumEmojiTabs)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_hide_premium_emoji_tabs", false)));
        items.add(UItem.asShadow(getString(R.string.YumiHidePremiumEmojiTabsInfo)));
        items.add(UItem.asCheck(KEEP_EMOJI_TABS, getString(R.string.YumiKeepEmojiTabs)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_keep_emoji_tabs", false)));
        items.add(UItem.asShadow(getString(R.string.YumiKeepEmojiTabsInfo)));
        items.add(UItem.asCheck(KEEP_STICKER_TABS, getString(R.string.YumiKeepStickerTabs)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_keep_sticker_tabs", false)));
        items.add(UItem.asShadow(getString(R.string.YumiKeepStickerTabsInfo)));
        items.add(UItem.asButton(STICKER_SIZE, getString(R.string.YumiStickerSize), getMessagesController().getMainSettings().getInt("yumigram_sticker_size_percent", 100) + "%"));
        items.add(UItem.asShadow(getString(R.string.YumiStickerSizeInfo)));
        items.add(UItem.asCheck(SYSTEM_EMOJI, getString(R.string.YumiSystemEmoji)).setChecked(org.telegram.messenger.SharedConfig.useSystemEmoji));
        items.add(UItem.asShadow(getString(R.string.YumiSystemEmojiInfo)));
        items.add(UItem.asCheck(LARGE_EMOJI, getString(R.string.LargeEmoji)).setChecked(org.telegram.messenger.SharedConfig.allowBigEmoji));
        items.add(UItem.asHeader(getString(R.string.YumiMediaHeader)));
        items.add(UItem.asCheck(PAUSE_MUSIC, getString(R.string.PauseMusicOnRecord)).setChecked(org.telegram.messenger.SharedConfig.pauseMusicOnRecord));
        items.add(UItem.asCheck(HIDE_CAMERA, getString(R.string.YumiHideCamera)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_hide_attach_camera", false)));
        items.add(UItem.asCheck(ROUND_BACK, getString(R.string.YumiRoundBack)).setChecked(getMessagesController().getMainSettings().getBoolean("yumigram_round_back_camera", false)));
        items.add(UItem.asShadow(getString(R.string.YumiMediaSettingsInfo)));
    }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == CONFIRM_STORY) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_confirm_story_open", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_confirm_story_open", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == SWIPE_FORWARD) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_swipe_forward", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_swipe_forward", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == DRAFTS_EMOJI_BUTTON) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_show_drafts_emoji_button", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_show_drafts_emoji_button", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == SAVED_TAGS) {
            presentFragment(new YumigramDraftsActivity(true, null));
        } else if (item.id == SAVED_DRAFTS) {
            presentFragment(new YumigramDraftsActivity());
        } else if (item.id == HOME_CONTACTS) {
            presentFragment(new YumigramSettingsActivity(Page.CONTACTS));
        } else if (item.id == CONTACTS_MUTUAL) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_show_mutual_contacts", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_show_mutual_contacts", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == CONTACT_AVATAR_PROFILE) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_contact_avatar_profile", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_contact_avatar_profile", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HOME_DIALOGS) {
            presentFragment(new YumigramSettingsActivity(Page.DIALOGS));
        } else if (item.id == DIALOGS_THREE_LINES) {
            org.telegram.messenger.SharedConfig.setUseThreeLinesLayout(!org.telegram.messenger.SharedConfig.useThreeLinesLayout);
            listView.adapter.update(true);
        } else if (item.id == DIALOGS_HIDE_STORIES) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_hide_dialog_stories", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_hide_dialog_stories", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == DIALOGS_DOUBLE_BACK) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_double_back_exit", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_double_back_exit", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == DIALOGS_FOLDERS) {
            presentFragment(new FiltersSetupActivity());
        } else if (item.id == HOME_BACKUP) {
            presentFragment(new YumigramBackupActivity());
        } else if (item.id == HOME_MESSAGES) {
            presentFragment(new YumigramSettingsActivity(Page.MESSAGES));
        } else if (item.id == HOME_PHOTO_VIEWER) {
            presentFragment(new YumigramSettingsActivity(Page.PHOTO_VIEWER));
        } else if (item.id == PHOTO_MKV) {
            org.telegram.messenger.SharedConfig.toggleStreamMkv();
            listView.adapter.update(true);
        } else if (item.id == PHOTO_NEXT_TAP) {
            org.telegram.messenger.SharedConfig.toggleNextMediaTap();
            listView.adapter.update(true);
        } else if (item.id == PHOTO_CANCEL_CLOSE) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_cancel_download_on_close", true);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_cancel_download_on_close", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == PHOTO_PAUSE_EARLY) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_pause_video_on_pause", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_pause_video_on_pause", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == LOOP_VIDEOS) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_loop_videos", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_loop_videos", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HOME_PROFILE) {
            presentFragment(new YumigramSettingsActivity(Page.PROFILE));
        } else if (item.id == EXPAND_PROFILE_BIO) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_expand_profile_bio", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_expand_profile_bio", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HOME_GHOST) {
            presentFragment(new YumigramSettingsActivity(Page.GHOST));
        } else if (item.id == HOME_GENERAL) {
            presentFragment(new YumigramSettingsActivity(Page.GENERAL));
        } else if (item.id == OPEN_LANGUAGE) {
            presentFragment(new LanguageSelectActivity());
        } else if (item.id == GENERAL_ANIMATIONS) {
            android.content.SharedPreferences preferences = org.telegram.messenger.MessagesController.getGlobalMainSettings();
            boolean enabled = !preferences.getBoolean("view_animations", true);
            preferences.edit().putBoolean("view_animations", enabled).apply();
            org.telegram.messenger.SharedConfig.setAnimationsEnabled(enabled);
            listView.adapter.update(true);
        } else if (item.id == CLOCK_24) {
            boolean value = !org.telegram.messenger.LocaleController.is24HourFormat;
            org.telegram.messenger.MessagesController.getGlobalMainSettings().edit().putBoolean("yumigram_clock_24h", value).apply();
            org.telegram.messenger.LocaleController.is24HourFormat = value;
            org.telegram.messenger.LocaleController.getInstance().recreateFormatters();
            listView.adapter.update(true);
            org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(org.telegram.messenger.NotificationCenter.reloadInterface);
        } else if (item.id == GHOST) {
            getMessagesController().setYumigramGhostMode(!getMessagesController().isYumigramGhostMode());
            listView.adapter.update(true);
        } else if (item.id == ARCHIVE) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_archive_deleted", true);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_archive_deleted", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == OPEN_CHAT_APPEARANCE) {
            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
        } else if (item.id == CONFIRM_DIRECT_FORWARD) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_confirm_direct_forward", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_confirm_direct_forward", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == AUTO_DOWNLOAD_GIF) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_auto_download_gif", true);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_auto_download_gif", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == KEEP_FORWARD_SELECTION) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_keep_selection_after_forward", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_keep_selection_after_forward", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == CONFIRM_CHANNEL_JOIN) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_confirm_channel_join", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_confirm_channel_join", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HIDE_PREMIUM_EMOJI_TABS) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_hide_premium_emoji_tabs", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_hide_premium_emoji_tabs", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == KEEP_EMOJI_TABS) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_keep_emoji_tabs", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_keep_emoji_tabs", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == KEEP_STICKER_TABS) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_keep_sticker_tabs", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_keep_sticker_tabs", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HIDE_GREETING_STICKER) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_hide_greeting_sticker", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_hide_greeting_sticker", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == CONFIRM_LINKS) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_confirm_message_links", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_confirm_message_links", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HEART_CHECKS) {
            CharSequence[] choices = {getString(R.string.Default), getString(R.string.YumiCheckHeart), getString(R.string.YumiCheckStar), getString(R.string.YumiCheckSakura)};
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(getString(R.string.YumiCheckStyle))
                .setItems(choices, (dialog, index) -> {
                    if (index < 0 || index >= choices.length) return;
                    getMessagesController().getMainSettings().edit().putInt("yumigram_check_style", index).putBoolean("yumigram_heart_checks", index == 1).apply();
                    listView.adapter.update(true);
                }).show();
        } else if (item.id == FORWARD_HIDE_SENDER) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_forward_hide_sender", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_forward_hide_sender", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == KEEP_JUMPED_CHATS) {
            boolean enabled = getMessagesController().getMainSettings().getBoolean("yumigram_keep_chats_on_jump", false);
            getMessagesController().getMainSettings().edit().putBoolean("yumigram_keep_chats_on_jump", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == OPEN_ARCHIVE) {
            presentFragment(new YumigramDeletedActivity());
        } else if (item.id == MENU_OPTIONS) {
            presentFragment(new YumigramMessageMenuActivity());
        } else if (item.id == PERFORMANCE) {
            presentFragment(new LiteModeSettingsActivity());
        } else if (item.id == SYSTEM_EMOJI) {
            org.telegram.messenger.SharedConfig.useSystemEmoji = !org.telegram.messenger.SharedConfig.useSystemEmoji;
            org.telegram.messenger.MessagesController.getGlobalMainSettings().edit().putBoolean("useSystemEmoji", org.telegram.messenger.SharedConfig.useSystemEmoji).apply();
            listView.adapter.update(true);
        } else if (item.id == LARGE_EMOJI) {
            org.telegram.messenger.SharedConfig.toggleBigEmoji();
            listView.adapter.update(true);
        } else if (item.id == PAUSE_MUSIC) {
            org.telegram.messenger.SharedConfig.togglePauseMusicOnRecord();
            listView.adapter.update(true);
        } else if (item.id == CONFIRM_GROUP_CALL) {
            android.content.SharedPreferences preferences = getMessagesController().getMainSettings();
            boolean enabled = preferences.getBoolean("yumigram_confirm_group_call", preferences.getBoolean("yumigram_confirm_call", false));
            preferences.edit().putBoolean("yumigram_confirm_group_call", !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == CONFIRM_CALL || item.id == CONFIRM_VOICE || item.id == CONFIRM_ROUND) {
            String key = item.id == CONFIRM_CALL ? "yumigram_confirm_call" : item.id == CONFIRM_VOICE ? "yumigram_confirm_voice" : "yumigram_confirm_round";
            android.content.SharedPreferences preferences = getMessagesController().getMainSettings();
            boolean enabled = preferences.getBoolean(key, false);
            android.content.SharedPreferences.Editor editor = preferences.edit();
            // Preserve the legacy group choice before the two switches become independent.
            if (item.id == CONFIRM_CALL && !preferences.contains("yumigram_confirm_group_call")) {
                editor.putBoolean("yumigram_confirm_group_call", enabled);
            }
            editor.putBoolean(key, !enabled).apply();
            listView.adapter.update(true);
        } else if (item.id == HIDE_CAMERA || item.id == ROUND_BACK || item.id == EXACT_VIEWS || item.id == NO_LINK_PREVIEWS || item.id == CONFIRM_STICKER || item.id == CONFIRM_GIF || item.id == COPY_SENDER || item.id == EXACT_SUBSCRIBERS || item.id == SWIPE_REPLY || item.id == SWIPE_VOICE || item.id == SWIPE_VIBRATION || item.id == EDIT_PENCIL || item.id == NEXT_CHANNEL || item.id == HIDE_RECEIVED_PREVIEWS || item.id == REACTIONS_MENU || item.id == REACTION_EFFECTS || item.id == COMPACT_MENU) {
            String key = item.id == COMPACT_MENU ? "yumigram_compact_menu" : item.id == REACTIONS_MENU ? "yumigram_reactions_menu" : item.id == REACTION_EFFECTS ? "yumigram_reaction_effects" : item.id == HIDE_RECEIVED_PREVIEWS ? "yumigram_hide_displayed_previews" : item.id == HIDE_CAMERA ? "yumigram_hide_attach_camera" : item.id == ROUND_BACK ? "yumigram_round_back_camera" : item.id == NO_LINK_PREVIEWS ? "yumigram_no_sent_previews" : item.id == CONFIRM_STICKER ? "yumigram_confirm_sticker" : item.id == CONFIRM_GIF ? "yumigram_confirm_gif" : item.id == COPY_SENDER ? "yumigram_copy_sender" : item.id == EXACT_SUBSCRIBERS ? "yumigram_exact_subscribers" : item.id == SWIPE_REPLY ? "yumigram_swipe_reply" : item.id == SWIPE_VOICE ? "yumigram_swipe_voice" : item.id == SWIPE_VIBRATION ? "yumigram_swipe_vibration" : item.id == EDIT_PENCIL ? "yumigram_edit_pencil" : item.id == NEXT_CHANNEL ? "yumigram_next_channel" : "yumigram_exact_views";
            boolean value = getMessagesController().getMainSettings().getBoolean(key, item.id == SWIPE_REPLY || item.id == SWIPE_VOICE || item.id == SWIPE_VIBRATION || item.id == NEXT_CHANNEL || item.id == REACTIONS_MENU || item.id == REACTION_EFFECTS);
            getMessagesController().getMainSettings().edit().putBoolean(key, !value).apply();
            listView.adapter.update(true);
        } else if (item.id == STICKER_SIZE) {
            final int[] sizes = {50, 65, 80, 100};
            CharSequence[] choices = new CharSequence[sizes.length];
            for (int i = 0; i < sizes.length; i++) choices[i] = sizes[i] + "%";
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(getString(R.string.YumiStickerSize))
                .setItems(choices, (dialog, index) -> {
                    getMessagesController().getMainSettings().edit().putInt("yumigram_sticker_size_percent", sizes[index]).apply();
                    listView.adapter.update(true);
                }).show();
        } else if (item.id == AVATAR_ACTION) {
            CharSequence[] choices = {getString(R.string.Default), getString(R.string.OpenProfile), getString(R.string.YumiAvatarOpenChat), getString(R.string.Mention), getString(R.string.AvatarPreviewSearchMessages), getString(R.string.None)};
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(getString(R.string.YumiAvatarLongPress))
                .setItems(choices, (dialog, index) -> {
                    getMessagesController().getMainSettings().edit().putInt("yumigram_avatar_long_press", index).apply();
                    listView.adapter.update(true);
                }).show();
        } else if (item.id == DOUBLE_TAP) {
            CharSequence[] choices = {getString(R.string.YumiDoubleTapReaction), getString(R.string.YumiDoubleTapCopy), getString(R.string.YumiDoubleTapEdit), getString(R.string.YumiDoubleTapDelete), getString(R.string.YumiDoubleTapSelect), getString(R.string.YumiDoubleTapNone), getString(R.string.YumiDoubleTapForward), getString(R.string.YumiDoubleTapTranslate), getString(R.string.YumiDoubleTapSave), getString(R.string.Reply), getString(R.string.YumiDoubleTapSelectText), getString(R.string.CopyLink)};
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider())
                .setTitle(getString(R.string.YumiDoubleTap))
                .setItems(choices, (dialog, index) -> {
                    getMessagesController().getMainSettings().edit().putInt("yumigram_double_tap", index).apply();
                    listView.adapter.update(true);
                }).show();
        } else if (item.id == STORY_STEALTH) {
            showDialog(new org.telegram.ui.Stories.StealthModeAlert(getParentActivity(), 0,
                org.telegram.ui.Stories.StealthModeAlert.TYPE_FROM_STORIES, getResourceProvider()));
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
