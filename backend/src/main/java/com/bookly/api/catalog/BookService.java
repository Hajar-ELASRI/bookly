package com.bookly.api.catalog;

import java.util.List;
import com.bookly.api.user.AppUser;
import com.bookly.api.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final SavedBookRepository savedBookRepository;
    private final UserRepository userRepository;

    public BookService(BookRepository bookRepository, SavedBookRepository savedBookRepository, UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.savedBookRepository = savedBookRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BookResponse createBook(CreateBookRequest request, String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Book book = Book.create(request.title(), request.author());
        Book savedBook = bookRepository.save(book);
        SavedBook shelfEntry = SavedBook.create(user, savedBook);
        savedBookRepository.save(shelfEntry);
        return toResponse(savedBook, shelfEntry.getReadingStatus());
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooks() {
        return bookRepository.findAllByOrderByTitleAsc()
                .stream()
                .map(BookService::toResponse)
                .toList();
    }

    static BookResponse toResponse(Book book) {
        return toResponse(book, null);
    }

    static BookResponse toResponse(Book book, ReadingStatus readingStatus) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCreatedAt(),
                book.getOpenLibraryKey(),
                book.getCoverId(),
                book.getFirstPublishYear(),
                readingStatus
        );
    }
}
