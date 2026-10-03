package com.bookly.api.journal;

import com.bookly.api.catalog.Book;
import com.bookly.api.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reading_notes")
public class ReadingNote {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected ReadingNote() {
    }

    private ReadingNote(AppUser user, Book book, String content) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.book = book;
        this.content = content;
        this.createdAt = Instant.now();
    }

    public static ReadingNote create(AppUser user, Book book, String content) {
        return new ReadingNote(user, book, content);
    }

    public UUID getId() { return id; }
    public Book getBook() { return book; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
