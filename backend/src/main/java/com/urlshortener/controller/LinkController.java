package com.urlshortener.controller;

import com.urlshortener.dto.CreateLinkRequest;
import com.urlshortener.dto.LinkResponse;
import com.urlshortener.service.LinkService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API controller for managing shortened links.
 * <p>
 * This controller provides CRUD operations (Create, Read, Update, Delete) for shortened links.
 * All endpoints are under the /api/v1/links path.
 * <p>
 * Base path: /api/v1/links
 */
@RestController
@RequestMapping("/api/v1/links")
public class LinkController {
    @Autowired
    private LinkService linkService;

    /**
     * Creates a new shortened link. You can either provide your own custom slug or let the system generate one automatically.
     *
     * @param request the link creation request containing optional slug and required targetUrl
     * @return ResponseEntity with HTTP 201 (Created) and the created LinkResponse,
     * or HTTP 400 (Bad Request) with error message if slug already exists or validation fails
     */
    @PostMapping
    public ResponseEntity<?> createLink(@Valid @RequestBody CreateLinkRequest request) {
        try {
            LinkResponse link = linkService.createLink(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(link);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Retrieves all shortened links.
     * <p>
     * Returns a list of all links in the system. The list may be empty if no links have been created yet.
     * In the future we should consider adding pagination to this endpoint.
     *
     * @return ResponseEntity with HTTP 200 (OK) and list of all LinkResponse objects
     */
    @GetMapping
    public ResponseEntity<List<LinkResponse>> getAllLinks() {
        List<LinkResponse> links = linkService.getAllLinks();
        return ResponseEntity.ok(links);
    }

    /**
     * Deletes a shortened link and all its associated click events.
     * <p>
     * This permanently removes the link from the database. All click history for this link
     * will also be deleted due to the cascade delete configured in the database.
     * <p>
     * Note: This returns HTTP 204 (No Content) even if the link doesn't exist.
     *
     * @param id the database ID of the link to delete
     * @return ResponseEntity with HTTP 204 (No Content) indicating successful deletion
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLink(@PathVariable Long id) {
        linkService.deleteLink(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Exception handler for validation errors.
     * <p>
     * This catches validation errors from the @Valid annotation on createLink() and returns
     * a user-friendly error message with details about which fields failed validation.
     * <p>
     * Example error response (HTTP 400 Bad Request):
     * {
     * "slug": "Slug can only contain letters, numbers, underscores, and hyphens",
     * "targetUrl": "Target URL is required"
     * }
     *
     * @param ex the validation exception containing field errors
     * @return ResponseEntity with HTTP 400 (Bad Request) and a map of field names to error messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }
}
