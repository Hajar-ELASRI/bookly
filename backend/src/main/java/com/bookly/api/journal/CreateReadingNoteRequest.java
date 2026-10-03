package com.bookly.api.journal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateReadingNoteRequest(
        @NotNull(message = "Choose a book") UUID bookId,
        @NotBlank(message = "Write a note")
        @Size(max = 2000, message = "Note must be at most 2000 characters") String content
) {
}
