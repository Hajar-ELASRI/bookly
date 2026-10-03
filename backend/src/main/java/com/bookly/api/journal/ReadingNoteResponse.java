package com.bookly.api.journal;

import java.time.Instant;
import java.util.UUID;

public record ReadingNoteResponse(
        UUID id,
        UUID bookId,
        String bookTitle,
        String bookAuthor,
        String content,
        Instant createdAt
) {
}
