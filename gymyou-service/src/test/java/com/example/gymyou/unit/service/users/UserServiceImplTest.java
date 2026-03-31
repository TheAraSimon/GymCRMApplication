package com.example.gymyou.unit.service.users;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.UserRepository;
import com.example.gymyou.service.users.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TraineeRepository traineeRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userService = new UserServiceImpl(
                userRepository,
                traineeRepository,
                trainerRepository,
                passwordEncoder
        );
    }

    @Test
    void givenNoDuplicates_whenGenerateUsername_thenFormsBaseUsername() {
        when(traineeRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(Collections.emptyList());
        when(trainerRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(Collections.emptyList());

        String result = userService.generateUsername("Peter", "Parker");

        assertEquals("Peter.Parker", result);
    }

    @Test
    void givenDuplicatesAcrossBothRepos_whenGenerateUsername_thenReturnsNextSuffix() {
        TraineeEntity traineeEntity1 = new TraineeEntity();
        traineeEntity1.setUsername("Peter.Parker");

        TraineeEntity traineeEntity2 = new TraineeEntity();
        traineeEntity2.setUsername("Peter.Parker2");

        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setUsername("Peter.Parker3");

        when(traineeRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(List.of(traineeEntity1, traineeEntity2));
        when(trainerRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(List.of(trainerEntity));

        String result = userService.generateUsername("Peter", "Parker");

        assertEquals("Peter.Parker4", result);
    }

    @Test
    void givenNamesWithGarbage_whenGenerateUsername_thenCleansAndCapitalizes() {
        when(traineeRepository.findByFirstNameAndLastName(any(), any()))
                .thenReturn(Collections.emptyList());
        when(trainerRepository.findByFirstNameAndLastName(any(), any()))
                .thenReturn(Collections.emptyList());

        String result = userService.generateUsername("  pEteR-123 ", "  mCdONALD** ");

        assertEquals("Peter.Mcdonald", result);
    }

    @Test
    void givenBlankName_whenGenerateUsername_thenThrows() {
        IllegalArgumentException illegalArgumentException =
                assertThrows(IllegalArgumentException.class, () ->
                        userService.generateUsername("   ", "Parker"));

        assertEquals("Name part must not be blank", illegalArgumentException.getMessage());
    }

    @Test
    void givenOnlyNonLetters_whenGenerateUsername_thenThrows() {
        IllegalArgumentException illegalArgumentException =
                assertThrows(IllegalArgumentException.class, () ->
                        userService.generateUsername("###", "Parker"));

        assertEquals("Name part contains only no valid characters", illegalArgumentException.getMessage());
    }

    @Test
    void givenGeneratePassword_thenReturns10ValidChars() {
        String possible = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Set<Character> valid = new HashSet<>();
        for (char c : possible.toCharArray()) valid.add(c);

        String password = userService.generatePassword();

        assertEquals(10, password.length());
        for (char c : password.toCharArray()) {
            assertTrue(valid.contains(c), String.format("Invalid char found: %s", c));
        }
    }

    @Test
    void givenMultiplePasswords_thenShouldBeDifferent() {
        Set<String> passwords = new HashSet<>();

        for (int i = 0; i < 5; i++) {
            passwords.add(userService.generatePassword());
        }

        assertTrue(passwords.size() > 1, "Generated passwords are identical");
    }

    @Test
    void givenExistingUserAndCorrectOldPassword_whenChangePassword_thenEncodesAndSaves() {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername("User1");
        userEntity.setPassword("encoded-old");

        when(userRepository.findByUsername("User1")).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches("oldPwd", "encoded-old")).thenReturn(true);
        when(passwordEncoder.matches("newPwd", "encoded-old")).thenReturn(false);
        when(passwordEncoder.encode("newPwd")).thenReturn("encoded-new");

        userService.changePassword("User1", "oldPwd", "newPwd");

        assertEquals("encoded-new", userEntity.getPassword());
        verify(userRepository).save(userEntity);
        verify(passwordEncoder).matches("oldPwd", "encoded-old");
        verify(passwordEncoder).encode("newPwd");
    }

    @Test
    void givenMissingUser_whenChangePassword_thenThrowsUserNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        UserNotFoundException userNotFoundException = assertThrows(
                UserNotFoundException.class,
                () -> userService.changePassword("missing", "old", "new")
        );

        assertEquals("User not found for changing password: missing", userNotFoundException.getMessage());
        verify(userRepository).findByUsername("missing");
        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any());
    }

    @Test
    void givenWrongOldPassword_whenChangePassword_thenThrowsAuthenticationException() {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername("User1");
        userEntity.setPassword("encoded-old");

        when(userRepository.findByUsername("User1")).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches("wrongOld", "encoded-old")).thenReturn(false);

        AuthenticationException authenticationException = assertThrows(
                AuthenticationException.class,
                () -> userService.changePassword("User1", "wrongOld", "newPwd")
        );

        assertEquals("Old password is incorrect", authenticationException.getMessage());
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void givenBlankNewPassword_whenChangePassword_thenThrowsIllegalArgumentException() {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername("User1");
        userEntity.setPassword("encoded-old");

        when(userRepository.findByUsername("User1")).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches("oldPwd", "encoded-old")).thenReturn(true);

        IllegalArgumentException illegalArgumentException = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword("User1", "oldPwd", "   ")
        );

        assertEquals("New password must not be blank", illegalArgumentException.getMessage());
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void givenNewPasswordEqualsOld_whenChangePassword_thenThrowsIllegalArgumentException() {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername("User1");
        userEntity.setPassword("encoded-old");

        when(userRepository.findByUsername("User1")).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches("oldPwd", "encoded-old")).thenReturn(true);
        when(passwordEncoder.matches("oldPwd", "encoded-old")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword("User1", "oldPwd", "oldPwd")
        );

        assertEquals("New password must be different from old password", ex.getMessage());
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}
