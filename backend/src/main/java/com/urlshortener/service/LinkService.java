package com.urlshortener.service;

import com.urlshortener.dto.CreateLinkRequest;
import com.urlshortener.dto.LinkResponse;
import com.urlshortener.entity.Link;
import com.urlshortener.repository.LinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Application service for creating, reading, and deleting shortened links.
 * <p>
 * Responsibilities:
 * - Generate and validate slugs (unique short identifiers).
 * - Normalize and persist target URLs.
 * - Convert Link entities to API-friendly {@link LinkResponse} DTOs including the current click count.
 * - Provide simple read/delete operations for links.
 * <p>
 * Key behaviors and rules:
 * - If no slug is provided, a random one is generated using characters in {@code CHARACTERS}
 * with length {@code SLUG_LENGTH}. A uniqueness check is performed with up to 100 attempts.
 * - If a slug is provided, the method ensures it does not already exist, otherwise an
 * {@link IllegalArgumentException} is thrown.
 * - Target URLs are normalized: if they don't start with "http://" or "https://",
 * the service automatically prefixes them with "https://".
 * - This service is annotated {@link Transactional}, so each public method runs in a transaction.
 * - Click counts are derived via {@link com.urlshortener.service.ClickEventService#getClickCount} and included in the
 * returned DTOs.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class LinkService {
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-_";
    private static final int SLUG_LENGTH = 6;
    private final Random random = new Random();
    private final LinkRepository linkRepository;
    private final ClickEventService clickEventService;

    /**
     * Create a new shortened link.
     * <p>
     * Behavior:
     * - Uses the slug from the request if provided; otherwise generates a unique slug.
     * - Normalizes the target URL to include a protocol (defaults to HTTPS when missing).
     * - Persists the new link and returns a {@link LinkResponse} including current click count (0 initially).
     * <p>
     * Error modes:
     * - Throws {@link IllegalArgumentException} if the provided slug already exists.
     * - May throw runtime persistence exceptions if the database is unavailable.
     *
     * @param request DTO containing optional slug and required target URL
     * @return a {@link LinkResponse} representing the newly created link
     * @throws IllegalArgumentException if the provided slug already exists
     */
    public LinkResponse createLink(CreateLinkRequest request) {
        String slug = request.slug();

        // Generate slug if not provided
        if (slug == null || slug.trim().isEmpty()) {
            slug = generateUniqueSlug();
        } else {
            slug = slug.trim();
            // Check if slug already exists
            if (linkRepository.existsBySlug(slug)) {
                throw new IllegalArgumentException("Slug already exists: " + slug);
            }
        }

        // Validate target URL
        String targetUrl = request.targetUrl().trim();
        if (!targetUrl.startsWith("http://") && !targetUrl.startsWith("https://")) {
            targetUrl = "https://" + targetUrl;
        }

        Link link = new Link();
        link.setSlug(slug);
        link.setTargetUrl(targetUrl);
        link = linkRepository.save(link);

        return toLinkResponse(link);
    }

    /**
     * Find the Link entity by its slug.
     * <p>
     * This is typically used by the redirect flow to resolve a short slug to its target URL.
     *
     * @param slug the short identifier of the link (e.g., "abc123")
     * @return an {@link Optional} containing the Link if found, otherwise empty
     */
    public Optional<Link> findBySlug(String slug) {
        return linkRepository.findBySlug(slug);
    }

    /**
     * Retrieve all links as {@link LinkResponse} DTOs.
     * <p>
     * Each response includes the link's current click count (computed via {@link ClickEventService}).
     *
     * @return a list of all links mapped to {@link LinkResponse}
     */
    public List<LinkResponse> getAllLinks() {
        return linkRepository.findAll().stream()
                .map(this::toLinkResponse)
                .collect(Collectors.toList());
    }

    /**
     * Delete a link by its database ID. Associated click events will also be deleted.
     *
     * @param id the database identifier of the link to delete
     */
    public void deleteLink(Long id) {
        linkRepository.deleteById(id);
    }

    /**
     * Generate a unique slug by repeatedly generating random slugs until one does not exist.
     * <p>
     * We attempt to generate a unique slug up to 100 times before giving up and throwing a RuntimeException.
     * If we start to receive frequent exceptions, this is in indication that we should increase the slug length.
     *
     * @return a unique slug that does not currently exist in the database
     * @throws RuntimeException if a unique slug cannot be generated within 100 attempts
     */
    private String generateUniqueSlug() {
        String slug;
        int attempts = 0;
        do {
            slug = generateRandomSlug();
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Unable to generate unique slug after 100 attempts");
            }
        } while (linkRepository.existsBySlug(slug));
        return slug;
    }

    /**
     * Generate a random slug using {@link #CHARACTERS} with length {@link #SLUG_LENGTH}.
     *
     * @return a random candidate slug (not guaranteed to be unique)
     */
    private String generateRandomSlug() {
        StringBuilder sb = new StringBuilder(SLUG_LENGTH);
        for (int i = 0; i < SLUG_LENGTH; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    /**
     * Map a Link entity to an API-facing {@link LinkResponse}.
     * <p>
     * Enriches the entity data with current click count via {@link ClickEventService}.
     *
     * @param link the persisted Link entity
     * @return a {@link LinkResponse} containing id, slug, targetUrl, createdAt, and clickCount
     */
    private LinkResponse toLinkResponse(Link link) {
        long clickCount = clickEventService.getClickCount(link.getId());
        return new LinkResponse(
                link.getId(),
                link.getSlug(),
                link.getTargetUrl(),
                link.getCreatedAt(),
                clickCount
        );
    }
}
