package com.bookly.api.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenLibraryDiscoveryServiceTest {
    private final OpenLibraryDiscoveryService service = new OpenLibraryDiscoveryService();

    @Test
    void mapsOnlyUsableRealCoverResults() {
        DiscoveredBook book = service.mapDocument(Map.of(
                "key", "/works/OL20893680W",
                "title", "Piranesi",
                "author_name", List.of("Susanna Clarke"),
                "cover_i", 10226290,
                "first_publish_year", 2020
        ));

        assertThat(book.workKey()).isEqualTo("OL20893680W");
        assertThat(book.author()).isEqualTo("Susanna Clarke");
        assertThat(book.coverId()).isEqualTo(10226290L);
        assertThat(service.mapDocument(Map.of(
                "key", "/works/OL20893680W",
                "title", "Piranesi",
                "author_name", List.of("Susanna Clarke")
        ))).isNull();
    }

    @Test
    void mapsDescriptionAndReadableSubjectsForDetails() {
        DiscoveredBook summary = new DiscoveredBook(
                "OL20893680W", "Piranesi", "Susanna Clarke", 10226290L, 2020);

        BookDetails details = service.mapDetails(summary, Map.of(
                "description", Map.of("value", "A house of endless rooms."),
                "subjects", List.of("Fantasy", "Labyrinths", "genre:fantasy", "Fantasy")
        ));

        assertThat(details.description()).isEqualTo("A house of endless rooms.");
        assertThat(details.subjects()).containsExactly("Fantasy", "Labyrinths");
    }
}
