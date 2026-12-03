
package com.smartdelivery.persistence;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class JsonFileStorage {

    private final ObjectMapper mapper;

    public JsonFileStorage() {
        mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public <T> List<T> readList(Path filePath, Class<T> itemType)
            throws IOException {

        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        JavaType listType = mapper.getTypeFactory()
                .constructCollectionType(List.class, itemType);

        return mapper.readValue(filePath.toFile(), listType);
    }

    public void writeList(Path filePath, List<?> data)
            throws IOException {

        Path absolutePath = filePath.toAbsolutePath();
        Path parent = absolutePath.getParent();

        Files.createDirectories(parent);

        Path tempFile = Files.createTempFile(
                parent,
                absolutePath.getFileName().toString(),
                ".tmp"
        );

        try {
            // Write data to the temporary file first
            mapper.writeValue(tempFile.toFile(), data);

            // Replace the original file after successful writing
            try {
                Files.move(
                        tempFile,
                        absolutePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                // Use a normal move if atomic move is not supported
                Files.move(
                        tempFile,
                        absolutePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            // Remove the temporary file if it still exists
            Files.deleteIfExists(tempFile);
        }
    }
}
