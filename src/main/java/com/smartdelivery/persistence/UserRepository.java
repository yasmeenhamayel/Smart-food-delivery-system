package com.smartdelivery.persistence;

import com.smartdelivery.domain.Role;
import com.smartdelivery.domain.User;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private final JsonFileStorage storage;
    private final Path filePath;

    public UserRepository(Path filePath) {
        this.storage = new JsonFileStorage();
        this.filePath = filePath;
    }

    public void saveAll(List<User> users) throws IOException {
        List<UserData> data = new ArrayList<>();

        for (User user : users) {
            data.add(new UserData(
                    user.getName(),
                    user.getUsername(),
                    user.getPasswordHash(),
                    user.getSalt(),
                    user.getRole()
            ));
        }

        storage.writeList(filePath, data);
    }

    public List<User> findAll() throws IOException {
        List<UserData> data =
                storage.readList(filePath, UserData.class);

        List<User> users = new ArrayList<>();

        for (UserData item : data) {
            users.add(User.restore(
                    item.name,
                    item.username,
                    item.passwordHash,
                    item.salt,
                    item.role
            ));
        }

        return users;
    }

    public static class UserData {
        public String name;
        public String username;
        public String passwordHash;
        public String salt;
        public Role role;

        public UserData() {
        }

        public UserData(String name, String username,
                        String passwordHash, String salt, Role role) {
            this.name = name;
            this.username = username;
            this.passwordHash = passwordHash;
            this.salt = salt;
            this.role = role;
        }
    }
}