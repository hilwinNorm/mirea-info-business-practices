package ru.edu.pr01;

public class OrderCalculator {
	//private static final double VAT_RATE = 20.0;
	
    public static boolean isValid(int quantity, double unitPrice, double discountPercent) {
        // TODO 1
		if (quantity < 0 || quantity > 10000) {
			throw new IllegalArgumentException(String.format("Quantity %d is out of bounds (0-10000)", quantity));
		}
		
		if (!Double.isFinite(unitPrice) || unitPrice <= 0 || unitPrice > 5000000) {
			// %.2f formats the price to 2 decimal places
			throw new IllegalArgumentException(String.format("Unit price %.2f is out of bounds (0-5000000)", unitPrice));
		}
		if (!Double.isFinite(discountPercent) || 0 > discountPercent || discountPercent > 30) {
			throw new IllegalArgumentException(String.format("Discount %.1f%% is out of bounds (0-30%%)", discountPercent));
		}
		
		return true; 
	}

    public static double calculateBase(int quantity, double unitPrice) {
        // TODO 2
		return quantity * unitPrice;
		//return 0.0;
    }
    public static double applyDiscount(double base, double discountPercent) {
        // TODO 3
        return base * (1 - discountPercent / 100.0);
        //return base;
    }
    public static double calculateVat(double discounted, double vatPercent) {
        // TODO 4
		return discounted * vatPercent / 100.0;
		//return 0.0;
    }
    public static double calculateTotal(int quantity, double unitPrice, double discountPercent, double vatPercent) {
        // TODO 5  Использовать методы выше
		
		isValid(quantity, unitPrice, discountPercent);
		
		if (!Double.isFinite(vatPercent) || vatPercent < 0 || vatPercent > 100) {
			throw new IllegalArgumentException("Invalid VAT");
		}
        double base = calculateBase(quantity, unitPrice);
		double discounted = applyDiscount(base, discountPercent);
		double vat = calculateVat(discounted, vatPercent);
		
		return discounted + vat;
        //return 0.0;
    }
}
