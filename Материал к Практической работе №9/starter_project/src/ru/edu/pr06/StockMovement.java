package ru.edu.pr09;

import java.util.Objects;

public record StockMovement(String itemCode, MovementType type, int quantity) {
    public StockMovement {
        itemCode = StockItem.normalizeCode(itemCode);
        Objects.requireNonNull(type, "Тип движения не должен быть null");
        StockItem.requirePositiveQuantity(quantity);
    }
}
