package ru.edu.pr04;

public class SelfCheck {
    private static int unitPassed = 0;
    private static int unitFailed = 0;
    private static int testNum = 1;

    public static void main(String[] args) {

        runUnitChecks();

        System.out.println("\n=== RESULTS ===");
        System.out.println("Passed: " + unitPassed);
        System.out.println("Failed: " + unitFailed);
        System.out.println("Total:  " + (unitPassed + unitFailed));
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
    }

    private static void runProductChecks() {
        // Tests 1–6

        checkProduct("M01", "Monitor", 30000, true);
        checkProduct(null, "Monitor", 30000, false);
        checkProduct("", "Monitor", 30000, false);
        checkProduct("M01", null, 30000, false);
        checkProduct("M01", "Monitor", 0, false);
        checkProduct("M01", "Monitor", -100, false);
    }

    private static void runOrderItemChecks(Product exampleProduct) {
        // Tests 7–12

        checkOrderItem(exampleProduct, 2, true);
        checkOrderItem(exampleProduct, 0, false);
        checkOrderItem(exampleProduct, 101, false);
        checkOrderItem(exampleProduct, 1, true);
        checkOrderItem(exampleProduct, 100, true);
        checkQuantityIncrease(exampleProduct, 2, 3, 5);
    }

    private static void runOrderChecks() {
        // Tests 13–18

        Employee employee = new Employee("E01", "John Smith");

        Product monitor = new Product("M01", "Monitor", 30000);
        Product keyboard = new Product("K01", "Keyboard", 5000);

        // Test 13: Adding two different products
        Order order = new Order(employee);
        order.addProduct(monitor, 2);
        order.addProduct(keyboard, 3);

        check(
            "Order adds two different products",
            order.getItems().size() == 2
        );

        // Test 14: Rejecting the same product ID
        boolean duplicateRejected = false;

        try {
            order.addProduct(monitor, 1);
        }
        catch (IllegalStateException e) {
            duplicateRejected = true;
        }

        check(
            "Order rejects duplicate products",
            duplicateRejected
        );

        // Test 15: Calculating total
        check(
            "Order calculates total",
            order.total() == 75000.0
        );

        // Test 16: Confirming a nonempty order
        Order orderToConfirm = new Order(employee);
        orderToConfirm.addProduct(monitor, 1);
        orderToConfirm.confirm();

        check(
            "Confirming nonempty order changes status",
            orderToConfirm.getStatus() == OrderStatus.CONFIRMED
        );

        // Test 17: Confirming an empty order
        checkEmptyOrderConfirmation();

        // Test 18: Adding a product after confirmation
        boolean addAfterConfirmRejected = false;

        try {
            orderToConfirm.addProduct(keyboard, 1);
        }
        catch (IllegalStateException e) {
            addAfterConfirmRejected = true;
        }

        check(
            "Adding product after confirmation throws exception",
            addAfterConfirmRejected
        );
    }

    private static void checkEmptyOrderConfirmation() {

        Order order = new Order(
            new Employee("E02", "Jane Smith")
        );

        boolean exceptionThrown = false;

        try {
            order.confirm();
        }
        catch (IllegalStateException e) {
            exceptionThrown = true;
        }

        check(
            "Confirming empty order throws exception",
            exceptionThrown
        );
    }

    private static void runVariantChecks() {
        // Tests 19–22

        Employee employee = new Employee("E10", "Variant Test");

        Product firstMonitor = new Product("M10", "Monitor", 30000);
        Product secondMonitor = new Product("M10", "Another monitor", 35000);

        Order order = new Order(employee);
        order.addProduct(firstMonitor, 2);

        // Test 19: Two different Product objects with the same ID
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

        // Test 20: Duplicate rejection must not change the order
        check(
            "Variant 10: duplicate rejection leaves order unchanged",
            order.getItems().size() == 1
                && order.getItems().get(0).getQuantity() == 2
                && order.getItems().get(0).getProduct().getPrice() == 30000.0
        );

        // Tests 21–22: addDuplicateCheck()
        OrderService service = new OrderService();

        check(
            "Variant 10: duplicate check returns true for existing ID",
            service.addDuplicateCheck(order, "M10")
        );

        check(
            "Variant 10: duplicate check returns false for missing ID",
            !service.addDuplicateCheck(order, "X99")
        );
    }

    private static void check(String testName, boolean condition) {
        if (condition) {
            unitPassed++;
            System.out.println("[PASS] unit/Test " + testNum + " - " + testName);
        } else {
            unitFailed++;
            System.out.println("[FAIL] unit/Test " + testNum + " - " + testName);
        }

        testNum++;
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
