package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.common.app.models.playback.manager.PlayerUI;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * An action for displaying subscribe states.
 */
public class SubscribeAction extends TwoStateAction {
    private final Context mContext;

    public SubscribeAction(Context context) {
        super(context, R.id.action_subscribe, R.drawable.player_bell);
        mContext = context;

        String[] labels = new String[2];
        // Note, labels denote the action taken when clicked
        labels[INDEX_OFF] = context.getString(R.string.unsubscribed_from_channel);
        labels[INDEX_ON] = context.getString(R.string.subscribed_to_channel);
        setLabels(labels);

        setNotificationLevel(PlayerUI.NOTIFICATION_PERSONALIZED);
    }

    /**
     * UI Revamped: the bell shown while subscribed tells the notification setting.
     */
    public void setNotificationLevel(int level) {
        int bell = level == PlayerUI.NOTIFICATION_ALL ? R.drawable.player_bell_on_all
                : level == PlayerUI.NOTIFICATION_NONE ? R.drawable.player_bell_on_none : R.drawable.player_bell_on;
        int index = getIndex();
        setDrawables(new Drawable[] {getDrawable(INDEX_OFF), ContextCompat.getDrawable(mContext, bell)});
        setIndex(index);
    }
}
