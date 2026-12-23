package org.ikigaidigital.timedeposit.service.interest;

public class PremiumInterestRule extends FixedRateInterestRule {
    public PremiumInterestRule() {
        super("premium", 0.05);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > 45;
    }
}
