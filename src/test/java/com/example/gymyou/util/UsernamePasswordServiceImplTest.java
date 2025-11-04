package com.example.gymyou.util;

import com.example.gymyou.model.User;
import com.example.gymyou.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UsernamePasswordServiceImplTest {
    private UserRepository userRepository;
    private UsernamePasswordServiceImpl service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        service = new UsernamePasswordServiceImpl(userRepository);
    }

    @Test
    void generateUsername_formsFromNames_whenNoDuplicates() {
        when(userRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(Collections.emptyList());

        String result = service.generateUsername("Peter", "Parker");

        assertEquals("Peter.Parker", result);
        verify(userRepository).findByFirstNameAndLastName("Peter", "Parker");
    }

    @Test
    void generateUsername_appendsCounter_whenDuplicatesFound() {
        when(userRepository.findByFirstNameAndLastName("Peter", "Parker"))
                .thenReturn(List.of(new User(), new User()));

        String result = service.generateUsername("Peter", "Parker");

        assertEquals("Peter.Parker3", result);
        verify(userRepository).findByFirstNameAndLastName("Peter", "Parker");
    }

    @Test
    void generateUsername_capitalizesAndStrips_nonLetters() {
        when(userRepository.findByFirstNameAndLastName("  peTER-123  ", "  mCdoNALd "))
                .thenReturn(Collections.emptyList());

        String result = service.generateUsername("  peTER-123  ", "  mCdoNALd ");

        assertEquals("Peter.Mcdonald", result);
    }

    @Test
    void generateUsername_throws_onBlankParts() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.generateUsername("   ", "Parker"));
        assertEquals("Name part must not be blank", e.getMessage());
        verify(userRepository, never()).findByFirstNameAndLastName(any(), any());
    }

    @Test
    void generateUsername_throws_onOnlyNonLetters() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.generateUsername("###", "Parker"));
        assertEquals("Name part contains only no valid characters", e.getMessage());
        verify(userRepository, never()).findByFirstNameAndLastName(any(), any());
    }

    @Test
    void generatePassword_returns10Chars_fromAllowedSet() {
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
    void generatePassword_multipleCallsLikelyDifferent() {
        Set<String> generated = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            generated.add(service.generatePassword());
        }
        assertTrue(generated.size() > 1, "all generated passwords were identical");
    }
}
