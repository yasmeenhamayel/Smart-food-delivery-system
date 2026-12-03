package com.smartdelivery.persistence;

import com.smartdelivery.domain.Role;
import com.smartdelivery.domain.User;
import com.smartdelivery.service.AuthService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndLoadUsers() throws IOException {
        Path filePath = tempDir.resolve("users.json");

        JsonFileStorage storage = new JsonFileStorage();
        UserRepository repository =
                new UserRepository(filePath);

        User customer = new User(
                "Ahmad", "ahmad123", "pass123", Role.CUSTOMER
        );

        User manager = new User(
                "Sara", "sara123", "admin123", Role.MANAGER
        );

        repository.saveAll(List.of(customer, manager));

        List<User> loadedUsers = repository.findAll();

        assertEquals(2, loadedUsers.size());

        assertEquals("Ahmad", loadedUsers.get(0).getName());
        assertEquals("ahmad123", loadedUsers.get(0).getUsername());
        assertEquals(Role.CUSTOMER, loadedUsers.get(0).getRole());

        assertEquals("Sara", loadedUsers.get(1).getName());
        assertEquals("sara123", loadedUsers.get(1).getUsername());
        assertEquals(Role.MANAGER, loadedUsers.get(1).getRole());

        assertTrue(loadedUsers.get(0).checkPassword("pass123"));
        assertTrue(loadedUsers.get(1).checkPassword("admin123"));
        assertFalse(loadedUsers.get(0).checkPassword("wrong"));
    }

    @Test
    void shouldReturnEmptyListWhenFileDoesNotExist() throws IOException {
        Path filePath = tempDir.resolve("missing-users.json");

        JsonFileStorage storage = new JsonFileStorage();
        UserRepository repository =
                new UserRepository(filePath);

        List<User> users = repository.findAll();

        assertTrue(users.isEmpty());
    }

    @Test
    void shouldNotStorePlainTextPasswords() throws IOException {
        Path filePath = tempDir.resolve("users.json");

        JsonFileStorage storage = new JsonFileStorage();
        UserRepository repository =
                new UserRepository(filePath);

        User user = new User(
                "Ahmad", "ahmad123", "pass123", Role.CUSTOMER
        );

        repository.saveAll(List.of(user));

        String json = java.nio.file.Files.readString(filePath);

        assertFalse(json.contains("pass123"));
        assertTrue(json.contains(user.getPasswordHash()));
    }

    @Test
    void loadedUsersShouldWorkWithAuthService() throws IOException {
        Path filePath = tempDir.resolve("users.json");

        JsonFileStorage storage = new JsonFileStorage();
        UserRepository repository =
                new UserRepository(filePath);

        User customer = new User(
                "Ahmad", "ahmad123", "pass123", Role.CUSTOMER
        );

        repository.saveAll(List.of(customer));

        List<User> loadedUsers = repository.findAll();
        AuthService authService = new AuthService(loadedUsers);

        User loggedIn = authService.login("ahmad123", "pass123");

        assertNotNull(loggedIn);
        assertEquals("Ahmad", loggedIn.getName());
    }
}