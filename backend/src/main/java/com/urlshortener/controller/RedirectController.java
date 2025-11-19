package com.urlshortener.controller;

import com.urlshortener.entity.Link;
import com.urlshortener.service.ClickEventService;
import com.urlshortener.service.LinkService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Controller for handling shortened URL redirects.
 * <p>
 * This is the core functionality of the URL shortener - when a user visits a shortened URL,
 * this controller looks up the target URL, records the click event, and redirects the user.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/r")
public class RedirectController {
    private final LinkService linkService;
    private final ClickEventService clickEventService;

    /**
     * Redirects a shortened URL to its target destination.
     * <p>
     * When a user visits a shortened URL (e.g., http://localhost:5173/r/abc123), this endpoint:
     * 1. Looks up the link by its slug (e.g., "abc123")
     * 2. If found, records a click event with the user's browser information
     * 3. Returns an HTTP 302 redirect to the target URL
     * 4. If not found, returns HTTP 404
     *
     * @param slug    the short identifier of the link (e.g., "abc123")
     * @param request the HTTP request, used to extract user agent information for click tracking
     * @return a ResponseEntity with a redirect to the target URL or a 404 if the slug is not found
     */
    @GetMapping("/{slug}")
    public ResponseEntity<Void> redirect(@PathVariable String slug, HttpServletRequest request) {
        Optional<Link> linkOpt = linkService.findBySlug(slug);

        if (linkOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Link link = linkOpt.get();
        String userAgent = request.getHeader("User-Agent");

        try {
            // Record click event
            clickEventService.recordClick(link, userAgent);
        } catch (Exception e) {
            // We want to log the error for the click event but still proceed with the redirect
            log.error("Failed to record click event for slug {}", slug, e);
        }

        // Redirect to the target URL
        return ResponseEntity.status(HttpStatus.FOUND)
                .header("Location", link.getTargetUrl())
                .build();
    }
}
