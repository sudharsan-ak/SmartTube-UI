package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.ObjectAdapter;
import androidx.leanback.widget.PageRow;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.browse.SectionHeaderItem;

/**
 * View-only strip of section icons, shown while the sidebar is collapsed.<br/>
 * Each icon sits at the height of its row in the open sidebar.<br/>
 * Never takes focus, so remote navigation is the same as without it.
 */
public class IconRailView extends FrameLayout {
    public IconRailView(Context context) {
        super(context);

        setFocusable(false);
        setFocusableInTouchMode(false);
        setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        setBackgroundResource(R.drawable.icon_rail_bg);
    }

    /**
     * @param frame common parent of the strip and the sidebar list
     * @param headers list of the open sidebar, laid out even while off screen
     */
    public void update(ViewGroup frame, RecyclerView headers, ObjectAdapter sections, int selectedPosition) {
        removeAllViews();

        int size = getResources().getDimensionPixelSize(R.dimen.icon_rail_item_size);
        int padding = getResources().getDimensionPixelSize(R.dimen.icon_rail_item_padding);
        int railTop = ((MarginLayoutParams) getLayoutParams()).topMargin;
        Rect bounds = new Rect();

        for (int i = 0; i < headers.getChildCount(); i++) {
            View row = headers.getChildAt(i);
            int position = headers.getChildAdapterPosition(row);

            if (position < 0 || position >= sections.size()) {
                continue;
            }

            View anchor = row.findViewById(R.id.header_icon);

            if (anchor == null) {
                anchor = row;
            }

            bounds.set(0, 0, anchor.getWidth(), anchor.getHeight());
            frame.offsetDescendantRectToMyCoords(anchor, bounds);
            int top = bounds.centerY() - size / 2 - railTop;

            if (top < 0) {
                continue; // scrolled under the title bar
            }

            ImageView icon = new ImageView(getContext());
            icon.setPadding(padding, padding, padding, padding);
            bindIcon(icon, (SectionHeaderItem) ((PageRow) sections.get(position)).getHeaderItem());

            if (position == selectedPosition) {
                icon.setBackgroundResource(R.drawable.header_glass_pill);
            } else {
                icon.setAlpha(0.5f);
            }

            LayoutParams params = new LayoutParams(size, size, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            params.topMargin = top;
            addView(icon, params);
        }
    }

    private void bindIcon(ImageView icon, SectionHeaderItem header) {
        Drawable fallback = ContextCompat.getDrawable(getContext(), R.color.lb_grey);

        if (header.getIconUrl() != null) {
            Glide.with(getContext())
                    .load(header.getIconUrl())
                    .apply(ViewUtil.glideOptions().error(fallback))
                    .into(icon);
        } else {
            icon.setImageDrawable(header.getResId() > 0 ? ContextCompat.getDrawable(getContext(), header.getResId()) : fallback);
        }
    }
}
