package com.smartdelivery.persistence;

import com.smartdelivery.domain.Restaurant;
import com.smartdelivery.domain.MenuItem;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class RestaurantRepository {

    private final JsonFileStorage storage;
    private final Path filePath;

    public RestaurantRepository(Path filePath) {
        this.storage = new JsonFileStorage();
        this.filePath = filePath;
    }

    public void saveAll(List<Restaurant> restaurants)
            throws IOException {

        List<RestaurantData> data = new ArrayList<>();

        for (Restaurant restaurant : restaurants) {

            List<MenuItemData> menuData = new ArrayList<>();

            for (MenuItem item : restaurant.getMenuItems()) {
                menuData.add(new MenuItemData(
                        item.getName(),
                        item.getPrice(),
                        item.isAvailable(),
                        item.getWeight()
                ));
            }

            data.add(new RestaurantData(
                    restaurant.getName(),
                    restaurant.isOpen(),
                    restaurant.getMinOrderValue(),
                    restaurant.getDeliveryAreas(),
                    menuData
            ));
        }

        storage.writeList(filePath, data);
    }

    public List<Restaurant> findAll() throws IOException {

        List<RestaurantData> data =
                storage.readList(filePath, RestaurantData.class);

        List<Restaurant> restaurants = new ArrayList<>();

        for (RestaurantData item : data) {

            Restaurant restaurant = new Restaurant(
                    item.name,
                    item.open,
                    item.minOrderValue,
                    item.deliveryAreas
            );

            if (item.menuItems != null) {
                for (MenuItemData menuItem : item.menuItems) {

                    MenuItem newItem;

                    if (menuItem.weight == 0.0) {
                        newItem = new MenuItem(
                                menuItem.name,
                                menuItem.price,
                                menuItem.available
                        );
                    } else {
                        newItem = new MenuItem(
                                menuItem.name,
                                menuItem.price,
                                menuItem.available,
                                menuItem.weight
                        );
                    }

                    restaurant.addMenuItem(newItem);
                }
            }

            restaurants.add(restaurant);
        }

        return restaurants;
    }

    public static class RestaurantData {

        public String name;
        public boolean open;
        public double minOrderValue;
        public Set<String> deliveryAreas;
        public List<MenuItemData> menuItems;

        public RestaurantData() {
        }

        public RestaurantData(
                String name,
                boolean open,
                double minOrderValue,
                Set<String> deliveryAreas,
                List<MenuItemData> menuItems) {

            this.name = name;
            this.open = open;
            this.minOrderValue = minOrderValue;
            this.deliveryAreas = deliveryAreas;
            this.menuItems = menuItems;
        }
    }

    public static class MenuItemData {

        public String name;
        public double price;
        public boolean available;
        public double weight;

        public MenuItemData() {
        }

        public MenuItemData(
                String name,
                double price,
                boolean available,
                double weight) {

            this.name = name;
            this.price = price;
            this.available = available;
            this.weight = weight;
        }
    }
}