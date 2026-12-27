package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;

public class ThumbsUpAction extends TwoStateAction {
    public ThumbsUpAction(Context context) {
        super(context, R.id.action_thumbs_up, R.drawable.lb_ic_thumb_up, false);

        String[] labels = new String[2];
        // Note, labels denote the action taken when clicked
        labels[INDEX_OFF] = context.getString(R.string.action_like);
        labels[INDEX_ON] = context.getString(R.string.action_like);
        setLabels(labels);

        // UI Revamped: a white filled thumb marks the "on" state of the outlined icon.
        BitmapDrawable onDrawable = (BitmapDrawable) ContextCompat.getDrawable(context, R.drawable.player_thumb_up_on);
        setDrawables(new Drawable[] {getDrawable(INDEX_OFF), onDrawable});
        setIndex(INDEX_OFF);
    }
}
