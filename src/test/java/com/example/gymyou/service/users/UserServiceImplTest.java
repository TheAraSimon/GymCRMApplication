package com.example.gymyou.service.users;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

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

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userService = new UserServiceImpl(
                userRepository,
                traineeRepository,
                trainerRepository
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
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () ->
                        userService.generateUsername("   ", "Parker"));

        assertEquals("Name part must not be blank", ex.getMessage());
    }

    @Test
    void givenOnlyNonLetters_whenGenerateUsername_thenThrows() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () ->
                        userService.generateUsername("###", "Parker"));

        assertEquals("Name part contains only no valid characters", ex.getMessage());
    }

    @Test
    void givenGeneratePassword_thenReturns10ValidChars() {
        String possible = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Set<Character> valid = new HashSet<>();
        for (char c : possible.toCharArray()) valid.add(c);

        String password = userService.generatePassword();

        assertEquals(10, password.length());
        for (char c : password.toCharArray()) {
            assertTrue(valid.contains(c), "Invalid char found: " + c);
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
    void givenExistingUser_whenChangePassword_thenUpdatesPassword() {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername("User1");
        userEntity.setPassword("oldPassword");

        when(userRepository.findByUsername("User1"))
                .thenReturn(Optional.of(userEntity));

        userService.changePassword("User1", "newPassword");

        assertEquals("newPassword", userEntity.getPassword());
        verify(userRepository).save(userEntity);
    }

    @Test
    void givenMissingUser_whenChangePassword_thenThrows() {
        when(userRepository.findByUsername("missing"))
                .thenReturn(Optional.empty());

        UserNotFoundException ex =
                assertThrows(UserNotFoundException.class,
                        () -> userService.changePassword("missing", "pwd"));

        assertEquals(
                "User not found for changing password: missing",
                ex.getMessage()
        );
    }
}
