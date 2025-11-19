package com.urlshortener.service;

import com.urlshortener.dto.DailyClickStats;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.Link;
import com.urlshortener.repository.ClickEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Application service responsible for recording and querying click events.
 * <p>
 * What it does:
 * - Records a click against a specific {@link Link}, including the user agent and timestamp.
 * - Provides simple aggregation helpers: total clicks, clicks per link, and daily stats.
 * <p>
 * Time handling:
 * - Uses an injected {@link Clock} to obtain the current time when recording clicks (production code).
 * - Also exposes an overload that accepts an explicit {@link OffsetDateTime} so tests and import jobs
 * can provide historical timestamps.
 * - The daily stats returned by {@link #getDailyClickStats(Integer)} are grouped by UTC day in the repository layer.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ClickEventService {
    private final ClickEventRepository clickEventRepository;
    private final Clock clock;

    /**
     * Record a click event with the current timestamp from the injected clock.
     * This is the primary method used by controllers in production.
     *
     * @param link      the link that was clicked (must be a persisted entity with a valid ID)
     * @param userAgent the user agent string from the incoming request header; may be null/empty
     */
    public void recordClick(Link link, String userAgent) {
        recordClick(link, userAgent, OffsetDateTime.now(clock));
    }

    /**
     * Record a click event with an explicit timestamp.
     * Useful for tests, replays, and importing historical data.
     *
     * @param link      the link that was clicked (must be a persisted entity with a valid ID)
     * @param userAgent the user agent string from the incoming request; may be null/empty
     * @param clickedAt the exact timestamp to associate with the click (stored as timestamptz)
     */
    public void recordClick(Link link, String userAgent, OffsetDateTime clickedAt) {
        ClickEvent clickEvent = new ClickEvent();
        clickEvent.setLink(link);
        clickEvent.setUserAgent(userAgent);
        clickEvent.setClickedAt(clickedAt);
        clickEventRepository.save(clickEvent);
    }

    /**
     * Count clicks for a specific link.
     *
     * @param linkId the database ID of the link
     * @return total number of recorded clicks for that link
     */
    public long getClickCount(Integer linkId) {
        return clickEventRepository.countByLinkId(linkId);
    }

    /**
     * Count all clicks across all links.
     *
     * @return total number of recorded clicks in the system
     */
    public long getTotalClickCount() {
        return clickEventRepository.count();
    }

    /**
     * Get daily click statistics grouped by UTC day.
     * If a linkId is provided, results are filtered to that link; otherwise they cover all links.
     * The returned list is ordered by day in descending order (most recent first).
     *
     * @param linkId optional link ID to filter stats by a single link; pass null for all links
     * @return list of day/count pairs (UTC day and number of clicks)
     */
    public List<DailyClickStats> getDailyClickStats(Integer linkId) {
        var rows = (linkId != null)
                ? clickEventRepository.findDailyCountsForLink(linkId)
                : clickEventRepository.findDailyCountsAll();
        return rows.stream()
                .map(r -> new DailyClickStats(r.getDay(), r.getCount()))
                .toList();
    }
}
