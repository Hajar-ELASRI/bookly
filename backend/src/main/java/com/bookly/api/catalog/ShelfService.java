package com.bookly.api.catalog;

import com.bookly.api.user.AppUser;
import com.bookly.api.user.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShelfService {
    private final SavedBookRepository savedBookRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final OpenLibraryDiscoveryService discoveryService;

    public ShelfService(SavedBookRepository savedBookRepository, UserRepository userRepository,
                        BookRepository bookRepository, OpenLibraryDiscoveryService discoveryService) {
        this.savedBookRepository = savedBookRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.discoveryService = discoveryService;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getShelf(String email) {
        AppUser user = findUser(email);
        return savedBookRepository.findShelf(user.getId()).stream()
                .map(this::toShelfResponse)
                .toList();
    }

    @Transactional
    public BookResponse saveBook(String email, UUID bookId) {
        AppUser user = findUser(email);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        SavedBook savedBook = savedBookRepository.findByUser_IdAndBook_Id(user.getId(), bookId)
                .orElseGet(() -> saveShelfEntry(user, book));
        return toShelfResponse(savedBook);
    }

    @Transactional
    public BookResponse importBook(String email, String workKey) {
        AppUser user = findUser(email);
        Book book = bookRepository.findByOpenLibraryKey(workKey)
                .orElseGet(() -> bookRepository.save(Book.importFromOpenLibrary(discoveryService.findWork(workKey))));
        SavedBook savedBook = savedBookRepository.findByUser_IdAndBook_Id(user.getId(), book.getId())
                .orElseGet(() -> saveShelfEntry(user, book));
        return toShelfResponse(savedBook);
    }

    @Transactional
    public BookResponse updateReadingStatus(String email, UUID bookId, ReadingStatus readingStatus) {
        AppUser user = findUser(email);
        SavedBook savedBook = savedBookRepository.findByUser_IdAndBook_Id(user.getId(), bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book is not on your shelf"));
        savedBook.changeReadingStatus(readingStatus);
        return toShelfResponse(savedBook);
    }

    @Transactional
    public void removeBook(String email, UUID bookId) {
        AppUser user = findUser(email);
        savedBookRepository.deleteByUser_IdAndBook_Id(user.getId(), bookId);
    }

    private AppUser findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private BookResponse toShelfResponse(SavedBook savedBook) {
        return BookService.toResponse(savedBook.getBook(), savedBook.getReadingStatus());
    }

    private SavedBook saveShelfEntry(AppUser user, Book book) {
        SavedBook savedBook = SavedBook.create(user, book);
        savedBookRepository.save(savedBook);
        return savedBook;
    }
}
