package org.ikigaidigital.timedeposit.service.interest;

public class BasicInterestRule extends FixedRateInterestRule {
    public BasicInterestRule() {
        super("basic", 0.01);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > 30;
    }
}
