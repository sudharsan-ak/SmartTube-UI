package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnLayoutChangeListener;
import android.view.ViewGroup;
import android.view.ViewGroup.MarginLayoutParams;
import androidx.leanback.app.HeadersSupportFragment;
import androidx.leanback.widget.ItemBridgeAdapter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;
import androidx.leanback.widget.VerticalGridView;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.helpers.KeyHelpers;
import com.liskovsoft.smartyoutubetv2.tv.R;

public class ExtendedHeadersSupportFragment extends HeadersSupportFragment {
    public interface OnHeaderLongPressedListener {
        /**
         * Called when a header item has been long pressed.
         *
         * @param viewHolder Row ViewHolder object corresponding to the selected Header.
         * @param row Row object corresponding to the selected Header.
         */
        void onHeaderLongPressed(RowHeaderPresenter.ViewHolder viewHolder, Row row);
    }

    private OnHeaderLongPressedListener mOnHeaderLongPressedListener;
    private View mBackdrop;

    public ExtendedHeadersSupportFragment() {
        Helpers.setField(this, "mAdapterListener", mCustomAdapterListener);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Glass layer on top, so the theme's sidebar color (set by Leanback) stays in charge.
        if (view instanceof ViewGroup) {
            View glass = new View(view.getContext());
            glass.setBackgroundResource(R.drawable.headers_glass_panel);
            ((ViewGroup) view).addView(glass, new ViewGroup.LayoutParams(
                    getResources().getDimensionPixelSize(R.dimen.lb_browse_headers_width), ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    /**
     * Keep the list in place: it starts where Leanback puts the first item and scrolls
     * only when the items don't fit on screen.
     */
    @Override
    public void setAlignment(int windowAlignOffsetTop) {
        // A little more room under the search button
        windowAlignOffsetTop += getResources().getDimensionPixelSize(R.dimen.headers_top_shift);
        // The list starts just above its first item: room for the highlight and for the fade
        int headroom = getResources().getDimensionPixelSize(R.dimen.headers_top_headroom);

        super.setAlignment(headroom);

        VerticalGridView list = getVerticalGridView();

        if (list != null) {
            MarginLayoutParams params = (MarginLayoutParams) list.getLayoutParams();
            params.topMargin = windowAlignOffsetTop - headroom;
            list.setLayoutParams(params);
            list.setPaddingRelative(getResources().getDimensionPixelSize(R.dimen.sidebar_padding_start),
                    headroom, list.getPaddingEnd(), 0);
            list.setWindowAlignment(VerticalGridView.WINDOW_ALIGN_BOTH_EDGE);

            // Items scrolled upwards fade out instead of being sliced
            list.setClipToPadding(false);
            list.setVerticalFadingEdgeEnabled(true);
            list.setFadingEdgeLength(headroom * 2);

            // The list's background no longer reaches the top, so paint the same color behind it
            if (getView() instanceof ViewGroup && list.getBackground() instanceof ColorDrawable) {
                paintBehindList((ViewGroup) getView(), ((ColorDrawable) list.getBackground()).getColor());
            }
        }
    }

    /** Same width as the list, so no strip of color shows beside it. */
    private void paintBehindList(ViewGroup root, int color) {
        if (mBackdrop == null || mBackdrop.getParent() != root) {
            mBackdrop = new View(root.getContext());
            root.addView(mBackdrop, 0, new ViewGroup.LayoutParams(
                    getResources().getDimensionPixelSize(R.dimen.lb_browse_headers_width), ViewGroup.LayoutParams.MATCH_PARENT));
        }

        mBackdrop.setBackgroundColor(color);
    }

    public void setOnHeaderLongPressedListener(OnHeaderLongPressedListener listener) {
        mOnHeaderLongPressedListener = listener;
    }

    private final ItemBridgeAdapter.AdapterListener mCustomAdapterListener =
            new ItemBridgeAdapter.AdapterListener() {
                @Override
                public void onCreate(final ItemBridgeAdapter.ViewHolder viewHolder) {
                    ItemBridgeAdapter.Wrapper wrapper = (ItemBridgeAdapter.Wrapper) Helpers.getField(ExtendedHeadersSupportFragment.this, "mWrapper");
                    OnLayoutChangeListener layoutChangeListener = (OnLayoutChangeListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "sLayoutChangeListener");

                    View headerView = viewHolder.getViewHolder().view;
                    headerView.setOnClickListener(v -> {
                        OnHeaderClickedListener onHeaderClickedListener =
                                (OnHeaderClickedListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "mOnHeaderClickedListener");
                        if (onHeaderClickedListener != null) {
                            onHeaderClickedListener.onHeaderClicked(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                        }
                    });

                    // NEW CODE
                    headerView.setOnLongClickListener(v -> {
                        if (mOnHeaderLongPressedListener != null) {
                            mOnHeaderLongPressedListener.onHeaderLongPressed(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                            return true; // don't provoke single click event
                        }

                        return false; // work as usual
                    });

                    // NEW CODE
                    headerView.setOnKeyListener((v, keyCode, event) -> {
                        if (mOnHeaderLongPressedListener != null) {
                            if (KeyHelpers.isMenuKey(keyCode)) {
                                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                                    mOnHeaderLongPressedListener.onHeaderLongPressed(
                                            (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                            (Row) viewHolder.getItem());
                                }
                            }
                        }

                        return false; // enable navigation events
                    });

                    if (wrapper != null) {
                        viewHolder.itemView.addOnLayoutChangeListener(layoutChangeListener);
                    } else {
                        headerView.addOnLayoutChangeListener(layoutChangeListener);
                    }
                }

            };
}
