package com.fitai.fitai.service;

import com.fitai.fitai.exception.TooManyRequestsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginAttemptServiceTest {

    private LoginAttemptService loginAttemptService;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptService();
    }

    @Test
    void shouldBlockUserAfterFiveFailedAttempts() {
        for (int i = 0; i < 5; i++) {
            loginAttemptService.loginFailed("borna");
        }

        assertThrows(
                TooManyRequestsException.class,
                () -> loginAttemptService.checkNotBlocked("borna")
        );
    }

    @Test
    void shouldNotBlockNewUser() {
        assertDoesNotThrow(
                () -> loginAttemptService.checkNotBlocked("new-user")
        );
    }

    @Test
    void shouldResetAttemptsAfterSuccessfulLogin() {
        for (int i = 0; i < 5; i++) {
            loginAttemptService.loginFailed("borna");
        }

        loginAttemptService.loginSucceeded("borna");

        assertDoesNotThrow(
                () -> loginAttemptService.checkNotBlocked("borna")
        );
    }

    @Test
    void shouldTrackAttemptsSeparatelyPerUser() {
        for (int i = 0; i < 5; i++) {
            loginAttemptService.loginFailed("borna");
        }

        assertDoesNotThrow(
                () -> loginAttemptService.checkNotBlocked("another-user")
        );
    }
}