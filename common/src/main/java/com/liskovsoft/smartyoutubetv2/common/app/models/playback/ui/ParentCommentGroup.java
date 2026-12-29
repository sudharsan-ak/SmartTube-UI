package com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui;

import com.liskovsoft.mediaserviceinterfaces.data.CommentGroup;
import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;

import java.util.Collections;
import java.util.List;

/**
 * UI Revamped: the comment being replied to, shown above its replies.
 */
public class ParentCommentGroup implements CommentGroup {
    private final CommentItem mParent;

    public ParentCommentGroup(CommentItem parent) {
        mParent = parent;
    }

    @Override
    public List<CommentItem> getComments() {
        return Collections.singletonList(mParent);
    }

    @Override
    public String getNextCommentsKey() {
        return null;
    }
}
