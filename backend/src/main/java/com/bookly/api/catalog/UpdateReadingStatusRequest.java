package com.bookly.api.catalog;

import jakarta.validation.constraints.NotNull;

public record UpdateReadingStatusRequest(@NotNull ReadingStatus readingStatus) {
}
