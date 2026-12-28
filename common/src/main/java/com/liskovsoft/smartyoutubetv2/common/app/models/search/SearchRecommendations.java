package com.liskovsoft.smartyoutubetv2.common.app.models.search;

import com.liskovsoft.mediaserviceinterfaces.ContentService;
import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.mediaserviceinterfaces.data.MediaItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import io.reactivex.Observable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * UI Revamped: videos for the empty search screen. Mixes results of the latest searches with
 * Home (signed in) or Trending (signed out).
 */
public class SearchRecommendations {
    private static final int RECENT_SEARCHES = 3;
    private static final int VIDEOS_PER_SEARCH = 6;
    private static final int MAX_VIDEOS = 24;

    public static Observable<List<Video>> load(ContentService service, boolean signed, boolean useHistory) {
        Observable<List<String>> history = useHistory ?
                service.getSearchTagsObserve("").take(1).onErrorReturnItem(new ArrayList<>()).defaultIfEmpty(new ArrayList<>()) :
                Observable.just(new ArrayList<>());

        // Every search moves its term to the top of the history. Running them one at a time,
        // oldest first, leaves the history in the order it was.
        Observable<List<Video>> searched = history
                .concatMap(tags -> Observable.fromIterable(oldestFirst(tags))
                        .concatMap(tag -> firstVideos(service.getSearchObserve(tag), VIDEOS_PER_SEARCH)))
                .toList()
                .map(lists -> {
                    Collections.reverse(lists); // newest search goes first in the row
                    return interleave(lists);
                })
                .toObservable();

        Observable<List<Video>> feed = firstVideos(signed ? service.getHomeObserve() : service.getTrendingObserve(), MAX_VIDEOS);

        return Observable.zip(searched, feed, SearchRecommendations::mix);
    }

    private static List<String> oldestFirst(List<String> tags) {
        List<String> recent = new ArrayList<>(tags.subList(0, Math.min(RECENT_SEARCHES, tags.size())));
        Collections.reverse(recent);
        return recent;
    }

    /** First batch of regular videos. A failed source counts as empty. */
    private static Observable<List<Video>> firstVideos(Observable<List<MediaGroup>> source, int limit) {
        return source
                .take(1)
                .map(groups -> toVideos(groups, limit))
                .onErrorReturnItem(new ArrayList<>())
                .defaultIfEmpty(new ArrayList<>());
    }

    private static List<Video> toVideos(List<MediaGroup> groups, int limit) {
        List<Video> result = new ArrayList<>();

        for (MediaGroup group : groups) {
            if (group == null || group.getMediaItems() == null) {
                continue;
            }

            for (MediaItem item : group.getMediaItems()) {
                Video video = Video.from(item);

                if (video != null && video.videoId != null && !video.isShorts) {
                    result.add(video);
                }

                if (result.size() >= limit) {
                    return result;
                }
            }
        }

        return result;
    }

    /** One video from each search in turn. */
    private static List<Video> interleave(List<List<Video>> lists) {
        List<Video> result = new ArrayList<>();

        for (int i = 0; i < VIDEOS_PER_SEARCH; i++) {
            for (List<Video> list : lists) {
                if (i < list.size()) {
                    result.add(list.get(i));
                }
            }
        }

        return result;
    }

    /** Two searched videos, then one from the feed, without repeats. */
    private static List<Video> mix(List<Video> searched, List<Video> feed) {
        Map<String, Video> result = new LinkedHashMap<>();
        int s = 0;
        int f = 0;

        while (result.size() < MAX_VIDEOS && (s < searched.size() || f < feed.size())) {
            for (int i = 0; i < 2 && s < searched.size(); i++, s++) {
                result.put(searched.get(s).videoId, searched.get(s));
            }

            if (f < feed.size()) {
                result.put(feed.get(f).videoId, feed.get(f));
                f++;
            }
        }

        return new ArrayList<>(result.values());
    }
}
