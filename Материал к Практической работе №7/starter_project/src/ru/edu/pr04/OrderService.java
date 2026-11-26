package ru.edu.pr04;

import java.util.Objects;

public class OrderService {
    public Order createOrder(Employee employee) {
        return new Order(employee);
    }

    // Variant 10, part B: check whether an order already contains this product ID.
    public boolean addDuplicateCheck(Order order, String productId) {
        Objects.requireNonNull(order, "order is null");

        for (OrderItem item : order.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                return true;
            }
        }

        return false;
    }
}
