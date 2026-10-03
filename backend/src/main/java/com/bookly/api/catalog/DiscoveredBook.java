package com.bookly.api.catalog;

public record DiscoveredBook(
        String workKey,
        String title,
        String author,
        Long coverId,
        Integer firstPublishYear
) {
}
