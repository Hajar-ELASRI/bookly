package com.bookly.api.journal;

import com.bookly.api.catalog.Book;
import com.bookly.api.catalog.BookRepository;
import com.bookly.api.catalog.SavedBookRepository;
import com.bookly.api.user.AppUser;
import com.bookly.api.user.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReadingNoteService {
    private final ReadingNoteRepository noteRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final SavedBookRepository savedBookRepository;

    public ReadingNoteService(
            ReadingNoteRepository noteRepository,
            UserRepository userRepository,
            BookRepository bookRepository,
            SavedBookRepository savedBookRepository
    ) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.savedBookRepository = savedBookRepository;
    }

    @Transactional(readOnly = true)
    public List<ReadingNoteResponse> getJournal(String email) {
        AppUser user = findUser(email);
        return noteRepository.findJournal(user.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReadingNoteResponse createNote(String email, CreateReadingNoteRequest request) {
        AppUser user = findUser(email);
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        if (!savedBookRepository.existsByUser_IdAndBook_Id(user.getId(), book.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Save this book to your shelf first");
        }
        ReadingNote note = noteRepository.save(ReadingNote.create(user, book, request.content().trim()));
        return toResponse(note);
    }

    private AppUser findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private ReadingNoteResponse toResponse(ReadingNote note) {
        Book book = note.getBook();
        return new ReadingNoteResponse(note.getId(), book.getId(), book.getTitle(), book.getAuthor(),
                note.getContent(), note.getCreatedAt());
    }
}
