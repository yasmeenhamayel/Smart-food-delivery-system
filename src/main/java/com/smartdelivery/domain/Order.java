
package com.smartdelivery.domain;

import com.smartdelivery.observer.OrderObserver;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents a customer order containing items, delivery information,
 * payment details, and its current status.
 *
 * <p>
 * An order follows a defined lifecycle, starting from PENDING and
 * ending with DELIVERED or CANCELLED.
 * </p>
 */
public class Order {

    /** The items included in this order. */
    private List<OrderItem> items;

    /** The current status of the order. */
    private OrderStatus status;

    /** The delivery cost associated with this order. */
    private double deliveryCost;

    /** The driver assigned to this order, if any. */
    private Driver driver;

    /** The payment recorded for this order, if any. */
    private Payment payment;

    /** Observers notified when the order status or driver assignment changes. */
    private List<OrderObserver> observers = new ArrayList<>();

    /**
     * Creates a new order with the given items and delivery cost.
     *
     * <p>
     * The order is initialized with PENDING status and no assigned
     * driver or recorded payment.
     * </p>
     *
     * @param items        the items included in the order
     * @param deliveryCost the delivery cost; must be non-negative and finite
     * @throws IllegalArgumentException if the items are null or empty,
     *                                  contain null elements, or the delivery cost
     *                                  is invalid
     */
    public Order(List<OrderItem> items, double deliveryCost) {

        if (items == null) {
            throw new IllegalArgumentException("Null Order");
        }

        if (items.isEmpty()) {
            throw new IllegalArgumentException("The Order is Empty");
        }

        if (deliveryCost < 0 || !Double.isFinite(deliveryCost)) {
            throw new IllegalArgumentException("Invalid delivery cost");
        }

        for (OrderItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Order item cannot be null");
            }
        }

        this.items = new ArrayList<>(items);
        this.deliveryCost = deliveryCost;
        this.status = OrderStatus.PENDING;
        this.driver = null;
        this.payment = null;
    }

    /**
     * Returns a copy of the items included in this order.
     *
     * @return a new list containing the order items
     */
    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Calculates the total price of all items before delivery cost.
     *
     * @return the sum of all order item subtotals
     */
    public double getItemTotal() {
        double total = 0;

        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    /**
     * Calculates the complete order total, including delivery cost.
     *
     * @return the item total plus the delivery cost
     */
    public double getTotal() {
        return getItemTotal() + deliveryCost;
    }

    /**
     * Returns the delivery cost of this order.
     *
     * @return the delivery cost
     */
    public double getDeliveryCost() {
        return deliveryCost;
    }

    /**
     * Returns the current status of this order.
     *
     * @return the current order status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns the payment recorded for this order.
     *
     * @return the recorded payment, or null if no payment has been recorded
     */
    public Payment getPayment() {
        return payment;
    }

    /**
     * Records a payment for this order.
     *
     * @param payment the payment to record
     * @throws IllegalArgumentException if the payment is null or its amount
     *                                  does not match the order total
     * @throws IllegalStateException    if a payment has already been recorded
     */
    public void recordPayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }

        if (this.payment != null) {
            throw new IllegalStateException("Order already has a payment");
        }

        if (Double.compare(payment.getAmount(), getTotal()) != 0) {
            throw new IllegalArgumentException(
                    "Payment amount does not match order total");
        }

        this.payment = payment;
    }

    /**
     * Registers an observer to receive order updates.
     *
     * <p>
     * The same observer is not added more than once.
     * </p>
     *
     * @param observer the observer to register
     * @throws IllegalArgumentException if the observer is null
     */
    public void addObserver(OrderObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Notifies all registered observers about the current order status.
     */
    private void notifyObservers() {
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(this, status);
        }
    }

    /**
     * Notifies all registered observers that a driver has been assigned.
     */
    private void notifyDriverAssigned() {
        for (OrderObserver observer : observers) {
            observer.onDriverAssigned(this, driver);
        }
    }

    /**
     * Cancels the order if it is still pending.
     *
     * @throws IllegalStateException if the order is not pending
     */
    public void cancel() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be cancelled");
        }

        status = OrderStatus.CANCELLED;
        notifyObservers();
    }

    /**
     * Confirms a pending order.
     *
     * @throws IllegalStateException if the order is not pending
     */
    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException();
        }

        status = OrderStatus.CONFIRMED;
        notifyObservers();
    }

    /**
     * Moves a confirmed order to the preparing state.
     *
     * @throws IllegalStateException if the order is not confirmed
     */
    public void startPreparing() {
        if (status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException();
        }

        status = OrderStatus.PREPARING;
        notifyObservers();
    }

    /**
     * Marks an order as ready after preparation.
     *
     * @throws IllegalStateException if the order is not being prepared
     */
    public void markReady() {
        if (status != OrderStatus.PREPARING) {
            throw new IllegalStateException();
        }

        status = OrderStatus.READY;
        notifyObservers();
    }

    /**
     * Marks a ready order as out for delivery.
     *
     * @throws IllegalStateException if the order is not ready
     */
    public void markOutForDelivery() {
        if (status != OrderStatus.READY) {
            throw new IllegalStateException();
        }

        status = OrderStatus.OUT_FOR_DELIVERY;
        notifyObservers();
    }

    /**
     * Marks an order as delivered and releases its assigned driver.
     *
     * @throws IllegalStateException if the order is not out for delivery
     */
    public void markDelivered() {
        if (status != OrderStatus.OUT_FOR_DELIVERY) {
            throw new IllegalStateException();
        }

        status = OrderStatus.DELIVERED;

        if (driver != null) {
            driver.setStatus(DriverStatus.AVAILABLE);
        }

        notifyObservers();
    }

    /**
     * Assigns a driver when the delivery distance is not known.
     *
     * <p>
     * Only drivers whose eligibility can be confirmed from the order alone
     * are accepted: plain drivers, and car drivers whose capacity covers the
     * order weight. Bicycle, motorcycle and electric vehicle drivers depend on
     * the delivery distance, so they must be assigned with
     * {@link #assignDriver(Driver, double)}.
     * </p>
     *
     * @param driver the driver to assign
     * @throws IllegalArgumentException if the driver is null
     * @throws IllegalStateException    if the order cannot be modified, already
     *                                  has a driver, the driver is not available,
     *                                  or the driver is not
     *                                  eligible without a distance
     */
    public void assignDriver(Driver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Driver cannot be null");
        }

        checkCanAssign(driver);

        if (!driver.canHandleOrderWithoutDistance(this)) {
            throw new IllegalStateException(
                    "Driver is not eligible for this order without a delivery distance");
        }

        completeAssignment(driver);
    }

    /**
     * Assigns a driver after checking that the driver's vehicle type can
     * handle a delivery of the given distance.
     *
     * @param driver   the driver to assign
     * @param distance the delivery distance in kilometres
     * @throws IllegalArgumentException if the driver is null or the distance
     *                                  is not positive and finite
     * @throws IllegalStateException    if the order cannot be modified, already
     *                                  has a driver, the driver is not available,
     *                                  or the driver's
     *                                  vehicle cannot handle this delivery
     */
    public void assignDriver(Driver driver, double distance) {
        if (driver == null) {
            throw new IllegalArgumentException("Driver cannot be null");
        }

        if (distance <= 0 || !Double.isFinite(distance)) {
            throw new IllegalArgumentException("Invalid delivery distance");
        }

        checkCanAssign(driver);

        if (!driver.canHandleDelivery(this, distance)) {
            throw new IllegalStateException("Driver cannot handle this delivery");
        }

        completeAssignment(driver);
    }

    /**
     * Checks whether the order and driver are in a valid state for assignment.
     *
     * @param driver the driver being checked
     * @throws IllegalStateException if the order is cancelled or delivered,
     *                               already has a driver, or the driver is not
     *                               available
     */
    private void checkCanAssign(Driver driver) {

        if (status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled orders cannot be modified");
        }

        if (status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Delivered orders cannot be modified");
        }

        if (this.driver != null) {
            throw new IllegalStateException("Order already has a driver");
        }

        if (driver.getStatus() != DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver is not available");
        }
    }

    /**
     * Completes driver assignment, marks the driver as busy, and notifies
     * registered observers.
     *
     * @param driver the driver being assigned
     */
    private void completeAssignment(Driver driver) {
        this.driver = driver;
        driver.setStatus(DriverStatus.BUSY);
        notifyDriverAssigned();
    }

    /**
     * Returns the driver assigned to this order.
     *
     * @return the assigned driver, or null if no driver has been assigned
     */
    public Driver getDriver() {
        return driver;
    }

    /**
     * Calculates the combined weight of all items in this order.
     *
     * @return the total weight of the order
     */
    public double getTotalWeight() {
        double totalWeight = 0;

        for (OrderItem item : items) {
            totalWeight += item.getTotalWeight();
        }

        return totalWeight;
    }
}
