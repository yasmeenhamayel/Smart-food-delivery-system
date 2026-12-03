package com.smartdelivery.domain;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class User {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private String name;
    private String username;
    private String passwordHash;
    private String salt;
    private Role role;

    public User(String name, String username, String password, Role role) {
        this.name = name;
        this.username = username;
        this.role = role;

        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);

        this.salt = Base64.getEncoder().encodeToString(saltBytes);
        this.passwordHash = hashPassword(password, saltBytes);
    }

    private User(String name, String username, String passwordHash,
                 String salt, Role role) {
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public boolean checkPassword(String password) {
        if (password == null) {
            return false;
        }

        byte[] saltBytes = Base64.getDecoder().decode(salt);
        String enteredHash = hashPassword(password, saltBytes);

        return MessageDigest.isEqual(
                passwordHash.getBytes(),
                enteredHash.getBytes()
        );
    }

    public static User restore(String name, String username,
                               String passwordHash, String salt, Role role) {
        return new User(name, username, passwordHash, salt, role);
    }

    private String hashPassword(String password, byte[] saltBytes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    saltBytes,
                    ITERATIONS,
                    KEY_LENGTH
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

                byte[] hash = factory.generateSecret(spec).getEncoded();

                return Base64.getEncoder().encodeToString(hash);
            } finally {
                spec.clearPassword();
            }

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not hash password", e);
        }
    }
}