package com.urlshortener.controller;

import com.urlshortener.dto.DailyClickStats;
import com.urlshortener.service.ClickEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final ClickEventService clickEventService;

    /**
     * Get the total number of recorded clicks.
     * <p>
     * - When linkId is provided, returns total clicks for that link only.
     * - When linkId is omitted, returns total clicks across all links.
     *
     * @param linkId optional link ID to filter the total by link
     * @return JSON body with a single key: { "totalClicks": number }
     */
    @GetMapping("/clicks/total")
    public ResponseEntity<Map<String, Long>> getTotalClicks(@RequestParam(required = false) Integer linkId) {
        long count;
        if (linkId != null) {
            count = clickEventService.getClickCount(linkId);
        } else {
            count = clickEventService.getTotalClickCount();
        }
        return ResponseEntity.ok(Map.of("totalClicks", count));
    }

    /**
     * Get daily click statistics (UTC) as a list of day/count pairs.
     * <p>
     * - When linkId is provided, returns daily counts for that link only.
     * - When linkId is omitted, returns daily counts across all links.
     *
     * @param linkId optional link ID to filter the daily stats by link
     * @return list of DailyClickStats records (date, count) ordered by date descending
     */
    @GetMapping("/clicks/daily")
    public ResponseEntity<List<DailyClickStats>> getDailyClicks(@RequestParam(required = false) Integer linkId) {
        List<DailyClickStats> stats = clickEventService.getDailyClickStats(linkId);
        return ResponseEntity.ok(stats);
    }
}
