package com.liskovsoft.smartyoutubetv2.tv.ui.dialogs.other;

import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.DialogPreference;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.liskovsoft.mediaserviceinterfaces.data.CommentGroup;
import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.CommentsReceiver;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.CommentsReceiver.Backup;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.CommentsReceiver.Callback;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.ParentCommentGroup;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerTweaksData;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.preference.LeanbackPreferenceDialogFragment;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat.ChatItemMessage;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat.CommentCardViewHolder;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;
import com.stfalcon.chatkit.commons.models.IMessage;
import com.stfalcon.chatkit.messages.MessageHolders;
import com.stfalcon.chatkit.messages.MessagesList;
import com.stfalcon.chatkit.messages.MessagesListAdapter;

import java.util.List;

public class CommentsPreferenceDialogFragment extends LeanbackPreferenceDialogFragment {
    private static final String SENDER_ID = CommentsPreferenceDialogFragment.class.getSimpleName();
    private boolean mIsTransparent;
    private CommentsReceiver mCommentsReceiver;
    private CharSequence mDialogTitle;
    private CommentGroup mCurrentGroup;
    private List<ChatItemMessage> mBackupMessages;
    private ChatItemMessage mFocusedMessage;
    private boolean mIsReplies;

    private static class CommentsBackup implements Backup {
        public CommentsBackup(List<ChatItemMessage> backupMessages, ChatItemMessage focusedMessage, CommentGroup currentGroup) {
            this.backupMessages = backupMessages;
            this.focusedMessage = focusedMessage;
            this.currentGroup = currentGroup;
        }

        public final List<ChatItemMessage> backupMessages;
        public final ChatItemMessage focusedMessage;
        public final CommentGroup currentGroup;
    }

    public static CommentsPreferenceDialogFragment newInstance(CommentsReceiver commentsReceiver, String key) {
        final Bundle args = new Bundle(1);
        args.putString(ARG_KEY, key);

        final CommentsPreferenceDialogFragment
                fragment = new CommentsPreferenceDialogFragment();
        fragment.setArguments(args);
        fragment.mCommentsReceiver = commentsReceiver;

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            final DialogPreference preference = getPreference();
            mDialogTitle = preference.getDialogTitle();
        }
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        final View view = inflater.inflate(R.layout.chat_preference_fragment, container,
                false);

        final CharSequence title = mDialogTitle;
        if (!TextUtils.isEmpty(title)) {
            final TextView titleView = (TextView) view.findViewById(R.id.decor_title);
            titleView.setText(title);
        }

        if (mCommentsReceiver == null) {
            return view;
        }

        floatPanel(view);

        MessageHolders holders = new MessageHolders()
                .setIncomingTextConfig(CommentCardViewHolder.class, R.layout.comment_card);
        MessagesList messagesList = (MessagesList) view.findViewById(R.id.messagesList);
        MessagesListAdapter<ChatItemMessage> adapter = new MessagesListAdapter<>(SENDER_ID, holders, (imageView, url, payload) ->
                Glide.with(view.getContext())
                    .load(url)
                    .apply(ViewUtil.glideOptions())
                    .circleCrop() // resize image
                    .into(imageView));
        adapter.setLoadMoreListener((page, totalItemsCount) -> mCommentsReceiver.onLoadMore(mCurrentGroup));
        adapter.setOnMessageViewClickListener((v, message) -> mCommentsReceiver.onCommentClicked(message.getCommentItem()));
        adapter.setOnMessageViewLongClickListener((v, message) -> mCommentsReceiver.onCommentLongClicked(message.getCommentItem()));
        adapter.setOnMessageViewFocusListener((view1, message) -> mFocusedMessage = message);
        messagesList.setAdapter(adapter);
        keepFocus(messagesList, adapter);
        messagesList.requestFocus(); // hold focus even when there's no messages
        adapter.enableStackFromEnd(true);
        adapter.setLoadingMessage(mCommentsReceiver.getLoadingMessage());

        mCommentsReceiver.setCallback(new Callback() {
            @Override
            public void onCommentGroup(CommentGroup commentGroup) {
                if (commentGroup == null || commentGroup.getComments() == null) {
                    adapter.setLoadingMessage(mCommentsReceiver.getErrorMessage());
                    return;
                }

                if (commentGroup instanceof ParentCommentGroup) {
                    mIsReplies = true;
                }
                boolean isReply = mIsReplies && !(commentGroup instanceof ParentCommentGroup);

                for (CommentItem commentItem : commentGroup.getComments()) {
                    if (ChatItemMessage.shouldSplit(commentItem)) {
                        List<ChatItemMessage> split = ChatItemMessage.fromSplit(view.getContext(), commentItem);
                        for (ChatItemMessage splitItem : split) {
                            splitItem.setReply(isReply);
                            appendMessage(adapter, splitItem);
                        }
                    } else {
                        ChatItemMessage message = ChatItemMessage.from(view.getContext(), commentItem);
                        message.setReply(isReply);
                        appendMessage(adapter, message);
                    }
                }
                if (adapter.getMessagesCount() == 0) { // No comments under the video
                    adapter.setLoadingMessage(mCommentsReceiver.getErrorMessage());
                }
                if (mCurrentGroup == null || mCurrentGroup.getNextCommentsKey() == null) {
                    adapter.scrollToTop();
                }
                mCurrentGroup = commentGroup;

                // Fix small replies list that can be continued (Show more replies link).
                // On the such list 'onLoadMore' isn't called.
                if (adapter.getItemCount() <= 10 && mCurrentGroup.getNextCommentsKey() != null) {
                    mCommentsReceiver.onLoadMore(mCurrentGroup);
                }
            }

            @Override
            public void onBackup(Backup backup) {
                mBackupMessages = ((CommentsBackup) backup).backupMessages;
                mFocusedMessage = ((CommentsBackup) backup).focusedMessage;
                mCurrentGroup = ((CommentsBackup) backup).currentGroup;
                adapter.addToEnd(mBackupMessages, false);
                adapter.setFocusedMessage(mFocusedMessage);
                if (adapter.getMessagesCount() == 0) { // No comments under the video
                    adapter.setLoadingMessage(mCommentsReceiver.getErrorMessage());
                }
                adapter.scrollToPosition(adapter.getMessagePosition(mFocusedMessage));
            }

            @Override
            public void onSync(CommentItem commentItem) {
                syncMessage(adapter, ChatItemMessage.from(view.getContext(), commentItem));
            }
        });

        if (mBackupMessages == null) {
            mCommentsReceiver.onStart();
        } else {
            adapter.addToEnd(mBackupMessages, false);
            adapter.setFocusedMessage(mFocusedMessage);
        }

        if (mIsTransparent) {
            // Enable transparent shadow outline on parent (R.id.settings_preference_fragment_container)
            ViewUtil.enableTransparentDialog(getActivity(), getParentFragment().getView());
            // Enable transparency on child fragment itself (isn't attached to parent yet)
            ViewUtil.enableTransparentDialog(getActivity(), view);
        }

        if (PlayerTweaksData.instance(getActivity()).isCommentsPlacedLeft()) {
            ViewUtil.enableLeftDialog(getActivity(), container);
        }

        return view;
    }

    /**
     * UI Revamped: the comments float over the video as a rounded panel.
     */
    private void floatPanel(View view) {
        int margin = getResources().getDimensionPixelSize(R.dimen.comment_panel_margin);
        ViewGroup.LayoutParams params = view.getLayoutParams();

        if (params instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) params).setMargins(margin, margin, margin, margin);
        }

        view.setBackgroundResource(R.drawable.comments_panel_glass);
        if (Build.VERSION.SDK_INT >= 21) {
            view.setClipToOutline(true);
        }

        View title = view.findViewById(R.id.decor_title_container);
        if (title != null) {
            title.setBackground(null);
            ((FrameLayout) title).setForeground(null);
        }

        View titleText = view.findViewById(R.id.decor_title);
        if (titleText != null && titleText.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) titleText.getLayoutParams()).topMargin =
                    getResources().getDimensionPixelSize(R.dimen.comment_header_margin_top);
            // The library height is much taller than the text, which leaves empty space around it
            titleText.getLayoutParams().height = getResources().getDimensionPixelSize(R.dimen.comment_header_height);
        }

        // The surrounding container would fill the margin
        View parent = getParentFragment() != null ? getParentFragment().getView() : null;
        View container = parent != null ? parent.findViewById(R.id.settings_preference_fragment_container) : null;
        if (container != null && Build.VERSION.SDK_INT >= 21) {
            container.setBackground(null);
            container.setElevation(0);
        }
    }

    /**
     * UI Revamped: the list can drop the focused card while scrolling or loading more, which leaves nothing
     * highlighted. Put the highlight back on that comment, or on the last one fully on screen.
     */
    private void keepFocus(MessagesList list, MessagesListAdapter<ChatItemMessage> adapter) {
        Runnable restore = () -> restoreFocus(list, adapter);

        list.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(@NonNull View child) {
                list.post(restore);
            }

            @Override
            public void onChildViewDetachedFromWindow(@NonNull View child) {
                list.post(restore);
            }
        });
        list.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    list.post(restore);
                }
            }
        });
    }

    private void restoreFocus(MessagesList list, MessagesListAdapter<ChatItemMessage> adapter) {
        View focused = list.getRootView().findFocus();

        // Nothing to do while a card (or anything else outside the list) has the focus
        if (!list.hasWindowFocus() || (focused != null && focused != list)) {
            return;
        }

        if (mFocusedMessage != null) {
            RecyclerView.ViewHolder holder = list.findViewHolderForAdapterPosition(adapter.getMessagePosition(mFocusedMessage));

            if (holder != null && holder.itemView.isFocusable() && holder.itemView.getBottom() > 0
                    && holder.itemView.getTop() < list.getHeight()) {
                holder.itemView.requestFocus();
                return;
            }
        }

        View target = null;

        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);

            if (child.isFocusable() && child.getTop() >= 0 && child.getBottom() <= list.getHeight()
                    && (target == null || child.getBottom() > target.getBottom())) {
                target = child;
            }
        }

        if (target != null) {
            target.requestFocus();
        }
    }

    private void appendMessage(MessagesListAdapter<ChatItemMessage> adapter, ChatItemMessage message) {
        adapter.addToStart(message, false);

        if (mFocusedMessage == null && IMessage.checkMessage(message)) {
            mFocusedMessage = message;
            adapter.setFocusedMessage(message);
        }
    }

    private void syncMessage(MessagesListAdapter<ChatItemMessage> adapter, ChatItemMessage message) {
        for (ChatItemMessage old : adapter.getMessages()) {
            if (Helpers.equals(old.getId(), message.getId())) {
                message.copyCardState(old);
                break;
            }
        }

        adapter.update(message);

        if ((mFocusedMessage == null || Helpers.equals(mFocusedMessage.getId(), message.getId())) && IMessage.checkMessage(message)) {
            mFocusedMessage = message;
            adapter.setFocusedMessage(message);
        }
    }

    public void enableTransparent(boolean enable) {
        mIsTransparent = enable;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        backupMessages();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mCommentsReceiver != null && mFocusedMessage != null) {
            mCommentsReceiver.onFinish(new CommentsBackup(mBackupMessages, mFocusedMessage, mCurrentGroup));
        }
    }

    private void backupMessages() {
        MessagesList messagesList = getView().findViewById(R.id.messagesList);

        MessagesListAdapter<ChatItemMessage> adapter = (MessagesListAdapter<ChatItemMessage>) messagesList.getAdapter();

        mBackupMessages = adapter != null ? adapter.getMessages() : null;
    }
}
