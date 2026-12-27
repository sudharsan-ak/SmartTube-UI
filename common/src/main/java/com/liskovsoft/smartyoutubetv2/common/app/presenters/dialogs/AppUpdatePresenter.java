package com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import com.liskovsoft.appupdatechecker2.AppUpdateChecker;
import com.liskovsoft.appupdatechecker2.AppUpdateCheckerListener;
import com.liskovsoft.sharedutils.helpers.MessageHelpers;
import com.liskovsoft.sharedutils.okhttp.OkHttpManager;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.errors.ErrorFragmentData;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.base.BasePresenter;
import com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData;
import com.liskovsoft.smartyoutubetv2.common.utils.LoadingManager;
import com.liskovsoft.smartyoutubetv2.common.utils.Utils;

import okhttp3.Response;

import java.util.ArrayList;
import java.util.List;

public class AppUpdatePresenter extends BasePresenter<Void> implements AppUpdateCheckerListener {
    @SuppressLint("StaticFieldLeak")
    private static AppUpdatePresenter sInstance;
    private final AppUpdateChecker mUpdateChecker;
    private final AppDialogPresenter mSettingsPresenter;
    private final String[] mUpdateManifestUrls;
    private boolean mIsForceCheck;
    private boolean mIsTestCheck;
    // UI Revamped: check at launch at most once a day. The time is stored only after an "up to date"
    // answer, so a pending update is offered again on every launch.
    private static final String REVAMP_PREFS = "revamp_update";
    private static final String LAST_UP_TO_DATE_MS = "last_up_to_date_ms";
    private static final long LAUNCH_CHECK_INTERVAL_MS = 24 * 60 * 60 * 1_000L;

    public AppUpdatePresenter(Context context) {
        super(context);
        mUpdateChecker = new AppUpdateChecker(context, this);
        mSettingsPresenter = AppDialogPresenter.instance(context);
        mUpdateManifestUrls = context.getResources().getStringArray(R.array.update_urls);
    }

    public static AppUpdatePresenter instance(Context context) {
        if (sInstance == null) {
            sInstance = new AppUpdatePresenter(context);
        }

        sInstance.setContext(context);

        return sInstance;
    }

    public static void unhold() {
        sInstance = null;
    }

    /** UI Revamped: offers the newest untested build. Only run by hand. */
    public void startTestCheck() {
        Context context = getContext();
        String url = context.getResources().getStringArray(R.array.test_update_urls)[0];

        LoadingManager.showLoading(context, true);

        // The feed only exists after a test build was published, so look for it before calling the updater.
        new Thread(() -> {
            int code = 0;
            String error = null;

            try (Response response = OkHttpManager.instance().doGetRequest(url)) {
                code = response.code();
            } catch (RuntimeException e) {
                error = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            }

            int resultCode = code;
            String resultError = error;
            new Handler(Looper.getMainLooper()).post(() -> onTestFeedResult(context, resultCode, resultError));
        }).start();
    }

    private void onTestFeedResult(Context context, int code, String error) {
        if (code == 200) {
            mIsForceCheck = true;
            mIsTestCheck = true;
            mUpdateChecker.forceCheckForUpdates(context.getResources().getStringArray(R.array.test_update_urls));
            return;
        }

        LoadingManager.showLoading(context, false);

        if (code == 404) {
            MessageHelpers.showMessage(context, R.string.test_build_not_found);
        } else {
            MessageHelpers.showMessage(context, String.format("%s: %s", context.getString(R.string.update_error),
                    error != null ? error : "HTTP " + code));
        }
    }

    public void start(boolean forceCheck) {
        mIsForceCheck = forceCheck;
        mIsTestCheck = false;

        if (forceCheck) {
            LoadingManager.showLoading(getContext(), true);
            mUpdateChecker.forceCheckForUpdates(mUpdateManifestUrls);
        } else if (isLaunchCheckDue()) {
            mUpdateChecker.checkForUpdates(mUpdateManifestUrls);
        }
    }

    @Override
    public void onUpdateFound(String versionName, List<String> changelog, String apkPath) {
        if (mIsForceCheck) {
            LoadingManager.showLoading(getContext(), false);
            showUpdateDialog(versionName, changelog, apkPath);
        } else if (GeneralData.instance(getContext()).isOldUpdateNotificationsEnabled()) {
            showUpdateDialog(versionName, changelog, apkPath);
        } else {
            pinUpdateSection(versionName, changelog, apkPath);
        }
    }

    private boolean isLaunchCheckDue() {
        long elapsed = System.currentTimeMillis() - getRevampPrefs().getLong(LAST_UP_TO_DATE_MS, 0);
        return elapsed < 0 || elapsed >= LAUNCH_CHECK_INTERVAL_MS;
    }

    private SharedPreferences getRevampPrefs() {
        return getContext().getSharedPreferences(REVAMP_PREFS, Context.MODE_PRIVATE);
    }

    @Override
    public void onUpdateError(Exception error) {
        if (getContext() != null && !mIsTestCheck && AppUpdateCheckerListener.LATEST_VERSION.equals(error.getMessage())) {
            getRevampPrefs().edit().putLong(LAST_UP_TO_DATE_MS, System.currentTimeMillis()).apply();
        }

        if (mIsForceCheck) {
            LoadingManager.showLoading(getContext(), false);

            if (mIsTestCheck) { // also covers a feed that doesn't exist yet
                MessageHelpers.showMessage(getContext(), R.string.test_build_not_found);
            } else if (AppUpdateCheckerListener.LATEST_VERSION.equals(error.getMessage())) {
                MessageHelpers.showMessage(getContext(), R.string.update_not_found);
            } else {
                MessageHelpers.showMessage(getContext(), String.format("%s: %s", getContext().getString(R.string.update_error),
                        error.getCause() != null ? error.getCause().getMessage() : error.getMessage()));
            }
        }

        onFinish();
    }

    private void showUpdateDialog(String versionName, List<String> changelog, String apkPath) {
        // Don't show update dialog if the player opened or the app is collapsed
        if (getContext() == null || getViewManager().isPlayerInForeground() || !Utils.isAppInForegroundFixed()) {
            return;
        }

        mSettingsPresenter.appendSingleButton(
                UiOptionItem.from(getContext().getString(R.string.install_update), optionItem -> {
                    GeneralData.instance(getContext()).setChangelog(changelog);
                    mUpdateChecker.installUpdate();
                }, false));
        mSettingsPresenter.appendStringsCategory(getContext().getString(R.string.update_changelog), createChangelogOptions(changelog));
        //mSettingsPresenter.appendSingleSwitch(UiOptionItem.from(getContext().getString(R.string.show_again), optionItem -> {
        //    mUpdateChecker.enableUpdateCheck(optionItem.isSelected());
        //}, mUpdateChecker.isUpdateCheckEnabled()));

        //mSettingsPresenter.setOnFinish(getOnFinish());
        mSettingsPresenter.showDialog(String.format("%s %s", getContext().getString(R.string.app_name), versionName), AppUpdatePresenter::unhold);
    }

    private void pinUpdateSection(String versionName, List<String> changelog, String apkPath) {
        // Don't show update dialog if the player opened or the app is collapsed
        if (getContext() == null) {
            return;
        }

        BrowsePresenter.instance(getContext()).pinItem(getContext().getString(R.string.update_found), R.drawable.action_info, new ErrorFragmentData() {
            @Override
            public void onAction() {
                GeneralData.instance(getContext()).setChangelog(changelog);
                mUpdateChecker.installUpdate();
            }

            @Override
            public String getMessage() {
                return String.format("%s %s", getContext().getString(R.string.app_name), versionName) + " " +
                        getContext().getString(R.string.update_changelog) + ":\n" +
                        createChangelog(changelog);
            }

            @Override
            public String getActionText() {
                return getContext().getString(R.string.install_update);
            }
        });
    }

    private List<OptionItem> createChangelogOptions(List<String> changelog) {
        List<OptionItem> options = new ArrayList<>();

        for (String change : changelog) {
            options.add(UiOptionItem.from(change));
        }

        return options;
    }

    private String createChangelog(List<String> changelog) {
        StringBuilder builder = new StringBuilder();

        int maxLines = 30;
        int lineNum = 0;

        for (String change : changelog) {
            if (lineNum > maxLines) {
                break;
            }

            builder.append("- ");
            builder.append(change);
            builder.append("\n");

            lineNum++;
        }

        return builder.toString();
    }
}
