package ru.edu.pr06;

import java.util.Objects;

public class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;
    private final double price;

    public StockItem(String code, String name, Category category, int quantity, double price) {
        this.code = normalizeCode(code);
        this.name = normalizeName(name);
        this.category = Objects.requireNonNull(category, "Категория не должна быть null");
        if (quantity < 0) {
            throw new IllegalArgumentException("Начальный остаток не может быть отрицательным");
        }
        this.quantity = quantity;
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Цена должна быть конечным неотрицательным числом");
        }
        this.price = price;
    }

    public void increase(int amount) {
        requirePositiveQuantity(amount);
        try {
            quantity = Math.addExact(quantity, amount);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Переполнение остатка при приходе", exception);
        }
    }

    public void decrease(int amount) {
        requirePositiveQuantity(amount);
        if (amount > quantity) {
            throw new IllegalStateException(
                    "Недостаточно оборудования: доступно " + quantity + ", запрошено " + amount
            );
        }
        quantity -= amount;
    }

    public StockItem copy() {
        return new StockItem(code, name, category, quantity, price);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    static String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Инвентарный код не должен быть пустым");
        }
        String normalized = code.trim();
        if (normalized.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Инвентарный код не должен содержать пробелы");
        }
        return normalized;
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название позиции не должно быть пустым");
        }
        return name.trim();
    }

    static void requirePositiveQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество операции должно быть больше нуля");
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StockItem that)) {
            return false;
        }
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "StockItem{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}
