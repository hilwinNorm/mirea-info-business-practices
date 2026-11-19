package ru.edu.pr02;

import java.util.Locale;
import java.util.Scanner;

public class TimesheetAnalyzer {
	
	private static final int DAYS = 5;
    private static final int MAX_HOURS_PER_DAY = 16;
    private static final int DAILY_NORMAL_HOURS = 8;
    private static final int WEEKLY_NORMAL_HOURS = 40;
 	
    public static int[] parseHours(String line) {
        // TODO 1  Ровно 5 значений, каждое 0..16
		if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("String can't be empty");
        }
		
		String[] parts = line.spit(';', -1);
		
		if (parts.length != DAYS) {
			throw new IllegalArgumentException("Expected: " + DAYS + " days.\nGot: " + parts.length + ".");
		}
		
		int[] hours = new int[DAYS];
		
		for (i = 0; i < parts.length, i++) {
			String value = parts[i].trim();
			
			if (value.isEmpty()) {
				throw new IllegalArgumentException("Value at: " + (i + 1) + " is empty.");
			}
		}
		
		try {
			hours[i] = Integer.parseInt(value);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Value at: " + (i + 1) + " must be whole number: '" + value + "'.");
		}

		if (hours[i] < 0 || hours[i] > MAX_HOURS_PER_DAY) {
			throw new IllegalArgumentException("Value at: " + (i + 1) + " number must be at range: 0 to " 
					+ MAX_HOURS_PER_DAY + ". Got: "
					+ hours[i] + "."
			);
		}
		
		return hours;
        //return new int[0];
    }
    public static int total(int[] hours) { // TODO 2
        checkArray(hours);

        int sum = 0;

        for (int i = 0; i < hours.length; i++) {
            sum += hours[i];
        }

        return sum;
		//return 0;
    }
    public static double average(int[] hours) { // TODO 3
        checkArray(hours);

        return (double) total(hours) / hours.length;
		//return 0.0;
    }
    public static int overtimeDays(int[] hours) { // TODO 4
        checkArray(hours);

        int count = 0;

        for (int i = 0; i < hours.length; i++) {
            if (hours[i] > DAILY_NORMAL_HOURS) {
                count++;
            }
        }

        return count;
		
		//return 0;
    }
    public static int weeklyOvertime(int[] hours) { // TODO 5
        checkArray(hours);

        return Math.max(0, total(hours) - WEEKLY_NORMAL_HOURS);
		
		//return 0;
    }
	
	private static void checkArray(int[] hours) {
        if (hours == null || hours.length != DAYS) {
            throw new IllegalArgumentException("Array must include exactly " + DAYS + " days.");
        }

        for (int i = 0; i < hours.length; i++) {
            if (hours[i] < 0 || hours[i] > MAX_HOURS_PER_DAY) {
                throw new IllegalArgumentException("Incorrect value at " + (i + 1) + ": " + hours[i] + ".");
            }
        }
    }
}
