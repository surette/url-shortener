package com.urlshortener.service;

import com.urlshortener.config.TestContainersConfig;
import com.urlshortener.dto.DailyClickStats;
import com.urlshortener.entity.Link;
import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.LinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestContainersConfig.class)
@Transactional
public class ClickEventServiceTest {
    private static final ZoneId UTC = ZoneId.of("UTC");

    @Autowired
    private ClickEventService clickEventService;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ClickEventRepository clickEventRepository;

    @Autowired
    private Clock clock;

    private Link link1;
    private Link link2;

    private static final OffsetDateTime NOV15_MIDNIGHT = OffsetDateTime.of(LocalDateTime.of(2025, 11, 15, 0, 0), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        clickEventRepository.deleteAll();
        linkRepository.deleteAll();

        link1 = new Link();
        link1.setSlug("link1");
        link1.setTargetUrl("https://example1.com");
        link1 = linkRepository.save(link1);

        link2 = new Link();
        link2.setSlug("link2");
        link2.setTargetUrl("https://example2.com");
        link2 = linkRepository.save(link2);
    }

    @Test
    void testGetClickCount_NoClicks_ReturnsZero() {
        long count = clickEventService.getClickCount(link1.getId());
        assertEquals(0, count);
    }

    @Test
    void testGetClickCount_WithClicks_ReturnsCorrectCount() {
        OffsetDateTime now = OffsetDateTime.now(clock.getZone());

        // Record 3 clicks for link1
        clickEventService.recordClick(link1, "Agent1", now);
        clickEventService.recordClick(link1, "Agent2", now);
        clickEventService.recordClick(link1, "Agent3", now);

        // Record 2 clicks for link2
        clickEventService.recordClick(link2, "Agent1", now);

        long count1 = clickEventService.getClickCount(link1.getId());
        long count2 = clickEventService.getClickCount(link2.getId());

        assertEquals(3, count1);
        assertEquals(1, count2);
    }

    @Test
    void testGetTotalClickCount_ReturnsAllClicks() {
        OffsetDateTime now = OffsetDateTime.now(clock.getZone());

        clickEventService.recordClick(link1, "Agent1", now);
        clickEventService.recordClick(link1, "Agent2", now);
        clickEventService.recordClick(link2, "Agent1", now);

        long total = clickEventService.getTotalClickCount();
        assertEquals(3, total);
    }

    @Test
    void testGetDailyClickStats_ForSpecificLink_GroupsByDay() {
        // Create click events on different days for link1
        clickEventService.recordClick(link1, "Agent1", NOV15_MIDNIGHT.minusDays(2));
        clickEventService.recordClick(link1, "Agent2", NOV15_MIDNIGHT.minusDays(2).plusHours(12));
        clickEventService.recordClick(link1, "Agent3", NOV15_MIDNIGHT.minusDays(1));
        clickEventService.recordClick(link1, "Agent4", NOV15_MIDNIGHT);

        // Create click events for link2 (should not be included)
        clickEventService.recordClick(link2, "Agent1", NOV15_MIDNIGHT);

        List<DailyClickStats> stats = clickEventService.getDailyClickStats(link1.getId());

        assertNotNull(stats);
        assertEquals(3, stats.size(), "Should have stats for exactly 3 days");

        // Verify counts per day
        long twoDaysAgoCount = stats.stream()
                .filter(s -> s.date().equals(NOV15_MIDNIGHT.minusDays(2).toLocalDate()))
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(2, twoDaysAgoCount, "Should have 2 clicks from two days ago");

        long yesterdayCount = stats.stream()
                .filter(s -> s.date().equals(NOV15_MIDNIGHT.minusDays(1).toLocalDate()))
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(1, yesterdayCount, "Should have 1 click from yesterday");

        long todayCount = stats.stream()
                .filter(s -> s.date().equals(NOV15_MIDNIGHT.toLocalDate()))
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(1, todayCount, "Should have 1 click from today");

        // Verify total count for link1
        long totalCount = stats.stream()
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(4, totalCount, "Should have 4 clicks total for link1");
    }

    @Test
    void testGetDailyClickStats_ForAllLinks_GroupsByDay() {
        // Create clicks for both links across different days
        clickEventService.recordClick(link1, "Agent1", NOV15_MIDNIGHT.minusDays(3));
        clickEventService.recordClick(link1, "Agent2", NOV15_MIDNIGHT.minusDays(1));
        clickEventService.recordClick(link1, "Agent3", NOV15_MIDNIGHT);
        clickEventService.recordClick(link2, "Agent1", NOV15_MIDNIGHT.minusDays(1).plusHours(14));
        clickEventService.recordClick(link2, "Agent2", NOV15_MIDNIGHT.plusHours(10));

        List<DailyClickStats> stats = clickEventService.getDailyClickStats(null);

        assertNotNull(stats);
        assertEquals(3, stats.size(), "Should have stats for exactly 3 days");

        // Verify total count across all links
        long totalCount = stats.stream()
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(5, totalCount, "Should have 5 clicks total from both links");

        // Verify counts per day
        long threeDaysAgoCount = stats.stream()
                .filter(s -> s.date().equals(NOV15_MIDNIGHT.minusDays(3).toLocalDate()))
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(1, threeDaysAgoCount, "Should have 1 click from three days ago");

        long yesterdayCount = stats.stream()
                .filter(s -> s.date().equals(NOV15_MIDNIGHT.minusDays(1).toLocalDate()))
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(2, yesterdayCount, "Should have 2 clicks from yesterday (1 from each link)");

        long todayCount = stats.stream()
                .filter(s -> s.date().equals(NOV15_MIDNIGHT.toLocalDate()))
                .mapToLong(DailyClickStats::count)
                .sum();
        assertEquals(2, todayCount, "Should have 2 clicks from today (1 from each link)");
    }

}

