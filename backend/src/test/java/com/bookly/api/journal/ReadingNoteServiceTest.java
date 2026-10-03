package com.bookly.api.journal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.bookly.api.catalog.Book;
import com.bookly.api.catalog.BookRepository;
import com.bookly.api.catalog.SavedBookRepository;
import com.bookly.api.user.AppUser;
import com.bookly.api.user.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ReadingNoteServiceTest {
    @Mock private ReadingNoteRepository noteRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookRepository bookRepository;
    @Mock private SavedBookRepository savedBookRepository;
    @InjectMocks private ReadingNoteService noteService;

    @Test
    void createsTrimmedNoteOnlyForBookOnReadersShelf() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        Book book = Book.create("Piranesi", "Susanna Clarke");
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(bookRepository.findById(book.getId())).willReturn(Optional.of(book));
        given(savedBookRepository.existsByUser_IdAndBook_Id(user.getId(), book.getId())).willReturn(true);
        given(noteRepository.save(any(ReadingNote.class))).willAnswer(invocation -> invocation.getArgument(0));

        ReadingNoteResponse response = noteService.createNote(user.getEmail(),
                new CreateReadingNoteRequest(book.getId(), "  A strange and beautiful place.  "));

        assertThat(response.content()).isEqualTo("A strange and beautiful place.");
        assertThat(response.bookTitle()).isEqualTo("Piranesi");
        assertThat(response.id()).isNotNull();
    }

    @Test
    void rejectsNoteForBookNotOnReadersShelf() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        Book book = Book.create("Piranesi", "Susanna Clarke");
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(bookRepository.findById(book.getId())).willReturn(Optional.of(book));

        assertThatThrownBy(() -> noteService.createNote(user.getEmail(),
                new CreateReadingNoteRequest(book.getId(), "A note")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        verify(noteRepository, never()).save(any(ReadingNote.class));
    }
}
