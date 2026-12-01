package ru.edu.pr05;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SelfCheck {
    private static int passed;
    private static int failed;

    private interface TestAction {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            runInteractive();
            return;
        }
		
		startEndChecks();
        runUnitChecks();
        runDataDriven("data/sample.csv");

        System.out.println();
        System.out.println("Result: " + passed + " PASS, " + failed + " FAIL");
        if (failed > 0) {
            System.exit(1);
        }
    }
	
	private static void startEndChecks() {
		final LocalDate october10 = LocalDate.of(2026, 10, 10);
		final LocalDate october12 = LocalDate.of(2026, 10, 12);

		// Start позже end: ожидаем IllegalArgumentException
		expect("date check: start after end",
		IllegalArgumentException.class,
		"start must be <= end",
		new TestAction() {
			public void run() {
				new BusinessTrip("T-01", october12, october10);
			}
		});

		// Start равен end: создание должно пройти успешно
		check("date check: start equals end",
		new TestAction() {
			public void run() {
				BusinessTrip trip = new BusinessTrip(
						"T-02", october10, october10
				);

				require(trip.getStatus() == TripStatus.DRAFT,
						"status must be DRAFT");

				require(trip.getStart().equals(trip.getEnd()),
						"dates must be equal");
			}
		});
	}

    private static void runUnitChecks() {
        passed = 0;
        failed = 0;
        final LocalDate today = LocalDate.now();
        final LocalDate past = today.minusDays(2);
        final LocalDate tomorrow = today.plusDays(1);

        check("01 constructor: valid data", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-01", today, tomorrow);
                require(trip.getStatus() == TripStatus.DRAFT, "initial status must be DRAFT");
            }
        });
        expect("02 constructor: id=null", IllegalArgumentException.class, "id is null or blank", new TestAction() {
            public void run() { new BusinessTrip(null, today, tomorrow); }
        });
        expect("03 constructor: blank id", IllegalArgumentException.class, "id is null or blank", new TestAction() {
            public void run() { new BusinessTrip("  ", today, tomorrow); }
        });
        expect("04 constructor: start=null", IllegalArgumentException.class, "start must be <= end", new TestAction() {
            public void run() { new BusinessTrip("T-04", null, tomorrow); }
        });
        expect("05 constructor: start after end", IllegalArgumentException.class, "start must be <= end", new TestAction() {
            public void run() { new BusinessTrip("T-05", tomorrow, today); }
        });
		
        check("06 submit: DRAFT -> SUBMITTED", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-06", today, tomorrow);
                trip.submit();
                require(trip.getStatus() == TripStatus.SUBMITTED, "status must be SUBMITTED");
            }
        });
        expect("07 submit: repeated submit", IllegalStateException.class, "SUBMITTED", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-07", today, tomorrow);
                trip.submit();
                trip.submit();
            }
        });
        check("08 approve: SUBMITTED -> APPROVED", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-08", today, tomorrow);
                trip.submit();
                trip.approve();
                require(trip.getStatus() == TripStatus.APPROVED, "status must be APPROVED");
            }
        });
        expect("09 approve from DRAFT", IllegalStateException.class, "APPROVED", new TestAction() {
            public void run() { new BusinessTrip("T-09", today, tomorrow).approve(); }
        });
        check("10 reject: valid 10-character reason", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-10", today, tomorrow);
                trip.submit();
                trip.reject("Not enough");
                require(trip.getStatus() == TripStatus.REJECTED, "status must be REJECTED");
            }
        });
        expect("11 reject: short reason", IllegalArgumentException.class, "at least 10", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-11", today, tomorrow);
                trip.submit();
                trip.reject("bad");
            }
        });
        expect("12 reject from DRAFT", IllegalStateException.class, "REJECTED", new TestAction() {
            public void run() { new BusinessTrip("T-12", today, tomorrow).reject("Long enough reason"); }
        });
        check("13 cancel from DRAFT", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-13", today, tomorrow);
                trip.cancel();
                require(trip.getStatus() == TripStatus.CANCELLED, "status must be CANCELLED");
            }
        });
        expect("14 cancel from COMPLETED", IllegalStateException.class, "CANCELLED", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-14", today, today);
                trip.submit();
                trip.approve();
                trip.complete(today);
                trip.cancel();
            }
        });
        check("15 complete: APPROVED and today >= end", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-15", today, today);
                trip.submit();
                trip.approve();
                trip.complete(today);
                require(trip.getStatus() == TripStatus.COMPLETED, "status must be COMPLETED");
            }
        });
        expect("16 complete from SUBMITTED", IllegalStateException.class, "COMPLETED", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-16", today, tomorrow);
                trip.submit();
                trip.complete(today);
            }
        });
        expect("17 complete before end date", IllegalStateException.class, "complete возможен только после", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-17", today, tomorrow);
                trip.submit();
                trip.approve();
                trip.complete(today);
            }
        });
        check("18 getRejectionReason after reject", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("T-18", today, tomorrow);
                trip.submit();
                trip.reject("Budget issue");
                require("Budget issue".equals(trip.getRejectionReason()), "rejection reason was not saved");
            }
        });

        // Variant 10A: submission of an already-started trip is forbidden.
        expect("19 variant 10A: past start cannot be submitted", IllegalStateException.class, "прошлом", new TestAction() {
            public void run() { new BusinessTrip("V10-A1", past, today).submit(); }
        });
        check("20 variant 10A: start=today can be submitted", new TestAction() {
            public void run() {
                BusinessTrip trip = new BusinessTrip("V10-A2", today, tomorrow);
                trip.submit();
                require(trip.getStatus() == TripStatus.SUBMITTED, "today is not in the past");
            }
        });

        final BusinessTripService service = new BusinessTripService();
        final BusinessTrip futureTrip = service.create("V10-B1", tomorrow, tomorrow.plusDays(2));
        final BusinessTrip todayTrip = service.create("V10-B2", today, tomorrow);
        check("21 variant 10B: future trip", new TestAction() {
            public void run() {
                require(service.addIsFutureTrip(futureTrip), "future trip should return true");
            }
        });
        check("22 variant 10B: trip starting today", new TestAction() {
            public void run() {
                require(!service.addIsFutureTrip(todayTrip), "trip starting today should return false");
            }
        });
        check("23 service: create and findByStatus", new TestAction() {
            public void run() {
                List<BusinessTrip> found = service.findByStatus(TripStatus.DRAFT);
                require(found.size() == 2, "expected two DRAFT trips");
            }
        });
        check("24 service: findByStatus returns immutable list", new TestAction() {
            public void run() {
                List<BusinessTrip> found = service.findByStatus(TripStatus.DRAFT);
                try {
                    found.clear();
                    throw new AssertionError("returned list must be immutable");
                } catch (UnsupportedOperationException expected) {
                    // Expected: the service does not expose its internal collection.
                }
            }
        });
    }

    private static void check(String name, TestAction action) {
        try {
            action.run();
            pass(name);
        } catch (Throwable e) {
            fail(name + ": " + messageOf(e));
        }
    }

    private static void expect(String name, Class<? extends Throwable> expectedType,
                               String messagePart, TestAction action) {
        Throwable actual = null;
        try {
            action.run();
        } catch (Throwable error) {
            actual = error;
        }

        if (actual == null) {
            fail(name + ": expected " + expectedType.getSimpleName());
        } else if (!expectedType.isInstance(actual)) {
            fail(name + ": expected " + expectedType.getSimpleName()
                    + ", got " + actual.getClass().getSimpleName());
        } else if (messagePart != null && !messageOf(actual).contains(messagePart)) {
            fail(name + ": exception message does not contain '" + messagePart + "'");
        } else {
            pass(name);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static String messageOf(Throwable error) {
        return error.getMessage() == null ? "(no message)" : error.getMessage();
    }

    private static void pass(String name) {
        passed++;
        System.out.println("PASS " + name);
    }

    private static void fail(String name) {
        failed++;
        System.out.println("FAIL " + name);
    }

    private static void runDataDriven(String fileName) {
        System.out.println();
        System.out.println("Data-driven tests: " + fileName);
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            failed++;
            System.out.println("FAIL data: file not found: " + fileName);
            return;
        }

        int rowNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line = reader.readLine(); // Header
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                runCsvRow(line, rowNumber);
            }
        } catch (IOException e) {
            failed++;
            System.out.println("FAIL data: " + e.getMessage());
        }
    }

    private static void runCsvRow(String line, int rowNumber) {
        String[] columns = line.split(";", -1);
        if (columns.length != 5) {
            fail("data/" + rowNumber + ": expected 5 columns, got " + columns.length);
            return;
        }

        String id = columns[0];
        String expected = columns[4];
        BusinessTrip trip;
        try {
            LocalDate start = LocalDate.parse(columns[1]);
            LocalDate end = LocalDate.parse(columns[2]);
            trip = new BusinessTrip(id, start, end);
        } catch (IllegalArgumentException e) {
            if (expected.startsWith("SKIP:") && messageOf(e).contains(expected.substring(5))) {
                pass("data/" + rowNumber + " constructor skip");
            } else if (expected.startsWith("SKIP:")) {
                fail("data/" + rowNumber + ": SKIP reason mismatch: " + messageOf(e));
            } else if (expected.startsWith("ERROR:IllegalArgumentException")) {
                pass("data/" + rowNumber + " expected IAE");
            } else {
                fail("data/" + rowNumber + ": unexpected constructor error: " + messageOf(e));
            }
            return;
        } catch (RuntimeException e) {
            fail("data/" + rowNumber + ": invalid CSV value: " + messageOf(e));
            return;
        }

        String action = columns[3];
        try {
            if ("SUBMIT".equals(action)) {
                trip.submit();
            } else if ("APPROVE".equals(action)) {
                trip.approve();
            } else if ("REJECT".equals(action)) {
                trip.reject("Rejected by test");
            } else if ("CANCEL".equals(action)) {
                trip.cancel();
            } else if ("COMPLETE".equals(action)) {
                trip.complete(LocalDate.now());
            } else if ("IS_FUTURE".equals(action)) {
                boolean actual = new BusinessTripService().addIsFutureTrip(trip);
                String actualText = "OK:" + actual;
                if (actualText.equals(expected)) {
                    pass("data/" + rowNumber);
                } else {
                    fail("data/" + rowNumber + ": expected " + expected + ", got " + actualText);
                }
                return;
            } else {
                fail("data/" + rowNumber + ": unknown action " + action);
                return;
            }

            String actual = "OK:status=" + trip.getStatus();
            if (actual.equals(expected)) {
                pass("data/" + rowNumber);
            } else {
                fail("data/" + rowNumber + ": expected " + expected + ", got " + actual);
            }
        } catch (IllegalStateException e) {
            if (expected.startsWith("ERROR:IllegalStateException")) {
                pass("data/" + rowNumber + " expected ISE");
            } else {
                fail("data/" + rowNumber + ": unexpected ISE: " + messageOf(e));
            }
        } catch (IllegalArgumentException e) {
            if (expected.startsWith("ERROR:IllegalArgumentException")) {
                pass("data/" + rowNumber + " expected IAE");
            } else {
                fail("data/" + rowNumber + ": unexpected IAE: " + messageOf(e));
            }
        }
    }

    private static void runInteractive() {
        System.out.println("Interactive mode for BusinessTrip");
        System.out.println("Enter trip as id;start;end (dates: yyyy-MM-dd):");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String input = reader.readLine();
            if (input == null || input.isBlank()) {
                return;
            }
            String[] data = input.split(";", -1);
            if (data.length != 3) {
                System.out.println("ERROR: expected id;start;end");
                return;
            }

            BusinessTrip trip = new BusinessTrip(
                    data[0], LocalDate.parse(data[1]), LocalDate.parse(data[2])
            );
            System.out.println("Created: " + trip.getStatus());
            System.out.println("Commands: SUBMIT, APPROVE, REJECT:<reason>, CANCEL, COMPLETE, STATUS, exit");

            while (true) {
                System.out.print("> ");
                String commandLine = reader.readLine();
                if (commandLine == null || commandLine.isBlank()
                        || "exit".equalsIgnoreCase(commandLine.trim())) {
                    break;
                }

                String command = commandLine.trim();
                try {
                    if ("SUBMIT".equalsIgnoreCase(command)) {
                        trip.submit();
                    } else if ("APPROVE".equalsIgnoreCase(command)) {
                        trip.approve();
                    } else if (command.regionMatches(true, 0, "REJECT:", 0, 7)) {
                        trip.reject(command.substring(7));
                    } else if ("CANCEL".equalsIgnoreCase(command)) {
                        trip.cancel();
                    } else if ("COMPLETE".equalsIgnoreCase(command)) {
                        trip.complete();
                    } else if ("STATUS".equalsIgnoreCase(command)) {
                        // No state change.
                    } else {
                        System.out.println("Unknown command: " + command);
                        continue;
                    }
                    System.out.println("Current status: " + trip.getStatus());
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getClass().getSimpleName() + ": " + messageOf(e));
                    System.out.println("Current status: " + trip.getStatus());
                }
            }
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getClass().getSimpleName() + ": " + messageOf(e));
        }
    }
}
