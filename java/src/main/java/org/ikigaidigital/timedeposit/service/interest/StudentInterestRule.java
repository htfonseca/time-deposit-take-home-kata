package org.ikigaidigital.timedeposit.service.interest;

public class StudentInterestRule extends FixedRateInterestRule {
    public StudentInterestRule() {
        super("student", 0.03);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > 30 && ageInDays < 366;
    }
}
