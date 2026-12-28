package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * An action for displaying chat/comments.
 */
public class ChatAction extends TwoStateAction {
    public ChatAction(Context context) {
        super(context, R.id.action_chat, R.drawable.action_chat);

        String[] labels = new String[2];
        // Note, labels denote the action taken when clicked
        labels[INDEX_OFF] = context.getString(R.string.open_chat);
        labels[INDEX_ON] = context.getString(R.string.open_chat);
        setLabels(labels);

        // UI Revamped: a white filled bubble marks chat on, instead of the highlight color.
        setDrawables(new Drawable[] {getDrawable(INDEX_OFF),
                ContextCompat.getDrawable(context, R.drawable.player_chat_on)});
        setIndex(INDEX_OFF);
    }
}
