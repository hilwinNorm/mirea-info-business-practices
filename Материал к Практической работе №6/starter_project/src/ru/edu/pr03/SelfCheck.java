package ru.edu.pr03;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class SelfCheck {
    private static final double DOUBLE_EPSILON = 0.000001;

    private static int unitPassed;
    private static int unitFailed;
    private static int dataPassed;
    private static int dataFailed;

    public static void main(String[] args) {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            runInteractive();
            return;
        }

        runUnitChecks();
        runDataDrivenChecks("data/sample.csv");

        int totalPassed = unitPassed + dataPassed;
        int totalFailed = unitFailed + dataFailed;
        System.out.println();
        System.out.println("Результат: успешно " + totalPassed
                + ", ошибок " + totalFailed
                + " (unit: " + unitPassed + "/" + (unitPassed + unitFailed)
                + ", data: " + dataPassed + "/" + (dataPassed + dataFailed) + ").");

        if (totalFailed > 0) {
            System.exit(1);
        }
    }

    private static void runUnitChecks() {
        ApprovalRouter router = new ApprovalRouter();
        unitPassed = 0;
        unitFailed = 0;

        System.out.println("=== Базовые unit-проверки (13) ===");

        // 1. Personal имеет приоритет над urgent.
        checkRoute(router, "unit/1 Personal over urgent",
                10_000L, true, RiskLevel.LOW, true,
                ApprovalRoute.SECURITY_REVIEW);

        // 2. HIGH имеет приоритет над urgent.
        checkRoute(router, "unit/2 HIGH over urgent",
                10_000L, true, RiskLevel.HIGH, false,
                ApprovalRoute.DIRECTOR_REVIEW);

        // 3. Personal имеет приоритет над HIGH.
        checkRoute(router, "unit/3 Personal over HIGH",
                10_000L, false, RiskLevel.HIGH, true,
                ApprovalRoute.SECURITY_REVIEW);

        // 4. Финансовый порог имеет приоритет над urgent.
        checkRoute(router, "unit/4 Finance over urgent",
                600_000L, true, RiskLevel.LOW, false,
                ApprovalRoute.FINANCE_REVIEW);

        // 5. Базовый FAST_TRACK.
        checkRoute(router, "unit/5 FAST_TRACK",
                10_000L, true, RiskLevel.LOW, false,
                ApprovalRoute.FAST_TRACK);

        // 6. Граница FINANCE_LIMIT включается в FINANCE_REVIEW.
        checkRoute(router, "unit/6 FINANCE_LIMIT boundary",
                500_000L, false, RiskLevel.LOW, false,
                ApprovalRoute.FINANCE_REVIEW);

        // 7. Базовый STANDARD.
        checkRoute(router, "unit/7 STANDARD",
                10_000L, false, RiskLevel.LOW, false,
                ApprovalRoute.STANDARD);

        // 8. MEDIUM не активирует правило R2.
        checkRoute(router, "unit/8 MEDIUM is neutral",
                10_000L, false, RiskLevel.MEDIUM, false,
                ApprovalRoute.STANDARD);

        // 9. Персональные данные без других условий.
        checkRoute(router, "unit/9 SECURITY_REVIEW",
                10_000L, false, RiskLevel.LOW, true,
                ApprovalRoute.SECURITY_REVIEW);

        // 10. Значение непосредственно ниже FINANCE_LIMIT.
        checkRoute(router, "unit/10 below FINANCE_LIMIT",
                499_999L, true, RiskLevel.LOW, false,
                ApprovalRoute.FAST_TRACK);

        // 11. Значение непосредственно выше FINANCE_LIMIT.
        checkRoute(router, "unit/11 above FINANCE_LIMIT",
                500_001L, false, RiskLevel.LOW, false,
                ApprovalRoute.FINANCE_REVIEW);

        // 12. amount < 0 должен приводить к IllegalArgumentException.
        checkIllegalArgument(router, "unit/12 negative amount",
                -1L, true, RiskLevel.LOW, false);

        // 13. risk == null должен приводить к IllegalArgumentException.
        checkIllegalArgument(router, "unit/13 null risk",
                10_000L, true, null, false);

        System.out.println("=== Индивидуальный вариант 10 (4 проверки) ===");

        // Часть А: CRITICAL направляется в SECURITY_REVIEW.
        checkRoute(router, "variant10/A1 CRITICAL risk",
                10_000L, false, RiskLevel.CRITICAL, false,
                ApprovalRoute.SECURITY_REVIEW);

        // Часть А: CRITICAL имеет приоритет над HIGH/суммой/срочностью.
        checkRoute(router, "variant10/A2 CRITICAL priority",
                600_000L, true, RiskLevel.CRITICAL, false,
                ApprovalRoute.SECURITY_REVIEW);

        // Часть Б: при CRITICAL применяется множитель 2.0.
        checkDouble("variant10/B1 critical payment",
                router.addCriticalPay(10_000L, RiskLevel.CRITICAL, 1.5),
                30_000.0);

        // Часть Б: для остальных уровней риска множитель остаётся обычным.
        checkDouble("variant10/B2 regular payment",
                router.addCriticalPay(10_000L, RiskLevel.HIGH, 1.5),
                15_000.0);

        System.out.println("Unit-итог: PASS " + unitPassed + ", FAIL " + unitFailed);
        System.out.println();
    }

    private static void checkRoute(ApprovalRouter router, String testName,
                                   long amount, boolean urgent, RiskLevel risk,
                                   boolean personal, ApprovalRoute expected) {
        try {
            ApprovalRoute actual = router.route(amount, urgent, risk, personal);
            if (actual == expected) {
                unitPassed++;
                System.out.println("PASS " + testName);
            } else {
                unitFailed++;
                System.out.println("FAIL " + testName + ": ожидалось "
                        + expected + ", получено " + actual);
            }
        } catch (RuntimeException e) {
            unitFailed++;
            System.out.println("FAIL " + testName + ": неожиданное исключение: "
                    + e.getMessage());
        }
    }

    private static void checkIllegalArgument(ApprovalRouter router, String testName,
                                             long amount, boolean urgent,
                                             RiskLevel risk, boolean personal) {
        try {
            ApprovalRoute actual = router.route(amount, urgent, risk, personal);
            unitFailed++;
            System.out.println("FAIL " + testName + ": ожидалось IllegalArgumentException,"
                    + " получено " + actual);
        } catch (IllegalArgumentException e) {
            unitPassed++;
            System.out.println("PASS " + testName);
        } catch (RuntimeException e) {
            unitFailed++;
            System.out.println("FAIL " + testName + ": неверный тип исключения: "
                    + e.getClass().getSimpleName());
        }
    }

    private static void checkDouble(String testName, double actual, double expected) {
        if (Math.abs(actual - expected) <= DOUBLE_EPSILON) {
            unitPassed++;
            System.out.println("PASS " + testName);
        } else {
            unitFailed++;
            System.out.println("FAIL " + testName + ": ожидалось "
                    + expected + ", получено " + actual);
        }
    }

    private static void runDataDrivenChecks(String csvFile) {
        dataPassed = 0;
        dataFailed = 0;
        ApprovalRouter router = new ApprovalRouter();
        int physicalLineNumber = 0;
        boolean headerRead = false;

        System.out.println("=== Data-driven проверки: " + csvFile + " ===");

        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                physicalLineNumber++;

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (!headerRead) {
                    headerRead = true;
                    if (!"amount;urgent;risk;personal;expected".equals(line)) {
                        dataFailed++;
                        System.out.println("FAIL data/" + physicalLineNumber
                                + ": неверный заголовок CSV");
                    }
                    continue;
                }

                checkCsvLine(router, line, physicalLineNumber);
            }

            if (!headerRead) {
                dataFailed++;
                System.out.println("FAIL data: заголовок CSV не найден");
            }
        } catch (IOException e) {
            dataFailed++;
            System.out.println("FAIL data: не удалось прочитать " + csvFile
                    + ": " + e.getMessage());
        }

        System.out.println("Data-итог: PASS " + dataPassed + ", FAIL " + dataFailed);
    }

    private static void checkCsvLine(ApprovalRouter router, String line, int lineNumber) {
        String[] data = line.split(";", -1);
        String expected = data.length >= 5 ? data[4] : null;

        try {
            if (data.length != 5) {
                throw new IllegalArgumentException("ожидалось ровно 5 колонок");
            }

            for (int i = 0; i < data.length; i++) {
                if (data[i].isEmpty()) {
                    throw new IllegalArgumentException("пустое значение в колонке " + (i + 1));
                }
                if (!data[i].equals(data[i].trim())) {
                    throw new IllegalArgumentException("пробелы вокруг значений не допускаются");
                }
            }

            long amount = Long.parseLong(data[0]);
            boolean urgent = parseBoolean(data[1]);
            RiskLevel risk = parseRisk(data[2]);
            boolean personal = parseBoolean(data[3]);

            if (isErrorExpected(expected)) {
                // Для ERROR ожидаем, что route выбросит IllegalArgumentException.
                try {
                    router.route(amount, urgent, risk, personal);
                    dataFailed++;
                    System.out.println("FAIL data/" + lineNumber
                            + ": ожидалось IllegalArgumentException, но маршрут возвращён");
                } catch (IllegalArgumentException e) {
                    dataPassed++;
                    System.out.println("PASS data/" + lineNumber);
                }
                return;
            }

            ApprovalRoute expectedRoute = ApprovalRoute.valueOf(expected);
            ApprovalRoute actualRoute = router.route(amount, urgent, risk, personal);

            if (actualRoute == expectedRoute) {
                dataPassed++;
                System.out.println("PASS data/" + lineNumber);
            } else {
                dataFailed++;
                System.out.println("FAIL data/" + lineNumber + ": ожидалось "
                        + expectedRoute + ", получено " + actualRoute);
            }
        } catch (IllegalArgumentException e) {
            if (isErrorExpected(expected)) {
                dataPassed++;
                System.out.println("PASS data/" + lineNumber + " (ожидаемая ошибка данных)");
            } else {
                dataFailed++;
                System.out.println("FAIL data/" + lineNumber + ": " + e.getMessage());
            }
        }
    }

    private static boolean isErrorExpected(String expected) {
        return "ERROR".equals(expected) || "IllegalArgumentException".equals(expected);
    }

    private static boolean parseBoolean(String value) {
        if ("true".equals(value)) {
            return true;
        }
        if ("false".equals(value)) {
            return false;
        }
        throw new IllegalArgumentException("boolean должен быть true или false: " + value);
    }

    private static RiskLevel parseRisk(String value) {
        if ("null".equals(value)) {
            return null;
        }
        return RiskLevel.valueOf(value);
    }

    private static void runInteractive() {
        ApprovalRouter router = new ApprovalRouter();
        System.out.println("Интерактивный режим. Формат: amount;urgent;risk;personal");
        System.out.println("Пример: 10000;true;LOW;false");
        System.out.println("Для выхода введите exit или пустую строку.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String line = scanner.nextLine();
                if (line.trim().isEmpty() || "exit".equalsIgnoreCase(line.trim())) {
                    break;
                }

                try {
                    String[] data = line.split(";", -1);
                    if (data.length != 4) {
                        throw new IllegalArgumentException("нужно ровно 4 значения через ;");
                    }
                    for (int i = 0; i < data.length; i++) {
                        if (data[i].isEmpty() || !data[i].equals(data[i].trim())) {
                            throw new IllegalArgumentException("пустые значения и пробелы не допускаются");
                        }
                    }

                    long amount = Long.parseLong(data[0]);
                    boolean urgent = parseBoolean(data[1]);
                    RiskLevel risk = parseRisk(data[2]);
                    boolean personal = parseBoolean(data[3]);

                    ApprovalRoute route = router.route(amount, urgent, risk, personal);
                    System.out.println("Маршрут: " + route);
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        }

        System.out.println("Интерактивный режим завершён.");
    }
}
