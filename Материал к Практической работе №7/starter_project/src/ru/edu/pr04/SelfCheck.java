package ru.edu.pr04;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {
    private static int unitPassed = 0;
    private static int unitFailed = 0;
    private static int dataPassed = 0;
    private static int dataFailed = 0;
    private static int testNum = 1;

    public static void main(String[] args) {
        runUnitChecks();
        runDataDrivenChecks();

        System.out.println("\n=== RESULTS ===");
        System.out.println("Unit checks: " + unitPassed + " PASS, " + unitFailed + " FAIL");
        System.out.println("CSV checks:  " + dataPassed + " PASS, " + dataFailed + " FAIL");
        System.out.println("Total:       " + (unitPassed + unitFailed + dataPassed + dataFailed));

        if (args.length > 0 && "interactive".equalsIgnoreCase(args[0])) {
            runInteractiveMode();
        }

        if (unitFailed > 0 || dataFailed > 0) {
            System.exit(1);
        }
    }

    private static void runUnitChecks() {
        unitPassed = 0;
        unitFailed = 0;
        testNum = 1;

        System.out.println("=== Base unit-checks (18) ===");

        runProductChecks();

        Product exampleProduct = new Product("01", "Pogo", 1200);
        runOrderItemChecks(exampleProduct);
        runOrderChecks();

        System.out.println("\n=== Variant 10 checks (4) ===");
        runVariantChecks();

        System.out.println("\n=== Additional checks ===");
        runAdditionalChecks();
    }

    private static void runProductChecks() {
        // Tests 1-6
        checkProduct("M01", "Monitor", 30000, true);
        checkProduct(null, "Monitor", 30000, false);
        checkProduct("", "Monitor", 30000, false);
        checkProduct("M01", null, 30000, false);
        checkProduct("M01", "Monitor", 0, false);
        checkProduct("M01", "Monitor", -100, false);
    }

    private static void runOrderItemChecks(Product exampleProduct) {
        // Tests 7-12
        checkOrderItem(exampleProduct, 2, true);
        checkOrderItem(exampleProduct, 0, false);
        checkOrderItem(exampleProduct, 101, false);
        checkOrderItem(exampleProduct, 1, true);
        checkOrderItem(exampleProduct, 100, true);
        checkQuantityIncrease(exampleProduct, 2, 3, 5);
    }

    private static void runOrderChecks() {
        // Tests 13-18
        Employee employee = new Employee("E01", "John Smith");

        Product monitor = new Product("M01", "Monitor", 30000);
        Product keyboard = new Product("K01", "Keyboard", 5000);

        Order order = new Order(employee);
        order.addProduct(monitor, 2);
        order.addProduct(keyboard, 3);

        check(
            "Order adds two different products",
            order.getItems().size() == 2
        );

        // Variant 10 changes the base duplicate behavior: reject instead of merge.
        boolean duplicateRejected = false;
        try {
            order.addProduct(monitor, 1);
        }
        catch (IllegalStateException e) {
            duplicateRejected = true;
        }

        check(
            "Order rejects a duplicate product ID",
            duplicateRejected
                && order.getItems().size() == 2
                && order.getItems().get(0).getQuantity() == 2
        );

        check(
            "Order calculates total",
            order.total() == 75000.0
        );

        Order orderToConfirm = new Order(employee);
        orderToConfirm.addProduct(monitor, 1);
        orderToConfirm.confirm();

        check(
            "Confirming nonempty order changes status",
            orderToConfirm.getStatus() == OrderStatus.CONFIRMED
        );

        checkEmptyOrderConfirmation();

        boolean addAfterConfirmRejected = false;
        try {
            orderToConfirm.addProduct(keyboard, 1);
        }
        catch (IllegalStateException e) {
            addAfterConfirmRejected = true;
        }

        check(
            "Adding a product after confirmation throws exception",
            addAfterConfirmRejected
        );
    }

    private static void checkEmptyOrderConfirmation() {
        Order order = new Order(new Employee("E02", "Jane Smith"));

        boolean exceptionThrown = false;
        try {
            order.confirm();
        }
        catch (IllegalStateException e) {
            exceptionThrown = "order is empty".equals(e.getMessage());
        }

        check(
            "Confirming an empty order throws the expected exception",
            exceptionThrown
        );
    }

    private static void runVariantChecks() {
        Employee employee = new Employee("E10", "Variant Test");

        Product firstMonitor = new Product("M10", "Monitor", 30000);
        Product secondMonitor = new Product("M10", "Another monitor", 35000);

        Order order = new Order(employee);
        order.addProduct(firstMonitor, 2);

        // Test 19: different Product objects with the same ID are duplicates.
        boolean duplicateRejected = false;
        try {
            order.addProduct(secondMonitor, 1);
        }
        catch (IllegalStateException e) {
            duplicateRejected = true;
        }

        check(
            "Variant 10: rejects different Product objects with the same ID",
            duplicateRejected
        );

        // Test 20: a rejected duplicate must not change the order.
        check(
            "Variant 10: duplicate rejection leaves the order unchanged",
            order.getItems().size() == 1
                && order.getItems().get(0).getQuantity() == 2
                && order.getItems().get(0).getProduct().getPrice() == 30000.0
        );

        OrderService service = new OrderService();
        check(
            "Variant 10: duplicate check returns true for an existing ID",
            service.addDuplicateCheck(order, "M10")
        );

        check(
            "Variant 10: duplicate check returns false for a missing ID",
            !service.addDuplicateCheck(order, "X99")
        );
    }

    private static void runAdditionalChecks() {
        Employee employee = new Employee("E20", "Additional Test");
        Product monitor = new Product("M20", "Monitor", 1000);
        Product keyboard = new Product("K20", "Keyboard", 500);

        Order removableOrder = new Order(employee);
        removableOrder.addProduct(monitor, 1);
        removableOrder.addProduct(keyboard, 1);
        removableOrder.removeProduct("M20");

        check(
            "removeProduct removes the requested item",
            removableOrder.getItems().size() == 1
                && removableOrder.getItems().get(0).getProduct().getId().equals("K20")
        );

        Order confirmedOrder = new Order(employee);
        confirmedOrder.addProduct(monitor, 1);
        confirmedOrder.confirm();

        boolean removeAfterConfirmRejected = false;
        try {
            confirmedOrder.removeProduct("M20");
        }
        catch (IllegalStateException e) {
            removeAfterConfirmRejected = true;
        }

        check(
            "removeProduct after confirmation throws exception",
            removeAfterConfirmRejected
        );

        boolean secondConfirmRejected = false;
        try {
            confirmedOrder.confirm();
        }
        catch (IllegalStateException e) {
            secondConfirmRejected = true;
        }

        check(
            "confirm called twice throws exception",
            secondConfirmRejected
        );

        boolean listIsImmutable = false;
        try {
            List<OrderItem> items = removableOrder.getItems();
            items.add(new OrderItem(monitor, 1));
        }
        catch (UnsupportedOperationException e) {
            listIsImmutable = true;
        }

        check(
            "getItems returns an immutable list",
            listIsImmutable
        );

        boolean nullEmployeeRejected = false;
        try {
            new Order(null);
        }
        catch (NullPointerException e) {
            nullEmployeeRejected = true;
        }

        check(
            "Order rejects a null employee",
            nullEmployeeRejected
        );

        boolean tooLargeIncreaseRejected = false;
        try {
            new OrderItem(monitor, 100).increase(1);
        }
        catch (IllegalArgumentException e) {
            tooLargeIncreaseRejected = true;
        }

        check(
            "increase cannot exceed the maximum quantity",
            tooLargeIncreaseRejected
        );
    }

    private static void runDataDrivenChecks() {
        System.out.println("\n=== Data-driven checks: data/sample.csv ===");
        dataPassed = 0;
        dataFailed = 0;

        Path csvPath = Path.of("data", "sample.csv");
        Order order = new Order(new Employee("CSV", "CSV Test"));

        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            String line;
            int lineNumber = 0;
            boolean headerSkipped = false;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }

                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                String[] values = line.split(";", -1);
                if (values.length != 5) {
                    dataCheck(
                        "CSV line " + lineNumber + " has five columns",
                        false,
                        "expected 5 columns, found " + values.length
                    );
                    continue;
                }

                String productId = values[0];
                String expected = values[4];
                String actual;

                try {
                    validateNoSurroundingWhitespace(values);
                    Product product = new Product(
                        productId,
                        values[1],
                        Double.parseDouble(values[2])
                    );
                    int quantity = Integer.parseInt(values[3]);
                    order.addProduct(product, quantity);
                    actual = "OK:qty=" + findQuantity(order, productId);
                }
                catch (IllegalStateException e) {
                    actual = "ERROR:IllegalStateException";
                }
                catch (IllegalArgumentException e) {
                    actual = "SKIP:" + e.getMessage();
                }

                dataCheck(
                    "CSV line " + lineNumber + " (" + productId + ")",
                    expected.equals(actual),
                    "expected " + expected + ", actual " + actual
                );
            }
        }
        catch (IOException e) {
            dataCheck(
                "CSV file can be read",
                false,
                "could not read " + csvPath + ": " + e.getMessage()
            );
        }

        System.out.println(
            "CSV summary: " + dataPassed + " PASS, " + dataFailed + " FAIL"
        );
        System.out.println(
            "CSV order: " + order.getItems().size()
                + " unique positions, total = " + order.total()
        );
    }

    private static int findQuantity(Order order, String productId) {
        for (OrderItem item : order.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                return item.getQuantity();
            }
        }

        return 0;
    }

    private static void runInteractiveMode() {
        System.out.println("\n=== Interactive order mode ===");
        System.out.println("Enter: productId;name;price;quantity");
        System.out.println("Enter 'exit' or an empty line to finish.");

        Order order = new Order(new Employee("INTERACTIVE", "Interactive User"));
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine();
            if (line.isBlank() || "exit".equalsIgnoreCase(line.trim())) {
                break;
            }

            String[] values = line.split(";", -1);
            if (values.length != 4) {
                System.out.println("Input error: enter exactly four values separated by ';'.");
                printOrderSummary(order);
                continue;
            }

            try {
                validateNoSurroundingWhitespace(values);
                Product product = new Product(
                    values[0],
                    values[1],
                    Double.parseDouble(values[2])
                );
                int quantity = Integer.parseInt(values[3]);
                order.addProduct(product, quantity);
                System.out.println("Product added.");
            }
            catch (IllegalArgumentException e) {
                System.out.println("Input error: " + e.getMessage());
            }
            catch (IllegalStateException e) {
                System.out.println("Order error: " + e.getMessage());
            }

            printOrderSummary(order);
        }

        System.out.println("Interactive mode finished.");
        printOrderSummary(order);
    }

    private static void validateNoSurroundingWhitespace(String[] values) {
        for (String value : values) {
            if (!value.equals(value.strip())) {
                throw new IllegalArgumentException("surrounding spaces are not allowed");
            }
        }
    }

    private static void printOrderSummary(Order order) {
        System.out.println(
            "Positions: " + order.getItems().size()
                + "; total: " + order.total()
        );
    }

    private static void check(String testName, boolean condition) {
        if (condition) {
            unitPassed++;
            System.out.println("[PASS] unit/Test " + testNum + " - " + testName);
        }
        else {
            unitFailed++;
            System.out.println("[FAIL] unit/Test " + testNum + " - " + testName);
        }

        testNum++;
    }

    private static void dataCheck(String testName, boolean condition, String details) {
        if (condition) {
            dataPassed++;
            System.out.println("[PASS] " + testName + " - " + details);
        }
        else {
            dataFailed++;
            System.out.println("[FAIL] " + testName + " - " + details);
        }
    }

    private static void checkProduct(
        String id,
        String name,
        double price,
        boolean expected
    ) {
        boolean passed = false;

        try {
            Product product = new Product(id, name, price);
            passed = expected && product != null;
        }
        catch (IllegalArgumentException e) {
            passed = !expected;
        }
        catch (Exception e) {
            passed = false;
        }

        check(
            "Product constructor (" + id + ", " + name + ", " + price + ")",
            passed
        );
    }

    private static void checkOrderItem(
        Product product,
        int quantity,
        boolean expected
    ) {
        boolean passed = false;

        try {
            OrderItem orderItem = new OrderItem(product, quantity);
            passed = expected && orderItem != null;
        }
        catch (IllegalArgumentException e) {
            passed = !expected;
        }
        catch (Exception e) {
            passed = false;
        }

        check(
            "OrderItem constructor (quantity=" + quantity + ")",
            passed
        );
    }

    private static void checkQuantityIncrease(
        Product product,
        int quantity,
        int increaseAmount,
        int expectedQuantity
    ) {
        boolean correctQuantity = false;

        try {
            OrderItem orderItem = new OrderItem(product, quantity);
            orderItem.increase(increaseAmount);
            correctQuantity = orderItem.getQuantity() == expectedQuantity;
        }
        catch (Exception e) {
            correctQuantity = false;
        }

        check(
            "OrderItem increase(" + increaseAmount + ") gives quantity "
                + expectedQuantity,
            correctQuantity
        );
    }
}
