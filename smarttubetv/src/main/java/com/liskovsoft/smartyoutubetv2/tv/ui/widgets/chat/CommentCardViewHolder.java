package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.stfalcon.chatkit.messages.MessageHolders;

/**
 * UI Revamped: a comment as a card, with likes and replies on their own row.
 */
public class CommentCardViewHolder extends MessageHolders.BaseIncomingMessageViewHolder<ChatItemMessage> {
    private final TextView mHeader;
    private final TextView mText;
    private final View mFooter;
    private final View mLikes;
    private final ImageView mLikeIcon;
    private final TextView mLikeCount;
    private final View mReplies;
    private final TextView mReplyCount;

    public CommentCardViewHolder(View itemView, Object payload) {
        super(itemView, payload);
        mHeader = itemView.findViewById(R.id.comment_header);
        mText = itemView.findViewById(R.id.comment_text);
        mFooter = itemView.findViewById(R.id.comment_footer);
        mLikes = itemView.findViewById(R.id.comment_likes);
        mLikeIcon = itemView.findViewById(R.id.comment_like_icon);
        mLikeCount = itemView.findViewById(R.id.comment_like_count);
        mReplies = itemView.findViewById(R.id.comment_replies);
        mReplyCount = itemView.findViewById(R.id.comment_reply_count);
    }

    @Override
    public void onBind(ChatItemMessage message) {
        super.onBind(message); // avatar

        CommentItem comment = message.getCommentItem();

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) itemView.getLayoutParams();
        int side = itemView.getResources().getDimensionPixelSize(R.dimen.comment_card_margin);
        int indent = message.isReply() ? itemView.getResources().getDimensionPixelSize(R.dimen.comment_reply_indent) : 0;
        params.setMarginStart(side + indent);
        itemView.setLayoutParams(params);

        CharSequence header = comment.getAuthorName() != null ? comment.getAuthorName() : "";
        if (comment.getPublishedDate() != null) {
            header = TextUtils.concat(header, " " + Video.TERTIARY_TEXT_DELIM + " ", comment.getPublishedDate());
        }
        mHeader.setText(header);
        mText.setText(comment.getMessage());

        boolean hasLikes = comment.getLikeCount() != null || comment.isLiked();
        mLikes.setVisibility(hasLikes ? View.VISIBLE : View.GONE);
        mLikeIcon.setImageResource(comment.isLiked() ? R.drawable.player_thumb_up_on : R.drawable.lb_ic_thumb_up);
        mLikeCount.setText(comment.getLikeCount());

        boolean hasReplies = comment.getReplyCount() != null && !message.isReply();
        mReplies.setVisibility(hasReplies ? View.VISIBLE : View.GONE);
        mReplyCount.setText(comment.getReplyCount());

        mFooter.setVisibility(!message.hasMore() && (hasLikes || hasReplies) ? View.VISIBLE : View.GONE);
    }
}
