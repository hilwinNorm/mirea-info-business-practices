package ru.edu.pr03;
public class ApprovalRouter {
    public static final long FINANCE_LIMIT = 500_000L;
    public ApprovalRoute route(long amount, boolean urgent, RiskLevel risk, boolean containsPersonalData) {
        // TODO 1  Реализовать правило с правильным приоритетом условий
		
		if (amount < 0) {
			throw new IllegalArgumentException("amount must be >= 0, got " + amount);
		}

		if (risk == null) {
			throw new IllegalArgumentException("risk is null");
		}
		
		if (amount > 5_000_000L) {
			return ApprovalRoute.BOARD_REVIEW;
		}
		
		if (containsPersonalData) {
			if (urgent) {
                return ApprovalRoute.COMBINED_REVIEW;
            }
			return ApprovalRoute.SECURITY_REVIEW;
		}
		
		if (risk == RiskLevel.HIGH) {
			return ApprovalRoute.DIRECTOR_REVIEW;
		}
		
		if (amount >= FINANCE_LIMIT) {
            return ApprovalRoute.FINANCE_REVIEW;
        }
		
		if (urgent && amount < FINANCE_LIMIT) {
            return ApprovalRoute.FAST_TRACK;
        }
		
        return ApprovalRoute.STANDARD;
    }
	/**
     * Вариант 10, часть Б.
     * Для критического риска применяется надбавка 100% к расчётной оплате.
     */
    public double addCriticalPay(long amount, RiskLevel risk, double rate) {
        if (risk == RiskLevel.CRITICAL) {
            return amount * rate * 2.0;
        }
        return amount * rate;
    }
}
