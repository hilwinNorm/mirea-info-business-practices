package ru.edu.pr09;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();
    private final Map<Category, Integer> totals = new EnumMap<>(Category.class);

    public Warehouse() {
        for (Category category : Category.values()) {
            totals.put(category, 0);
        }
    }

    public void addItem(StockItem item) {
        Objects.requireNonNull(item, "Позиция не должна быть null");
        String code = item.getCode();
        if (items.containsKey(code)) {
            throw new IllegalArgumentException("Инвентарный код уже существует: " + code);
        }

        Category category = item.getCategory();
        int updatedTotal = addExactly(totals.get(category), item.getQuantity());
        items.put(code, item.copy());
        totals.put(category, updatedTotal);
    }

    public void receive(String code, int quantity) {
        StockItem item = requireItem(code);
        StockItem.requirePositiveQuantity(quantity);

        int updatedTotal = addExactly(totals.get(item.getCategory()), quantity);
        item.increase(quantity);
        totals.put(item.getCategory(), updatedTotal);
        movements.add(new StockMovement(item.getCode(), MovementType.RECEIVE, quantity));
    }

    public void issue(String code, int quantity) {
        StockItem item = requireItem(code);
        StockItem.requirePositiveQuantity(quantity);
        item.decrease(quantity);

        int updatedTotal = totals.get(item.getCategory()) - quantity;
        totals.put(item.getCategory(), updatedTotal);
        movements.add(new StockMovement(item.getCode(), MovementType.ISSUE, quantity));
    }

    public Optional<StockItem> findByCode(String code) {
        String normalizedCode = StockItem.normalizeCode(code);
        StockItem item = items.get(normalizedCode);
        return item == null ? Optional.empty() : Optional.of(item.copy());
    }

    public List<StockItem> findByCategory(Category category) {
        Objects.requireNonNull(category, "Категория не должна быть null");
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == category) {
                result.add(item.copy());
            }
        }
        return result;
    }

    public Map<Category, Double> totalsByCategory() {
        Map<Category, Double> result = new EnumMap<>(Category.class);
        for (StockItem item : items.values()) {
            Category.category = item.getCategory();
            double value = item.getPrice() * item.getQuantity();
            result.put(category, result.getOrDefault(category, 0.0) + value);
        }

        return result;
    }

    public static double addTotalValue(Warehouse wh) {
        Objects.requireNonNull(wh, "Warehouse cannot be null");
        double total = 0.0;

        for (StockItem item : wh.items.values()) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }

    public Set<Category> categories() {
        Set<Category> result = new HashSet<>();
        for (StockItem item : items.values()) {
            result.add(item.getCategory());
        }
        return result;
    }

    public List<StockMovement> movements() {
        return new ArrayList<>(movements);
    }

    public Set<String> itemCodes() {
        return new HashSet<>(items.keySet());
    }

    public int size() {
        return items.size();
    }

    private StockItem requireItem(String code) {
        String normalizedCode = StockItem.normalizeCode(code);
        StockItem item = items.get(normalizedCode);
        if (item == null) {
            throw new NoSuchElementException("Позиция не найдена: " + normalizedCode);
        }
        return item;
    }

    private static int addExactly(int current, int addition) {
        try {
            return Math.addExact(current, addition);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Переполнение сводного количества по категории", exception);
        }
    }
}
