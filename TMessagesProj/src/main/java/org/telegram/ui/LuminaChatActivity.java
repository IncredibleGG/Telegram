package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.LuminaConfig;
import org.telegram.messenger.LuminaLocale;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.lumina.LuminaAdShieldManager;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;

/**
 * LuminaGram chat settings ("Chats").
 * Mirrors {@link LuminaGramSettingsActivity} (UItem / UniversalRecyclerView).
 * SAFE toggles are persisted via {@link LuminaConfig} generic accessors.
 *
 * Groups: Messaging / Input row / Confirm &amp; undo / Message filter.
 * The long-press menu toggles live one level down in {@link LuminaMessageMenuActivity};
 * the input row toggles came from the former Interface page and the stranger inbox
 * from the Privacy page (same keys, defaults and click side effects).
 */
public class LuminaChatActivity extends BaseFragment {

    // Kept ids (unchanged meaning).
    private static final int ID_HIDE_KEYBOARD_ON_SCROLL = 11;
    private static final int ID_UNDO_SEND_WINDOW = 13;
    private static final int ID_FORWARD_ORIGIN_WARNING = 14;
    private static final int ID_DOUBLE_TAP_EDIT = 20;
    private static final int ID_CONFIRM_START_CALL = 21;
    private static final int ID_MESSAGE_FILTER = 28;
    private static final int ID_AD_SHIELD = 29;
    // Rows that moved here in the settings regrouping.
    private static final int ID_MESSAGE_MENU = 30;
    private static final int ID_STRANGER_INBOX = 31;
    private static final int ID_CONFIRM_VOICE_VIDEO = 32;
    private static final int ID_HIDE_AI_BUTTON = 33;
    private static final int ID_HIDE_VOICE_BUTTON = 34;
    private static final int ID_HIDE_SEND_AS = 35;
    private static final int ID_SEND_BY_RETURN = 36;
    private static final int ID_FORMATTING_BAR = 37;

    private static final String KEY_CONFIRM_VOICE_VIDEO = "confirmSendVoiceVideo";
    private static final String KEY_HIDE_VOICE_BUTTON = "hideVoiceButton";
    private static final String KEY_HIDE_SEND_AS = "hideSendAsButton";
    private static final String KEY_SEND_BY_RETURN = "sendByReturnKey";
    private static final String KEY_FORMATTING_BAR = "formattingBar";

    private UniversalRecyclerView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LuminaLocale.getString(R.string.LuminaChatSettings));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = frameLayout;

        listView = new UniversalRecyclerView(this, this::fillItems, this::onClick, null);
        listView.setSections();
        actionBar.setAdaptiveBackground(listView);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        // the 隱藏重複廣告 row shows the global on/off value, which its sub page may have changed
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        // Each explanatory shadow must directly follow the row it describes.

        // ---- Messaging ----
        items.add(UItem.asHeader(LuminaLocale.getString(R.string.LuminaInterfaceMessagingHeader)));
        items.add(UItem.asButton(ID_MESSAGE_MENU, LuminaLocale.getString(R.string.LuminaMessageMenuTitle)));
        items.add(UItem.asSwitch(ID_DOUBLE_TAP_EDIT, LuminaLocale.getString(R.string.LuminaDoubleTapEdit)).setChecked(LuminaConfig.getBoolean("doubleTapEditOwn", false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaDoubleTapEditInfo)));
        items.add(UItem.asSwitch(ID_FORWARD_ORIGIN_WARNING, LuminaLocale.getString(R.string.LuminaForwardWarningTitle)).setChecked(LuminaConfig.getBoolean("forwardOriginWarning", true)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaForwardWarningInfo)));

        // ---- Input row (from the former Interface page, plus hide keyboard on scroll) ----
        items.add(UItem.asHeader(LuminaLocale.getString(R.string.LuminaInputRowHeader)));
        items.add(UItem.asSwitch(ID_HIDE_AI_BUTTON, LuminaLocale.getString(R.string.LuminaHideAiButton))
                .setChecked(LuminaConfig.hideInputAiButton));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaHideAiButtonInfo)));
        items.add(UItem.asSwitch(ID_HIDE_VOICE_BUTTON, LuminaLocale.getString(R.string.LuminaHideVoiceButton))
                .setChecked(LuminaConfig.getBoolean(KEY_HIDE_VOICE_BUTTON, false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaHideVoiceButtonInfo)));
        items.add(UItem.asSwitch(ID_HIDE_SEND_AS, LuminaLocale.getString(R.string.LuminaHideSendAsButton))
                .setChecked(LuminaConfig.getBoolean(KEY_HIDE_SEND_AS, false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaHideSendAsButtonInfo)));
        items.add(UItem.asSwitch(ID_SEND_BY_RETURN, LuminaLocale.getString(R.string.LuminaSendByReturnKey))
                .setChecked(LuminaConfig.getBoolean(KEY_SEND_BY_RETURN, false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaSendByReturnKeyInfo)));
        items.add(UItem.asSwitch(ID_FORMATTING_BAR, LuminaLocale.getString(R.string.LuminaFormattingBar))
                .setChecked(LuminaConfig.getBoolean(KEY_FORMATTING_BAR, false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaFormattingBarInfo)));
        items.add(UItem.asSwitch(ID_HIDE_KEYBOARD_ON_SCROLL, LuminaLocale.getString(R.string.LuminaHideKeyboardOnScroll)).setChecked(LuminaConfig.getBoolean("hideKeyboardOnScroll", false)));
        items.add(UItem.asShadow(null));

        // ---- Confirm & undo ----
        items.add(UItem.asHeader(LuminaLocale.getString(R.string.LuminaChatConfirmHeader)));
        items.add(UItem.asSwitch(ID_UNDO_SEND_WINDOW, LuminaLocale.getString(R.string.LuminaUndoSendWindow)).setChecked(LuminaConfig.getBoolean("undoSendWindow", false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaUndoSendWindowInfo)));
        items.add(UItem.asSwitch(ID_CONFIRM_VOICE_VIDEO, LuminaLocale.getString(R.string.LuminaInterfaceConfirmVoiceVideo))
                .setChecked(LuminaConfig.getBoolean(KEY_CONFIRM_VOICE_VIDEO, false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaInterfaceConfirmVoiceVideoInfo)));
        items.add(UItem.asSwitch(ID_CONFIRM_START_CALL, LuminaLocale.getString(R.string.LuminaConfirmStartCall)).setChecked(LuminaConfig.getBoolean("confirmStartCall", false)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaConfirmStartCallInfo)));

        // ---- Message filter (stranger inbox from the Privacy page, keyword filter, ad shield) ----
        items.add(UItem.asHeader(LuminaLocale.getString(R.string.LuminaMessageFilter)));
        items.add(UItem.asSwitch(ID_STRANGER_INBOX, LuminaLocale.getString(R.string.LuminaStrangerInbox))
                .setChecked(LuminaConfig.strangerInbox));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaStrangerInboxInfo)));
        items.add(UItem.asButton(ID_MESSAGE_FILTER, LuminaLocale.getString(R.string.LuminaMessageFilterManage)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaMessageFilterInfo)));

        // 隱藏重複廣告 (hide repeated ads in groups)
        items.add(UItem.asButton(ID_AD_SHIELD, LuminaLocale.getString(R.string.LuminaAdShieldTitle),
                LuminaLocale.getString(LuminaAdShieldManager.isGloballyEnabled() ? R.string.LuminaAdShieldValueOn : R.string.LuminaAdShieldValueOff)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaAdShieldEntryInfo)));

        items.add(UItem.asShadow(null));
    }

    private void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_MESSAGE_MENU:
                presentFragment(new LuminaMessageMenuActivity());
                return;
            case ID_HIDE_KEYBOARD_ON_SCROLL:
                LuminaConfig.putBoolean("hideKeyboardOnScroll", !LuminaConfig.getBoolean("hideKeyboardOnScroll", false));
                break;
            case ID_UNDO_SEND_WINDOW:
                LuminaConfig.putBoolean("undoSendWindow", !LuminaConfig.getBoolean("undoSendWindow", false));
                break;
            case ID_FORWARD_ORIGIN_WARNING:
                LuminaConfig.putBoolean("forwardOriginWarning", !LuminaConfig.getBoolean("forwardOriginWarning", true));
                break;
            case ID_DOUBLE_TAP_EDIT:
                LuminaConfig.putBoolean("doubleTapEditOwn", !LuminaConfig.getBoolean("doubleTapEditOwn", false));
                break;
            case ID_CONFIRM_START_CALL:
                LuminaConfig.putBoolean("confirmStartCall", !LuminaConfig.getBoolean("confirmStartCall", false));
                break;
            case ID_STRANGER_INBOX:
                // From the Privacy page, which also refreshed the list and posted mainUserInfoChanged.
                LuminaConfig.toggleStrangerInbox();
                break;
            case ID_MESSAGE_FILTER:
                presentFragment(new LuminaMessageFilterActivity());
                return;
            case ID_AD_SHIELD:
                presentFragment(new LuminaAdShieldActivity());
                return;
            // ---- Rows from the former Interface page: same writes, list refresh only ----
            case ID_HIDE_AI_BUTTON:
                LuminaConfig.hideInputAiButton = !LuminaConfig.hideInputAiButton;
                LuminaConfig.putBoolean("hideInputAiButton", LuminaConfig.hideInputAiButton);
                updateList();
                return;
            case ID_CONFIRM_VOICE_VIDEO:
                toggleInterfaceKey(KEY_CONFIRM_VOICE_VIDEO);
                return;
            case ID_HIDE_VOICE_BUTTON:
                toggleInterfaceKey(KEY_HIDE_VOICE_BUTTON);
                return;
            case ID_HIDE_SEND_AS:
                toggleInterfaceKey(KEY_HIDE_SEND_AS);
                return;
            case ID_SEND_BY_RETURN:
                toggleInterfaceKey(KEY_SEND_BY_RETURN);
                return;
            case ID_FORMATTING_BAR:
                toggleInterfaceKey(KEY_FORMATTING_BAR);
                return;
        }
        updateList();
        getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
    }

    /** Former Interface page behaviour: flip a default-false key, then refresh the list only. */
    private void toggleInterfaceKey(String key) {
        LuminaConfig.putBoolean(key, !LuminaConfig.getBoolean(key, false));
        updateList();
    }

    private void updateList() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }
}
