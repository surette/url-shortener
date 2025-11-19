package com.urlshortener.dto;

import java.time.LocalDate;

public record DailyClickStats(
        LocalDate date,
        long count
) {
}

