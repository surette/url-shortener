package com.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateLinkRequest(
        @Pattern(regexp = "^[a-zA-Z0-9_-]*$", message = "Slug can only contain letters, numbers, underscores, and hyphens")
        String slug,

        @NotBlank(message = "Target URL is required")
        String targetUrl
) {
}

