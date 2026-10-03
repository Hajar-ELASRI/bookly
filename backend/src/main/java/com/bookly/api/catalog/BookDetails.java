package com.bookly.api.catalog;

import java.util.List;

public record BookDetails(
        String workKey,
        String title,
        String author,
        Long coverId,
        Integer firstPublishYear,
        String description,
        List<String> subjects
) {
}
