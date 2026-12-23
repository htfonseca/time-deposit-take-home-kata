package org.ikigaidigital.timedeposit.service.interest;

import org.ikigaidigital.timedeposit.model.TimeDeposit;

/**
 * Pays a fixed annual rate, one month at a time, while the deposit's age is eligible.
 */
abstract class FixedRateInterestRule implements InterestRule {
    private static final int MONTHS_PER_YEAR = 12;

    private final String planType;
    private final double annualRate;

    protected FixedRateInterestRule(String planType, double annualRate) {
        this.planType = planType;
        this.annualRate = annualRate;
    }

    protected abstract boolean isEligible(long ageInDays);

    @Override
    public final String planType() {
        return planType;
    }

    @Override
    public final double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (!isEligible(ageInDays)) {
            return 0;
        }
        // Kept in double, in this order: production rounding depends on it.
        return deposit.getBalance() * annualRate / MONTHS_PER_YEAR;
    }
}
