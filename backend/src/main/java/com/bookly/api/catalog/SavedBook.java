package com.bookly.api.catalog;

import com.bookly.api.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "saved_books", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "book_id"}))
public class SavedBook {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, updatable = false)
    private Instant savedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReadingStatus readingStatus;

    protected SavedBook() {
    }

    private SavedBook(AppUser user, Book book) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.book = book;
        this.savedAt = Instant.now();
        this.readingStatus = ReadingStatus.WANT_TO_READ;
    }

    public static SavedBook create(AppUser user, Book book) {
        return new SavedBook(user, book);
    }

    public Book getBook() {
        return book;
    }

    public ReadingStatus getReadingStatus() {
        return readingStatus;
    }

    public void changeReadingStatus(ReadingStatus readingStatus) {
        this.readingStatus = readingStatus;
    }
}
