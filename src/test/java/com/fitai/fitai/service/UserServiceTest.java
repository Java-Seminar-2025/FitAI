package com.fitai.fitai.service;

import com.fitai.fitai.dto.RegisterRequest;
import com.fitai.fitai.dto.UpdateUserRequest;
import com.fitai.fitai.dto.UserResponse;
import com.fitai.fitai.exception.DuplicateResourceException;
import com.fitai.fitai.exception.ResourceNotFoundException;
import com.fitai.fitai.model.User;
import com.fitai.fitai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void shouldRegisterUserWithEncodedPassword() {
        RegisterRequest request = new RegisterRequest(
                "borna",
                "borna@example.com",
                "secret123"
        );

        when(userRepository.existsByUsername("borna")).thenReturn(false);
        when(userRepository.existsByEmail("borna@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setUuid(UUID.randomUUID());
            return user;
        });

        UserResponse response = userService.register(request);

        assertEquals("borna", response.username());
        assertEquals("borna@example.com", response.email());
    }

    @Test
    void shouldRejectDuplicateUsername() {
        when(userRepository.existsByUsername("borna")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.register(new RegisterRequest(
                        "borna",
                        "borna@example.com",
                        "secret123"
                ))
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {
        when(userRepository.existsByUsername("borna")).thenReturn(false);
        when(userRepository.existsByEmail("borna@example.com")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.register(new RegisterRequest(
                        "borna",
                        "borna@example.com",
                        "secret123"
                ))
        );
    }

    @Test
    void shouldReturnUserByUuid() {
        UUID uuid = UUID.randomUUID();
        User user = new User();
        user.setUuid(uuid);
        user.setUsername("borna");
        user.setEmail("borna@example.com");

        when(userRepository.findByUuid(uuid)).thenReturn(Optional.of(user));

        UserResponse response = userService.getByUuid(uuid);

        assertEquals("borna", response.username());
    }

    @Test
    void shouldThrowForMissingUser() {
        UUID uuid = UUID.randomUUID();

        when(userRepository.findByUuid(uuid)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getByUuid(uuid)
        );
    }

    @Test
    void shouldAllowOwnerToUpdateUser() {
        UUID uuid = UUID.randomUUID();
        User user = new User();
        user.setId(1);
        user.setUuid(uuid);
        user.setUsername("borna");
        user.setEmail("old@example.com");

        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        "borna",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        when(userRepository.findByUuid(uuid)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(
                "new@example.com",
                1
        )).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateByUuid(
                uuid,
                new UpdateUserRequest("new@example.com", null),
                authentication
        );

        assertEquals("new@example.com", response.email());
    }

    @Test
    void shouldRejectUserModifyingAnotherAccount() {
        UUID uuid = UUID.randomUUID();
        User user = new User();
        user.setUuid(uuid);
        user.setUsername("borna");

        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        "ivan",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        when(userRepository.findByUuid(uuid)).thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> userService.updateByUuid(
                        uuid,
                        new UpdateUserRequest("ivan@example.com", null),
                        authentication
                )
        );
    }

    @Test
    void shouldAllowAdminToUpdateAnotherAccount() {
        UUID uuid = UUID.randomUUID();
        User user = new User();
        user.setId(1);
        user.setUuid(uuid);
        user.setUsername("borna");
        user.setEmail("old@example.com");

        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        "admin",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );

        when(userRepository.findByUuid(uuid)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(
                "new@example.com",
                1
        )).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateByUuid(
                uuid,
                new UpdateUserRequest("new@example.com", null),
                authentication
        );

        assertEquals("new@example.com", response.email());
    }
}