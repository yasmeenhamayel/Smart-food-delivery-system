
package com.smartdelivery.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonFileStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldWriteAndReadList() throws IOException {
        JsonFileStorage storage = new JsonFileStorage();

        Path file = tempDir.resolve("items.json");

        List<String> items = List.of("Pizza", "Burger", "Pasta");

        storage.writeList(file, items);

        List<String> result = storage.readList(file, String.class);

        assertEquals(items, result);
    }

    @Test
    void shouldReturnEmptyListWhenFileDoesNotExist()
            throws IOException {

        JsonFileStorage storage = new JsonFileStorage();

        Path file = tempDir.resolve("missing.json");

        List<String> result = storage.readList(file, String.class);

        assertTrue(result.isEmpty());
    }
}
