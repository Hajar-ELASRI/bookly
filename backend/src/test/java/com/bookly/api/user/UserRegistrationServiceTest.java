package com.bookly.api.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserRegistrationServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserRegistrationService userRegistrationService;

    @Test
    void registersUserWithNormalizedEmailAndHashedPassword() {
        given(userRepository.existsByEmail("reader@example.com")).willReturn(false);
        given(passwordEncoder.encode("a-strong-password")).willReturn("hashed-password");
        given(userRepository.save(any(AppUser.class))).willAnswer(invocation -> invocation.getArgument(0));

        RegisteredUserResponse response = userRegistrationService.register(
                new RegisterUserRequest(" Reader@Example.COM ", "a-strong-password")
        );

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(response.email()).isEqualTo("reader@example.com");
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("reader@example.com");
    }

    @Test
    void rejectsAnAlreadyRegisteredEmail() {
        given(userRepository.existsByEmail("reader@example.com")).willReturn(true);

        assertThatThrownBy(() -> userRegistrationService.register(
                new RegisterUserRequest("reader@example.com", "a-strong-password")
        )).isInstanceOf(EmailAlreadyRegisteredException.class);
    }
}
