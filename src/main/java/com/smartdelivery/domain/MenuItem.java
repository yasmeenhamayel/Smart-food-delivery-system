
package com.smartdelivery.domain;

public class MenuItem {

    private String name;
    private double price;
    private boolean available;
    private double weight;

    // Backward compatibility with previous sprints
    public MenuItem(String name, double price, boolean available) {
        validateName(name);
        validatePrice(price);

        this.name = name;
        this.price = price;
        this.available = available;
        this.weight = 0.0;
    }

    // Constructor used for items with a specified weight
    public MenuItem(String name, double price, boolean available, double weight) {
        validateName(name);
        validatePrice(price);

        if (weight <= 0 || !Double.isFinite(weight)) {
            throw new IllegalArgumentException("Weight must be positive and finite");
        }

        this.name = name;
        this.price = price;
        this.available = available;
        this.weight = weight;
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item name cannot be null or empty");
        }
    }

    private void validatePrice(double price) {
        if (price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Price must be non-negative and finite");
        }
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public double getWeight() {
        return weight;
    }
}
