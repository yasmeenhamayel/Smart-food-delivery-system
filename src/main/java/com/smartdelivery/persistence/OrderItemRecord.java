
package com.smartdelivery.persistence;

/**
 * Stores a snapshot of one item in an order.
 */
public class OrderItemRecord {

    private String itemName;
    private double unitPrice;
    private int quantity;
    private double weight;
    private double subtotal;

    public OrderItemRecord() {
    }

    public OrderItemRecord(
            String itemName,
            double unitPrice,
            int quantity,
            double weight,
            double subtotal) {

        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.weight = weight;
        this.subtotal = subtotal;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
