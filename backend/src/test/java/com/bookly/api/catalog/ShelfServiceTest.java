package com.bookly.api.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.bookly.api.user.AppUser;
import com.bookly.api.user.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShelfServiceTest {
    @Mock private SavedBookRepository savedBookRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookRepository bookRepository;
    @Mock private OpenLibraryDiscoveryService discoveryService;
    @InjectMocks private ShelfService shelfService;

    @Test
    void savesExistingBookOnlyOnceForReader() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        Book book = Book.create("Piranesi", "Susanna Clarke");
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(bookRepository.findById(book.getId())).willReturn(Optional.of(book));
        SavedBook savedBook = SavedBook.create(user, book);
        given(savedBookRepository.findByUser_IdAndBook_Id(user.getId(), book.getId()))
                .willReturn(Optional.empty(), Optional.of(savedBook));

        assertThat(shelfService.saveBook(user.getEmail(), book.getId()).title()).isEqualTo("Piranesi");
        assertThat(shelfService.saveBook(user.getEmail(), book.getId()).title()).isEqualTo("Piranesi");

        verify(savedBookRepository).save(any(SavedBook.class));
    }

    @Test
    void changesReadingStatusOnThePersonalShelfRelationship() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        Book book = Book.create("Piranesi", "Susanna Clarke");
        SavedBook savedBook = SavedBook.create(user, book);
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(savedBookRepository.findByUser_IdAndBook_Id(user.getId(), book.getId()))
                .willReturn(Optional.of(savedBook));

        BookResponse response = shelfService.updateReadingStatus(
                user.getEmail(), book.getId(), ReadingStatus.READING);

        assertThat(response.readingStatus()).isEqualTo(ReadingStatus.READING);
    }

    @Test
    void removingAbookDoesNotDeleteItFromTheCatalogue() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        UUID bookId = UUID.randomUUID();
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));

        shelfService.removeBook(user.getEmail(), bookId);

        verify(savedBookRepository).deleteByUser_IdAndBook_Id(user.getId(), bookId);
        verify(bookRepository, never()).deleteById(bookId);
    }

    @Test
    void importsVerifiedWorkAndSavesItToTheReadersShelf() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        DiscoveredBook discovered = new DiscoveredBook("OL59800W", "The Left Hand of Darkness",
                "Ursula K. Le Guin", 10618463L, 1969);
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(discoveryService.findWork(discovered.workKey())).willReturn(discovered);
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = shelfService.importBook(user.getEmail(), discovered.workKey());

        assertThat(response.openLibraryKey()).isEqualTo("OL59800W");
        assertThat(response.coverId()).isEqualTo(10618463L);
        assertThat(response.firstPublishYear()).isEqualTo(1969);
        verify(savedBookRepository).save(any(SavedBook.class));
    }

    @Test
    void reusesAlreadyImportedCatalogueBook() {
        AppUser user = AppUser.create("reader@example.com", "hash");
        Book existing = Book.importFromOpenLibrary(new DiscoveredBook("OL59800W",
                "The Left Hand of Darkness", "Ursula K. Le Guin", 10618463L, 1969));
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(bookRepository.findByOpenLibraryKey("OL59800W")).willReturn(Optional.of(existing));

        BookResponse response = shelfService.importBook(user.getEmail(), "OL59800W");

        assertThat(response.id()).isEqualTo(existing.getId());
        verify(discoveryService, never()).findWork("OL59800W");
        verify(savedBookRepository).save(any(SavedBook.class));
    }
}
