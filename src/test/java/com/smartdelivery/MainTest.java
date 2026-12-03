
package com.smartdelivery;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    private InputStream originalIn;
    private PrintStream originalOut;

    private byte[] usersBackup;
    private byte[] restaurantsBackup;
    private byte[] ordersBackup;

    private final Path usersFile = Path.of("data/users.json");
    private final Path restaurantsFile = Path.of("data/restaurants.json");
    private final Path ordersFile = Path.of("data/orders.json");

    @BeforeEach
    void saveOriginalData() throws Exception {

        originalIn = System.in;
        originalOut = System.out;

        usersBackup = backupFile(usersFile);
        restaurantsBackup = backupFile(restaurantsFile);
        ordersBackup = backupFile(ordersFile);
    }

    @AfterEach
    void restoreOriginalData() throws Exception {

        System.setIn(originalIn);
        System.setOut(originalOut);

        restoreFile(usersFile, usersBackup);
        restoreFile(restaurantsFile, restaurantsBackup);
        restoreFile(ordersFile, ordersBackup);
    }

    private byte[] backupFile(Path path) throws Exception {

        if (Files.exists(path)) {
            return Files.readAllBytes(path);
        }

        return null;
    }

    private void restoreFile(Path path, byte[] backup) throws Exception {

        if (backup == null) {
            Files.deleteIfExists(path);
        } else {
            Files.createDirectories(path.getParent());
            Files.write(path, backup);
        }
    }

    private String runMain(String input) throws Exception {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        System.setIn(new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)
        ));

        System.setOut(new PrintStream(
                output, true, StandardCharsets.UTF_8
        ));

        Main.main(new String[]{});

        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void displaysErrorForInvalidLogin() throws Exception {

        String result = runMain(
                "invalid-user\ninvalid-password\n"
        );

        assertTrue(result.contains(
                "Invalid username or password!"
        ));
    }

    @Test
    void logsInSuccessfullyAsManager() throws Exception {

        String result = runMain(
                "manager\nmanager123\n"
        );

        assertTrue(result.contains("Welcome, System Manager!"));
        assertTrue(result.contains("You are logged in as MANAGER."));
    }

    @Test
    void logsInAsCustomerAndLogsOutSuccessfully() throws Exception {

        String result = runMain(
                "customer\ncustomer123\n5\n"
        );

        assertTrue(result.contains("You are logged in as CUSTOMER."));
        assertTrue(result.contains("CUSTOMER MENU"));
        assertTrue(result.contains("Logged out successfully."));
    }

    @Test
    void browsesRestaurantsSuccessfully() throws Exception {

        String result = runMain(
                "customer\ncustomer123\n1\n5\n"
        );

        assertTrue(result.contains("AVAILABLE RESTAURANTS"));
        assertTrue(result.contains("Logged out successfully."));
    }

    @Test
    void selectsRestaurantAndViewsItsMenu() throws Exception {

        String result = runMain(
                "customer\ncustomer123\n2\nabc\n99\n1\n5\n"
        );

        assertTrue(result.contains("SELECT RESTAURANT"));
        assertTrue(result.contains("Please enter a valid number."));
        assertTrue(result.contains(" MENU =========="));
        assertTrue(result.contains("Logged out successfully."));
    }

    @Test
    void placesOrderAndViewsPreviousOrders() throws Exception {

        String input =
                "customer\n" +
                "customer123\n" +
                "3\n" +
                "1\n" +
                "1\n" +
                "1\n" +
                "0\n" +
                "Nablus\n" +
                "Rafidia\n" +
                "Main Street\n" +
                "\n" +
                "0\n" +
                "abc\n" +
                "5\n" +
                "4\n" +
                "5\n";

        String result = runMain(input);

        assertTrue(result.contains("ORDER CONFIRMED"));
        assertTrue(result.contains("Order saved successfully."));
        assertTrue(result.contains("Distance must be a positive number."));
        assertTrue(result.contains("Please enter a valid number."));
        assertTrue(result.contains("MY PREVIOUS ORDERS"));
        assertTrue(result.contains("Logged out successfully."));
    }
}
