package ru.edu.pr07;

public class SelfCheck {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());

        DeliveryRequest pickup = new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 1000);
        DeliveryRequest standard = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
        DeliveryRequest express = new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000);
        DeliveryRequest drone = new DeliveryRequest(DeliveryType.DRONE, 3, 2, 5000);

        check("01 pickup supports", new PickupPolicy().supports(pickup));
        check("02 pickup cost", eq(new PickupPolicy().calculateCost(pickup), 0.0));

        check("03 standard supports", new StandardCourierPolicy().supports(standard));
        check("04 standard rejects >20kg",
                !new StandardCourierPolicy().supports(
                        new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000)));
        check("05 standard cost", eq(new StandardCourierPolicy().calculateCost(standard), 600.0));
        check("06 standard min cost 30",
                eq(new StandardCourierPolicy().calculateCost(
                        new DeliveryRequest(DeliveryType.STANDARD, 0.5, 1, 500)), 30.0));

        check("07 express supports", new ExpressPolicy().supports(express));
        check("08 express rejects >10kg",
                !new ExpressPolicy().supports(
                        new DeliveryRequest(DeliveryType.EXPRESS, 5, 15, 3000)));
        check("09 express cost", eq(new ExpressPolicy().calculateCost(express), 1040.0));
        check("10 express cost 2",
                eq(new ExpressPolicy().calculateCost(
                        new DeliveryRequest(DeliveryType.EXPRESS, 20, 5, 10000)), 2100.0));

        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        check("11 factory standard",
                factory.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy);
        check("12 factory express",
                factory.get(DeliveryType.EXPRESS) instanceof ExpressPolicy);
        check("13 factory pickup",
                factory.get(DeliveryType.PICKUP) instanceof PickupPolicy);
        check("14 factory drone",
                factory.get(DeliveryType.DRONE) instanceof DronePolicy);

        check("15 service standard", eq(service.calculate(standard), 600.0));
        check("16 service express", eq(service.calculate(express), 1040.0));
        check("17 service pickup", eq(service.calculate(pickup), 0.0));

        boolean thrown = false;
        try {
            service.calculate(new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000));
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("18 service throws on overweight", thrown);

        runDataDriven("data/sample.csv");

        boolean negativeDistanceRejected = false;
        DeliveryRequest record = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12);
        System.out.println("Created standart record: " + record);

        try {
            DeliveryRequest invalidRequest = new DeliveryRequest(DeliveryType.STANDARD, -5, 4.5, 12000);
            System.out.println("Created invalid request: " + invalidRequest);
        } catch(IllegalArgumentException e) {
            negativeDistanceRejected = true;
            System.out.println("Expected exception for distanceKm < 0: " + e);
        }

        check("19 record throws on negative speed", negativeDistanceRejected);

        System.out.println("TOTAL: passed=" + passed + ", failed=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runDataDriven(String fileName) {
        java.nio.file.Path path = java.nio.file.Path.of(fileName);
        if (!java.nio.file.Files.exists(path)) return;
        try (var br = java.nio.file.Files.newBufferedReader(path)) {
            String line; boolean header = true;
            DeliveryService svc = new DeliveryService(new DeliveryPolicyFactory());
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.isBlank()) continue;
                String[] f = line.split(";", -1);
                if (f.length != 5) { check("CSV format", false); continue; }
                DeliveryType t = DeliveryType.valueOf(f[0].trim());
                double d = Double.parseDouble(f[1].trim());
                double w = Double.parseDouble(f[2].trim());
                double o = Double.parseDouble(f[3].trim());
                String exp = f[4].trim();
                DeliveryRequest req = new DeliveryRequest(t, d, w, o);
                if (exp.startsWith("OK:cost=")) {
                    double want = Double.parseDouble(exp.substring(8));
                    check("CSV " + line, eq(svc.calculate(req), want));
                } else if (exp.startsWith("SKIP:")) {
                    boolean thrown = false;
                    try { svc.calculate(req); }
                    catch (IllegalArgumentException e) { thrown = true; }
                    check("CSV " + line, thrown);
                }
            }
        } catch (Exception e) {
            check("CSV read", false);
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static boolean eq(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }
}