package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LuminaChangelogText;
import org.telegram.messenger.LuminaConfig;
import org.telegram.messenger.LuminaLocale;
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
 * LuminaGram — What's New / version changelog.
 * Shows version history cards. Hub entry id 26 in LuminaGramSettingsActivity.
 * Auto-triggers on first launch after update (compares lastSeenChangelog vs current versionName).
 */
public class LuminaChangelogActivity extends BaseFragment {

    // Changelog entries: newest first. Each entry is {versionName, versionCode, englishLines[]}.
    //
    // This array is the canonical release list and has to stay in this file, in this shape:
    // release/publish.sh greps it for the build number of the newest entry and refuses to
    // publish when that number does not match the release being cut. Keep the newest entry
    // first, and keep each entry opening with the version string followed by the build int.
    //
    // The lines here are English and act as the fallback. Translations live in
    // org.telegram.messenger.LuminaChangelogText, keyed by the version name: one call there
    // per release covers all nine languages. A version (or language) with no translation
    // simply shows these English lines.
    private static final Object[][] CHANGELOG = {
        {"1.7.0", 7061, new String[]{
            "Security update: now based on Telegram 13.4.6 with FFmpeg 9.1, keeping the fix for specially crafted voice messages and adding the later media hardening",
            "Fixed a loop where, after a duress logout with the vault on, logging in again kept sending you back to the vault door; the same fix stops permission prompts and share sheets inside the app from sending you to the vault door",
            "If you leave the app in the middle of logging in (to read a code or copy your two-step verification password), you come back to the same step after the vault; when adding an account, tap Add Account again to continue",
            "Returning from picture-in-picture after you leave the app while a video plays now goes through the vault too, like every other way back in",
            "The duress code settings now warn when no passcode lock is set, with a button to set one up",
            "LuminaGram settings are regrouped into Translation & voice, Privacy & security, Chats & appearance, Tools and Updates; the old Interface page's options are now under Chats, Chat list and Appearance, and the profile photo date option is under Privacy",
        }},
        {"1.3.8", 7030, new String[]{
            "Translating text inside an image is now a button in the photo viewer, no longer hidden in the menu",
        }},
        {"1.3.7", 7029, new String[]{
            "Translate text inside images and screenshots: open an image, then Translate image text",
            "Explain a message - long-press it for tone, slang and how to reply, using your own AI key",
            "In group chats, messages already in a language you read are left untranslated",
            "People who are not your contacts and share no group land in a separate requests list, not your main chats",
            "Experimental: long-press Send to send your text as a translated voice message",
        }},
        {"1.3.6", 7028, new String[]{
            "Your numeric user ID now shows on your profile and on others - long-press to copy",
            "A do-not-translate list keeps brand names, @usernames and links from being translated",
            "You can hide the AI button in the message field (Interface settings)",
            "Lock a chat into a private folder: long-press it, and it stays out of the list and search until you type your secret code",
        }},
        {"1.3.5", 7027, new String[]{
            "Account security checkup: a one-page view of two-step verification, recovery email, privacy and signed-in devices, each linking straight to its official setting",
            "Warns when a contact or sender name mixes in look-alike characters, a common trick for impersonating people and official accounts",
            "Warns before opening a file whose name or type is disguised, such as an app pretending to be a video or photo",
            "Up to 10 accounts, and no longer limited to fewer without Premium",
        }},
        {"1.3.4", 7026, new String[]{
            "Translate-before-send is now per chat: the global switch just enables it, and you turn it on for each contact or group from the send button's menu",
            "Long bilingual messages fold the original to one line with a tap to expand; the translation always stays in full",
        }},
        {"1.3.3", 7025, new String[]{
            "A downloaded update could get stranded: the first time Android asked permission to install, the offer was marked as delivered and never came back",
            "Checking for updates by hand always answers now, instead of staying silent on a version it had already seen",
        }},
        {"1.3.2", 7024, new String[]{
            "The crypto address warning now shows the address it asks you to check",
            "Notifications keep arriving with the app closed, and settings say so when Android is silencing us",
            "Vault settings read properly again, and mark which mode and decoy style are active",
            "Turning the vault on switches the home screen icon to match the decoy app",
            "Voice models: only the languages Vosk actually ships, with sizes, and they can be deleted",
            "Saved photos and files go into a LuminaGram folder; anything saved earlier stays where it is",
            "What's New is now translated into every language the app supports",
        }},
        {"1.3.1", 7023, new String[]{
            "A stray tap no longer throws away an update download",
            "Downloads carry on in the background, with progress in the notification shade",
            "A finished download offers to install itself, right away or when you come back",
            "What's New had stopped at 1.2.8; the missing releases are written up",
        }},
        {"1.3.0", 7022, new String[]{
            "Login code leak guard: warns before you send a Telegram login code to anyone",
            "Session guard: alerts on new logins, confirms before QR authorisation",
            "Stories can now be switched off completely, rings and notifications included",
            "Voice-to-text carries on into translation instead of stopping at the transcript",
            "Per-chat tone: client, colleague, friend, family, elder or your own wording",
        }},
        {"1.2.9", 7021, new String[]{
            "Chat language menu on the header translate icon: set their side and yours",
            "Update check now reports progress instead of sitting silent",
            "Profile photo upload date",
        }},
        {"1.2.8", 7020, new String[]{
            "Fix: translation header icon always visible when translate-before-send is on",
            "Fix: sent messages now always show original + translation (no more lost originals)",
        }},
        {"1.2.7", 7019, new String[]{
            "Drag-to-reorder photos and files before sending",
            "Forward-origin warning label on forwarded messages",
            "Unread digest banner when returning after absence",
        }},
        {"1.2.6", 7018, new String[]{
            "Auto-blur incoming media until you tap to reveal",
            "Screenshot detection alerts in private chats",
            "What's New changelog screen",
        }},
        {"1.2.5", 7017, new String[]{
            "Voice-to-text transcription (Vosk offline + your own cloud key)",
            "Settings page for speech-to-text engines and model downloads",
        }},
        {"1.2.4", 7016, new String[]{
            "Unified vault: password-door mode + decoy app mode",
            "Functional notepad decoy activity",
            "Vault settings redesign (mode/skin/code)",
        }},
        {"1.2.3", 7015, new String[]{
            "7-agent security audit + all fixes applied",
            "Translation mode gate fix (trMode bypass on resume)",
            "Translate-before-send 20s watchdog (prevents stuck sends)",
            "Preview language cache invalidation",
            "Undo-send zero-length guard + persistence",
            "Same-language re-translate prevention",
            "Panic wipe: logout-first + background erase",
            "Fake crash code collision check vs real passcode",
            "Disguise icons hidden from icon selector + premium preview",
        }},
        {"1.2.2", 7014, new String[]{
            "Translate toggle icon in chat title bar",
            "Translation mode: All (auto) vs Manual (per-chat toggle)",
            "Dual-language subtitle time overlap fix",
        }},
        {"1.2.1", 7013, new String[]{
            "Bidirectional translation: separate send/read languages",
            "Auto-detect recipient language for outgoing translation",
            "Send/read language selectors in translate settings",
            "Private/group scope toggles for translation",
        }},
        {"1.2.0", 7012, new String[]{
            "Brand protection: cloud language pack no longer overwrites LuminaGram branding",
            "Dynamic brand replacement in LocaleController",
        }},
        {"1.1.9", 7011, new String[]{
            "Major stability release: decoy vault crash fix",
            "Launcher icon brick prevention",
            "Receive-side translation: premium gate bypass for non-Telegram engines",
            "Send-side original text persistence (dialogId+mid)",
            "In-flight translation lock (no duplicate sends)",
            "Grey stealth features parked for Safe milestone",
        }},
        {"1.1.2", 7004, new String[]{
            "Link safety inspector (anti-phishing URL check)",
            "Fake-crash unlock (duress protection)",
            "Cross-language search (NFKD transliteration)",
            "Private contact notes and tags",
            "Scrollable keyboard dismiss on chat scroll",
            "Adjustable sticker size slider",
        }},
        {"1.0.8", 7000, new String[]{
            "System emoji option",
            "Voice/video send confirmation",
            "Disable number rounding",
            "One-tap unblock all",
            "Interface settings page",
        }},
        {"1.0.5", 6997, new String[]{
            "Quick reply templates",
            "Message bookmarks",
            "Chat list compact mode and list options",
            "Multi-engine incoming message translation",
        }},
        {"1.0.0", 6992, new String[]{
            "Initial release: LuminaGram settings hub",
            "Hide tabs and Stories toggles",
            "In-app updater from R2",
            "10-language localization",
        }},
    };

    private UniversalRecyclerView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LuminaLocale.getString(R.string.LuminaChangelogTitle));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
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
        for (int i = 0; i < CHANGELOG.length; i++) {
            String version = (String) CHANGELOG[i][0];
            int code = (int) CHANGELOG[i][1];
            String[] changes = LuminaChangelogText.get(version, (String[]) CHANGELOG[i][2]);

            items.add(UItem.asHeader("v" + version + " (build " + code + ")"));
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < changes.length; j++) {
                sb.append("• ").append(changes[j]);
                if (j < changes.length - 1) sb.append("\n");
            }
            items.add(UItem.asShadow(sb.toString()));
        }
    }

    private void onClick(UItem item, View view, int position, float x, float y) {
        // No clickable items in changelog
    }

    /**
     * Mark the current version as seen. Called after showing the changelog.
     */
    public static void markCurrentVersionSeen() {
        LuminaConfig.putString("lastSeenChangelog", BuildVars.BUILD_VERSION_STRING);
    }

    /**
     * Returns true if the user has NOT seen the changelog for the current version.
     */
    public static boolean hasUnseenChangelog() {
        String lastSeen = LuminaConfig.getString("lastSeenChangelog", "");
        return !BuildVars.BUILD_VERSION_STRING.equals(lastSeen);
    }
}
