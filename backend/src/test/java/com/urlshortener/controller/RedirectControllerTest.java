package com.urlshortener.controller;

import com.urlshortener.config.TestContainersConfig;
import com.urlshortener.entity.Link;
import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.LinkRepository;
import com.urlshortener.service.LinkService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestContainersConfig.class)
@Transactional
public class RedirectControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ClickEventRepository clickEventRepository;

    @Autowired
    private LinkService linkService;

    private Link testLink;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        clickEventRepository.deleteAll();
        linkRepository.deleteAll();

        // Create a test link
        testLink = new Link();
        testLink.setSlug("test-slug");
        testLink.setTargetUrl("https://www.example.com");
        testLink = linkRepository.save(testLink);
    }

    @Test
    void testRedirect_ValidSlug_RedirectsToTargetUrl() throws Exception {
        mockMvc.perform(get("/r/" + testLink.getSlug()))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://www.example.com"));
    }

    @Test
    void testRedirect_ValidSlug_RecordsClickEvent() throws Exception {
        long initialCount = clickEventRepository.count();

        mockMvc.perform(get("/r/" + testLink.getSlug())
                        .header("User-Agent", "Test-Agent/1.0"))
                .andExpect(status().isFound());

        long finalCount = clickEventRepository.count();
        assertEquals(initialCount + 1, finalCount, "Click event should be recorded");
    }

    @Test
    void testRedirect_ValidSlug_RecordsUserAgent() throws Exception {
        String userAgent = "Test-Agent/1.0";

        mockMvc.perform(get("/r/" + testLink.getSlug())
                        .header("User-Agent", userAgent))
                .andExpect(status().isFound());

        var clickEvent = clickEventRepository.findAll().get(0);
        assertEquals(userAgent, clickEvent.getUserAgent(), "User agent should be recorded");
    }

    @Test
    void testRedirect_InvalidSlug_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/r/non-existent-slug"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testRedirect_InvalidSlug_DoesNotRecordClick() throws Exception {
        long initialCount = clickEventRepository.count();

        mockMvc.perform(get("/r/non-existent-slug"))
                .andExpect(status().isNotFound());

        long finalCount = clickEventRepository.count();
        assertEquals(initialCount, finalCount, "No click event should be recorded for invalid slug");
    }
}
