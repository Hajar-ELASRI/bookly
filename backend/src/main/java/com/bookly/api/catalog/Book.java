package com.bookly.api.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "books")
public class Book {

    @Id
    private UUID id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String author;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(unique = true, length = 32)
    private String openLibraryKey;

    private Long coverId;

    private Integer firstPublishYear;

    protected Book() {
    }

    private Book(UUID id, String title, String author, Instant createdAt,
                 String openLibraryKey, Long coverId, Integer firstPublishYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.createdAt = createdAt;
        this.openLibraryKey = openLibraryKey;
        this.coverId = coverId;
        this.firstPublishYear = firstPublishYear;
    }

    public static Book create(String title, String author) {
        return new Book(UUID.randomUUID(), title, author, Instant.now(), null, null, null);
    }

    public static Book importFromOpenLibrary(DiscoveredBook book) {
        return new Book(UUID.randomUUID(), book.title(), book.author(), Instant.now(),
                book.workKey(), book.coverId(), book.firstPublishYear());
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getOpenLibraryKey() { return openLibraryKey; }
    public Long getCoverId() { return coverId; }
    public Integer getFirstPublishYear() { return firstPublishYear; }
}
