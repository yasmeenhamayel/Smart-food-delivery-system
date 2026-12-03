
package com.smartdelivery.persistence;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class OrderRepository {

    private final JsonFileStorage storage;
    private final Path filePath;

    public OrderRepository(Path filePath) {
        this.storage = new JsonFileStorage();
        this.filePath = filePath;
    }

    public void saveAll(List<OrderRecord> orders)
            throws IOException {

        storage.writeList(filePath, orders);
    }

    public List<OrderRecord> findAll()
            throws IOException {

        return storage.readList(filePath, OrderRecord.class);
    }
}
