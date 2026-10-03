package com.bookly.api.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ImportOpenLibraryBookRequest(
        @NotBlank(message = "Choose a book")
        @Pattern(regexp = "OL[0-9]+W", message = "Invalid Open Library work id")
        String workKey
) {
}
