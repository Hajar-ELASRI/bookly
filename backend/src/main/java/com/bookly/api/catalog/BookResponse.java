package com.bookly.api.catalog;

import java.time.Instant;
import java.util.UUID;

public record BookResponse(
        UUID id,
        String title,
        String author,
        Instant createdAt,
        String openLibraryKey,
        Long coverId,
        Integer firstPublishYear,
        ReadingStatus readingStatus
) {
}
