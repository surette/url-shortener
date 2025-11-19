package com.urlshortener.repository;

import java.time.LocalDate;

/**
 * Projection for daily click aggregation.
 */
public interface DateCountProjection {
    LocalDate getDay();

    Long getCount();
}

