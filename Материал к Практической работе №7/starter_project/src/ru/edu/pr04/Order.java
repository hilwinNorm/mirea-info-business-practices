package ru.edu.pr04;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class Order {
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "employee is null");
    }

    public void addProduct(Product product, int quantity) {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("order is confirmed");
        }

        // Validate the product and quantity before checking for a duplicate ID.
        OrderItem newItem = new OrderItem(product, quantity);
        String productId = product.getId();

        // Variant 10, part A: duplicate product IDs are rejected.
        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                throw new IllegalStateException(
                    "product with id " + productId + " already exists in order"
                );
            }
        }

        items.add(newItem);
    }

    public void removeProduct(String productId) {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("order is confirmed");
        }

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("productId is null or blank");
        }

        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem item = iterator.next();
            if (item.getProduct().getId().equals(productId)) {
                iterator.remove();
                return;
            }
        }
    }

    public double total() {
        double sum = 0.0;

        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }

        return sum;
    }

    public void confirm() {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("order is confirmed");
        }

        if (items.isEmpty()) {
            throw new IllegalStateException("order is empty");
        }

        status = OrderStatus.CONFIRMED;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Employee getEmployee() {
        return employee;
    }
}
