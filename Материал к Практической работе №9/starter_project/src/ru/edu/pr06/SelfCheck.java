package ru.edu.pr06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SelfCheck {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        run("загрузка sample.csv и подсчёт категорий", SelfCheck::checksSampleCsv);
        run("приход увеличивает остаток, сводку и журнал", SelfCheck::checksReceive);
        run("выдача точного остатка допускает нулевой итог", SelfCheck::checksIssueExactBalance);
        run("выдача сверх остатка отклоняется без побочных изменений", SelfCheck::checksIssueAboveBalance);
        run("нулевое и отрицательное количество отклоняются", SelfCheck::checksNonPositiveQuantity);
        run("повтор инвентарного кода отклоняется", SelfCheck::checksDuplicateCode);
        run("неизвестный и пустой код обрабатываются контролируемо", SelfCheck::checksMissingCode);
        run("переполнение при приходе не меняет состояние склада", SelfCheck::checksOverflow);
        run("поиск возвращает независимые список и карточки", SelfCheck::checksDefensiveCopies);
        run("сводка, история и множества являются снимками", SelfCheck::checksCollectionSnapshots);
        run("equals и hashCode используют инвентарный код", SelfCheck::checksEquality);
        run("отрицательная и некорректная цена отклоняются", SelfCheck::checksInvalidPrice);

        System.out.println();
        System.out.println("ИТОГ: " + passed + " PASS, " + failed + " FAIL");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void checksSampleCsv() {
        Warehouse warehouse = loadSampleCsv(Path.of("data", "sample.csv"));
        check(warehouse.size() == 3, "В sample.csv должно быть загружено 3 позиции");
        Map<Category, Integer> totals = warehouse.totalsByCategory();
        check(totals.get(Category.COMPUTER) == 12, "Ожидается 12 единиц COMPUTER");
        check(totals.get(Category.DISPLAY) == 7, "Ожидается 7 единиц DISPLAY");
        check(totals.get(Category.PERIPHERAL) == 20, "Ожидается 20 единиц PERIPHERAL");
        check(totals.get(Category.NETWORK) == 0, "Для пустой категории итог равен 0");
        check(Warehouse.addTotalValue(warehouse) == 271500.0,
                "Стоимость оборудования должна учитывать пятый столбец price");
    }

    private static void checksReceive() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("PC-01", "Компьютер", Category.COMPUTER, 2, 1000.0));
        warehouse.receive("PC-01", 3);
        check(warehouse.findByCode("PC-01").orElseThrow().getQuantity() == 5, "Остаток должен стать 5");
        check(warehouse.totalsByCategory().get(Category.COMPUTER) == 5, "Сводка должна стать 5");
        check(warehouse.movements().size() == 1, "В журнале должна быть одна операция");
        check(warehouse.movements().get(0).type() == MovementType.RECEIVE, "Тип движения — RECEIVE");
    }

    private static void checksIssueExactBalance() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("KB-01", "Клавиатура", Category.PERIPHERAL, 4, 500.0));
        warehouse.issue("KB-01", 4);
        check(warehouse.findByCode("KB-01").orElseThrow().getQuantity() == 0,
                "Выдача всего остатка должна оставить 0");
        check(warehouse.totalsByCategory().get(Category.PERIPHERAL) == 0, "Сводка должна стать 0");
        check(warehouse.movements().get(0).type() == MovementType.ISSUE, "Тип движения — ISSUE");
    }

    private static void checksIssueAboveBalance() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("MN-01", "Монитор", Category.DISPLAY, 2, 15000.0));
        expectThrows(IllegalStateException.class, () -> warehouse.issue("MN-01", 3));
        check(warehouse.findByCode("MN-01").orElseThrow().getQuantity() == 2,
                "После неудачной выдачи остаток должен сохраниться");
        check(warehouse.totalsByCategory().get(Category.DISPLAY) == 2, "Сводка не должна измениться");
        check(warehouse.movements().isEmpty(), "Неуспешная операция не попадает в журнал");
    }

    private static void checksNonPositiveQuantity() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("NW-01", "Маршрутизатор", Category.NETWORK, 1, 3000.0));
        expectThrows(IllegalArgumentException.class, () -> warehouse.receive("NW-01", 0));
        expectThrows(IllegalArgumentException.class, () -> warehouse.issue("NW-01", -1));
        check(warehouse.findByCode("NW-01").orElseThrow().getQuantity() == 1,
                "Некорректное количество не должно менять остаток");
        check(warehouse.movements().isEmpty(), "Некорректные операции не должны журналироваться");
    }

    private static void checksDuplicateCode() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("PC-01", "Компьютер A", Category.COMPUTER, 1, 12000.0));
        expectThrows(IllegalArgumentException.class,
                () -> warehouse.addItem(new StockItem("PC-01", "Компьютер B", Category.COMPUTER, 10, 11000.0)));
        check(warehouse.size() == 1, "Количество карточек не должно измениться");
        check(warehouse.findByCode("PC-01").orElseThrow().getQuantity() == 1,
                "Исходная карточка должна остаться без изменений");
    }

    private static void checksMissingCode() {
        Warehouse warehouse = new Warehouse();
        expectThrows(IllegalArgumentException.class, () -> warehouse.findByCode("   "));
        expectThrows(IllegalArgumentException.class, () -> warehouse.receive("BAD CODE", 1));
        expectThrows(java.util.NoSuchElementException.class, () -> warehouse.issue("ABSENT-01", 1));
        check(warehouse.movements().isEmpty(), "Поиск отсутствующего кода не создаёт движение");
    }

    private static void checksOverflow() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("MAX-01", "Позиция с большим остатком", Category.COMPUTER,Integer.MAX_VALUE, 5000.0));
        expectThrows(IllegalArgumentException.class, () -> warehouse.receive("MAX-01", 1));
        check(warehouse.findByCode("MAX-01").orElseThrow().getQuantity() == Integer.MAX_VALUE,
                "Остаток не должен переполниться");
        check(warehouse.totalsByCategory().get(Category.COMPUTER) == Integer.MAX_VALUE,
                "Сводка не должна переполниться");
        check(warehouse.movements().isEmpty(), "Неуспешный приход не должен попасть в журнал");
    }

    private static void checksDefensiveCopies() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("PC-01", "Компьютер", Category.COMPUTER, 5, 3000.0));
        List<StockItem> found = warehouse.findByCategory(Category.COMPUTER);
        found.get(0).increase(10);
        found.clear();
        check(warehouse.findByCode("PC-01").orElseThrow().getQuantity() == 5,
                "Изменение списка и его карточки не должно влиять на склад");
        check(warehouse.size() == 1, "Удаление из результата поиска не удаляет позицию со склада");
    }

    private static void checksCollectionSnapshots() {
        Warehouse warehouse = new Warehouse();
        warehouse.addItem(new StockItem("PC-01", "Компьютер", Category.COMPUTER, 2, 2000.0));
        Map<Category, Integer> totals = warehouse.totalsByCategory();
        totals.put(Category.COMPUTER, 999);
        List<StockMovement> movements = warehouse.movements();
        movements.clear();
        Set<Category> categories = warehouse.categories();
        categories.clear();
        Set<String> codes = warehouse.itemCodes();
        codes.clear();
        check(warehouse.totalsByCategory().get(Category.COMPUTER) == 2, "Копия сводки независима");
        check(warehouse.categories().contains(Category.COMPUTER), "Копия Set категорий независима");
        check(warehouse.itemCodes().contains("PC-01"), "Копия Set кодов независима");
    }

    private static void checksEquality() {
        StockItem first = new StockItem("PC-01", "Первый компьютер", Category.COMPUTER, 2, 1000.0);
        StockItem second = new StockItem("PC-01", "Другое название", Category.DISPLAY, 50, 500.0);
        check(first.equals(second), "Карточки с одинаковым кодом равны");
        check(first.hashCode() == second.hashCode(), "Равные карточки имеют одинаковый hashCode");
        Set<StockItem> unique = new HashSet<>(List.of(first, second));
        check(unique.size() == 1, "Set оставляет одну карточку с одинаковым кодом");
    }

    private static void checksInvalidPrice() {
        expectThrows(IllegalArgumentException.class,
                () -> new StockItem("PC-01", "Компьютер", Category.COMPUTER, 1, -0.01));
        expectThrows(IllegalArgumentException.class,
                () -> new StockItem("PC-02", "Компьютер", Category.COMPUTER, 1, Double.NaN));
        expectThrows(IllegalArgumentException.class,
                () -> new StockItem("PC-03", "Компьютер", Category.COMPUTER, 1, Double.POSITIVE_INFINITY));
    }

    private static Warehouse loadSampleCsv(Path path) {
        try {
            List<String> lines = Files.readAllLines(path);
            if (lines.isEmpty() || !lines.get(0).trim().equals("code;name;category;quantity;price")) {
                throw new IllegalArgumentException("Неверный заголовок CSV: " + path);
            }
            Warehouse warehouse = new Warehouse();
            for (int lineNumber = 2; lineNumber <= lines.size(); lineNumber++) {
                String line = lines.get(lineNumber - 1).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] fields = line.split(";", -1);
                if (fields.length != 5) {
                    throw new IllegalArgumentException(
                            "Ожидается 5 столбцов (code;name;category;quantity;price), строка " + lineNumber
                    );
                }
                String code = fields[0].trim();
                String name = fields[1].trim();
                Category category;
                try {
                    category = Category.valueOf(fields[2].trim());
                } catch (IllegalArgumentException exception) {
                    throw new IllegalArgumentException(
                            "Неизвестная категория в строке " + lineNumber + ": " + fields[2], exception
                    );
                }
                int quantity;
                try {
                    quantity = Integer.parseInt(fields[3].trim());
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Неверное количество в строке " + lineNumber, exception);
                }
                double price;
                try {
                    price = Double.parseDouble(fields[4].trim());
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Неверная цена в строке " + lineNumber, exception);
                }
                warehouse.addItem(new StockItem(code, name, category, quantity, price));
            }
            return warehouse;
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать " + path.toAbsolutePath(), exception);
        }
    }

    private static void run(String name, Runnable check) {
        try {
            check.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable throwable) {
            failed++;
            System.out.println("FAIL: " + name + " — " + throwable.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static <T extends Throwable> void expectThrows(Class<T> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return;
            }
            throw new AssertionError(
                    "Ожидалось исключение " + expectedType.getSimpleName() +
                            ", получено " + actual.getClass().getSimpleName(), actual
            );
        }
        throw new AssertionError("Ожидалось исключение " + expectedType.getSimpleName());
    }
}
