
package com.smartdelivery.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderRepositoryTest {

    @TempDir
    Path tempDir;

    private OrderRecord createOrder() {
        return new OrderRecord(
                "yasmeen",
                "Pizza House",
                Arrays.asList("Pizza x2", "Burger x1"),
                "Nablus",
                "Rafidia",
                "University Street",
                "Near the university",
                35.0,
                5.0,
                40.0,
                2.5,
                "PENDING"
        );
    }

    @Test
    void saveAllAndFindAllShouldPreserveOrders() throws IOException {
        Path file = tempDir.resolve("orders.json");
        OrderRepository repository = new OrderRepository(file);

        List<OrderRecord> orders = Arrays.asList(
                createOrder(),
                new OrderRecord(
                        "ahmad",
                        "Burger Place",
                        Collections.singletonList("Burger x2"),
                        "Nablus",
                        "City Center",
                        "Main Street",
                        "Building 5",
                        20.0,
                        4.0,
                        24.0,
                        1.5,
                        "CONFIRMED"
                )
        );

        repository.saveAll(orders);

        List<OrderRecord> result = repository.findAll();

        assertEquals(2, result.size());

        assertEquals("yasmeen", result.get(0).getCustomerUsername());
        assertEquals("Pizza House", result.get(0).getRestaurantName());
        assertEquals(35.0, result.get(0).getFoodTotal(), 0.001);
        assertEquals("PENDING", result.get(0).getStatus());

        assertEquals("ahmad", result.get(1).getCustomerUsername());
        assertEquals("Burger Place", result.get(1).getRestaurantName());
        assertEquals(24.0, result.get(1).getTotal(), 0.001);
        assertEquals("CONFIRMED", result.get(1).getStatus());
    }

    @Test
    void saveAllShouldHandleEmptyList() throws IOException {
        Path file = tempDir.resolve("empty-orders.json");
        OrderRepository repository = new OrderRepository(file);

        repository.saveAll(Collections.emptyList());

        List<OrderRecord> result = repository.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findAllShouldReturnEmptyListWhenFileDoesNotExist()
            throws IOException {

        Path file = tempDir.resolve("missing-orders.json");
        OrderRepository repository = new OrderRepository(file);

        List<OrderRecord> result = repository.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findAllShouldThrowIOExceptionWhenFileContainsInvalidJson()
            throws IOException {

        Path file = tempDir.resolve("invalid-orders.json");
        Files.writeString(file, "{ invalid json }");

        OrderRepository repository = new OrderRepository(file);

        assertThrows(IOException.class, repository::findAll);
    }
}
