package com.example.gymyou.service;

import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.repository.UserRepository;
import com.example.gymyou.service.users.UserAuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserAuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserAuthenticationService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new UserAuthenticationService(userRepository);
    }

    private UserEntity activeUser(String password) {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername("user1");
        userEntity.setPassword(password);
        userEntity.setActive(true);
        return userEntity;
    }

    private UserEntity inactiveUser() {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(2L);
        userEntity.setUsername("user1");
        userEntity.setPassword("pwd");
        userEntity.setActive(false);
        return userEntity;
    }

    @Test
    void givenActiveUserWithCorrectPassword_whenAuthenticate_thenReturnsUserEntity() {
        UserEntity userEntity = activeUser("pwd");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));

        UserEntity result = service.authenticate("user1", "pwd");

        assertSame(userEntity, result);
        verify(userRepository).findByUsername("user1");
    }

    @Test
    void givenMissingUser_whenAuthenticate_thenThrowsAuthenticationException() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        AuthenticationException ex = assertThrows(
                AuthenticationException.class,
                () -> service.authenticate("missing", "pwd")
        );

        assertEquals("User not found: missing", ex.getMessage());
        verify(userRepository).findByUsername("missing");
    }

    @Test
    void givenInactiveUser_whenAuthenticate_thenThrowsAuthenticationExceptionProfileInactive() {
        UserEntity userEntity = inactiveUser();
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));

        AuthenticationException ex = assertThrows(
                AuthenticationException.class,
                () -> service.authenticate("user1", "pwd")
        );

        assertEquals("Profile is inactive", ex.getMessage());
        verify(userRepository).findByUsername("user1");
    }

    @Test
    void givenActiveUserWithWrongPassword_whenAuthenticate_thenThrowsAuthenticationExceptionBadCredentials() {
        UserEntity userEntity = activeUser("correct");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));

        AuthenticationException ex = assertThrows(
                AuthenticationException.class,
                () -> service.authenticate("user1", "wrong")
        );

        assertEquals("Bad credentials", ex.getMessage());
        verify(userRepository).findByUsername("user1");
    }

    @Test
    void givenValidUser_whenAuthenticateUser_thenNoException() {
        UserEntity userEntity = activeUser("pwd");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));

        assertDoesNotThrow(() -> service.authenticateUser("user1", "pwd"));
        verify(userRepository).findByUsername("user1");
    }
}
