package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.LuminaConfig;
import org.telegram.messenger.LuminaLocale;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;

/**
 * LuminaGram "Message menu" settings, opened from {@link LuminaChatActivity}.
 *
 * Collects every toggle that controls what appears when a message is long-pressed:
 *   - Standard actions: which built-in Telegram actions are shown (menuShow*).
 *   - LuminaGram actions: LuminaGram's own menu items (forward without author/caption,
 *     save to Saved Messages, select all from author, bookmark, details).
 *
 * Ids, pref keys and defaults are the ones the Chat page used before the regrouping,
 * so stored values carry over unchanged. Same UItem / UniversalRecyclerView pattern
 * as {@link LuminaChatActivity}.
 */
public class LuminaMessageMenuActivity extends BaseFragment {

    // LuminaGram actions
    private static final int ID_FORWARD_NO_AUTHOR = 1;
    private static final int ID_FORWARD_NO_CAPTION = 2;
    private static final int ID_SAVE_TO_CLOUD = 3;
    private static final int ID_SELECT_FROM_AUTHOR = 4;
    private static final int ID_MESSAGE_DETAILS = 8;
    private static final int ID_BOOKMARKS = 12;
    // Standard actions
    private static final int ID_MENU_REPLY = 22;
    private static final int ID_MENU_COPY = 23;
    private static final int ID_MENU_FORWARD = 24;
    private static final int ID_MENU_PIN = 25;
    private static final int ID_MENU_REPORT = 26;
    private static final int ID_MENU_SAVE_DOWNLOAD = 27;

    private UniversalRecyclerView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LuminaLocale.getString(R.string.LuminaMessageMenuTitle));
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

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        // ---- Standard actions: which built-in long-press menu actions to show ----
        items.add(UItem.asHeader(LuminaLocale.getString(R.string.LuminaMenuStandardHeader)));
        items.add(UItem.asSwitch(ID_MENU_REPLY, LuminaLocale.getString(R.string.LuminaMenuShowReply)).setChecked(LuminaConfig.getBoolean("menuShowReply", true)));
        items.add(UItem.asSwitch(ID_MENU_COPY, LuminaLocale.getString(R.string.LuminaMenuShowCopy)).setChecked(LuminaConfig.getBoolean("menuShowCopy", true)));
        items.add(UItem.asSwitch(ID_MENU_FORWARD, LuminaLocale.getString(R.string.LuminaMenuShowForward)).setChecked(LuminaConfig.getBoolean("menuShowForward", true)));
        items.add(UItem.asSwitch(ID_MENU_PIN, LuminaLocale.getString(R.string.LuminaMenuShowPin)).setChecked(LuminaConfig.getBoolean("menuShowPin", true)));
        items.add(UItem.asSwitch(ID_MENU_REPORT, LuminaLocale.getString(R.string.LuminaMenuShowReport)).setChecked(LuminaConfig.getBoolean("menuShowReport", true)));
        items.add(UItem.asSwitch(ID_MENU_SAVE_DOWNLOAD, LuminaLocale.getString(R.string.LuminaMenuShowSaveDownload)).setChecked(LuminaConfig.getBoolean("menuShowSaveDownload", true)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaMenuVisibilityInfo)));

        // ---- LuminaGram actions: labels match the menu items they add ----
        items.add(UItem.asHeader(LuminaLocale.getString(R.string.LuminaMenuLuminaHeader)));
        items.add(UItem.asSwitch(ID_FORWARD_NO_AUTHOR, LuminaLocale.getString(R.string.LuminaForwardNoAuthorTitle)).setChecked(LuminaConfig.getBoolean("forwardNoAuthor", false)));
        items.add(UItem.asSwitch(ID_FORWARD_NO_CAPTION, LuminaLocale.getString(R.string.LuminaForwardNoCaptionTitle)).setChecked(LuminaConfig.getBoolean("forwardNoCaption", false)));
        items.add(UItem.asSwitch(ID_SAVE_TO_CLOUD, LuminaLocale.getString(R.string.LuminaSaveToCloudTitle)).setChecked(LuminaConfig.getBoolean("saveToCloud", true)));
        items.add(UItem.asSwitch(ID_SELECT_FROM_AUTHOR, LuminaLocale.getString(R.string.LuminaSelectFromAuthorTitle)).setChecked(LuminaConfig.getBoolean("selectFromAuthor", true)));
        items.add(UItem.asSwitch(ID_BOOKMARKS, LuminaLocale.getString(R.string.LuminaBookmark)).setChecked(LuminaConfig.getBoolean("showBookmarks", true)));
        items.add(UItem.asSwitch(ID_MESSAGE_DETAILS, LuminaLocale.getString(R.string.LuminaMessageDetails)).setChecked(LuminaConfig.getBoolean("showMessageDetails", true)));
        items.add(UItem.asShadow(LuminaLocale.getString(R.string.LuminaMenuLuminaInfo)));
    }

    private void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_FORWARD_NO_AUTHOR:
                LuminaConfig.putBoolean("forwardNoAuthor", !LuminaConfig.getBoolean("forwardNoAuthor", false));
                break;
            case ID_FORWARD_NO_CAPTION:
                LuminaConfig.putBoolean("forwardNoCaption", !LuminaConfig.getBoolean("forwardNoCaption", false));
                break;
            case ID_SAVE_TO_CLOUD:
                LuminaConfig.putBoolean("saveToCloud", !LuminaConfig.getBoolean("saveToCloud", true));
                break;
            case ID_SELECT_FROM_AUTHOR:
                LuminaConfig.putBoolean("selectFromAuthor", !LuminaConfig.getBoolean("selectFromAuthor", true));
                break;
            case ID_BOOKMARKS:
                LuminaConfig.putBoolean("showBookmarks", !LuminaConfig.getBoolean("showBookmarks", true));
                break;
            case ID_MESSAGE_DETAILS:
                LuminaConfig.putBoolean("showMessageDetails", !LuminaConfig.getBoolean("showMessageDetails", true));
                break;
            case ID_MENU_REPLY:
                LuminaConfig.putBoolean("menuShowReply", !LuminaConfig.getBoolean("menuShowReply", true));
                break;
            case ID_MENU_COPY:
                LuminaConfig.putBoolean("menuShowCopy", !LuminaConfig.getBoolean("menuShowCopy", true));
                break;
            case ID_MENU_FORWARD:
                LuminaConfig.putBoolean("menuShowForward", !LuminaConfig.getBoolean("menuShowForward", true));
                break;
            case ID_MENU_PIN:
                LuminaConfig.putBoolean("menuShowPin", !LuminaConfig.getBoolean("menuShowPin", true));
                break;
            case ID_MENU_REPORT:
                LuminaConfig.putBoolean("menuShowReport", !LuminaConfig.getBoolean("menuShowReport", true));
                break;
            case ID_MENU_SAVE_DOWNLOAD:
                LuminaConfig.putBoolean("menuShowSaveDownload", !LuminaConfig.getBoolean("menuShowSaveDownload", true));
                break;
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
        getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
    }
}
