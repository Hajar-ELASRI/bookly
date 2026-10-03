package com.bookly.api.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.bookly.api.user.AppUser;
import com.bookly.api.user.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private SavedBookRepository savedBookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void createsAndReturnsABook() {
        AppUser user = AppUser.create("reader@example.com", "hashed-password");
        given(userRepository.findByEmail("reader@example.com")).willReturn(Optional.of(user));
        given(bookRepository.save(any(Book.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = bookService.createBook(
                new CreateBookRequest("The Left Hand of Darkness", "Ursula K. Le Guin"), "reader@example.com"
        );

        assertThat(response.id()).isNotNull();
        assertThat(response.title()).isEqualTo("The Left Hand of Darkness");
        assertThat(response.author()).isEqualTo("Ursula K. Le Guin");
        assertThat(response.createdAt()).isNotNull();
        verify(bookRepository).save(any(Book.class));
        verify(savedBookRepository).save(any(SavedBook.class));
    }
}
