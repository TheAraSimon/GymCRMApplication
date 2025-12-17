//package com.example.gymyou.service.users;
//
//import com.example.gymyou.entity.UserEntity;
//import com.example.gymyou.exception.AuthenticationException;
//import com.example.gymyou.repository.UserRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class UserAuthenticationServiceTest {
//
//    @Mock
//    private GymyouMetrics metrics;
//    @Mock
//    private UserRepository userRepository;
//
//    private UserAuthenticationService userAuthenticationService;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        userAuthenticationService = new UserAuthenticationService(metrics, userRepository);
//    }
//
//    private UserEntity activeUser(String password) {
//        UserEntity userEntity = new UserEntity();
//        userEntity.setId(1L);
//        userEntity.setUsername("active.user");
//        userEntity.setPassword(password);
//        userEntity.setActive(true);
//        return userEntity;
//    }
//
//    @Test
//    void givenActiveUserWithCorrectPassword_whenAuthenticate_thenReturnsUserEntity() {
//        UserEntity userEntity = activeUser("pwd");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        UserEntity result = userAuthenticationService.authenticate("user1", "pwd");
//
//        assertSame(userEntity, result);
//        verify(userRepository).findByUsername("user1");
//    }
//
//    @Test
//    void givenMissingUser_whenAuthenticate_thenThrowsAuthenticationException() {
//        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());
//
//        AuthenticationException e = assertThrows(
//                AuthenticationException.class,
//                () -> userAuthenticationService.authenticate("missing", "pwd")
//        );
//
//        assertEquals("User not found: missing", e.getMessage());
//        verify(userRepository).findByUsername("missing");
//    }
//
//    @Test
//    void givenActiveUserWithWrongPassword_whenAuthenticate_thenThrowsAuthenticationException() {
//        UserEntity userEntity = activeUser("correct");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        AuthenticationException e = assertThrows(
//                AuthenticationException.class,
//                () -> userAuthenticationService.authenticate("user1", "wrong")
//        );
//
//        assertEquals("Bad credentials", e.getMessage());
//        verify(userRepository).findByUsername("user1");
//    }
//
//    @Test
//    void givenValidUser_whenAuthenticateUser_thenNoException() {
//        UserEntity userEntity = activeUser("pwd");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        assertDoesNotThrow(() -> userAuthenticationService.authenticateUser("user1", "pwd"));
//        verify(userRepository).findByUsername("user1");
//    }
//}
