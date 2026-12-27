package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * An action for displaying a CC (Closed Captioning) icon.
 */
public class ClosedCaptioningAction extends TwoStateAction {
    public ClosedCaptioningAction(Context context) {
        super(context, R.id.lb_control_closed_captioning, R.drawable.lb_ic_cc);

        String[] labels = new String[2];
        // Note, labels denote the action taken when clicked
        labels[INDEX_OFF] = context.getString(R.string.lb_playback_controls_closed_captioning_enable);
        labels[INDEX_ON] = context.getString(R.string.lb_playback_controls_closed_captioning_disable);
        setLabels(labels);

        // UI Revamped: a white filled box marks captions on, instead of the highlight color.
        setDrawables(new Drawable[] {getDrawable(INDEX_OFF),
                ContextCompat.getDrawable(context, R.drawable.player_cc_on)});
        setIndex(INDEX_OFF);
    }
}
