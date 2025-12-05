package com.example.gymyou.service.users;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UsernamePasswordServiceImplTest {
    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private UsernamePasswordServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        traineeRepository = mock(TraineeRepository.class);
        trainerRepository = mock(TrainerRepository.class);
        service = new UsernamePasswordServiceImpl(traineeRepository, trainerRepository);
    }

    @Test
    void givenNoDuplicates_whenGenerateUsername_thenFormsFromNames() {
        when(traineeRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(Collections.emptyList());
        when(trainerRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(Collections.emptyList());

        String result = service.generateUsername("Peter", "Parker");

        assertEquals("Peter.Parker", result);
        verify(traineeRepository).findByFirstNameAndLastName("Peter", "Parker");
        verify(trainerRepository).findByFirstNameAndLastName("Peter", "Parker");
    }

    @Test
    void givenDuplicatesAcrossTraineesAndTrainers_whenGenerateUsername_thenAppendsCounter() {
        TraineeEntity traineeEntity1 = new TraineeEntity();
        traineeEntity1.setUsername("Peter.Parker");

        TraineeEntity traineeEntity2 = new TraineeEntity();
        traineeEntity2.setUsername("Peter.Parker2");

        TrainerEntity traineeEntity3 = new TrainerEntity();
        traineeEntity3.setUsername("Peter.Parker3");

        when(traineeRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(List.of(traineeEntity1, traineeEntity2));
        when(trainerRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(List.of(traineeEntity3));

        String result = service.generateUsername("Peter", "Parker");

        assertEquals("Peter.Parker4", result);
        verify(traineeRepository).findByFirstNameAndLastName("Peter", "Parker");
        verify(trainerRepository).findByFirstNameAndLastName("Peter", "Parker");
    }

    @Test
    void givenNamesWithNoise_whenGenerateUsername_thenCapitalizesAndStrips() {
        when(traineeRepository.findByFirstNameAndLastName("  peTER-123  ", "  mCdoNALd "))
                .thenReturn(Collections.emptyList());
        when(trainerRepository.findByFirstNameAndLastName("  peTER-123  ", "  mCdoNALd "))
                .thenReturn(Collections.emptyList());

        String result = service.generateUsername("  peTER-123  ", "  mCdoNALd ");

        assertEquals("Peter.Mcdonald", result);
        verify(traineeRepository).findByFirstNameAndLastName("  peTER-123  ", "  mCdoNALd ");
        verify(trainerRepository).findByFirstNameAndLastName("  peTER-123  ", "  mCdoNALd ");
    }

    @Test
    void givenBlankNamePart_whenGenerateUsername_thenThrowsIllegalArgument() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.generateUsername("   ", "Parker"));
        assertEquals("Name part must not be blank", e.getMessage());
        verifyNoInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void givenOnlyNonLetters_whenGenerateUsername_thenThrowsIllegalArgument() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.generateUsername("###", "Parker"));
        assertEquals("Name part contains only no valid characters", e.getMessage());
        verifyNoInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void givenRequest_whenGeneratePassword_thenReturns10AllowedChars() {
        String allowed = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Set<Character> allowedSet = new HashSet<>();
        for (char c : allowed.toCharArray()) allowedSet.add(c);

        String pwd = service.generatePassword();

        assertNotNull(pwd);
        assertEquals(10, pwd.length());
        for (char c : pwd.toCharArray()) {
            assertTrue(allowedSet.contains(c), "unexpected char in password: " + c);
        }
    }

    @Test
    void givenMultipleCalls_whenGeneratePassword_thenLikelyDifferent() {
        Set<String> generated = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            generated.add(service.generatePassword());
        }
        assertTrue(generated.size() > 1, "all generated passwords were identical");
    }
}
