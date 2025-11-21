package com.example.gymyou.service;

import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.service.impl.TraineeServiceImpl;
import com.example.gymyou.util.UsernamePasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TraineeServiceImplTest {
    private TraineeRepository traineeRepository;
    private UsernamePasswordService usernamePasswordService;
    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        traineeRepository = mock(TraineeRepository.class);
        usernamePasswordService = mock(UsernamePasswordService.class);
        service = new TraineeServiceImpl(traineeRepository, usernamePasswordService);
    }

    private Trainee trainee(Long id,
                            String username,
                            String firstName,
                            String lastName,
                            boolean active,
                            String address,
                            LocalDate dateOfBirth,
                            String password) {
        Trainee trainee = new Trainee();
        trainee.setId(id);
        trainee.setUsername(username);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setActive(active);
        trainee.setAddress(address);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setPassword(password);
        return trainee;
    }

    @Test
    void givenValidInput_whenCreate_thenTraineeSavedAndReturned() {
        String first = "Peter";
        String last = "Parker";
        LocalDate dateOfBirth = LocalDate.of(2000, 1, 2);
        String address = "NYC";

        when(usernamePasswordService.generateUsername(first, last)).thenReturn("Peter.Parker");
        when(usernamePasswordService.generatePassword()).thenReturn("secret123");

        when(traineeRepository.save(any(Trainee.class))).thenAnswer(invocation -> {
            Trainee trainee = invocation.getArgument(0);
            trainee.setId(100L);
            return trainee;
        });

        Trainee result = service.create(first, last, dateOfBirth, address);

        verify(usernamePasswordService).generateUsername(first, last);
        verify(usernamePasswordService).generatePassword();

        verify(traineeRepository).save(argThat(trainee -> {
            assertEquals(first, trainee.getFirstName());
            assertEquals(last, trainee.getLastName());
            assertEquals("Peter.Parker", trainee.getUsername());
            assertEquals("secret123", trainee.getPassword());
            assertTrue(trainee.isActive());
            assertEquals(dateOfBirth, trainee.getDateOfBirth());
            assertEquals(address, trainee.getAddress());
            return true;
        }));

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("Peter.Parker", result.getUsername());
        assertEquals("secret123", result.getPassword());
        assertTrue(result.isActive());
        assertEquals(dateOfBirth, result.getDateOfBirth());
        assertEquals(address, result.getAddress());
    }

    @Test
    void givenExistingTrainee_whenUpdate_thenOnlyAllowedFieldsUpdated() {
        String username = "p.parker";
        LocalDate newDateOfBirth = LocalDate.of(1999, 12, 31);
        String newAddress = "Queens";
        boolean newActive = false;

        Trainee existingTrainee = trainee(10L, username, "Peter", "Parker", true,
                "OldAddr", LocalDate.of(2000, 1, 2), "pwdOld");

        when(traineeRepository.findByUsername(username)).thenReturn(Optional.of(existingTrainee));
        when(traineeRepository.update(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));

        Trainee result = service.update(username, "IGNORED_FN", "IGNORED_LN", newDateOfBirth, newAddress, newActive);

        verify(traineeRepository).update(argThat(trainee -> {
            assertEquals(10L, trainee.getId());
            assertEquals(username, trainee.getUsername());
            assertEquals("Peter", trainee.getFirstName());
            assertEquals("Parker", trainee.getLastName());
            assertEquals("pwdOld", trainee.getPassword());
            assertEquals(newDateOfBirth, trainee.getDateOfBirth());
            assertEquals(newAddress, trainee.getAddress());
            assertFalse(trainee.isActive());
            return true;
        }));

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(newDateOfBirth, result.getDateOfBirth());
        assertEquals(newAddress, result.getAddress());
        assertFalse(result.isActive());
    }

    @Test
    void givenMissingTrainee_whenUpdate_thenThrowNotFound() {
        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class,
                () -> service.update("UserName", "FirstName", "LastName",
                        LocalDate.now(), "address", false));

        verify(traineeRepository, never()).update(any());
    }

    @Test
    void givenExistingTrainee_whenSelectByUsername_thenReturnTrainee() {
        Trainee trainee = trainee(30L, "user3", "X", "Y", true, "Addr",
                LocalDate.of(2001, 2, 3), "pwd");
        when(traineeRepository.findByUsername("user3")).thenReturn(Optional.of(trainee));

        Trainee result = service.selectTraineeByUsername("user3");
        assertSame(trainee, result);
    }

    @Test
    void givenMissingTrainee_whenSelectByUsername_thenThrowNotFound() {
        when(traineeRepository.findByUsername("nope")).thenReturn(Optional.empty());
        assertThrows(TraineeNotFoundException.class, () -> service.selectTraineeByUsername("nope"));
    }

    @Test
    void givenExistingTrainee_whenDeleteByUsername_thenDeleteByIdCalled() {
        Trainee trainee = trainee(40L, "UserName", "User", "Name", true,
                "A", LocalDate.of(1990, 1, 1), "pwd");
        when(traineeRepository.findByUsername("UserName")).thenReturn(Optional.of(trainee));

        service.deleteTraineeByUsername("UserName");

        verify(traineeRepository).deleteById(40L);
    }

    @Test
    void givenMissingTrainee_whenDeleteByUsername_thenThrowNotFound() {
        when(traineeRepository.findByUsername("NoName")).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> service.deleteTraineeByUsername("NoName"));
        verify(traineeRepository, never()).deleteById(anyLong());
    }
}
