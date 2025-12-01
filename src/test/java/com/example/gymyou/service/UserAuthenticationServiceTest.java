//package com.example.gymyou.service;
//
//import com.example.gymyou.entity.TraineeEntity;
//import com.example.gymyou.entity.TrainerEntity;
//import com.example.gymyou.entity.UserEntity;
//import com.example.gymyou.exception.AuthenticationException;
//import com.example.gymyou.repository.UserRepository;
//import com.example.gymyou.service.auth.UserAuthenticationService;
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
//    @Mock
//    private UserRepository userRepository;
//
//    private UserAuthenticationService service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new UserAuthenticationService(userRepository);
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
//    private UserEntity inactiveUser() {
//        UserEntity userEntity = new UserEntity();
//        userEntity.setId(2L);
//        userEntity.setUsername("inactive.user");
//        userEntity.setPassword("pwd");
//        userEntity.setActive(false);
//        return userEntity;
//    }
//
//    private TraineeEntity activeTrainee() {
//        TraineeEntity traineeEntity = new TraineeEntity();
//        traineeEntity.setId(10L);
//        traineeEntity.setUsername("trainee.username");
//        traineeEntity.setPassword("pwd");
//        traineeEntity.setActive(true);
//        return traineeEntity;
//    }
//
//    private TrainerEntity activeTrainer() {
//        TrainerEntity trainerEntity = new TrainerEntity();
//        trainerEntity.setId(20L);
//        trainerEntity.setUsername("trainer.username");
//        trainerEntity.setPassword("pwd");
//        trainerEntity.setActive(true);
//        return trainerEntity;
//    }
//
//    @Test
//    void givenActiveUserWithCorrectPassword_whenAuthenticate_thenReturnsUserEntity() {
//        UserEntity userEntity = activeUser("pwd");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        UserEntity result = service.authenticate("user1", "pwd");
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
//                () -> service.authenticate("missing", "pwd")
//        );
//
//        assertEquals("User not found: missing", e.getMessage());
//        verify(userRepository).findByUsername("missing");
//    }
//
//    @Test
//    void givenInactiveUser_whenAuthenticate_thenThrowsAuthenticationException() {
//        UserEntity userEntity = inactiveUser();
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        AuthenticationException e = assertThrows(
//                AuthenticationException.class,
//                () -> service.authenticate("user1", "pwd")
//        );
//
//        assertEquals("Profile is inactive", e.getMessage());
//        verify(userRepository).findByUsername("user1");
//    }
//
//    @Test
//    void givenActiveUserWithWrongPassword_whenAuthenticate_thenThrowsAuthenticationException() {
//        UserEntity userEntity = activeUser("correct");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        AuthenticationException e = assertThrows(
//                AuthenticationException.class,
//                () -> service.authenticate("user1", "wrong")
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
//        assertDoesNotThrow(() -> service.authenticateUser("user1", "pwd"));
//        verify(userRepository).findByUsername("user1");
//    }
//
//    @Test
//    void givenTraineeUser_whenAuthenticateTrainee_thenNoException() {
//        TraineeEntity traineeEntity = activeTrainee();
//        when(userRepository.findByUsername("trainee.u")).thenReturn(Optional.of(traineeEntity));
//
//        assertDoesNotThrow(() -> service.authenticateTrainee("trainee.u", "pwd"));
//        verify(userRepository).findByUsername("trainee.u");
//    }
//
//    @Test
//    void givenNonTraineeUser_whenAuthenticateTrainee_thenThrowsAuthenticationException() {
//        UserEntity userEntity = activeUser("pwd");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        AuthenticationException e = assertThrows(
//                AuthenticationException.class,
//                () -> service.authenticateTrainee("user1", "pwd")
//        );
//
//        assertEquals("User is not a trainee", e.getMessage());
//        verify(userRepository).findByUsername("user1");
//    }
//
//    @Test
//    void givenTrainerUser_whenAuthenticateTrainer_thenNoException() {
//        TrainerEntity trainerEntity = activeTrainer();
//        when(userRepository.findByUsername("trainer.u")).thenReturn(Optional.of(trainerEntity));
//
//        assertDoesNotThrow(() -> service.authenticateTrainer("trainer.u", "pwd"));
//        verify(userRepository).findByUsername("trainer.u");
//    }
//
//    @Test
//    void givenNonTrainerUser_whenAuthenticateTrainer_thenThrowsAuthenticationException() {
//        UserEntity userEntity = activeUser("pwd");
//        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(userEntity));
//
//        AuthenticationException e = assertThrows(
//                AuthenticationException.class,
//                () -> service.authenticateTrainer("user1", "pwd")
//        );
//
//        assertEquals("User is not a trainer", e.getMessage());
//        verify(userRepository).findByUsername("user1");
//    }
//}
