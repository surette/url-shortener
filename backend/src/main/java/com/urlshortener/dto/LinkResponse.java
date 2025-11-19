package com.urlshortener.dto;

import java.time.OffsetDateTime;

public record LinkResponse(
        Integer id,
        String slug,
        String targetUrl,
        OffsetDateTime createdAt,
        long clickCount
) {
}
