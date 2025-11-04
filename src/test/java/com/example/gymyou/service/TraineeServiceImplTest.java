package com.example.gymyou.service;

import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.User;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.UserRepository;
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
    private UserRepository userRepository;
    private UsernamePasswordService usernamePasswordService;
    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        traineeRepository = mock(TraineeRepository.class);
        userRepository = mock(UserRepository.class);
        usernamePasswordService = mock(UsernamePasswordService.class);
        service = new TraineeServiceImpl(traineeRepository, userRepository, usernamePasswordService);
    }

    private User user(Long id, String username, boolean active, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setActive(active);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }

    private Trainee trainee(Long id, Long userId, LocalDate dateOfBirth, String address) {
        Trainee trainee = new Trainee();
        trainee.setId(id);
        trainee.setUserId(userId);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        return trainee;
    }

    @Test
    void create_createsUserAndTrainee_returnsSavedTrainee() {
        String first = "Peter";
        String last = "Parker";
        LocalDate dateOfBirth = LocalDate.of(2000, 1, 2);
        String address = "NYC";

        when(usernamePasswordService.generateUsername(first, last)).thenReturn("Peter.Parker");
        when(usernamePasswordService.generatePassword()).thenReturn("secret123");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(42L);
            return user;
        });
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(invocation -> {
            Trainee trainee = invocation.getArgument(0);
            trainee.setId(100L);
            return trainee;
        });

        Trainee result = service.create(first, last, dateOfBirth, address);

        verify(usernamePasswordService).generateUsername(first, last);
        verify(usernamePasswordService).generatePassword();

        verify(userRepository).save(argThat(user -> {
            assertEquals(first, user.getFirstName());
            assertEquals(last, user.getLastName());
            assertEquals("Peter.Parker", user.getUsername());
            assertEquals("secret123", user.getPassword());
            assertTrue(user.isActive());
            assertEquals(42L, user.getId());
            return true;
        }));

        verify(traineeRepository).save(argThat(trainee -> {
            assertEquals(42L, trainee.getUserId());
            assertEquals(dateOfBirth, trainee.getDateOfBirth());
            assertEquals(address, trainee.getAddress());
            return true;
        }));

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(42L, result.getUserId());
        assertEquals(dateOfBirth, result.getDateOfBirth());
        assertEquals(address, result.getAddress());
    }

    @Test
    void update_updatesActiveAndTraineeFields_returnsUpdatedTrainee() {
        String username = "p.parker";
        LocalDate newDateOfBirth = LocalDate.of(1999, 12, 31);
        String newAddress = "Queens";
        boolean newActive = false;

        User existingUser = user(5L, username, true, "Peter", "Parker");
        Trainee existingTrainee = trainee(10L, 5L,
                LocalDate.of(2000, 1, 2), "OldAddr");

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));
        when(traineeRepository.findByUserId(5L)).thenReturn(Optional.of(existingTrainee));
        when(userRepository.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(traineeRepository.update(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trainee result = service.update(username, "IgnoredFirstName", "IgnoredLastName",
                newDateOfBirth, newAddress, newActive);

        verify(userRepository).update(argThat(user -> {
            assertEquals(5L, user.getId());
            assertEquals("Peter", user.getFirstName());
            assertEquals("Parker", user.getLastName());
            assertFalse(user.isActive());
            return true;
        }));

        verify(traineeRepository).update(argThat(trainee -> {
            assertEquals(10L, trainee.getId());
            assertEquals(5L, trainee.getUserId());
            assertEquals(newDateOfBirth, trainee.getDateOfBirth());
            assertEquals(newAddress, trainee.getAddress());
            return true;
        }));

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(5L, result.getUserId());
        assertEquals(newDateOfBirth, result.getDateOfBirth());
        assertEquals(newAddress, result.getAddress());
    }

    @Test
    void update_throwsUserNotFound_whenUsernameMissing() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> service.update("missing", "FirstName", "LastName",
                        LocalDate.now(), "address", true));

        verify(userRepository, never()).update(any());
        verify(traineeRepository, never()).findByUserId(anyLong());
        verify(traineeRepository, never()).update(any());
    }

    @Test
    void update_throwsTraineeNotFound_whenNoTraineeForUser() {
        User user = user(7L, "UserName", true, "A", "B");
        when(userRepository.findByUsername("UserName")).thenReturn(Optional.of(user));
        when(traineeRepository.findByUserId(7L)).thenReturn(Optional.empty());
        when(userRepository.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThrows(TraineeNotFoundException.class,
                () -> service.update("UserName", "FirstName", "LastName",
                        LocalDate.now(), "address", false));

        verify(userRepository).update(argThat(updated -> {
            assertEquals(7L, updated.getId());
            assertFalse(updated.isActive());
            assertEquals("A", updated.getFirstName());
            assertEquals("B", updated.getLastName());
            return true;
        }));
        verify(traineeRepository, never()).update(any());
    }

    // select

    @Test
    void select_returnsTrainee_whenUserAndTraineeExist() {
        User user = user(3L, "UserName", true, "User", "Name");
        Trainee trainee = trainee(30L, 3L, LocalDate.of(2001, 2, 3), "address");

        when(userRepository.findByUsername("user3")).thenReturn(Optional.of(user));
        when(traineeRepository.findByUserId(3L)).thenReturn(Optional.of(trainee));

        Trainee result = service.select("user3");
        assertSame(trainee, result);
    }

    @Test
    void select_throwsUserNotFound_whenUserMissing() {
        when(userRepository.findByUsername("NoName")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> service.select("NoName"));

        verify(traineeRepository, never()).findByUserId(anyLong());
    }

    @Test
    void select_throwsTraineeNotFound_whenTraineeMissing() {
        User user = user(9L, "UserName", true, "User", "Name");
        when(userRepository.findByUsername("UserName")).thenReturn(Optional.of(user));
        when(traineeRepository.findByUserId(9L)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> service.select("UserName"));
    }

    @Test
    void delete_deletesByTraineeId_whenExists() {
        User user = user(4L, "UserName", true, "User", "Name");
        Trainee trainee = trainee(40L, 4L, LocalDate.of(1990, 1, 1), "A");

        when(userRepository.findByUsername("UserName")).thenReturn(Optional.of(user));
        when(traineeRepository.findByUserId(4L)).thenReturn(Optional.of(trainee));

        service.delete("UserName");

        verify(traineeRepository).deleteById(40L);
    }

    @Test
    void delete_throwsUserNotFound_whenUserMissing() {
        when(userRepository.findByUsername("NoName")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.delete("NoName"));
        verify(traineeRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_throwsTraineeNotFound_whenTraineeMissing() {
        User user = user(12L, "UserName", true, "User", "Name");
        when(userRepository.findByUsername("UserName")).thenReturn(Optional.of(user));
        when(traineeRepository.findByUserId(12L)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> service.delete("UserName"));
        verify(traineeRepository, never()).deleteById(anyLong());
    }
}
